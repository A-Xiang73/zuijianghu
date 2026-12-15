from pathlib import Path
p = Path('server/tests/test_role.py')
s = p.read_text(encoding='utf-8')
old = '        self.assertEqual(skill_payload(), b"\\x00")\n'
new = (
    '        r = Reader(skill_payload())\n'
    '        self.assertEqual(r.u8(), 1)      # 条数\n'
    '        self.assertEqual(r.u8(), 1)      # 普攻段\n'
    '        self.assertEqual(r.i16(), 0)     # skillId\n'
    '        self.assertEqual(r.i16(), 20)    # hitDistance\n'
    '        self.assertEqual(r.u8(), 1)      # 武器分组数\n'
    '        r.u8()\n'
    '        self.assertEqual(r.remaining(), 6)   # RoleSkillEffectData 空壳\n'
)
assert s.count(old) == 1, s.count(old)
p.write_text(s.replace(old, new), encoding='utf-8')
print('patched')
