#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Index every data/obj/*.obj resource using the field layout read by
com.t4game.GObjectData.init (work/decompiled/sources/com/t4game/GObjectData.java:445-511).

Layout (big endian):
  u8  imageType
  u8  objectType        0..7
  u8  packed            low nibble = imageCount, high nibble = subObjCount
  imageCount  x (u16 imageId, u8 frameIndex)
  subObjCount x u16 objectId
  i16 boundX, boundY, boundW, boundH
  if objectType in (3,6): u8 frameBoundCount, then 4 x i16 each
  if objectType in (0,1,2): frame/anim blocks
  if objectType in (3..7):
      frame/anim blocks (same wire layout either way)
      if objectType in (4,7): u8 pad + 80 bytes actionAnimList
      if objectType == 5: u16 n, then n x GSEData
  frame/anim block: u8 n; if n: u16 total, n x i16 offset, total bytes
"""
import csv
import os
import struct
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OBJ_DIR = os.path.join(ROOT, "work", "res", "resources", "data", "obj")
OUT_CSV = os.path.join(ROOT, "tools", "out", "obj_index.csv")


class Cur:
    def __init__(self, data):
        self.d = data
        self.p = 0

    def u8(self):
        v = self.d[self.p]
        self.p += 1
        return v

    def u16(self):
        (v,) = struct.unpack_from(">H", self.d, self.p)
        self.p += 2
        return v

    def i16(self):
        (v,) = struct.unpack_from(">h", self.d, self.p)
        self.p += 2
        return v

    def skip(self, n):
        self.p += n


def read_frame_block(c):
    n = c.u8()
    if n == 0:
        return 0, 0
    total = c.u16()
    c.skip(2 * n)
    c.skip(total)
    return n, total


def parse(path):
    d = open(path, "rb").read()
    c = Cur(d)
    r = {"file": os.path.basename(path), "size": len(d)}
    r["imageType"] = c.u8()
    r["objectType"] = c.u8()
    packed = c.u8()
    img_n = packed & 0x0F
    sub_n = (packed >> 4) & 0x0F
    r["imageCount"] = img_n
    r["subObjCount"] = sub_n
    img_ids = []
    for _ in range(img_n):
        img_ids.append(c.u16())
        c.u8()
    r["imageIds"] = "|".join(str(x) for x in img_ids)
    c.skip(sub_n * 2)
    r["boundX"] = c.i16()
    r["boundY"] = c.i16()
    r["boundW"] = c.i16()
    r["boundH"] = c.i16()
    r["frameBounds"] = 0
    t = r["objectType"]
    if t in (3, 6):
        fb = c.u8()
        r["frameBounds"] = fb
        c.skip(fb * 8)
    if t in (0, 1, 2, 3, 4, 5, 6, 7):
        r["objFrames"], r["objFrameData"] = read_frame_block(c)
        r["animCount"], r["animBytes"] = read_frame_block(c)
    else:
        r["objFrames"] = r["animCount"] = r["animBytes"] = 0
    if t in (4, 7):
        c.u8()
        c.skip(80)
        r["hasActionList"] = 1
    else:
        r["hasActionList"] = 0
    r["consumed"] = c.p
    r["pct"] = round(100.0 * c.p / len(d), 1) if d else 0
    return r


def main():
    if not os.path.isdir(OBJ_DIR):
        print("obj dir not found:", OBJ_DIR)
        return 2
    rows = []
    for name in sorted(os.listdir(OBJ_DIR), key=lambda s: (len(s), s)):
        if not name.endswith(".obj"):
            continue
        try:
            rows.append(parse(os.path.join(OBJ_DIR, name)))
        except Exception as e:  # keep the sweep alive on truncated files
            rows.append({"file": name, "size": os.path.getsize(os.path.join(OBJ_DIR, name)),
                         "error": str(e)})
    os.makedirs(os.path.dirname(OUT_CSV), exist_ok=True)
    cols = ["file", "size", "imageType", "objectType", "imageCount", "subObjCount",
            "boundX", "boundY", "boundW", "boundH", "frameBounds", "objFrames",
            "animCount", "animBytes", "hasActionList", "consumed", "pct",
            "imageIds", "missingImages", "error"]
    img_dir = os.path.join(ROOT, "work", "res", "resources", "data", "img")
    have = set()
    if os.path.isdir(img_dir):
        for n in os.listdir(img_dir):
            if n.endswith(".img"):
                have.add(n[:-4])
    for r in rows:
        if "error" in r or not r.get("imageIds"):
            continue
        # 0xFFFF means "no image" (GObjectData.java:453 treats -1 as null)
        miss = [x for x in r["imageIds"].split("|") if x != "65535" and x not in have]
        r["missingImages"] = len(miss)
    with open(OUT_CSV, "w", newline="", encoding="utf-8") as fh:
        w = csv.DictWriter(fh, fieldnames=cols, extrasaction="ignore")
        w.writeheader()
        w.writerows(rows)
    ok = [r for r in rows if "error" not in r]
    bad = [r for r in ok if int(r.get("missingImages") or 0) > 0]
    print("img files on disk:", len(have), "obj with missing imgs:", len(bad))
    print("total=%d ok=%d error=%d -> %s" % (len(rows), len(ok), len(rows) - len(ok), OUT_CSV))
    from collections import Counter
    print("objectType:", dict(Counter(r["objectType"] for r in ok)))
    print("imageType:", dict(Counter(r["imageType"] for r in ok)))
    big = sorted(ok, key=lambda r: r["boundW"] * r["boundH"], reverse=True)[:12]
    print("\nlargest bounds:")
    for r in big:
        print("  %-12s t=%d i=%d %dx%d anim=%d frames=%d size=%d" % (
            r["file"], r["objectType"], r["imageType"], r["boundW"], r["boundH"],
            r["animCount"], r["objFrames"], r["size"]))
    print("\nprobe:")
    for pid in ("117.obj", "3.obj", "50.obj", "2013.obj", "2014.obj", "2015.obj", "2016.obj", "2025.obj"):
        m = [r for r in ok if r["file"] == pid]
        if m:
            r = m[0]
            print("  %-10s t=%d i=%d imgs=%d %dx%d anim=%d frames=%d act=%d consumed=%d/%d%%" % (
                r["file"], r["objectType"], r["imageType"], r["imageCount"],
                r["boundW"], r["boundH"], r["animCount"], r["objFrames"],
                r["hasActionList"], r["consumed"], r["pct"]))
    return 0


if __name__ == "__main__":
    sys.exit(main())
