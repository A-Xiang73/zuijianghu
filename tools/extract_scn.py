"""批量解析客户端 .scn 地图文件，生成场景表与传送门连通图。

格式来源（全部按反编译实现，非猜测）：
  com/t4game/GScene.java:1041-1129        init()
  com/t4game/GScene.java:293-327          initTileImageData()
  com/t4game/GScene.java:256-273          initDoodedData()  每项 7 字节
  com/t4game/GScene.java:275-291          initSingleClipData() 每项 6 字节
  com/t4game/GTransferArea.java:29-71     传送区域，点表每点 2 字节
  com/t4game/GSceneBackLayer.java:97-160  远景层（mapType & 0x80）

实测校准点：1001.scn tile 段止于 227，map_gs = 45*42*2 = 3780，
终点 11155 正好读完；183 个文件里 182 个零残留。

用法：
  python tools/extract_scn.py                       # 默认目录 + 默认输出
  python tools/extract_scn.py --scn DIR --out FILE  # 指定
"""

from __future__ import annotations

import argparse
import json
import os
import struct
import sys

GRID = 20  # GMap.setWinGridSize(20, 20)，1 格 = 20 像素
PNG_SIG = b"\x89PNG\r\n\x1a\n"


class SceneParseError(Exception):
    def __init__(self, msg: str, pos: int):
        super().__init__(f"{msg} @ {pos}")
        self.pos = pos


class Reader:
    def __init__(self, data: bytes):
        self.data = data
        self.pos = 0

    def remaining(self) -> int:
        return len(self.data) - self.pos

    def u8(self) -> int:
        if self.pos + 1 > len(self.data):
            raise SceneParseError("u8 越界", self.pos)
        v = self.data[self.pos]
        self.pos += 1
        return v

    def u16(self) -> int:
        if self.pos + 2 > len(self.data):
            raise SceneParseError("u16 越界", self.pos)
        v = struct.unpack_from(">H", self.data, self.pos)[0]
        self.pos += 2
        return v

    def i16(self) -> int:
        if self.pos + 2 > len(self.data):
            raise SceneParseError("i16 越界", self.pos)
        v = struct.unpack_from(">h", self.data, self.pos)[0]
        self.pos += 2
        return v

    def i32(self) -> int:
        if self.pos + 4 > len(self.data):
            raise SceneParseError("i32 越界", self.pos)
        v = struct.unpack_from(">i", self.data, self.pos)[0]
        self.pos += 4
        return v

    def take(self, n: int) -> bytes:
        if n < 0 or self.pos + n > len(self.data):
            raise SceneParseError(f"需要 {n} 字节", self.pos)
        v = self.data[self.pos:self.pos + n]
        self.pos += n
        return v

    def utf8(self) -> str:
        n = self.u16()
        if n <= 0:
            return ""
        if n > 4096:
            raise SceneParseError(f"UTF 长度异常 {n}", self.pos - 2)
        raw = self.take(n)
        return raw.decode("utf-8", "replace")


def _dood_layer(r: Reader) -> int:
    """initDoodedData：u16 数量 + 每项 7 字节（三个 short + 一个 byte）。"""
    cnt = r.u16()
    r.take(cnt * 7)
    return cnt


def _clip_layer(r: Reader) -> int:
    """initSingleClipData：u16 数量 + 每项 6 字节（三个 short）。"""
    cnt = r.u16()
    r.take(cnt * 6)
    return cnt


def _center(points: list[tuple[int, int]]) -> tuple[int, int]:
    xs = [p[0] for p in points]
    ys = [p[1] for p in points]
    # GTransferArea.java:69-70
    return (GRID * (max(xs) + min(xs) + 1)) // 2, (GRID * (max(ys) + min(ys) + 1)) // 2


def parse_scene(data: bytes) -> dict:
    """解析单个 .scn。返回场景信息；尾部不完整时仍返回核心字段。"""
    r = Reader(data)
    gw = r.u16() & 0x3FFF
    gh = r.u16()
    if not (1 <= gw <= 512 and 1 <= gh <= 512):
        raise SceneParseError(f"地图尺寸异常 {gw}x{gh}", 0)

    packed = r.u16()
    rows = (packed >> 4) + (1 if (packed & 15) else 0)
    img_cnt = r.u8()
    tiles = 0
    for _ in range(img_cnt):
        r.u16()          # imgId
        n = r.u16()
        r.take(n * 4)    # 每格 4 字节
        tiles += n

    anim_cnt = r.u8()
    for _ in range(anim_cnt):
        r.u8(); r.u8(); r.u8()   # playType / minInterval / maxInterval
        fr = r.u8()
        r.take(fr * 3)

    r.take(gw * gh * 2)          # map_gs

    obj_cnt = r.u8()
    r.take(obj_cnt * 2)          # dood 对象 id 表
    dood_counts = [_dood_layer(r) for _ in range(4)]

    clip_img_cnt = r.u8()
    r.take(clip_img_cnt * 2)
    clip_counts = [_clip_layer(r) for _ in range(3)]

    area_cnt = r.u8()
    areas = []
    for _ in range(area_cnt):
        aid = r.u8()
        atype = r.u8()
        target = None
        target_area = None
        name = ""
        if atype == 0:
            target = r.i16()
            if target != -1:
                name = r.utf8()
                target_area = r.u8()
        pc = r.u8()
        # GTransferArea.init (classes.dex:77-89): 先读 gy 再读 gx，点表存 (gx, gy)
        pts = []
        for _ in range(pc):
            gy, gx = r.u8(), r.u8()
            pts.append((gx, gy))
        if any(x > 255 or y > 255 for x, y in pts):
            raise SceneParseError("传送点坐标越界", r.pos - pc * 2)
        areas.append({
            "id": aid,
            "type": atype,
            "target": target,
            "target_area": target_area,
            "name": name,
            "points": pts,
            "center": _center(pts) if pts else (100, 100),
        })

    back_color = r.i32()
    map_type = r.u8()
    country = r.u8()
    world_map = r.u8()
    music = r.u8()
    name = r.utf8()
    entrance = r.u16()

    core = {
        "name": name,
        "gw": gw,
        "gh": gh,
        "entrance": entrance,
        "map_type": map_type,
        "country": country,
        "world_map": world_map,
        "music": music,
        "back_color": back_color,
        "tiles": tiles,
        "rows": rows,
        "dood": dood_counts,
        "clips": clip_counts,
        "areas": areas,
    }

    # 远景层 + 小地图：GSceneBackLayer.init + 末尾 int 长度 + 图片字节
    tail_start = r.pos
    try:
        if map_type & 0x80:
            bgw = r.u16()
            bgh = r.u16()
            if not (1 <= bgw <= 512 and 1 <= bgh <= 512):
                raise SceneParseError(f"远景层尺寸异常 {bgw}x{bgh}", r.pos - 4)
            n1 = r.u8()
            if n1:
                r.u16()
                r.take(n1 * 3)
            n2 = r.u8()
            if n2:
                r.u16()
                r.take(n2 * 6)
            n3 = r.u8()
            r.take(n3 * 4)
            core["back_layer"] = {"gw": bgw, "gh": bgh, "tiles": n1, "clips": n2, "fills": n3}
        small_len = r.i32()
        if small_len < 0:
            raise SceneParseError(f"小地图长度异常 {small_len}", r.pos - 4)
        r.take(small_len)
        if r.remaining() != 0:
            raise SceneParseError(f"残留 {r.remaining()} 字节", r.pos)
        core["tail_ok"] = True
        return core
    except SceneParseError as exc:
        # 已知特例：2001.scn 远景层后多出 7664 字节，但小地图仍在文件末尾。
        sig = data.rfind(PNG_SIG)
        if sig >= 4 and struct.unpack_from(">i", data, sig - 4)[0] == len(data) - sig:
            core["tail_ok"] = False
            core["tail_bytes"] = sig - tail_start
            core["tail_error"] = str(exc)
            return core
        raise


def build_graph(scenes: dict[str, dict]) -> tuple[list[dict], list[str]]:
    """按传送区域生成有向边；目标点取目标场景同名区域中心，否则取目标场景首个区域。"""
    edges: list[dict] = []
    warnings: list[str] = []
    for sid, scene in scenes.items():
        for area in scene["areas"]:
            if area["type"] != 0 or area["target"] is None or area["target"] < 0:
                continue
            target = str(area["target"])
            if target not in scenes:
                warnings.append(f"{sid} 区域 {area['id']} 指向不存在的场景 {target}")
                continue
            dst_areas = scenes[target]["areas"]
            pick = next((a for a in dst_areas if a["id"] == area["target_area"]), None)
            if pick is None and dst_areas:
                pick = dst_areas[0]
            spawn = pick["center"] if pick else [100, 100]
            edges.append({
                "from": int(sid),
                "area": area["id"],
                "to": int(target),
                "to_area": area["target_area"],
                "name": area["name"],
                "center": list(area["center"]),
                "spawn": list(spawn),
            })
    return edges, warnings


def extract(scn_dir: str) -> dict:
    files = sorted(f for f in os.listdir(scn_dir) if f.endswith(".scn"))
    scenes: dict[str, dict] = {}
    errors: list[dict] = []
    for fname in files:
        path = os.path.join(scn_dir, fname)
        sid = os.path.splitext(fname)[0]
        if not sid.isdigit():
            continue
        with open(path, "rb") as f:
            data = f.read()
        try:
            scenes[sid] = parse_scene(data)
        except SceneParseError as exc:
            errors.append({"file": fname, "error": str(exc)})
    edges, warnings = build_graph(scenes)
    return {
        "scene_count": len(scenes),
        "grid": GRID,
        "scenes": scenes,
        "edges": edges,
        "warnings": warnings + [f"{e['file']}: {e['error']}" for e in errors],
    }


def main(argv: list[str] | None = None) -> int:
    base = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    ap = argparse.ArgumentParser(description="解析 .scn 并生成场景连通图")
    ap.add_argument("--scn", default=os.path.join(base, "work", "res", "resources", "data", "scn"))
    ap.add_argument("--out", default=os.path.join(base, "server", "config", "scenes.json"))
    ap.add_argument("--quiet", action="store_true")
    args = ap.parse_args(argv)

    result = extract(args.scn)
    os.makedirs(os.path.dirname(args.out), exist_ok=True)
    with open(args.out, "w", encoding="utf-8", newline="\n") as f:
        json.dump(result, f, ensure_ascii=False, separators=(",", ":"))

    if not args.quiet:
        ok = sum(1 for s in result["scenes"].values() if s.get("tail_ok"))
        print(f"scenes={result['scene_count']} tail_ok={ok} edges={len(result['edges'])}")
        for w in result["warnings"]:
            print("WARN", w)
    return 0 if result["scene_count"] else 1


if __name__ == "__main__":
    sys.exit(main())
