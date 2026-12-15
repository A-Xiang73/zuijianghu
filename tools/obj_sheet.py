"""把一批 .obj 的代表帧拼成一张带 id 标注的对照表，便于挑造型。

用法: python tools/obj_sheet.py 1000 1012 1026 ...  (或传入范围 1000-1060)
"""
from __future__ import annotations

import os
import sys

from PIL import Image, ImageDraw

import obj_render

OBJ_DIR = "work/res/resources/data/obj"
COLS = 8
CELL = 120


def pick_frames(obj: dict) -> list[int]:
    """取有内容的两三帧；frame0 常常是 1px 占位。"""
    total = len(obj["frameOffs"])
    cand = [f for f in (2, 3, 1, 4, 0) if f < total]
    return cand[:1]


def main(argv: list[str]) -> None:
    ids: list[int] = []
    for a in argv:
        if "-" in a:
            lo, hi = a.split("-")
            ids.extend(range(int(lo), int(hi) + 1))
        else:
            ids.append(int(a))
    ids = [i for i in ids if os.path.exists(f"{OBJ_DIR}/{i}.obj")]
    rows = (len(ids) + COLS - 1) // COLS
    sheet = Image.new("RGBA", (COLS * CELL, rows * (CELL + 16)), (235, 235, 235, 255))
    draw = ImageDraw.Draw(sheet)
    imgs: dict = {}
    for n, oid in enumerate(ids):
        cx = (n % COLS) * CELL
        cy = (n // COLS) * (CELL + 16)
        draw.text((cx + 4, cy + 2), str(oid), fill=(20, 20, 20, 255))
        try:
            obj = obj_render.read_obj(f"{OBJ_DIR}/{oid}.obj")
            frame = pick_frames(obj)[0]
            tile = obj_render.render_frame(obj, frame, imgs)
        except Exception as exc:  # noqa: BLE001 - 单条失败不影响整表
            draw.text((cx + 4, cy + 60), type(exc).__name__, fill=(200, 0, 0, 255))
            continue
        if tile.width > CELL - 4 or tile.height > CELL - 4:
            k = min((CELL - 4) / tile.width, (CELL - 4) / tile.height)
            tile = tile.resize((max(1, int(tile.width * k)), max(1, int(tile.height * k))))
        sheet.alpha_composite(tile, (cx + 2, cy + 16))
    os.makedirs("work/objprev", exist_ok=True)
    out = "work/objprev/sheet.png"
    sheet.convert("RGB").save(out)
    print(len(ids), "objs ->", out, sheet.size)


if __name__ == "__main__":
    main(sys.argv[1:])
