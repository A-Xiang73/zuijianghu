"""把 tools/smoke_client.py 纳入 pytest 回归：无头跑完整 M0→M4 链。"""

import importlib.util
import os
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(os.path.dirname(HERE))
SMOKE = os.path.join(REPO, "tools", "smoke_client.py")


def _load_smoke():
    spec = importlib.util.spec_from_file_location("zjh_smoke_client", SMOKE)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


class TestSmokeClient(unittest.TestCase):
    def test_full_m0_to_m4_chain(self):
        smoke = _load_smoke()
        self.assertEqual(smoke.run(quiet=True), 0, "smoke_client 断言链失败，单独运行看步骤号")


if __name__ == "__main__":
    unittest.main()
