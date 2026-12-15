"""导出 DEX 中某个方法的指令流（只解码 invoke/const，够核对 IoBuffer 读序）.

用法：
    python tools/dex_method.py work/analysis/classes.dex com.t4game.GameWorld processSpriteSkillResultMessage
"""

from __future__ import annotations

import struct
import sys


def u16(b, o): return struct.unpack_from("<H", b, o)[0]
def u32(b, o): return struct.unpack_from("<I", b, o)[0]


def uleb(b, o):
    result = shift = 0
    while True:
        byte = b[o]
        o += 1
        result |= (byte & 0x7F) << shift
        if not byte & 0x80:
            return result, o
        shift += 7


def read_strings(data):
    n, off = u32(data, 0x38), u32(data, 0x3C)
    out = []
    for i in range(n):
        p = u32(data, off + i * 4)
        ln, q = uleb(data, p)
        out.append(data[q:q + ln].decode("utf-8", "replace"))
    return out


def read_types(data, strings):
    n, off = u32(data, 0x40), u32(data, 0x44)
    return [strings[u32(data, off + i * 4)] for i in range(n)]


def read_methods(data, strings, types):
    n, off = u32(data, 0x58), u32(data, 0x5C)
    out = []
    for i in range(n):
        p = off + i * 8
        cls = types[u16(data, p)]
        name = strings[u32(data, p + 4)]
        out.append((cls, name))
    return out


def find_method(data, strings, types, methods, cls_name, meth_name):
    n, off = u32(data, 0x60), u32(data, 0x64)
    for i in range(n):
        p = off + i * 32
        if types[u16(data, p)] != cls_name:
            continue
        cd = u32(data, p + 24)
        if not cd:
            continue
        q = cd
        sf, q = uleb(data, q)
        inf, q = uleb(data, q)
        dm, q = uleb(data, q)
        vm, q = uleb(data, q)
        for _ in range(sf + inf):
            _, q = uleb(data, q)
            _, q = uleb(data, q)
        for count in (dm, vm):
            midx = 0
            for _ in range(count):
                diff, q = uleb(data, q)
                midx += diff
                _, q = uleb(data, q)
                code_off, q = uleb(data, q)
                if methods[midx][1] == meth_name:
                    return code_off
    return None


WIDTH = [1] * 256
for op, w in {
    0x02: 2, 0x03: 3, 0x05: 2, 0x06: 3, 0x08: 2, 0x09: 3,
    0x13: 2, 0x14: 3, 0x15: 2, 0x16: 2, 0x17: 3, 0x18: 5, 0x19: 2,
    0x1a: 2, 0x1b: 3, 0x1c: 2, 0x1f: 2, 0x20: 2, 0x22: 2, 0x23: 2,
    0x24: 3, 0x25: 3, 0x26: 3, 0x29: 2, 0x2a: 3, 0x2b: 3, 0x2c: 3,
    **{o: 2 for o in range(0x2D, 0x3E)},
    **{o: 2 for o in range(0x44, 0x6E)},
    **{o: 3 for o in range(0x6E, 0x73)},
    **{o: 3 for o in range(0x74, 0x79)},
    **{o: 2 for o in range(0x90, 0xB0)},
    **{o: 2 for o in range(0xD0, 0xE3)},
    0xFA: 4, 0xFB: 4, 0xFC: 3, 0xFD: 3, 0xFE: 2, 0xFF: 2,
}.items():
    WIDTH[op] = w


def main():
    if len(sys.argv) < 4:
        print(__doc__)
        return 1
    data = open(sys.argv[1], "rb").read()
    strings = read_strings(data)
    types = read_types(data, strings)
    methods = read_methods(data, strings, types)
    cls = sys.argv[2] if sys.argv[2].startswith("L") else "L" + sys.argv[2].replace(".", "/") + ";"
    code_off = find_method(data, strings, types, methods, cls, sys.argv[3])
    if code_off is None:
        print("method not found")
        return 2
    insns_size = u32(data, code_off + 12)
    base = code_off + 16
    code = struct.unpack_from(f"<{insns_size}H", data, base)
    pc = 0
    while pc < insns_size:
        unit = code[pc]
        op = unit & 0xFF
        if op in (0x6E, 0x6F, 0x70, 0x71, 0x72):
            mi = code[pc + 1]
            print(f"{pc:5d}: invoke {methods[mi][0]}.{methods[mi][1]}")
        elif op in (0x74, 0x75, 0x76, 0x77, 0x78):
            mi = code[pc + 1]
            print(f"{pc:5d}: invoke/range {methods[mi][0]}.{methods[mi][1]}")
        elif op == 0x12:
            print(f"{pc:5d}: const/4 {unit >> 12}")
        elif op == 0x13:
            print(f"{pc:5d}: const/16 {code[pc + 1]}")
        elif op == 0x14:
            print(f"{pc:5d}: const {code[pc + 1] | (code[pc + 2] << 16)}")
        elif op == 0x1A:
            print(f"{pc:5d}: const-string {strings[code[pc + 1]]!r}")
        elif 0x32 <= op <= 0x3D:
            name = {
                0x32: "if-eq", 0x33: "if-ne", 0x34: "if-lt", 0x35: "if-ge",
                0x36: "if-gt", 0x37: "if-le", 0x38: "if-eqz", 0x39: "if-nez",
                0x3A: "if-ltz", 0x3B: "if-gez", 0x3C: "if-gtz", 0x3D: "if-lez",
            }[op]
            print(f"{pc:5d}: {name} v{unit >> 8} -> {pc + struct.unpack_from('<h', struct.pack('<H', code[pc + 1]))[0]}")
        else:
            print(f"{pc:5d}: op 0x{op:02x} {unit:04x}")
        pc += WIDTH[op]
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
