"""完整 DEX 方法反汇编（字段/方法/字符串/类型全解析）。

用法：
    python tools/dex_disasm.py work/analysis/classes.dex com.t4game.GameScreen pointerReleased
    python tools/dex_disasm.py ... --from 174 --to 400
"""

from __future__ import annotations

import struct
import sys

OPCODES = {
    0x00: "nop", 0x01: "move", 0x02: "move/from16", 0x03: "move/16",
    0x04: "move-wide", 0x05: "move-wide/from16", 0x06: "move-wide/16",
    0x07: "move-object", 0x08: "move-object/from16", 0x09: "move-object/16",
    0x0A: "move-result", 0x0B: "move-result-wide", 0x0C: "move-result-object",
    0x0D: "move-exception", 0x0E: "return-void", 0x0F: "return",
    0x10: "return-wide", 0x11: "return-object", 0x12: "const/4", 0x13: "const/16",
    0x14: "const", 0x15: "const/high16", 0x16: "const-wide/16", 0x17: "const-wide/32",
    0x18: "const-wide", 0x19: "const-wide/high16", 0x1A: "const-string",
    0x1B: "const-string/jumbo", 0x1C: "const-class", 0x1D: "monitor-enter",
    0x1E: "monitor-exit", 0x1F: "check-cast", 0x20: "instance-of",
    0x21: "array-length", 0x22: "new-instance", 0x23: "new-array",
    0x24: "filled-new-array", 0x25: "filled-new-array/range", 0x26: "fill-array-data",
    0x27: "throw", 0x28: "goto", 0x29: "goto/16", 0x2A: "goto/32",
    0x2B: "packed-switch", 0x2C: "sparse-switch",
    0x2D: "cmpl-float", 0x2E: "cmpg-float", 0x2F: "cmpl-double", 0x30: "cmpg-double",
    0x31: "cmp-long", 0x32: "if-eq", 0x33: "if-ne", 0x34: "if-lt", 0x35: "if-ge",
    0x36: "if-gt", 0x37: "if-le", 0x38: "if-eqz", 0x39: "if-nez", 0x3A: "if-ltz",
    0x3B: "if-gez", 0x3C: "if-gtz", 0x3D: "if-lez",
    0x44: "aget", 0x45: "aget-wide", 0x46: "aget-object", 0x47: "aget-boolean",
    0x48: "aget-byte", 0x49: "aget-char", 0x4A: "aget-short", 0x4B: "aput",
    0x4C: "aput-wide", 0x4D: "aput-object", 0x4E: "aput-boolean", 0x4F: "aput-byte",
    0x50: "aput-char", 0x51: "aput-short", 0x52: "iget", 0x53: "iget-wide",
    0x54: "iget-object", 0x55: "iget-boolean", 0x56: "iget-byte", 0x57: "iget-char",
    0x58: "iget-short", 0x59: "iput", 0x5A: "iput-wide", 0x5B: "iput-object",
    0x5C: "iput-boolean", 0x5D: "iput-byte", 0x5E: "iput-char", 0x5F: "iput-short",
    0x60: "sget", 0x61: "sget-wide", 0x62: "sget-object", 0x63: "sget-boolean",
    0x64: "sget-byte", 0x65: "sget-char", 0x66: "sget-short", 0x67: "sput",
    0x68: "sput-wide", 0x69: "sput-object", 0x6A: "sput-boolean", 0x6B: "sput-byte",
    0x6C: "sput-char", 0x6D: "sput-short",
    0x6E: "invoke-virtual", 0x6F: "invoke-super", 0x70: "invoke-direct",
    0x71: "invoke-static", 0x72: "invoke-interface",
    0x74: "invoke-virtual/range", 0x75: "invoke-super/range", 0x76: "invoke-direct/range",
    0x77: "invoke-static/range", 0x78: "invoke-interface/range",
    0x7B: "neg-int", 0x7C: "not-int", 0x7D: "neg-long", 0x7E: "not-long",
    0x7F: "neg-float", 0x80: "neg-double", 0x81: "int-to-long", 0x82: "int-to-float",
    0x83: "int-to-double", 0x84: "long-to-int", 0x85: "long-to-float",
    0x86: "long-to-double", 0x87: "float-to-int", 0x88: "float-to-long",
    0x89: "float-to-double", 0x8A: "double-to-int", 0x8B: "double-to-long",
    0x8C: "double-to-float", 0x8D: "int-to-byte", 0x8E: "int-to-char",
    0x8F: "int-to-short",
    0x90: "add-int", 0x91: "sub-int", 0x92: "mul-int", 0x93: "div-int",
    0x94: "rem-int", 0x95: "and-int", 0x96: "or-int", 0x97: "xor-int",
    0x98: "shl-int", 0x99: "shr-int", 0x9A: "ushr-int", 0x9B: "add-long",
    0x9C: "sub-long", 0x9D: "mul-long", 0x9E: "div-long", 0x9F: "rem-long",
    0xA0: "and-long", 0xA1: "or-long", 0xA2: "xor-long", 0xA3: "shl-long",
    0xA4: "shr-long", 0xA5: "ushr-long", 0xA6: "add-float", 0xA7: "sub-float",
    0xA8: "mul-float", 0xA9: "div-float", 0xAA: "rem-float", 0xAB: "add-double",
    0xAC: "sub-double", 0xAD: "mul-double", 0xAE: "div-double", 0xAF: "rem-double",
    0xB0: "add-int/2addr", 0xB1: "sub-int/2addr", 0xB2: "mul-int/2addr",
    0xB3: "div-int/2addr", 0xB4: "rem-int/2addr", 0xB5: "and-int/2addr",
    0xB6: "or-int/2addr", 0xB7: "xor-int/2addr", 0xB8: "shl-int/2addr",
    0xB9: "shr-int/2addr", 0xBA: "ushr-int/2addr", 0xBB: "add-long/2addr",
    0xBC: "sub-long/2addr", 0xBD: "mul-long/2addr", 0xBE: "div-long/2addr",
    0xBF: "rem-long/2addr", 0xC0: "and-long/2addr", 0xC1: "or-long/2addr",
    0xC2: "xor-long/2addr", 0xC3: "shl-long/2addr", 0xC4: "shr-long/2addr",
    0xC5: "ushr-long/2addr", 0xC6: "add-float/2addr", 0xC7: "sub-float/2addr",
    0xC8: "mul-float/2addr", 0xC9: "div-float/2addr", 0xCA: "rem-float/2addr",
    0xCB: "add-double/2addr", 0xCC: "sub-double/2addr", 0xCD: "mul-double/2addr",
    0xCE: "div-double/2addr", 0xCF: "rem-double/2addr",
    0xD0: "add-int/lit16", 0xD1: "rsub-int", 0xD2: "mul-int/lit16",
    0xD3: "div-int/lit16", 0xD4: "rem-int/lit16", 0xD5: "and-int/lit16",
    0xD6: "or-int/lit16", 0xD7: "xor-int/lit16", 0xD8: "add-int/lit8",
    0xD9: "rsub-int/lit8", 0xDA: "mul-int/lit8", 0xDB: "div-int/lit8",
    0xDC: "rem-int/lit8", 0xDD: "and-int/lit8", 0xDE: "or-int/lit8",
    0xDF: "xor-int/lit8", 0xE0: "shl-int/lit8", 0xE1: "shr-int/lit8",
    0xE2: "ushr-int/lit8",
    0xFA: "invoke-polymorphic", 0xFB: "invoke-polymorphic/range",
    0xFC: "invoke-custom", 0xFD: "invoke-custom/range",
    0xFE: "const-method-handle", 0xFF: "const-method-type",
}

WIDTH = [1] * 256
for _o, _w in {
    0x02: 2, 0x03: 3, 0x05: 2, 0x06: 3, 0x08: 2, 0x09: 3,
    0x13: 2, 0x14: 3, 0x15: 2, 0x16: 2, 0x17: 3, 0x18: 5, 0x19: 2,
    0x1A: 2, 0x1B: 3, 0x1C: 2, 0x1F: 2, 0x20: 2, 0x22: 2, 0x23: 2,
    0x24: 3, 0x25: 3, 0x26: 3, 0x29: 2, 0x2A: 3, 0x2B: 3, 0x2C: 3,
    0xFA: 4, 0xFB: 4, 0xFC: 3, 0xFD: 3, 0xFE: 2, 0xFF: 2,
    **{o: 2 for o in range(0x2D, 0x3E)},
    **{o: 2 for o in range(0x44, 0x6E)},
    **{o: 3 for o in range(0x6E, 0x73)},
    **{o: 3 for o in range(0x74, 0x79)},
    **{o: 2 for o in range(0x90, 0xB0)},
    **{o: 2 for o in range(0xD0, 0xE3)},
}.items():
    WIDTH[_o] = _w


def u16(b, o):
    return struct.unpack_from("<H", b, o)[0]


def u32(b, o):
    return struct.unpack_from("<I", b, o)[0]


def s16(x):
    return struct.unpack("<h", struct.pack("<H", x & 0xFFFF))[0]


def s8(x):
    return struct.unpack("<b", struct.pack("<B", x & 0xFF))[0]


def uleb(b, o):
    result = shift = 0
    while True:
        byte = b[o]
        o += 1
        result |= (byte & 0x7F) << shift
        if not byte & 0x80:
            return result, o
        shift += 7


class Dex:
    def __init__(self, data):
        self.data = data
        n, off = u32(data, 0x38), u32(data, 0x3C)
        self.strings = []
        for i in range(n):
            p = u32(data, off + i * 4)
            ln, q = uleb(data, p)
            self.strings.append(data[q:q + ln].decode("utf-8", "replace"))
        n, off = u32(data, 0x40), u32(data, 0x44)
        self.types = [self.strings[u32(data, off + i * 4)] for i in range(n)]
        n, off = u32(data, 0x48), u32(data, 0x4C)
        self.protos = []
        for i in range(n):
            p = off + i * 12
            self.protos.append((u32(data, p + 4), u32(data, p + 8)))
        n, off = u32(data, 0x50), u32(data, 0x54)
        self.fields = []
        for i in range(n):
            p = off + i * 8
            self.fields.append((u16(data, p), u16(data, p + 2), u32(data, p + 4)))
        n, off = u32(data, 0x58), u32(data, 0x5C)
        self.methods = []
        for i in range(n):
            p = off + i * 8
            self.methods.append((u16(data, p), u16(data, p + 2), u32(data, p + 4)))

    def type_name(self, idx):
        return self.types[idx]

    def cls_name(self, idx):
        t = self.types[idx]
        return t[1:-1].replace("/", ".") if t.startswith("L") else t

    def field_str(self, idx):
        c, t, n = self.fields[idx]
        return f"{self.cls_name(c)}.{self.strings[n]}:{self.types[t]}"

    def method_str(self, idx):
        c, proto, n = self.methods[idx]
        ret_idx, params_off = self.protos[proto]
        plist = []
        if params_off:
            cnt = u32(self.data, params_off)
            q = params_off + 4
            for _ in range(cnt):
                plist.append(self.types[u16(self.data, q)])
                q += 2
        return f"{self.cls_name(c)}.{self.strings[n]}({', '.join(plist)}){self.types[ret_idx]}"

    def find_code(self, cls_name, meth_name):
        cls = cls_name if cls_name.startswith("L") else "L" + cls_name.replace(".", "/") + ";"
        n, off = u32(self.data, 0x60), u32(self.data, 0x64)
        hits = []
        for i in range(n):
            p = off + i * 32
            if self.types[u16(self.data, p)] != cls:
                continue
            cd = u32(self.data, p + 24)
            if not cd:
                continue
            q = cd
            sf, q = uleb(self.data, q)
            inf, q = uleb(self.data, q)
            dm, q = uleb(self.data, q)
            vm, q = uleb(self.data, q)
            for _ in range(sf + inf):
                _, q = uleb(self.data, q)
                _, q = uleb(self.data, q)
            for count in (dm, vm):
                midx = 0
                for _ in range(count):
                    diff, q = uleb(self.data, q)
                    midx += diff
                    _, q = uleb(self.data, q)
                    code_off, q = uleb(self.data, q)
                    if self.strings[self.methods[midx][2]] == meth_name:
                        hits.append((midx, code_off, self.method_str(midx)))
        return hits


def disasm(dex: Dex, code_off: int):
    data = dex.data
    insns_size = u32(data, code_off + 12)
    base = code_off + 16
    code = struct.unpack_from(f"<{insns_size}H", data, base)
    code = code + (0,) * 8
    out = []
    pc = 0
    while pc < insns_size:
        unit = code[pc]
        op = unit & 0xFF
        name = OPCODES.get(op, f"op_{op:02x}")
        a8 = unit >> 8
        a4 = (unit >> 8) & 0xF
        b4 = unit >> 12
        w = WIDTH[op]
        txt = ""
        if op == 0x12:
            txt = f"v{a4}, #{s4(b4)}"
        elif op == 0x13:
            txt = f"v{a8}, #{s16(code[pc + 1])}"
        elif op == 0x14:
            v = code[pc + 1] | (code[pc + 2] << 16)
            txt = f"v{a8}, #{v if v < 0x80000000 else v - 0x100000000}"
        elif op == 0x15:
            txt = f"v{a8}, #{(s16(code[pc + 1]) << 16)}"
        elif op == 0x1A:
            txt = f'v{a8}, "{dex.strings[code[pc + 1]]}"'
        elif op in (0x1C, 0x22):
            txt = f"v{a8}, {dex.type_name(code[pc + 1])}"
        elif op == 0x1F:
            txt = f"v{a8}, {dex.type_name(code[pc + 1])}"
        elif op in (0x6E, 0x6F, 0x70, 0x71, 0x72):
            nreg, mi = a4, code[pc + 1]
            g = unit >> 12
            regs3 = code[pc + 2]
            cand = [regs3 & 0xF, (regs3 >> 4) & 0xF, (regs3 >> 8) & 0xF, regs3 >> 12, g]
            rl = [f"v{cand[min(k, 4)]}" for k in range(nreg)]
            txt = f"{{{', '.join(rl)}}}, {dex.method_str(mi)}"
        elif op in (0x74, 0x75, 0x76, 0x77, 0x78):
            nreg, mi = a8, code[pc + 1]
            rl = [f"v{code[pc + 2] + k}" for k in range(nreg)]
            txt = f"{{{', '.join(rl)}}}, {dex.method_str(mi)}"
        elif 0x52 <= op <= 0x5F:
            reg, obj, fid = a4, b4, code[pc + 1]
            if op <= 0x58:
                txt = f"v{reg}, v{obj}, {dex.field_str(fid)}"
            else:
                txt = f"v{obj}, v{reg}, {dex.field_str(fid)}"
        elif 0x60 <= op <= 0x6D:
            txt = f"v{a8}, {dex.field_str(code[pc + 1])}"
        elif 0x32 <= op <= 0x3D:
            txt = f"v{a4}, v{b4}, -> {pc + s16(code[pc + 1])}"
        elif op == 0x28:
            txt = f"-> {pc + s8(a8)}"
        elif op == 0x29:
            txt = f"-> {pc + s16(code[pc + 1])}"
        elif op == 0x2A:
            v = code[pc + 1] | (code[pc + 2] << 16)
            txt = f"-> {pc + (v if v < 0x80000000 else v - 0x100000000)}"
        elif 0x44 <= op <= 0x51:
            txt = f"v{a8}, v{b4}, v{(code[pc + 1] >> 8)}"
        elif op in (0x0A, 0x0B, 0x0C, 0x0D, 0x0F, 0x10, 0x11):
            txt = f"v{a8}"
        elif op in (0x21, 0x01, 0x04, 0x07):
            txt = f"v{a4}, v{b4}"
        elif op in (0x02, 0x05, 0x08):
            txt = f"v{a8}, v{code[pc + 1]}"
        elif op in (0x03, 0x06, 0x09):
            txt = f"v{code[pc + 1]}, v{code[pc + 2]}"
        elif op == 0x23:
            txt = f"v{a4}, v{b4}, {dex.type_name(code[pc + 1])}"
        elif 0x90 <= op <= 0xAF:
            txt = f"v{a8}, v{b4}, v{(code[pc + 1] >> 8)}"
        elif 0xB0 <= op <= 0xCF:
            txt = f"v{a4}, v{b4}"
        elif 0xD0 <= op <= 0xD7:
            txt = f"v{a4}, v{b4}, #{s16(code[pc + 1])}"
        elif 0xD8 <= op <= 0xE2:
            imm = code[pc + 1] & 0xFF
            txt = f"v{a8}, v{b4}, #{s8(imm)}"
        elif 0x7B <= op <= 0x8F:
            txt = f"v{a4}, v{b4}"
        elif op in (0x00, 0x0E, 0x1D, 0x1E, 0x27):
            txt = ""
        else:
            txt = f"raw={[hex(x) for x in code[pc:pc + w]]}"
        out.append(f"{pc:6d}: {name:20s} {txt}")
        pc += w
    return out


def s4(x):
    x &= 0xF
    return x - 16 if x >= 8 else x


def main():
    if len(sys.argv) < 4:
        print(__doc__)
        return 1
    dex = Dex(open(sys.argv[1], "rb").read())
    hits = dex.find_code(sys.argv[2], sys.argv[3])
    if not hits:
        print("method not found")
        return 2
    lo = int(sys.argv[sys.argv.index("--from") + 1]) if "--from" in sys.argv else None
    hi = int(sys.argv[sys.argv.index("--to") + 1]) if "--to" in sys.argv else None
    for midx, code_off, sig in hits:
        print(f"=== {sig}  code_off=0x{code_off:x} ===")
        for line in disasm(dex, code_off):
            p = int(line.split(":")[0])
            if lo is not None and p < lo:
                continue
            if hi is not None and p >= hi:
                continue
            print(line)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
