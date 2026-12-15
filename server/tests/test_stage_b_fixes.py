"""Stage B 真机联调修复回归测试（Cmd 325 / 450 / 510 等）。"""

from __future__ import annotations

import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(__file__), ".."))

from core.buffer import Reader
from core.db import Store
from game.handlers import activity, cultivation, daily_events, forge_auction, org_bonds, pets_mounts, progression
from game.router import COMMANDS


class _StubServer:
    def __init__(self, online_roles: set[int] | None = None) -> None:
        self._online = set(online_roles or ())

    def find_handlers_by_role(self, rid: int):
        return [object()] if int(rid) in self._online else []


class _StubHandler:
    def __init__(self, store: Store, role_id: int, online_roles: set[int] | None = None) -> None:
        self.store = store
        self.role_id = role_id
        self.server = _StubServer(online_roles)
        self.sent: list[tuple[int, bytes]] = []

    def send(self, cmd: int, payload: bytes) -> None:
        self.sent.append((cmd, payload))


_UID_SEQ = 100


def _make_role(store: Store, name: str) -> int:
    global _UID_SEQ
    _UID_SEQ += 1
    row = store.create_role(_UID_SEQ, name, job=0, sex=1, hair_id=1, face_id=1)
    assert row is not None
    return int(row["role_id"])


def test_router_registers_stage_b_menu_cmds():
    assert COMMANDS[325] == "on_battlefield_info"
    assert COMMANDS[450] == "on_teacher_group_list"
    assert COMMANDS[510] == "on_marry_show"


def test_battlefield_info_325_format(tmp_path):
    store = Store(str(tmp_path / "t.db"))
    rid = _make_role(store, "侠客甲")
    h = _StubHandler(store, rid)
    daily_events.on_battlefield_info(h, b"\x00")
    assert len(h.sent) == 1
    cmd, data = h.sent[0]
    assert cmd == 325
    r = Reader(data)
    assert r.u8() == 1  # ok
    assert r.u8() == 0  # type 0
    titles = [r.string(), r.string(), r.string()]
    assert titles == ["副本名称", "推荐等级", "今日进度"]
    cnt = r.u8()
    assert cnt >= 3
    for _ in range(cnt):
        _name, _lvl, _prog = r.string(), r.string(), r.string()
        assert _name
    assert r.pos == len(data)


def test_zhenqi_702_action1_echoes_element_and_trailer(tmp_path):
    store = Store(str(tmp_path / "t.db"))
    rid = _make_role(store, "真气侠")
    h = _StubHandler(store, rid)
    # 29-byte ZhenqiTrainingClient request: action=1, element=2, confirm=0, magic=0x72, ver=1, seq=2, uuid(16)
    ext = b"\x72\x01" + (2).to_bytes(8, "big") + bytes(range(16))
    req = bytes([1, 2, 0]) + ext
    cultivation.on_zhenqi_view(h, req)
    cmd, data = h.sent[-1]
    assert cmd == 702
    assert data[-27:] == ext + b"\x00"
    r = Reader(data[:-27])
    assert r.u8() == 1  # ok
    assert r.u8() == 1  # action=1
    assert r.string()
    assert r.u8() == 1  # leveledUp
    assert r.u8() == 2  # element echoed!
    assert r.string() and r.string() and r.string()
    assert r.pos == len(data) - 27


def test_cheats_detail_654_format(tmp_path):
    assert COMMANDS[654] == "on_cheats_detail_view"
    store = Store(str(tmp_path / "t.db"))
    rid = _make_role(store, "秘笈侠")
    h = _StubHandler(store, rid)
    cultivation.on_cheats_detail_view(h, b"\x00\x65")
    cmd, data = h.sent[-1]
    assert cmd == 654
    r = Reader(data)
    # setupTarget Icon
    assert r.i16() == 101
    _icon, _name, _lvl, _st, _style = r.i16(), r.string(), r.u8(), r.u8(), r.u8()
    setup_max = r.u8()
    assert setup_max == 2
    _cmax, _c = r.u8(), r.u8()
    for _ in range(setup_max):
        _id, _ic, _nm, _l, _s, _g = r.i16(), r.i16(), r.string(), r.u8(), r.u8(), r.u8()
    list_size = r.u8()
    assert list_size == 1
    assert r.string() == "门派秘笈"
    cnt = r.u8()
    assert cnt == 3
    for _ in range(cnt):
        _id, _ic, _nm, _l, _s, _g = r.i16(), r.i16(), r.string(), r.u8(), r.u8(), r.u8()
    assert r.pos == len(data)


def test_auction_check_244_and_see_gang_264_and_title_425(tmp_path):
    assert COMMANDS[244] == "on_auction_check_goods"
    assert COMMANDS[264] == "on_see_gang_info"
    store = Store(str(tmp_path / "t.db"))
    rid = _make_role(store, "测试侠")
    h = _StubHandler(store, rid)
    h.bag_item = lambda bt, sl: {"id": 300103, "name": "飘渺玄冰剑", "price": 7800}

    forge_auction.on_auction_check_goods(h, b"\x00\x00")
    cmd, data = h.sent[-1]
    assert cmd == 244
    r = Reader(data)
    assert r.u8() == 1
    assert r.i32() > 0 and r.i32() == 7800 and r.i32() == 15600
    assert r.pos == len(data)

    org_bonds.on_see_gang_info(h, (rid).to_bytes(4, "big"))
    cmd, data = h.sent[-1]
    assert cmd == 264
    r = Reader(data)
    assert r.u8() == 0
    assert "帮派" in r.string()

    # Cmd 425 must immediately push Cmd 423 to refresh title status
    h.sent.clear()
    store.ensure_default_titles(rid, 25)
    progression.on_title_change(h, (1002).to_bytes(4, "big") + b"\x00")
    cmds = [c for c, _ in h.sent]
    assert cmds == [425, 423]


def test_pet_mount_craft_and_pet_shop_cmds(tmp_path):
    for cid, fn in [
        (394, "on_pet_list"),
        (447, "on_pet_depot"),
        (658, "on_horse_stable"),
        (588, "on_life_skill_type_list"),
        (453, "on_life_skill_list"),
        (459, "on_npc_life_skill_list"),
        (460, "on_npc_life_skill_study"),
    ]:
        assert COMMANDS[cid] == fn

    store = Store(str(tmp_path / "t.db"))
    rid = _make_role(store, "灵兽侠")
    h = _StubHandler(store, rid)

    pets_mounts.on_pet_list(h, b"")
    cmd, data = h.sent[-1]
    assert cmd == 394
    r = Reader(data)
    _gold = r.i32()
    cnt = r.u8()
    assert cnt == 2
    assert r.i32() == 0 and r.i32() == 0 and r.i32() == 0
    assert r.pos == len(data)

    pets_mounts.on_pet_depot(h, b"")
    cmd, data = h.sent[-1]
    assert cmd == 447
    r = Reader(data)
    _gold, max_d, sz_d, max_p, sz_p = r.i32(), r.u8(), r.u8(), r.u8(), r.u8()
    assert max_d == 6 and sz_d == 0 and max_p == 6 and sz_p == 0
    assert r.pos == len(data)

    pets_mounts.on_horse_stable(h, b"\x00")
    cmd, data = h.sent[-1]
    assert cmd == 658
    assert data == b"\x00\x02\x00"

    pets_mounts.on_horse_stable(h, b"\x01")
    cmd, data = h.sent[-1]
    assert cmd == 658
    r = Reader(data)
    assert r.u8() == 1 and r.u8() == 0 and r.u8() == 3
    assert "扩容成功" in r.string()

    # Cmd 398 扩充兽栏 (confirm=0 弹窗确认, confirm=1 扣元宝扩充)
    assert COMMANDS[398] == "on_pet_bag_extend"
    store._conn.execute("UPDATE roles SET unbind_gold=500 WHERE role_id=?", (rid,))
    store._conn.commit()
    pets_mounts.on_pet_bag_extend(h, b"\x00")
    cmd, data = h.sent[-1]
    assert cmd == 398
    r = Reader(data)
    assert r.u8() == 0 and "100" in r.string()
    pets_mounts.on_pet_bag_extend(h, b"\x01")
    cmd, data = h.sent[-1]
    assert cmd == 398
    r = Reader(data)
    assert r.u8() == 1 and r.u8() == 3 and r.i32() == 400

    # Cmd 456 打造配方详情
    assert COMMANDS[456] == "on_life_skill_detail"
    cultivation.on_life_skill_detail(h, (101).to_bytes(4, "big") + b"\x00")
    cmd, data = h.sent[-1]
    assert cmd == 456
    assert data[0] == 1 and data[1] == 0
    assert data[-8:] == (1).to_bytes(8, "big")

    cultivation.on_life_skill_type_list(h, b"")
    cmd, data = h.sent[-1]
    assert cmd == 588
    r = Reader(data)
    assert r.u8() == 4
    assert r.string() == "1级"

    cultivation.on_npc_life_skill_list(h, b"")
    cmd, data = h.sent[-1]
    assert cmd == 459
    r = Reader(data)
    assert r.u8() == 1 and r.u8() == 1 and r.u8() == 4

    # 原服商城 8 项一级菜单：坐骑时装（24 号）21 条，礼金商店（2 号）38 条
    assert any(mid == 24 and name == "坐骑时装" for mid, name in activity.SHOP_MENU)
    assert len(activity.SHOP_MENU_ITEMS[24]) == 21
    assert len(activity.SHOP_MENU_ITEMS[2]) == 38


def test_teacher_group_list_450_empty_and_nonempty(tmp_path):
    store = Store(str(tmp_path / "t.db"))
    master = _make_role(store, "师父甲")
    pupil = _make_role(store, "徒弟乙")

    h = _StubHandler(store, master, online_roles={master, pupil})
    org_bonds.on_teacher_group_list(h, b"")
    cmd, data = h.sent[-1]
    assert cmd == 450
    r = Reader(data)
    assert r.u8() == 0
    assert "师徒" in r.string()
    assert r.pos == len(data)


def test_marry_show_510_empty_and_married(tmp_path):
    store = Store(str(tmp_path / "t.db"))
    r1 = _make_role(store, "杨过")
    r2 = _make_role(store, "小龙女")

    h = _StubHandler(store, r1, online_roles={r1, r2})
    org_bonds.on_marry_show(h, b"")
    cmd, data = h.sent[-1]
    assert cmd == 510
    assert data == b"\x00"

    store.add_bond(org_bonds.BOND_MARRY, r1, r2, title="神雕侠侣")
    org_bonds.on_marry_show(h, b"")
    cmd, data = h.sent[-1]
    assert cmd == 510
    r = Reader(data)
    assert r.u8() == 1
    base = [r.string() for _ in range(4)]
    detail = [r.string() for _ in range(8)]
    has_mini = r.u8()
    assert base[0] == "小龙女"
    assert base[1] == "在线"
    assert detail[0] == "神雕侠侣"
    assert has_mini == 0
    assert r.pos == len(data)


def test_books_view_699_matches_bookrack_reader(tmp_path):
    store = Store(str(tmp_path / "t.db"))
    rid = _make_role(store, "书生甲")
    h = _StubHandler(store, rid)
    cultivation.on_books_view(h, b"")
    assert len(h.sent) == 1
    cmd, data = h.sent[0]
    assert cmd == 699
    r = Reader(data)
    page_cnt = r.u8()
    assert page_cnt == 1
    for _ in range(page_cnt):
        _pid = r.u8()
        _pname = r.string()
        item_cnt = r.i16()
        assert item_cnt >= 1
        for _ in range(item_cnt):
            _bid = r.i32()
            _bname = r.string()
            _bdisc = r.string()
            rsize = r.u8()
            for _ in range(rsize):
                _rt = r.u8()
                _rd = r.string()
            grid_cnt = r.i16()
            assert grid_cnt >= 1
            for _ in range(grid_cnt):
                _gid = r.i32()
                _pic = r.i32()
                assert 5000 <= _pic <= 5242
                _gname = r.string()
                _state = r.u8()
                assert _state in (0, 1, 2)
                _gdisc = r.string()
                grsize = r.u8()
                for _ in range(grsize):
                    _grt = r.u8()
                    _grd = r.string()
    assert r.pos == len(data)

