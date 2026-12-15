"""校准 quests.json 中早期任务文案，使其与对应地图的实际刷怪名称及交付 NPC 严格一致。

约束：
- JSON 读取一律使用 utf-8-sig，写出使用无 BOM utf-8。
- 只更新文案/条件描述，不改变任务 ID、前置链、奖励数值与 source 标注。
"""

from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
QUESTS_PATH = ROOT / "server" / "config" / "quests.json"

QUEST_UPDATES: dict[str, dict[str, str]] = {
    "100001": {
        "summary": "碧桃山新手村周边近来月野兔、黄鼬与彩翼蝶骚扰村民，泉乐师兄请你先历练一番。",
        "condition": "击败新手村野怪",
        "accept_text": "初入江湖先练手脚，村外有月野兔、黄鼬、白羽利鸟和彩翼蝶，击败三只再回来找我。",
        "deliver_text": "身手不错！收下这些经验、银两与新手木剑，准备迎接更大的挑战吧。",
        "guide_text": "新手村外分布着月野兔、黄鼬、白羽利鸟与彩翼蝶，击败三只后回泉乐师兄处复命。",
    },
    "100103": {
        "guide_text": "击败四只野怪后回千里脚处复命。",
    },
    "100202": {
        "guide_text": "前往鹤渡镇外击败五只野怪（如害人疯鼠、流民、刺客），回小医仙处复命。",
    },
    "100205": {
        "guide_text": "在鹤渡镇东面或五毒山入口击败六只野怪后回王武头处交任务。",
    },
    "100301": {
        "guide_text": "五毒山各条山道都有五毒毒蛛、五毒蛇与绿蝎，击败六只后回董秀才处交任务。",
    },
    "100302": {
        "guide_text": "在五毒山击败六只五毒毒蛛、五毒蛇或绿蝎后，回医祠传人处复命。",
    },
    "100304": {
        "summary": "五毒山深处毒虫肆虐，董秀才请你清剿盘踞山道的毒虫毒蛇。",
        "condition": "清剿五毒毒虫",
        "guide_text": "在五毒山击败六只五毒毒蛛、五毒蛇或绿蝎后，回董秀才处复命。",
    },
    "100401": {
        "condition": "清剿寂静岭野怪",
        "guide_text": "出襄阳城西门前往寂静岭，击败八只棕狼、燕地煞或寂静毒蛇后回襄阳总督处复命。",
    },
    "100405": {
        "guide_text": "出襄阳西门进入寂静岭(1005)，击败八只棕狼、燕地煞或寂静毒蛇后回襄阳总督处复命。",
    },
    "100406": {
        "guide_text": "前往弱水河(1009)击败八只弱水蟹、蕴珠蚌妖或陆形蟹后，回襄阳总督处复命。",
    },
    "100501": {
        "guide_text": "活动任务每日可做，出镇东口或北口击败三只野怪后回王武头处复命。",
    },
    "100502": {
        "guide_text": "从襄阳城各城门出去，击败五只野怪后回襄阳总督处复命。",
    },
    "100602": {
        "guide_text": "从南京外城南门前往凤凰台(1010)，击败八只凤凰台使者、南疆侍卫或苍翎山鹰后回县尉老贾处复命。",
    },
}


def main() -> int:
    with open(QUESTS_PATH, encoding="utf-8-sig") as fh:
        quests = json.load(fh)

    changed = 0
    for qid, patch in QUEST_UPDATES.items():
        q = quests.get(qid)
        if not isinstance(q, dict):
            continue
        for k, v in patch.items():
            if q.get(k) != v:
                q[k] = v
                changed += 1

    with open(QUESTS_PATH, "w", encoding="utf-8") as fh:
        json.dump(quests, fh, ensure_ascii=False, indent=2)
        fh.write("\n")

    print(f"quests.json aligned: {len(QUEST_UPDATES)} quests checked, {changed} fields updated")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
