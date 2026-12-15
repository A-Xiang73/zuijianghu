"""按 objectType 批量渲染 .obj 代表帧，分页输出对照表，用于挑造型。

用法:
    python tools/obj_scan.py 3 17000-17999       # 只渲 objectType==3
    python tools/obj_scan.py any 1000-1100       # 不筛类型
每页 240 个，输出 work/objprev/scan_<lo>_<hi>_p<n>.png
"""
from __future__ import annotations

import os
import sys

from PIL import Image, ImageDraw

import obj_render

OBJ_DIR = "work/res/resources/data/obj"
COLS, CELL, LABEL = 20, 72, 14
PER_PAGE = 240


def best_frame(obj: dict, imgs: dict) -> Image.Image:
    """取"墨迹"最多的帧（frame0 常见是 1px 占位）。"""
    best, best_area = None, -1
    for f in range(len(obj["frameOffs"])):
        try:
            tile = obj_render.render_frame(obj, f, imgs)
        except Exception:  # noqa: BLE001
            continue
        area = tile.getbbox()
        if not area:
            continue
        a = (area[2] - area[0]) * (area[3] - area[1])
        if a > best_area:
            best, best_area = tile, a
    return best


def main(argv: list[str]) -> None:
    want = argv[0] if argv else "any"
    ids: list[int] = []
    for a in argv[1:]:
        if "-" in a:
            lo, hi = a.split("-")
            ids.extend(range(int(lo), int(hi) + 1))
        else:
            ids.append(int(a))

    picked: list[tuple[int, Image.Image]] = []
    imgs: dict = {}
    for oid in ids:
        path = f"{OBJ_DIR}/{oid}.obj"
        if not os.path.exists(path):
            continue
        try:
            obj = obj_render.read_obj(path)
        except Exception:  # noqa: BLE001
            continue
        if want != "any" and obj["objectType"] != int(want):
            continue
        tile = best_frame(obj, imgs)
        if tile is None:
            continue
        picked.append((oid, tile))

    os.makedirs("work/objprev", exist_ok=True)
    lo = ids[0] if ids else 0
    hi = ids[-1] if ids else 0
    for p in range((len(picked) + PER_PAGE - 1) // PER_PAGE):
        chunk = picked[p * PER_PAGE:(p + 1) * PER_PAGE]
        rows = (len(chunk) + COLS - 1) // COLS
        sheet = Image.new("RGBA", (COLS * CELL, rows * (CELL + LABEL)), (238, 238, 238, 255))
        draw = ImageDraw.Draw(sheet)
        for n, (oid, tile) in enumerate(chunk):
            cx, cy = (n % COLS) * CELL, (n // COLS) * (CELL + LABEL)
            draw.text((cx + 2, cy + 1), str(oid), fill=(10, 10, 10, 255))
            body = sheet.crop((cx, cy + LABEL, cx + CELL, cy + CELL + LABEL))
            piece = tile
            if piece.width > CELL or piece.height > CELL:
                k = min(CELL / piece.width, CELL / piece.height)
                piece = piece.resize((max(1, int(piece.width * k)), max(1, int(piece.height * k))))
            body.alpha_composite(piece, ((CELL - piece.width) // 2, (CELL - piece.height) // 2))
            sheet.paste(body, (cx, cy + LABEL))
        out = f"work/objprev/scan_{lo}_{hi}_p{p}.png"
        sheet.convert("RGB").save(out)
        print(len(chunk), "objs ->", out, sheet.size)


if __name__ == "__main__":
    main(sys.argv[1:])
