"""R98 回归：可装备武器的贴图必须真的能画在 obj150 上。

obj150（武器子层）站立帧引用 clip 21/22/23。若武器 image 的这三个 clip
是 1×1 占位（如旧配置里的 104），客户端穿武器后手上什么都不会出现，
服务端却"发送成功" —— 光有 image 字段不等于能显示。
"""
import json
import os
import sys
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
IMG_DIR = ROOT / 'work' / 'res' / 'resources' / 'data' / 'img'
CFG = ROOT / 'server' / 'config' / 'items.json'


class TestWeaponImageRenderable(unittest.TestCase):
    def test_every_weapon_image_has_standing_clips(self):
        if not IMG_DIR.exists():
            self.skipTest('客户端资源不在本机')
        sys.path.insert(0, str(ROOT / 'tools'))
        import obj_render as R

        cwd = os.getcwd()
        os.chdir(ROOT)  # tools/obj_render 内部按 work/... 相对路径找 img
        self.addCleanup(os.chdir, cwd)

        data = json.load(open(CFG, encoding='utf-8'))
        rows = data if isinstance(data, list) else data.get('items', data)
        seq = rows if isinstance(rows, list) else list(rows.values())

        broken = []
        for r in seq:
            if not isinstance(r, dict) or r.get('equip_slot') != 4:
                continue
            iid = r.get('image')
            path = IMG_DIR / f'{iid}.img'
            if not os.path.exists(path):
                broken.append((r.get('id'), r.get('name'), iid, 'missing'))
                continue
            _im, clips = R.load_img(iid)
            if len(clips) < 24 or any(
                    clips[c][2] <= 2 or clips[c][3] <= 2 for c in (21, 22, 23)):
                broken.append((r.get('id'), r.get('name'), iid, len(clips)))

        self.assertEqual(broken, [], '武器贴图在 obj150 站立帧画不出来')


class TestStaleSnapshotImage(unittest.TestCase):
    def test_config_image_wins_over_stale_snapshot(self):
        """老背包/装备行内的坏 image 不能盖住 items.json 的修复值。"""
        sys.path.insert(0, str(ROOT / 'server'))
        from zjh.inventory import item_image

        # 300011 配置 image=901；模拟早期快照行内残留 104（1×1 占位，画不出）
        self.assertEqual(item_image({'id': 300011, 'image': 104}), 901)
        self.assertEqual(item_image({'id': 300012}), 901)
        # 配置里没有 image 的特殊物品，仍然用行内值
        self.assertEqual(item_image({'id': -12345, 'image': 7}), 7)


if __name__ == '__main__':
    unittest.main()
