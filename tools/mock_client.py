"""不依赖游戏客户端的 M2/M3/M4 全链路回归：

auth 登录 → 277 → 20(0 角色) → 18 → 16 建角 → 20(1 角色) → 6 →
7/609/2/27/33/28/29/30/31/44/125/32 → 10/132×9 → 39 → 133 →
120/122 接任务 → 136 打怪 → 137/140 → 击杀 132/109/139/68/42 →
45 传送 → 32 → 10/132×9 → 20(地图已更新) → 22 删角 → 20(0) → 217。
"""

from __future__ import annotations

import socket
import struct
import sys
import time

HOST = sys.argv[1] if len(sys.argv) > 1 else "127.0.0.1"
AUTH_PORT = int(sys.argv[2]) if len(sys.argv) > 2 else 29001
GAME_PORT = int(sys.argv[3]) if len(sys.argv) > 3 else 29002

JOIN_PUSHES = [7, 609, 2, 27, 33, 28, 29, 30, 31, 44, 125, 32]
SCENE_SPRITES = 8                      # 4 NPC + 4 怪物（132 不含自身）


def sstr(s: str) -> bytes:
    b = s.encode("utf-8")
    return struct.pack(">H", len(b)) + b


def auth_frame(cmd: int, payload: bytes, ftype: int = 0) -> bytes:
    body = bytes([ftype]) + struct.pack(">H", cmd) + payload
    return b"\x24\x25" + struct.pack(">H", len(body)) + body


def game_frame(cmd: int, payload: bytes, sid: int = 1) -> bytes:
    body = b"\xFD" + bytes([sid]) + struct.pack(">H", cmd) + payload
    return b"\x24\x25" + struct.pack(">H", len(body)) + body


def _recv_exact(s: socket.socket, n: int) -> bytes:
    data = b""
    while len(data) < n:
        chunk = s.recv(n - len(data))
        if not chunk:
            raise EOFError
        data += chunk
    return data


def recv_frame(s: socket.socket) -> bytes:
    """返回 S→C 的 body（认证：cmd+payload；游戏：FD+sid+cmd+payload）."""
    head = _recv_exact(s, 2)
    while head != b"\x24\x25":
        head = head[1:] + _recv_exact(s, 1)
    ln = struct.unpack(">H", _recv_exact(s, 2))[0]
    return _recv_exact(s, ln - 2)


def rd_string(data: bytes, off: int):
    n = struct.unpack_from(">H", data, off)[0]
    return data[off + 2:off + 2 + n].decode("utf-8", "replace"), off + 2 + n


def parse_game(body: bytes) -> tuple[int, bytes]:
    assert body[0] == 0xFD, f"missing FD prefix: {body[:8].hex()}"
    sid = body[1]
    assert sid == 1, f"unexpected serverId {sid}"
    cmd = struct.unpack_from(">H", body, 2)[0]
    return cmd, body[4:]


def expect(s: socket.socket, cmd: int) -> bytes:
    body = recv_frame(s)
    got, payload = parse_game(body)
    assert got == cmd, f"expected cmd {cmd}, got {got} ({body.hex()})"
    return payload


def sprite_info(payload: bytes) -> dict:
    name_len = struct.unpack_from(">H", payload, 32)[0]
    return {
        "id": struct.unpack_from(">i", payload, 0)[0],
        "type": payload[4],
        "action": payload[6],
        "can_hit": payload[14],
        "hp": struct.unpack_from(">i", payload, 16)[0],
        "name": payload[34:34 + name_len].decode("utf-8", "replace"),
    }


def find_monsters(sprites: list[bytes]) -> list[dict]:
    return [info for info in (sprite_info(p) for p in sprites)
            if info["can_hit"] == 1 and info["hp"] > 0]


def main() -> None:
    try:
        sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    except (AttributeError, ValueError):
        pass
    stamp = int(time.time() * 1000) % 1000000
    user = f"mock{stamp}"
    password = "mock123"

    # ---------- auth ----------
    a = socket.create_connection((HOST, AUTH_PORT), timeout=8)
    a.sendall(auth_frame(99, b"\x00"))
    a.sendall(
        auth_frame(
            1,
            bytes([2, 1, 9, 0, 61]) + sstr("0001") + sstr(user) + sstr(password) + sstr("") + b"\x00" + sstr(""),
        )
    )
    data = recv_frame(a)
    assert data[0] == 0xFF and data[1] == 1, data.hex()
    uid = struct.unpack_from(">i", data, 3)[0]
    off = 3 + 4                       # phoneBind + uid
    count = struct.unpack_from(">i", data, off)[0]
    off += 4
    sid = struct.unpack_from(">i", data, off)[0]
    off += 4
    name, off = rd_string(data, off)
    host, off = rd_string(data, off)
    print(f"auth ok uid={uid} servers={count} first={sid}:{name} {host}")
    a.close()

    # ---------- game ----------
    g = socket.create_connection((HOST, GAME_PORT), timeout=8)

    g.sendall(game_frame(277, struct.pack(">h", 0) + bytes([1, 9, 0, 64]) + sstr("0001") + struct.pack(">i", uid) + sstr(password)))
    p = expect(g, 277)
    assert p == b"\x01\x00\x00", p.hex()
    print("277 ok")

    g.sendall(game_frame(20, b"\x01"))
    p = expect(g, 20)
    assert p[0] == 1 and p[1] == 0, p.hex()
    print("20 空角色列表 ok")

    g.sendall(game_frame(18, b""))
    p = expect(g, 18)
    assert p[0] == 1 and p[1] == 6, p[:2].hex()
    print("18 建角模板 ok")

    role_name = f"试剑{stamp % 10000}"
    g.sendall(game_frame(16, sstr(role_name) + bytes([0, 0]) + struct.pack(">h", 3001) + struct.pack(">h", 4001)))
    p = expect(g, 16)
    assert p[0] == 1, f"create failed code={p[0]}"
    role_id = struct.unpack_from(">i", p, 1)[0]
    print(f"16 建角 ok roleId={role_id} name={role_name}")

    g.sendall(game_frame(20, b"\x00"))
    p = expect(g, 20)
    assert p[0] == 1 and p[1] == 1, p.hex()
    assert struct.unpack_from(">i", p, 2)[0] == role_id
    print("20 角色列表 1 个 ok")

    g.sendall(
        game_frame(
            6,
            bytes([1, 9, 0, 61])
            + sstr("0001")
            + struct.pack(">i", uid)
            + sstr(password)
            + struct.pack(">i", role_id),
        )
    )
    for want in JOIN_PUSHES:
        payload = expect(g, want)
        print(f"  join push {want} len={len(payload)} ok")

    g.sendall(game_frame(10, b""))
    expect(g, 10)
    expect(g, 132)                       # 自身
    scene_sprites = [expect(g, 132) for _ in range(SCENE_SPRITES)]
    monsters = find_monsters(scene_sprites)
    assert len(monsters) == 4, monsters
    print(f"10 + 132×{SCENE_SPRITES + 1} ok, 怪物 {len(monsters)} 只")

    # ---- M4: 接任务 → 打怪 → 掉血 → 死亡 → 得经验 ----
    npc_id = 900000 + 1001 * 10
    g.sendall(game_frame(120, struct.pack(">i", npc_id)))
    expect(g, 120)
    g.sendall(game_frame(122, struct.pack(">i", 100001)))
    accepted = expect(g, 122)
    assert accepted[0] == 0, accepted.hex()
    print("120/122 接取任务 ok")

    total_exp = 0
    for monster in monsters[:3]:
        hp = 1
        while hp > 0:
            payload = (struct.pack(">i", monster["id"]) + bytes([2])
                       + struct.pack(">hh", 0, 0) + bytes([1, 1, 2])
                       + struct.pack(">h", 1) + struct.pack(">hh", 0, 0) + b"\x00")
            g.sendall(game_frame(136, payload))
            expect(g, 137)
            hpmp = expect(g, 140)
            hp = struct.unpack_from(">i", hpmp, 5)[0]
            print(f"  136 → 140 {monster['name']} hp={hp}")
        despawn = expect(g, 132)
        assert despawn[6] == 1
        expect(g, 140)                   # 自身 HP/MP
        total_exp = struct.unpack(">q", expect(g, 109))[0]
        expect(g, 139)
        expect(g, 68)
        expect(g, 42)
        print(f"  击杀 {monster['name']} → 132 离场 / 109 exp={total_exp}")

    g.sendall(game_frame(123, struct.pack(">i", npc_id)
                         + struct.pack(">i", 100001) + b"\x00"))
    delivered = expect(g, 123)
    assert delivered[0] == 0
    expect(g, 139)
    expect(g, 68)
    print("123 交任务 + 139/68 奖励 ok")

    g.sendall(game_frame(39, b""))
    p = expect(g, 39)
    assert len(p) > 20, p.hex()
    print(f"39 属性 len={len(p)} ok")

    # worldX=120, worldY=140, dir=2, action=0
    g.sendall(game_frame(133, bytes([0, 120, 140, 2 << 5])))
    print("133 移动上行 ok")

    g.sendall(game_frame(45, b"\x00"))       # 1001 的 area 0 → 1002
    p = expect(g, 32)
    scene_id = struct.unpack_from(">h", p, 1)[0]
    assert scene_id == 1002, f"expected 1002, got {scene_id}"
    print("45 传送 → 32 scene=1002 ok")

    g.sendall(game_frame(10, b""))
    expect(g, 10)
    expect(g, 132)
    for _ in range(SCENE_SPRITES):
        expect(g, 132)
    print(f"传送后 10 + 132×{SCENE_SPRITES + 1} ok")

    g.sendall(game_frame(20, b"\x01"))
    p = expect(g, 20)
    assert p[0] == 1 and p[1] == 1
    map_name, _ = rd_string(p, 6)          # status,count,roleId
    assert map_name == "鹤渡镇", map_name
    print(f"20 地图已持久化 ok map={map_name}")

    g.sendall(game_frame(22, struct.pack(">i", role_id) + sstr("")))
    assert expect(g, 22) == b"\x01"
    print("22 删角 ok")

    g.sendall(game_frame(20, b"\x01"))
    p = expect(g, 20)
    assert p[0] == 1 and p[1] == 0
    print("20 删角后 0 个 ok")

    g.sendall(game_frame(217, b"\x00" + struct.pack(">i", 0)))
    assert expect(g, 217) == b"\x00\x00"
    print("217 退出 ok")
    g.close()
    print("M2/M3/M4 mock client: ALL OK")


if __name__ == "__main__":
    main()
