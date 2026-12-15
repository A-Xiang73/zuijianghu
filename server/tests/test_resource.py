import os
import sys
import tempfile
import unittest

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from core.buffer import Reader, Writer
from zjh.resource import build_update_res_frames, resolve_res_root


def request(entries):
    w = Writer().u8(2).u16(len(entries))
    for dtype, did in entries:
        w.u8(dtype).i16(did)
    return w.data()


class TestUpdateRes(unittest.TestCase):
    def test_missing_resource_returns_empty_block(self):
        # (obj, 0) 是客户端 initScene 时对场景自身发的无效请求，必须回 0 长度块
        frames = build_update_res_frames(request([(1, 0)]), None)
        self.assertEqual(len(frames), 1)
        r = Reader(frames[0])
        self.assertNotEqual(r.u8(), 0)
        self.assertEqual(r.u8(), 1)
        self.assertEqual(r.i16(), 0)
        self.assertEqual(r.i32(), 0)
        self.assertEqual(r.i16(), 0)
        self.assertEqual(r.pos, len(frames[0]))

    def test_existing_resource_payload(self):
        with tempfile.TemporaryDirectory() as tmp:
            d = os.path.join(tmp, "data", "obj")
            os.makedirs(d)
            body = bytes(range(256)) * 3
            with open(os.path.join(d, "7.obj"), "wb") as f:
                f.write(body)
            frames = build_update_res_frames(request([(1, 7)]), tmp)
            self.assertEqual(len(frames), 1)
            r = Reader(frames[0])
            r.u8()
            self.assertEqual((r.u8(), r.i16(), r.i32(), r.i16()), (1, 7, len(body), len(body)))
            self.assertEqual(r.data[r.pos:], body)

    def test_multi_chunk(self):
        with tempfile.TemporaryDirectory() as tmp:
            d = os.path.join(tmp, "data", "scn")
            os.makedirs(d)
            body = b"x" * 70000
            with open(os.path.join(d, "9.scn"), "wb") as f:
                f.write(body)
            frames = build_update_res_frames(request([(2, 9)]), tmp)
            self.assertEqual(len(frames), 3)
            total = 0
            expected_headers = [70000, 32000, 64000]
            for frame, expected_hdr in zip(frames, expected_headers):
                r = Reader(frame)
                r.u8()
                r.u8()
                r.i16()
                self.assertEqual(r.i32(), expected_hdr)
                n = r.i16()
                total += n
            self.assertEqual(total, 70000)

    def test_truncated_payload(self):
        self.assertEqual(build_update_res_frames(b"", None), [])
        # 声明 2 条但只给 1 条
        self.assertEqual(len(build_update_res_frames(b"\x02\x00\x02\x01\x00\x05", None)), 1)
        # 真机抓到的 000001010000：flag=0, count=1, (obj, 0)
        self.assertEqual(len(build_update_res_frames(bytes.fromhex("000001010000"), None)), 1)

    def test_resolve_res_root_relative(self):
        root = resolve_res_root({"res_root": "../work/res/resources"})
        self.assertTrue(os.path.isabs(root))


if __name__ == "__main__":
    unittest.main()
