"""为 img / obj / pgg 资源生成统一索引（白名单）。

格式来源：
  com/t4game/GImageData.java:164-260      .img
  com/t4game/GObjectData.java:445-511     .obj（复用 tools/index_obj.py）
  com/t4game/GPNGGroupData.java:200-225   .pgg

输出 server/config/asset_index.json，条目用紧凑数组，避免 JSON 膨胀：
  img: [imageType, xnum|0, ynum|0, clipCount|0, width, height, pngLen]
  obj: [objectType, imageType, boundX, boundY, boundW, boundH, imageCount, animCount, frameCount]
  pgg: [dataType, dataNum, payloadBytes, fileSize]

用法：
  python tools/index_assets.py [--data DIR] [--out FILE]
"""

from __future__ import annotations

import argparse
import json
import os
import struct
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

import img_decode  # noqa: E402
import index_obj   # noqa: E402

PNG_SIG = b"\x89PNG\r\n\x1a\n"


def _png_size(png: bytes) -> tuple[int, int]:
    if png[:8] != PNG_SIG or len(png) < 24:
        raise ValueError("PNG 头无效")
    w, h = struct.unpack_from(">II", png, 16)
    if not (0 < w <= 4096 and 0 < h <= 4096):
        raise ValueError(f"PNG 尺寸异常 {w}x{h}")
    return w, h


def _empty_img_entry(data: bytes) -> list | None:
    """imgLen=0 的占位图（全 0 或仅头部）：按 GImageData.init 结构读头。"""
    if not data:
        return None
    t = data[0]
    if t not in (0, 2, 3, 5):
        return None
    if t == 0 and len(data) >= 3:
        x, y = data[1], data[2]
        if x > 64 or y > 64:
            return None
        pos = 3 + x * y
        if pos + 4 <= len(data):
            (size,) = struct.unpack_from(">i", data, pos)
            if size == 0:
                return [t, x, y, 0, 0, 0, 0]
    if len(data) >= 3:
        x, y = data[1], data[2]
        if x > 64 or y > 64:
            return None
        pos = 3
        if pos + 4 <= len(data):
            (size,) = struct.unpack_from(">i", data, pos)
            if size == 0:
                return [t, x, y, 0, 0, 0, 0]
    return None


def index_img(data_dir: str) -> tuple[dict, list[dict], int]:
    img_dir = os.path.join(data_dir, "img")
    items: dict[str, list] = {}
    errors: list[dict] = []
    empty = 0
    for name in os.listdir(img_dir):
        if not name.endswith(".img"):
            continue
        path = os.path.join(img_dir, name)
        try:
            info = img_decode.decode_file(path)
            w, h = _png_size(info["png"])
            items[name[:-4]] = [
                info["imageType"],
                info.get("xnum", 0),
                info.get("ynum", 0),
                info.get("clipCount", 0),
                w,
                h,
                info["imgLen"],
            ]
        except Exception as exc:  # noqa: BLE001 - 损坏文件记录后继续
            blank = _empty_img_entry(open(path, "rb").read())
            if blank is not None:
                items[name[:-4]] = blank
                empty += 1
            else:
                errors.append({"file": name, "error": str(exc)})
    return items, errors, empty


def index_objects(data_dir: str, img_ids: set[str]) -> tuple[dict, dict, list[dict]]:
    obj_dir = os.path.join(data_dir, "obj")
    items: dict[str, list] = {}
    errors: list[dict] = []
    missing = 0
    for name in os.listdir(obj_dir):
        if not name.endswith(".obj"):
            continue
        path = os.path.join(obj_dir, name)
        try:
            r = index_obj.parse(path)
            if not (0 <= r["objectType"] <= 7 and 0 <= r["imageType"] <= 5):
                raise ValueError(f"objectType={r['objectType']} imageType={r['imageType']}")
            if abs(r["boundW"]) > 2048 or abs(r["boundH"]) > 2048:
                raise ValueError(f"bounds={r['boundW']}x{r['boundH']}")
            oid = name[:-4]
            items[oid] = [
                r["objectType"],
                r["imageType"],
                r["boundX"],
                r["boundY"],
                r["boundW"],
                r["boundH"],
                r["imageCount"],
                r["animCount"],
                r["objFrames"],
            ]
            for ref in (r.get("imageIds") or "").split("|"):
                # 65535 表示"无图像"（GObjectData.java:453）
                if ref and ref != "65535" and ref not in img_ids:
                    missing += 1
        except Exception as exc:  # noqa: BLE001
            errors.append({"file": name, "error": str(exc)})
    return items, {"missing_images": missing}, errors


def index_pgg(data_dir: str) -> tuple[dict, list[dict]]:
    pgg_dir = os.path.join(data_dir, "pgg")
    items: dict[str, list] = {}
    errors: list[dict] = []
    if not os.path.isdir(pgg_dir):
        return items, errors
    for name in os.listdir(pgg_dir):
        if not name.endswith(".pgg"):
            continue
        path = os.path.join(pgg_dir, name)
        try:
            data = open(path, "rb").read()
            p = 0
            data_type = data[p]; p += 1
            num = struct.unpack_from(">h", data, p)[0]; p += 2
            if num <= 0:
                raise ValueError(f"dataNum={num}")
            if data_type == 0:
                p += 1  # transparent
                pal = struct.unpack_from(">H", data, p)[0]; p += 2
                p += pal
            sizes = struct.unpack_from(">%dh" % num, data, p)
            p += num * 2
            total = sum(sizes)
            if total < 0 or p + total > len(data):
                raise ValueError(f"负载越界 {total} @ {p} / {len(data)}")
            items[name[:-4]] = [data_type, num, total, len(data)]
        except Exception as exc:  # noqa: BLE001
            errors.append({"file": name, "error": str(exc)})
    return items, errors


def build(data_dir: str) -> dict:
    img, img_err, img_empty = index_img(data_dir)
    obj, obj_info, obj_err = index_objects(data_dir, set(img))
    pgg, pgg_err = index_pgg(data_dir)

    def _disk_count(sub: str, ext: str) -> int:
        d = os.path.join(data_dir, sub)
        return len([f for f in os.listdir(d) if f.endswith(ext)]) if os.path.isdir(d) else 0

    return {
        "files": {
            "img": _disk_count("img", ".img"),
            "obj": _disk_count("obj", ".obj"),
            "pgg": _disk_count("pgg", ".pgg"),
        },
        "counts": {"img": len(img), "obj": len(obj), "pgg": len(pgg)},
        "img_empty": img_empty,
        "img": img,
        "obj": obj,
        "pgg": pgg,
        "obj_missing_images": obj_info["missing_images"],
        "errors": img_err + obj_err + pgg_err,
    }


def main(argv: list[str] | None = None) -> int:
    base = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    ap = argparse.ArgumentParser(description="生成 img/obj/pgg 统一索引")
    ap.add_argument("--data", default=os.path.join(base, "work", "res", "resources", "data"))
    ap.add_argument("--out", default=os.path.join(base, "server", "config", "asset_index.json"))
    ap.add_argument("--quiet", action="store_true")
    args = ap.parse_args(argv)

    result = build(args.data)
    os.makedirs(os.path.dirname(args.out), exist_ok=True)
    with open(args.out, "w", encoding="utf-8", newline="\n") as f:
        json.dump(result, f, ensure_ascii=False, separators=(",", ":"))

    if not args.quiet:
        print("counts=%s obj_missing_images=%d errors=%d" % (
            result["counts"], result["obj_missing_images"], len(result["errors"])))
        for e in result["errors"]:
            print("WARN", e["file"], e["error"])
    return 0 if all(result["counts"].values()) else 1


if __name__ == "__main__":
    sys.exit(main())
