"""T4 by_job_live：54 技能 × 9 级回包结构测试。"""

from __future__ import annotations

import os
import sys
import unittest

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from core.buffer import Reader
from game.handlers.combat import on_role_skill_detail
from game.world.models import _SKILLS, skill_detail_payload


def parse_detail(payload: bytes) -> dict:
    r = Reader(payload)
    out = {"status": r.u8()}
    out["type"] = r.u8()
    out["desc"] = r.string()
    out["level"] = r.u8()
    out["weapons"] = [r.u8() for _ in range(r.u8())]
    out["range"] = r.u8()
    out["cast"] = r.u8()
    out["cd"] = r.i16()
    out["mp"] = r.i16()
    out["hp"] = r.i16()
    out["effects"] = [r.string() for _ in range(r.u8())]
    out["next_level"] = r.u8()
    return out


class FakeHandler:
    def __init__(self) -> None:
        self.sent: list[tuple[int, bytes]] = []

    def send(self, cmd: int, payload: bytes) -> None:
        self.sent.append((cmd, payload))


class SkillLevelsLiveTest(unittest.TestCase):
    def setUp(self) -> None:
        self.live = _SKILLS.get("by_job_live") or {}
        self.skills = [s for group in self.live.values() for s in group]

    def test_table_shape(self) -> None:
        self.assertEqual(len(self.live), 6)
        for job, group in self.live.items():
            self.assertEqual(len(group), 9, job)
        self.assertEqual(len(self.skills), 54)
        for s in self.skills:
            self.assertEqual(len(s["levels"]), 9, s["id"])
            self.assertIn(s["source"], ("live", "derived"))

    def test_every_level_has_body(self) -> None:
        for s in self.skills:
            for lv in range(1, 10):
                d = parse_detail(skill_detail_payload(s["id"], lv))
                self.assertEqual(d["status"], 1)
                self.assertEqual(d["level"], lv, (s["id"], lv))
                self.assertTrue(d["effects"], (s["id"], lv))

    def test_live_sect_curve_is_real(self) -> None:
        # 飘渺宫 1002（四荒六合）原服实测：Lv1 3.5% → Lv9 5%
        low = parse_detail(skill_detail_payload(1002, 1))["effects"][-1]
        high = parse_detail(skill_detail_payload(1002, 9))["effects"][-1]
        self.assertIn("3.5%", low)
        self.assertIn("5%", high)
        self.assertNotEqual(low, high)

    def test_derived_sect_scales(self) -> None:
        # 无花岛 1102 内抗应高于飘渺宫同序位（系数 1.08）
        base = parse_detail(skill_detail_payload(1002, 9))["effects"][-1]
        wuhua = parse_detail(skill_detail_payload(1102, 9))["effects"][-1]
        self.assertIn("5.4%", wuhua)
        self.assertNotEqual(base, wuhua)

    def test_handler_forwards_sub(self) -> None:
        h = FakeHandler()
        on_role_skill_detail(h, b"\x04\x4d\x00\x05")  # 1101, sub=5
        self.assertEqual(h.sent[0][0], 129)
        d = parse_detail(h.sent[0][1])
        self.assertEqual(d["level"], 5)

    def test_unknown_skill_still_unlocks(self) -> None:
        d = parse_detail(skill_detail_payload(999999, 3))
        self.assertEqual(d["status"], 1)
        self.assertEqual(d["desc"], "未知技能")


if __name__ == "__main__":
    unittest.main()
