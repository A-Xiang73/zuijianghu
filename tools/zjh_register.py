#!/usr/bin/env python3
"""zjh_register.py — 绕过 APK 注册界面，直接向认证服建号并验证登录。

帧格式（TcpNetwork.SendData）：
    magic 0x2425 | u16(len = payload + 3) | u8 type | u16 cmd | payload
    type: 0 = NET 通道，3 = WAP 通道
    string: u16 长度 + UTF-8

注册命令：
    cmd 39 快速注册（服务端生成账号密码）
        u8 netType,u8 1,u8 9,u8 0,u8 61, bool isABB, u8 registAgain
        [string registName 当 registAgain!=0]
        string channel, string phone, u8 0, string ""
        回包 0xD9: u8 1 + string user + string pass + 服务器列表
    cmd 2 指定账号注册
        ...同上... + string user + string pass + string phone + string str3
        + u8 b + string str4 + string deviceInfo
        回包 0xFE

用法：
    python tools/zjh_register.py --host 127.0.0.1 --mode named --user test01 --pass 123456
    python tools/zjh_register.py --mode quick --save work/out/accounts.json
    python tools/zjh_register.py --probe
"""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import socket
import struct
import sys
import time

MAGIC = b"\x24\x25"
# 默认目标：原 APK 的认证服。当前 DNS 指向的 CDN 已不跑游戏协议，
# 实测可用目标是本地复刻服 127.0.0.1:29001。
DEFAULT_HOST = "pay.zjh.open91.cc.cd"
DEFAULT_PORT = 29001
DEFAULT_CHANNEL = "0001"

if hasattr(sys.stdout, "reconfigure"):
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    sys.stderr.reconfigure(encoding="utf-8", errors="replace")


def sstr(text: str) -> bytes:
    raw = text.encode("utf-8")
    return struct.pack(">H", len(raw)) + raw


def build_frame(cmd: int, payload: bytes = b"", ftype: int = 0) -> bytes:
    body = bytes([ftype]) + struct.pack(">H", cmd) + payload
    return MAGIC + struct.pack(">H", len(payload) + 3) + body


def recv_exact(sock: socket.socket, n: int) -> bytes | None:
    buf = bytearray()
    while len(buf) < n:
        chunk = sock.recv(n - len(buf))
        if not chunk:
            return None
        buf.extend(chunk)
    return bytes(buf)


def read_frame(sock: socket.socket) -> bytes | None:
    """读一个认证帧，返回 body = cmd(1) + payload。"""
    pre = recv_exact(sock, 2)
    if pre is None:
        return None
    while pre != MAGIC:
        nxt = recv_exact(sock, 1)
        if nxt is None:
            return None
        pre = pre[1:] + nxt
    head = recv_exact(sock, 2)
    if head is None:
        return None
    (length,) = struct.unpack(">H", head)
    if length <= 2 or length > 4096:
        return None
    # 服务端回包长度字段含自身 2 字节（build_auth_response: len(body)+2），
    # 请求侧 build_frame 则是 payload+3，不含自身，两端口径不同。
    return recv_exact(sock, length - 2)


class Reader:
    def __init__(self, data: bytes):
        self.data = data
        self.pos = 0

    def u8(self) -> int:
        v = self.data[self.pos]
        self.pos += 1
        return v

    def u16(self) -> int:
        (v,) = struct.unpack_from(">H", self.data, self.pos)
        self.pos += 2
        return v

    def i32(self) -> int:
        (v,) = struct.unpack_from(">i", self.data, self.pos)
        self.pos += 4
        return v

    def string(self) -> str:
        n = self.u16()
        raw = self.data[self.pos:self.pos + n]
        self.pos += n
        return raw.decode("utf-8", "replace")


def load_or_make_device(path: str) -> tuple[str, str]:
    """返回 (android_id, device_info)。android_id 持久化，重复注册同一设备。"""
    try:
        with open(path, encoding="utf-8") as f:
            state = json.load(f)
        return state["android_id"], state["device_info"]
    except (OSError, KeyError, ValueError):
        pass
    seed = f"{os.environ.get('COMPUTERNAME', 'zjh')}:{time.time_ns()}"
    android_id = hashlib.sha256(seed.encode()).hexdigest()[:16]
    model = "zjh-pc"
    device_info = model + "#" + model + "#" + model + "#10#10#unknown#10#unknown#unknown"
    device_info += "#zjh-device-v1:a:" + hashlib.sha256(
        f"zjh-device-v1:android:{android_id}".encode()).hexdigest()
    os.makedirs(os.path.dirname(path) or ".", exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump({"android_id": android_id, "device_info": device_info}, f, ensure_ascii=False, indent=2)
    return android_id, device_info


def register(host: str, port: int, mode: str, user: str, password: str, phone: str,
             channel: str, ftype: int, device_info: str, timeout: float) -> dict:
    t0 = time.time()
    sock = socket.create_connection((host, port), timeout=timeout)
    sock.settimeout(timeout)
    result = {"host": host, "port": port, "mode": mode, "type": ftype,
              "connect_ms": int((time.time() - t0) * 1000)}
    try:
        # 99 通道信息，原版连接后立即发送，服务端不回包
        sock.sendall(build_frame(99, b"\x00", ftype))

        head = bytes([2, 1, 9, 0, 61, 1, 0]) + sstr(channel)
        if mode == "quick":
            payload = head + sstr(phone) + b"\x00" + sstr("")
            cmd, ok_cmd = 39, 0xD9
        else:
            payload = (head + sstr(user) + sstr(password) + sstr(phone) + sstr("")
                       + b"\x00" + sstr("") + sstr(device_info))
            cmd, ok_cmd = 2, 0xFE
        sock.sendall(build_frame(cmd, payload, ftype))

        body = read_frame(sock)
        if body is None:
            result.update(ok=False, error="连接被关闭，无回包")
            return result
        result["resp_cmd"] = body[0]
        result["resp_hex"] = body.hex()
        if body[0] != ok_cmd:
            r = Reader(body[1:])
            try:
                code = r.u8()
                err = r.string()
                extra = r.string()
            except (IndexError, struct.error):
                code, err, extra = -1, "", ""
            result.update(ok=False, code=code, error=err, recommend=extra)
            return result

        r = Reader(body[1:])
        flag = r.u8()
        if mode == "quick":
            account = r.string()
            passwd = r.string()
        else:
            account, passwd = user, password
        result.update(ok=(flag == 1), user=account, password=passwd)
        if flag != 1:
            # 失败回包：u8 flag 之后紧跟 string 提示 + string 推荐账号
            try:
                rr = Reader(body[2:])
                result["error"] = rr.string()
                result["recommend"] = rr.string()
            except (IndexError, struct.error):
                result["error"] = f"注册被拒绝（flag={flag}）"
            return result

        # 立刻用 cmd 1 账号登录，验证账号可用并取服务器列表
        login = (bytes([2, 1, 9, 0, 61]) + sstr(channel) + sstr(account)
                 + sstr(passwd) + sstr(phone) + b"\x00" + sstr(device_info))
        sock.sendall(build_frame(1, login, ftype))
        body2 = read_frame(sock)
        if body2 is not None:
            result["login_cmd"] = body2[0]
            result["login_hex"] = body2.hex()
            if body2[0] == 0xFF and body2[1] == 1:
                lr = Reader(body2[2:])
                lr.u8()                    # phoneBind
                uid = lr.i32()
                count = lr.i32()
                servers = []
                for _ in range(max(0, min(count, 16))):
                    sid = lr.i32()
                    sname = lr.string()
                    shost = lr.string()
                    state = lr.u8()
                    role_count = lr.u8()
                    extra = lr.string()
                    servers.append({"id": sid, "name": sname, "host": shost,
                                    "state": state, "role_count": role_count,
                                    "extra": extra})
                result.update(login_ok=True, uid=uid, servers=servers)
        return result
    finally:
        sock.close()


def probe(host: str, port: int, timeout: float) -> dict:
    t0 = time.time()
    out = {"host": host, "port": port}
    try:
        sock = socket.create_connection((host, port), timeout=timeout)
        out["tcp_ok"] = True
        out["connect_ms"] = int((time.time() - t0) * 1000)
        sock.settimeout(2.0)
        try:
            sock.sendall(b"GET / HTTP/1.0\r\nHost: " + host.encode() + b"\r\n\r\n")
            banner = sock.recv(32)
            if banner.startswith(b"HTTP/"):
                out["http_gateway"] = banner.split(b"\r\n")[0].decode("latin-1")
                out["verdict"] = "端口由 HTTP 网关接管，非游戏认证服"
            else:
                out["banner"] = banner.hex()
        except socket.timeout:
            out["banner"] = None
        sock.close()
    except OSError as exc:
        out.update(tcp_ok=False, error=f"{type(exc).__name__}: {exc}")
    return out


def main() -> int:
    ap = argparse.ArgumentParser(description="醉江湖认证服直连注册 / 连通性探测")
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--mode", choices=("quick", "named"), default="quick")
    ap.add_argument("--user", default="")
    ap.add_argument("--pass", dest="password", default="123456")
    ap.add_argument("--phone", default="")
    ap.add_argument("--channel", default=DEFAULT_CHANNEL)
    ap.add_argument("--type", type=int, choices=(0, 3), default=0)
    ap.add_argument("--timeout", type=float, default=8.0)
    ap.add_argument("--device-file", default="work/out/device.json")
    ap.add_argument("--save", default="")
    ap.add_argument("--probe", action="store_true", help="只测连通性")
    args = ap.parse_args()

    if args.probe:
        print(json.dumps(probe(args.host, args.port, args.timeout), ensure_ascii=False, indent=2))
        return 0

    if args.mode == "named" and not args.user:
        print("named 模式需要 --user", file=sys.stderr)
        return 2

    _android_id, device_info = load_or_make_device(args.device_file)
    try:
        result = register(args.host, args.port, args.mode, args.user, args.password,
                          args.phone, args.channel, args.type, device_info, args.timeout)
    except OSError as exc:
        result = {"ok": False, "host": args.host, "port": args.port,
                  "error": f"{type(exc).__name__}: {exc}"}

    print(json.dumps(result, ensure_ascii=False, indent=2))
    if args.save and result.get("ok"):
        os.makedirs(os.path.dirname(args.save) or ".", exist_ok=True)
        rows = []
        if os.path.exists(args.save):
            try:
                with open(args.save, encoding="utf-8") as f:
                    rows = json.load(f)
                if not isinstance(rows, list):
                    rows = [rows]
            except ValueError:
                rows = []
        rows.append(result)
        with open(args.save, "w", encoding="utf-8") as f:
            json.dump(rows, f, ensure_ascii=False, indent=2)
        print(f"已保存: {args.save}")
    return 0 if result.get("ok") else 1


if __name__ == "__main__":
    raise SystemExit(main())
