#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""zjh_live_client.py —— 直接对原服认证网关发协议帧，绕过 APK 的注册/登录界面。

目标：pay.zjh.open91.cc.cd:29001（T4game 认证网关，type 0 = NET 通道）
帧格式（TcpNetwork.SendData / PageIo.readFrame）：
    magic 0x2425 | u16(len) | u8 type | u16 cmd | payload
    请求 len = len(payload) + 3
    响应 len = len(body) + 2，读取 len - 2；body[0] = 有符号 cmd
    string = u16(len) + UTF-8

同端口还跑着月卡通道（TLS + 明文 9253 帧，见 MonthlyWire.java）：
  z=0 验证账号 → 回包带 challenge（36 字符 UUID）
  z=1 提交兑换码 → 必须同一条 TLS 连接、带同一个 challenge，且 z=1 时密码字段必须为空
所以 --monthly 是查询，--monthly-code 是一次连接内先验证再兑换。

用法：
    python tools/zjh_live_client.py probe
    python tools/zjh_live_client.py register --user zjhlive01 --pass zjh123456
    python tools/zjh_live_client.py login    --user zjhlive01 --pass zjh123456
    python tools/zjh_live_client.py monthly  --user zjha001  --pass zjh123456
    python tools/zjh_live_client.py monthly  --user zjha001  --pass zjh123456 --monthly-code ABCD-1234
    python tools/zjh_live_client.py all      --user zjhlive02
"""

from __future__ import annotations

import argparse
import json
import os
import socket
import ssl
import struct
import sys
import time
import uuid

if hasattr(sys.stdout, "reconfigure"):
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    sys.stderr.reconfigure(encoding="utf-8", errors="replace")

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DEFAULT_HOST = "pay.zjh.open91.cc.cd"
DEFAULT_PORT = 29001
MAGIC = b"\x24\x25"
DEFAULT_DEVICE = ("zjh-pc#zjh-pc#zjh-pc#10#10#unknown#10#unknown#unknown"
                  "#zjh-device-v1:a:9f4c7b0dc72824d8984b205e577add7ae0a42328f48764f90c14667cd845802c")

OP_LOGIN_RSP = -1
OP_REGIST_RSP = -2
OP_MONTHLY = 216


def sstr(text: str) -> bytes:
    raw = text.encode("utf-8")
    return struct.pack(">H", len(raw)) + raw


def build_frame(cmd: int, payload: bytes = b"", ftype: int = 0) -> bytes:
    return MAGIC + struct.pack(">H", len(payload) + 3) + bytes([ftype]) + struct.pack(">H", cmd) + payload


def _recv_exact(sock, n: int):
    buf = bytearray()
    while len(buf) < n:
        chunk = sock.recv(n - len(buf))
        if not chunk:
            return None
        buf.extend(chunk)
    return bytes(buf)


def read_frame(sock, timeout: float = 6.0):
    sock.settimeout(timeout)
    pre = b""
    while True:
        c = sock.recv(1)
        if not c:
            return None
        pre += c
        if len(pre) >= 2 and pre[-2:] == MAGIC:
            break
    head = _recv_exact(sock, 2)
    if head is None:
        return None
    (length,) = struct.unpack(">H", head)
    if length <= 2 or length > 8192:
        return None
    return _recv_exact(sock, length - 2)


def login_payload(channel: str, user: str, pwd: str, device: str) -> bytes:
    """T4game.java:1048 sendLoginMessage。空串 = 手机号；isABB = false。"""
    return (bytes([2, 1, 9, 0, 61]) + sstr(channel) + sstr(user) + sstr(pwd)
            + sstr("") + b"\x00" + sstr(device))


def register_payload(channel: str, user: str, pwd: str, device: str) -> bytes:
    """T4game.java:1109 sendRegiserMessage；registAgain=0 表示首次注册。"""
    return (bytes([2, 1, 9, 0, 61, 1, 0]) + sstr(channel) + sstr(user) + sstr(pwd)
            + sstr("") + sstr("") + b"\x00" + sstr("") + sstr(device))


def describe(body: bytes) -> dict:
    if not body:
        return {"op": None, "text": None}
    op = body[0] - 256 if body[0] > 127 else body[0]
    out = {"op": op, "flag": body[1] if len(body) > 1 else None}
    # 回包尾部：u8 长度 + UTF-8 文案（0x3F=63 字节，正好是那句 21 字月卡提示）；
    # 报错回包在文案后还跟 `00 + u16 长度 + 回显参数`（如重复注册回显账号名）。
    text = None
    if len(body) > 4 and body[3] <= len(body) - 4:
        try:
            text = body[4:4 + body[3]].decode("utf-8")
        except UnicodeDecodeError:
            text = None
    out["text"] = text
    if len(body) > 4 and len(body) > 4 + body[3]:
        out["echo_hex"] = body[4 + body[3]:].hex()
    return out


def tcp_call(host, port, cmd, payload, label, timeout=8.0) -> dict:
    s = socket.create_connection((host, port), timeout=timeout)
    peer = s.getpeername()[0]
    s.sendall(build_frame(99, b"\x00"))
    hs = read_frame(s, 4)
    s.sendall(build_frame(cmd, payload))
    try:
        body = read_frame(s, timeout)
    except socket.timeout:
        body = b""
    s.close()
    rec = {"label": label, "peer_ip": peer, "cmd": cmd,
           "req_hex": build_frame(cmd, payload).hex(),
           "handshake_hex": hs.hex() if hs else None,
           "resp_hex": body.hex() if body else ""}
    rec.update(describe(body or b""))
    return rec


class _R:
    def __init__(self, data):
        self.d = data
        self.i = 0

    def take(self, n):
        v = self.d[self.i:self.i + n]
        self.i += n
        return v

    def u8(self):
        return self.take(1)[0]

    def u16(self):
        return struct.unpack(">H", self.take(2))[0]

    def i32(self):
        return struct.unpack(">i", self.take(4))[0]

    def i64(self):
        return struct.unpack(">q", self.take(8))[0]

    def fld(self):
        return self.take(self.u16())


def _monthly_connect(host, port):
    raw = socket.create_connection((host, port), timeout=8)
    ctx = ssl.SSLContext(ssl.PROTOCOL_TLS_CLIENT)
    ctx.check_hostname = False
    ctx.verify_mode = ssl.CERT_NONE
    return ctx.wrap_socket(raw, server_hostname=None)


def _monthly_exchange(tls, uid, z, user, pwd, challenge, code, device):
    """一帧 9253 请求，对应 MonthlyWire.java:82 request(str, str2, str3, z, str4)。
    z=False：(user, pwd, "", "", device)
    z=True ：(user, "", challenge, 兑换码, "")   ← 密码位必须为空，否则客户端自己就抛异常
    """
    body = (bytes([2]) + sstr(uid) + bytes([1 if z else 0]) + sstr(user) + sstr(pwd)
            + sstr(challenge) + sstr(code) + sstr(device))
    req = struct.pack(">HH", 9253, len(body) + 3) + bytes([3]) + struct.pack(">H", 40) + body
    tls.sendall(req)
    hdr = _recv_exact(tls, 2)
    if hdr != MAGIC:
        return req, None, "bad magic " + (hdr.hex() if hdr else "eof")
    head = _recv_exact(tls, 2)
    if head is None:
        return req, None, "eof on length"
    (length,) = struct.unpack(">H", head)
    data = _recv_exact(tls, length - 2) or b""
    return req, data, None


def _monthly_parse(data, uid, label, ver=None, cipher=None) -> dict:
    r = _R(data)
    rec = {"label": label, "tls": ver, "cipher": cipher, "resp_hex": data.hex()}
    rec["op"], rec["ver"] = r.u8(), r.u8()
    rec["uuid_match"] = r.fld().decode("utf-8", "replace") == uid
    rec["state"] = r.u8()
    rec["challenge"] = r.fld().decode("utf-8", "replace")
    rec["account"] = r.i32()
    rec["expiry"] = r.i64()
    rec["pending_min"] = r.i64()
    rec["message"] = r.fld().decode("utf-8", "replace")
    return rec


def monthly_query(host, port, user, pwd, device="monthly") -> dict:
    """z=0：只查账号在月卡库里的 state / expiry。"""
    tls = _monthly_connect(host, port)
    ver, cipher = tls.version(), (tls.cipher()[0] if tls.cipher() else None)
    uid = str(uuid.uuid4())
    try:
        req, data, err = _monthly_exchange(tls, uid, False, user, pwd, "", "", device)
    finally:
        tls.close()
    if err:
        return {"label": "monthly " + user, "error": err}
    rec = _monthly_parse(data, uid, "monthly " + user, ver, cipher)
    rec["req_hex"] = req.hex()
    return rec


def monthly_redeem(host, port, user, pwd, code, device="monthly") -> list:
    """同一条 TLS 连接内 z=0 拿 challenge → z=1 提交兑换码。
    challenge 单次有效，账号校验失败（state != 1）时直接停，不浪费一次提交。
    """
    tls = _monthly_connect(host, port)
    ver, cipher = tls.version(), (tls.cipher()[0] if tls.cipher() else None)
    out = []
    try:
        uid = str(uuid.uuid4())
        req, data, err = _monthly_exchange(tls, uid, False, user, pwd, "", "", device)
        if err:
            return [{"label": "monthly-verify " + user, "error": err}]
        first = _monthly_parse(data, uid, "monthly-verify " + user, ver, cipher)
        first["req_hex"] = req.hex()
        out.append(first)
        if first["state"] != 1 or not first["challenge"]:
            return out
        uid2 = str(uuid.uuid4())
        req2, data2, err2 = _monthly_exchange(
            tls, uid2, True, user, "", first["challenge"], code, "")
        if err2:
            out.append({"label": "monthly-redeem " + user, "error": err2})
            return out
        second = _monthly_parse(data2, uid2, "monthly-redeem " + user, ver, cipher)
        second["req_hex"] = req2.hex()
        out.append(second)
    finally:
        tls.close()
    return out


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("action", choices=["probe", "register", "login", "monthly", "all"])
    ap.add_argument("--host", default=DEFAULT_HOST)
    ap.add_argument("--port", type=int, default=DEFAULT_PORT)
    ap.add_argument("--channel", default="0001")
    ap.add_argument("--user", default="")
    ap.add_argument("--pass", dest="password", default="zjh123456")
    ap.add_argument("--device", default=DEFAULT_DEVICE)
    ap.add_argument("--save", default="")
    ap.add_argument("--monthly-code", default="",
                    help="月卡兑换码；给出时在同一条 TLS 连接内先 z=0 验证再 z=1 提交")
    args = ap.parse_args(argv)

    if args.action in ("register", "login", "all", "monthly") and not args.user:
        ap.error("--user 必填")

    log = []
    if args.action == "probe":
        log.append(tcp_call(args.host, args.port, 99, b"\x00", "handshake cmd99"))
        log.append(tcp_call(args.host, args.port, 34, b"", "server ctrl flag cmd34"))
    if args.action in ("register", "all"):
        log.append(tcp_call(args.host, args.port, 2,
                            register_payload(args.channel, args.user, args.password, args.device),
                            "register " + args.user))
        time.sleep(0.4)
    if args.action in ("login", "all"):
        log.append(tcp_call(args.host, args.port, 1,
                            login_payload(args.channel, args.user, args.password, args.device),
                            "login " + args.user))
    if args.action in ("monthly", "all"):
        if args.monthly_code:
            log.extend(monthly_redeem(args.host, args.port, args.user,
                                      args.password, args.monthly_code))
        else:
            log.append(monthly_query(args.host, args.port, args.user, args.password))

    for rec in log:
        print(json.dumps(rec, ensure_ascii=False))
    if args.save:
        os.makedirs(os.path.dirname(os.path.abspath(args.save)), exist_ok=True)
        json.dump(log, open(args.save, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
        print("saved", args.save)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
