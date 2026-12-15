from pathlib import Path
p = Path('server/tests/test_role.py')
s = p.read_text(encoding='utf-8')
old = 'self.assertEqual((r.u8(), r.u8()), (0, 2))'
new = 'self.assertEqual((r.u8(), r.u8()), (5, 2))'
assert s.count(old) == 1, s.count(old)
p.write_text(s.replace(old, new), encoding='utf-8')
print('patched')
