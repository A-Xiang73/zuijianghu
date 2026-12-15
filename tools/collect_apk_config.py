#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""从**原始 APK**（zjh-2.1-online-update.apk）离线采集客户端侧配置。

数据源全部是 APK 解包出来的原始字节，不读 server/config/*.json：
    work/res/resources/data/obj   2716 个 GObjectData（武器/装备/怪物/道具的外观与动作）
    work/res/resources/data/scn   183 张地图（GScene，含传送门连通图）
    work/res/resources/data/ui     48 个界面布局 .bin
    work/res/resources/data/pgg     7 张图集
    work/res/resources/classes.dex  客户端 UI 文案 / 指令常量

说明（实测结论，写进 manifest 里）：
    商城商品表、武器数值表、技能表、任务表 **不在 APK 内**，客户端只在
    登录成功后按服务端下发的包渲染。APK 里能拿到的只有“外观/地图/界面骨架”。
    公告里出现的价格另存 notices_prices.csv，标明来源是公告而非配置表。

用法：
    python tools/collect_apk_config.py
    python tools/collect_apk_config.py --out work/out/zjh_live/apk_config --apk zjh-2.1-online-update.apk
"""

from __future__ import annotations

import argparse
import csv
import hashlib
import io
import json
import os
import re
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DATA = os.path.join(BASE, "work", "res", "resources", "data")

PRICE_UNITS = ("积分", "元宝", "金元宝", "银元宝", "天币", "绑定元宝", "铜钱", "两")
JAVA_CMD = {
    "http_commands.csv": os.path.join(
        BASE, "work", "decompiled", "sources", "com", "t4game", "HttpCommandID.java"),
    "game_commands.csv": os.path.join(
        BASE, "work", "decompiled", "sources", "com", "t4game", "mmorpg", "dreamgame",
        "MessageCommands.java"),
}


def write_csv(path: str, rows: list[dict], fields: list[str]) -> None:
    with open(path, "w", encoding="utf-8-sig", newline="") as f:
        w = csv.DictWriter(f, fieldnames=fields, extrasaction="ignore")
        w.writeheader()
        w.writerows(rows)


def sha256(path: str) -> str:
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def collect_scenes() -> tuple[list[dict], list[dict], dict]:
    """地图名在 .scn 里是 UTF-8；非法序列再退回 GBK（实测 183/183 都是合法 UTF-8）。"""
    import extract_scn as ex

    def tolerant_utf8(self):
        n = self.u16()
        if n <= 0:
            return ""
        raw = self.take(n)
        try:
            return raw.decode("utf-8")
        except UnicodeDecodeError:
            return raw.decode("gbk", "replace")

    ex.Reader.utf8 = tolerant_utf8
    result = ex.extract(os.path.join(DATA, "scn"))

    scene_rows, area_rows = [], []
    for sid, s in sorted(result["scenes"].items(), key=lambda kv: int(kv[0])):
        scene_rows.append({
            "scene_id": sid,
            "name": s.get("name", ""),
            "grid_w": s.get("gw"),
            "grid_h": s.get("gh"),
            "map_type": s.get("map_type"),
            "country": s.get("country"),
            "world_map": s.get("world_map"),
            "music": s.get("music"),
            "tiles": s.get("tiles"),
            "rows": s.get("rows"),
            "area_count": len(s.get("areas") or []),
            "tail_ok": s.get("tail_ok"),
        })
        for a in s.get("areas") or []:
            area_rows.append({
                "scene_id": sid,
                "area_id": a.get("id"),
                "type": a.get("type"),
                "target_scene": a.get("target"),
                "target_area": a.get("target_area"),
                "name": a.get("name", ""),
                "point_count": len(a.get("points") or []),
            })
    return scene_rows, area_rows, {
        "scene_count": result["scene_count"],
        "edge_count": len(result["edges"]),
        "warnings": result["warnings"][:20],
    }


def collect_objects() -> tuple[list[dict], dict]:
    import index_obj as io_idx

    obj_dir = os.path.join(DATA, "obj")
    rows = []
    for name in sorted(os.listdir(obj_dir), key=lambda s: (len(s), s)):
        if not name.endswith(".obj"):
            continue
        p = os.path.join(obj_dir, name)
        head = open(p, "rb").read(4)
        try:
            r = io_idx.parse(p)
        except Exception as exc:  # 截断文件不中断整批
            rows.append({"file": name, "size": os.path.getsize(p), "kind": "truncated",
                         "error": str(exc)})
            continue
        # 目录里混着一批非 GObjectData 的残留：J2ME 导出的 .obj 文本三维模型、
        # ELF 段表转储（0x64 0x86 开头）、全零占位。按首字节 + 解析完整度分开。
        if head.startswith(b"#"):
            r["kind"] = "text_obj"
        elif head[:2] == b"d\x86":
            r["kind"] = "elf_sections"
        elif head == b"\x00\x00\x00\x00":
            r["kind"] = "zero_fill"
        elif r.get("objectType", 99) <= 7 and float(r.get("pct") or 0) >= 90:
            r["kind"] = "gobject"
        else:
            r["kind"] = "other"
        rows.append(r)
    ok = [r for r in rows if "error" not in r]
    from collections import Counter
    kinds = Counter(r["kind"] for r in rows)
    gobjects = [r for r in rows if r["kind"] == "gobject"]
    return rows, {
        "object_count": len(rows),
        "parsed": len(ok),
        "failed": len(rows) - len(ok),
        "kinds": dict(kinds),
        "gobject_valid": len(gobjects),
        "object_type_hist": dict(Counter(r["objectType"] for r in gobjects)),
        "image_type_hist": dict(Counter(r["imageType"] for r in gobjects)),
    }


def collect_ui() -> list[dict]:
    ui_dir = os.path.join(DATA, "ui")
    rows = []
    for name in sorted(os.listdir(ui_dir)):
        p = os.path.join(ui_dir, name)
        if not os.path.isfile(p):
            continue
        with open(p, "rb") as f:
            head = f.read(32)
        rows.append({
            "file": name,
            "size": os.path.getsize(p),
            "head_hex": head.hex(),
            "u16_0": int.from_bytes(head[0:2], "big") if len(head) >= 2 else None,
            "u16_1": int.from_bytes(head[2:4], "big") if len(head) >= 4 else None,
            "u16_2": int.from_bytes(head[4:6], "big") if len(head) >= 6 else None,
        })
    return rows


def collect_pgg() -> list[dict]:
    pgg_dir = os.path.join(DATA, "pgg")
    rows = []
    for name in sorted(os.listdir(pgg_dir)):
        p = os.path.join(pgg_dir, name)
        with open(p, "rb") as f:
            head = f.read(16)
        rows.append({
            "file": name,
            "size": os.path.getsize(p),
            "is_png": head.startswith(b"\x89PNG"),
            "head_hex": head.hex(),
        })
    return rows


def collect_dex_text() -> list[dict]:
    """classes.dex 里的中文常量：客户端能显示的 UI 文案（不是数值表）。"""
    src = os.path.join(DATA, "..", "classes.dex")
    src = os.path.normpath(src)
    rows = []
    if not os.path.isfile(src):
        return rows
    blob = open(src, "rb").read()
    # dex string_data_item 是 MUTF-8；中文直接按 UTF-8 切块即可覆盖绝大多数条目
    for m in re.finditer(rb"(?:[\xe4-\xe9][\x80-\xbf]{2}){2,}", blob):
        try:
            text = m.group().decode("utf-8")
        except UnicodeDecodeError:
            continue
        rows.append({"text": text, "offset": m.start()})
    uniq = {}
    for r in rows:
        uniq.setdefault(r["text"], r["offset"])
    return [{"text": t, "offset": off} for t, off in sorted(uniq.items(), key=lambda kv: kv[1])]


def collect_notice_prices(notices_path: str) -> list[dict]:
    if not os.path.isfile(notices_path):
        return []
    d = json.load(open(notices_path, encoding="utf-8"))
    rows = []
    for u in d.get("updates", []):
        content = (u.get("title", "") + "\n" + u.get("content", "")).replace("\r", "")
        for line in re.split(r"[\n；;]+", content):
            line = line.strip()
            if not line or not any(k in line for k in PRICE_UNITS):
                continue
            if not re.search(r"\d", line):
                continue
            rows.append({
                "published_at": u.get("publishedAt", ""),
                "id": u.get("id", ""),
                "line": line,
                "source": "39.109.109.38/client-updates/notices.json（公告，非配置表）",
            })
    return rows


def collect_java_commands(path: str) -> list[dict]:
    """从反编译常量类抽 cmd id：客户端与服务端约定的报文编号。"""
    if not os.path.isfile(path):
        return []
    rows = []
    pat = re.compile(r"public\s+static\s+final\s+(?:byte|short|int)\s+([A-Z0-9_]+)\s*=\s*(-?\d+)")
    for line_no, line in enumerate(open(path, encoding="utf-8"), 1):
        m = pat.search(line)
        if m:
            rows.append({"name": m.group(1), "cmd": int(m.group(2)), "line": line_no})
    rows.sort(key=lambda r: (r["cmd"], r["name"]))
    return rows


def main(argv=None) -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--out", default=os.path.join(BASE, "work", "out", "zjh_live", "apk_config"))
    ap.add_argument("--apk", default=os.path.join(BASE, "zjh-2.1-online-update.apk"))
    ap.add_argument("--notices", default=os.path.join(BASE, "work", "out", "notices.json"))
    args = ap.parse_args(argv)
    os.makedirs(args.out, exist_ok=True)

    scene_rows, area_rows, scene_meta = collect_scenes()
    write_csv(os.path.join(args.out, "scenes.csv"), scene_rows,
              ["scene_id", "name", "grid_w", "grid_h", "map_type", "country",
               "world_map", "music", "tiles", "rows", "area_count", "tail_ok"])
    write_csv(os.path.join(args.out, "scene_areas.csv"), area_rows,
              ["scene_id", "area_id", "type", "target_scene", "target_area",
               "name", "point_count"])

    obj_rows, obj_meta = collect_objects()
    write_csv(os.path.join(args.out, "objects.csv"), obj_rows,
              ["file", "size", "kind", "imageType", "objectType", "imageCount", "subObjCount",
               "boundX", "boundY", "boundW", "boundH", "frameBounds", "objFrames",
               "animCount", "animBytes", "hasActionList", "consumed", "pct",
               "imageIds", "error"])

    write_csv(os.path.join(args.out, "ui_layouts.csv"), collect_ui(),
              ["file", "size", "u16_0", "u16_1", "u16_2", "head_hex"])
    write_csv(os.path.join(args.out, "pgg_atlases.csv"), collect_pgg(),
              ["file", "size", "is_png", "head_hex"])
    write_csv(os.path.join(args.out, "dex_ui_text.csv"), collect_dex_text(),
              ["text", "offset"])
    prices = collect_notice_prices(args.notices)
    write_csv(os.path.join(args.out, "notices_prices.csv"), prices,
              ["published_at", "id", "line", "source"])

    http_rows = collect_java_commands(JAVA_CMD["http_commands.csv"])
    game_rows = collect_java_commands(JAVA_CMD["game_commands.csv"])
    write_csv(os.path.join(args.out, "http_commands.csv"), http_rows, ["name", "cmd", "line"])
    write_csv(os.path.join(args.out, "game_commands.csv"), game_rows, ["name", "cmd", "line"])
    focus = [r for r in game_rows
             if re.search(r"SHOP|STORE|SKILL|QUEST|GOODS|PAYFOR|RECHARGE", r["name"])]
    write_csv(os.path.join(args.out, "game_commands_shop_skill_quest.csv"), focus,
              ["name", "cmd", "line"])

    manifest = {
        "generated_at": time.strftime("%Y-%m-%d %H:%M:%S"),
        "apk": os.path.basename(args.apk),
        "apk_size": os.path.getsize(args.apk) if os.path.isfile(args.apk) else None,
        "apk_sha256": sha256(args.apk) if os.path.isfile(args.apk) else None,
        "package": "com.t4game.jianghv",
        "runtime": "Java / J2AB，无 .so",
        "source": "原始 APK 解包资源（work/res/resources/data/**）",
        "files": {
            "scenes.csv": f'{scene_meta["scene_count"]} 张地图',
            "scene_areas.csv": f'{len(area_rows)} 个传送/触发区域',
            "objects.csv": (f'{obj_meta["object_count"]} 个 .obj，其中 '
                            f'{obj_meta["gobject_valid"]} 个是有效 GObjectData，'
                            f'其余为文本模型/ELF 段表/占位残留'),
            "ui_layouts.csv": f"{len(collect_ui())} 个界面 bin",
            "pgg_atlases.csv": f"{len(collect_pgg())} 张图集",
            "dex_ui_text.csv": "classes.dex 中文 UI 文案",
            "notices_prices.csv": f"{len(prices)} 行公告价格（来源非配置表）",
            "http_commands.csv": f"{len(http_rows)} 条认证网关 cmd",
            "game_commands.csv": f"{len(game_rows)} 条游戏服 cmd",
            "game_commands_shop_skill_quest.csv": f"{len(focus)} 条商城/技能/任务相关 cmd",
        },
        "counts": {"scene": scene_meta, "object": obj_meta},
        "not_in_apk": [
            "商城商品表（商品 id/名称/价格/限购/分类）",
            "武器数值表（攻击/攻速/耐久/等级需求）",
            "技能表（伤害系数/冷却/耗蓝/学习条件）",
            "任务表（NPC/目标/奖励/前置）",
            "怪物与掉落表",
        ],
        "why": "客户端只带外观/地图/界面骨架；上述表在登录成功后由服务端按协议下发"
               "（T4game.processServerList 之后才进游戏服），APK 内无 json/txt/csv/二进制表。",
    }
    json.dump(manifest, open(os.path.join(args.out, "manifest.json"), "w", encoding="utf-8"),
              ensure_ascii=False, indent=2)

    print(json.dumps({
        "out": args.out,
        "scenes": scene_meta["scene_count"],
        "areas": len(area_rows),
        "objects": obj_meta["parsed"],
        "ui": len(collect_ui()),
        "pgg": len(collect_pgg()),
        "dex_text": len(collect_dex_text()),
        "notice_prices": len(prices),
        "http_cmds": len(http_rows),
        "game_cmds": len(game_rows),
        "focus_cmds": len(focus),
    }, ensure_ascii=False, indent=2))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
