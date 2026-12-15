"""A2：tools/index_assets.py 生成 img / obj / pgg 统一索引。"""

from __future__ import annotations

import importlib.util
import json
import os

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
DATA_DIR = os.path.join(ROOT, "work", "res", "resources", "data")
INDEX_JSON = os.path.join(ROOT, "server", "config", "asset_index.json")


def _load(name: str):
    path = os.path.join(ROOT, "tools", name + ".py")
    spec = importlib.util.spec_from_file_location(name, path)
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod


def _index() -> dict:
    with open(INDEX_JSON, encoding="utf-8") as f:
        return json.load(f)


def _disk(sub: str, ext: str) -> int:
    return len([f for f in os.listdir(os.path.join(DATA_DIR, sub)) if f.endswith(ext)])


def test_disk_counts():
    idx = _index()
    assert idx["files"] == {"img": 6551, "obj": 2716, "pgg": 7}
    assert idx["files"]["img"] == _disk("img", ".img")
    assert idx["files"]["obj"] == _disk("obj", ".obj")
    assert idx["files"]["pgg"] == _disk("pgg", ".pgg")
    assert idx["counts"]["pgg"] == 7
    assert idx["counts"]["img"] >= 6540
    assert idx["counts"]["obj"] >= 1800


def test_img_entries_well_formed():
    idx = _index()
    for sid, row in idx["img"].items():
        assert len(row) == 7, sid
        t, x, y, clips, w, h, plen = row
        assert t in (0, 1, 2, 3, 4, 5), (sid, t)
        assert 0 <= w <= 4096 and 0 <= h <= 4096
        assert plen >= 0
        if w:
            assert h and plen > 0
    assert idx["img"]["1001"][0] == 4
    assert idx["img_empty"] == 287


def test_obj_entries_well_formed():
    idx = _index()
    for oid, row in idx["obj"].items():
        assert len(row) == 9, oid
        otype, itype, bx, by, bw, bh, imgs, anims, frames = row
        assert 0 <= otype <= 7
        assert imgs <= 15 and anims >= 0 and frames >= 0
    assert idx["obj"]["1000"][0] == 4


def test_pgg_matches_disk():
    idx = _index()
    pgg, errors = _load("index_assets").index_pgg(DATA_DIR)
    assert not errors
    assert {k: list(v) for k, v in pgg.items()} == idx["pgg"]
    for pid, (dtype, num, payload, size) in pgg.items():
        assert dtype == 0 and num > 0 and 0 < payload <= size, pid


def test_known_broken_files_reported():
    idx = _index()
    names = {e["file"] for e in idx["errors"]}
    assert {"12040.img", "12041.img", "24245.obj"} <= names
    assert len(idx["errors"]) == 899
    assert {e["file"] for e in idx["errors"] if e["file"].endswith(".img")} == {
        "12040.img", "12041.img", "20066.img", "20880.img", "22771.img", "22772.img", "6539.img",
    }
