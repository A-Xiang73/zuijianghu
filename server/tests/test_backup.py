"""§7.2-3：启动快照 —— 复制、缺失、按数量裁剪."""

from __future__ import annotations

import os
import sqlite3
import sys
import tempfile
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(HERE))

from zjh import backup  # noqa: E402


class TestSnapshot(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.db = os.path.join(self.tmp.name, "zjh.db")
        con = sqlite3.connect(self.db)
        con.execute("create table t(x int)")
        con.execute("insert into t values (7)")
        con.commit()
        con.close()

    def tearDown(self):
        self.tmp.cleanup()

    def test_missing_db_returns_none(self):
        self.assertIsNone(backup.snapshot_db(os.path.join(self.tmp.name, "nope.db")))

    def test_snapshot_copies_content(self):
        dest = backup.snapshot_db(self.db, os.path.join(self.tmp.name, "bk"))
        self.assertTrue(dest and os.path.isfile(dest))
        con = sqlite3.connect(dest)
        self.assertEqual(con.execute("select x from t").fetchone()[0], 7)
        con.close()

    def test_prune_keeps_latest(self):
        bdir = os.path.join(self.tmp.name, "bk")
        os.makedirs(bdir)
        for i in range(5):
            with open(os.path.join(bdir, f"zjh-2026010{i + 1}-000000.db"), "wb") as fh:
                fh.write(b"\x00")
        backup.snapshot_db(self.db, bdir, keep=2)
        files = sorted(n for n in os.listdir(bdir) if n.endswith(".db"))
        self.assertEqual(len(files), 2, files)
        self.assertTrue(files[-1].startswith("zjh-2026"), files)


if __name__ == "__main__":
    unittest.main()
