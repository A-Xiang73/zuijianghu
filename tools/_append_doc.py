from pathlib import Path
p = Path('docs/PROGRESS.md')
add = """

## M4 真机战斗打通（2026-11-29 11:30）

| 阶段 | 结论 | 证据 |
|---|---|---|
| 普攻按钮 | 通过 | 底部 1 号槽显示普攻图标，点击变铜色 CD |
| 136 上行 | 通过 | `cmd=136 ... 000dbc07...`，target=900103 |
| 扣血回写 | 通过 | 服务端 `world.damage` → 140，客户端目标血条下降 |
| 击杀结算 | 通过 | SQLite role 3：exp 250→390、money 1000→1195 |
| 掉血循环 | 通过 | 同一目标连打 hp 80→46→32→18→击杀 |

### 本轮三个真因

1. **快捷栏槽位不是 0**：`getQuickuseStart()` = `(quickUse_Skill_Misc ? 0 : 1) * 8 + 5`
   （`GameWorld.java:11024-11026`），`quickUse_Skill_Misc` 默认 true（`GameWorld.java:466`），
   可见槽是 5..12。cmd 33 必须下发槽 5，否则画在屏幕外。
2. **cmd 27 不能为空**：`processRoleSkillMessage` 先读条数再 `readRoleSkill`
   （`GameWorld.java:7054-7060` / `12978-13000`）。普攻条目缺失 → `normalAttackAction0` 为 null →
   点普攻时 `heroAttack` 里 `normalAttackAction.reset()` NPE
   （`GameWorld.java:11105`），包发不出去。已按普攻条目布局下发。
3. **怪物出生距离**：4 只怪放在自机 18 单位四方向（`world.py SPAWN_OFFSETS`），
   落在 `normalAttackHitDistance=20` 内，点角色本体即可选中贴脸怪并直接普攻；
   更远会进入走位分支且被地形卡住。

### 复现命令

```
python -m pytest server/tests -q          # 28 passed
python server/run.py                      # 29001 auth / 29002 game
adb -s emulator-5554 shell am start -n com.t4game.jianghv/j2ab.android.app.J2ABMIDletActivity
adb -s emulator-5554 shell input tap 960 540     # 开屏
adb -s emulator-5554 shell input tap 1330 695    # 快速进入
adb -s emulator-5554 shell input tap 1450 660    # 选贴脸怪（角色本体位置）
adb -s emulator-5554 shell input tap 658 985     # 1 号槽普攻
```
"""
p.write_bytes(p.read_bytes() + add.encode('utf-8'))
print('appended', len(add))
