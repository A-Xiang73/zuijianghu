"""Decode .img resources (com.t4game.GImageData format) into PNG + clip metadata.

Format (reverse-engineered from work/decompiled/sources/com/t4game/GImageData.java:164-260):

    byte imageType
    type 0: byte xnum, byte ynum, raw[xnum*ynum] clips
    type 1: byte animCnt, animCnt * [byte a, byte b, byte c, byte d, raw[d*2]]
            byte clipCnt, raw[clipCnt*6] clips, raw[clipCnt] clipAnimIndex
    type 4: same anim/clip block as type 1
    other : byte xnum, byte ynum
    int32 imgLen, raw[imgLen]  -> PNG payload
    type 4 only: byte connectCnt, connectCnt*3 bytes
                 byte effectCnt,  effectCnt*5 bytes
"""

import struct
import sys
from pathlib import Path


class Reader:
    def __init__(self, data):
        self.d = data
        self.p = 0

    def u8(self):
        v = self.d[self.p]
        self.p += 1
        return v

    def eof_u8(self):
        """Java InputStream.read() 语义：越界返回 -1 而不是抛错。"""
        if self.p >= len(self.d):
            return -1
        v = self.d[self.p]
        self.p += 1
        return v

    def raw(self, n):
        v = self.d[self.p:self.p + n]
        if len(v) != n:
            raise ValueError(f"truncated at {self.p}, need {n} got {len(v)}")
        self.p += n
        return v

    def i32(self):
        v = struct.unpack_from(">i", self.d, self.p)[0]
        self.p += 4
        return v


def parse(data):
    r = Reader(data)
    info = {"size": len(data)}
    t = r.u8()
    info["imageType"] = t
    if t == 0:
        info["xnum"] = r.u8()
        info["ynum"] = r.u8()
        info["clips"] = r.raw(info["xnum"] * info["ynum"])
    elif t in (1, 4):
        anim_cnt = r.u8()
        anims = []
        for _ in range(anim_cnt):
            a, b, c, d = r.u8(), r.u8(), r.u8(), r.u8()
            payload = r.raw(d * 2)
            anims.append((a, b, c, d, payload))
        info["animCount"] = anim_cnt
        info["anims"] = anims
        clip_cnt = r.u8()
        info["clipCount"] = clip_cnt
        if clip_cnt:
            info["clips"] = r.raw(clip_cnt * 6)
            info["clipAnimIndex"] = r.raw(clip_cnt)
    else:
        info["xnum"] = r.u8()
        info["ynum"] = r.u8()

    img_len = r.i32()
    info["imgLen"] = img_len
    png = r.raw(img_len)
    info["pngOffset"] = r.p - img_len
    if png[:8] != b"\x89PNG\r\n\x1a\n":
        raise ValueError(f"imgLen {img_len} does not land on a PNG at offset {info['pngOffset']}")
    info["png"] = png

    if t == 4:
        cc = r.eof_u8()
        info["connect"] = [] if cc <= 0 else [tuple(r.raw(3)) for _ in range(cc)]
        ec = r.eof_u8()
        info["effects"] = [] if ec <= 0 else [tuple(r.raw(5)) for _ in range(ec)]

    info["consumed"] = r.p
    info["leftover"] = len(data) - r.p
    return info


def decode_file(path):
    return parse(Path(path).read_bytes())


def main(argv):
    if len(argv) < 2:
        print("usage: img_decode.py <file.img> [out.png]")
        return 2
    info = decode_file(argv[1])
    out = Path(argv[2]) if len(argv) > 2 else Path(argv[1]).with_suffix(".png")
    out.write_bytes(info["png"])
    meta = {k: v for k, v in info.items() if k not in ("png", "anims")}
    print(f"{argv[1]} -> {out} ({len(info['png'])} bytes)")
    print(meta)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
