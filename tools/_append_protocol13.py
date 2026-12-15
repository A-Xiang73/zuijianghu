# -*- coding: utf-8 -*-
"""把第七轮协议追加到 protocol.md 末尾（UTF-8 显式写入，不碰 §8/§9 的乱码段）。"""
from __future__ import annotations

import os

BASE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "work", "out", "zjh_live")
PATH = os.path.join(BASE, "protocol.md")

TEXT = """

## 13. 第七轮：远程角色资料与宠物子系统

### 13.1 cmd54 查看他人角色资料

```
请求：i32 roleId | i32 requestId(非0自增) | u8 5
回包：u8 2 | i32 requestId | i32 roleId | u8 status
```

| status | 含义 | 长度 |
|---|---|---|
| 1 | 成功 | 750~970 |
| 0 | 对方不在线 | 10 |
| 2 | 稍后重试 | 10 |
| 3 | 恶名值超范围 | 10 |

status=1 正文：

```
u8 性别 | u8 门派(0-5) | i16 等级 | str 称号 | i16 红名值
str 家族 | str 家族职务 | str 帮派 | str 帮派职务 | str 恶名文本 | str 伴侣
i32 内功伤害 | i32 外功攻强min | i32 外功攻强max | i64 功力值 | i32 元气值
str 秘笈收集
21 x (u8 has | has=1 -> u8 1 + RoleGoods)
i16 fitObject | u8 outlineFlag | u8 imgCnt | imgCnt x i16 形象id
i32 装备评分
```

判定：解析完 21 个槽位后**剩余正好 4 字节**才算对齐；否则是 RoleGoods 类型分支读错。

### 13.2 RoleGoods 公共头与类型分支

```
u8 type | i32 id | str name | i16 iconId | u8 limitUseLevel | u8 canUse | u8 flags
| u8 num | u8 subType0
```

- canUse 位：bit0 门派可用、bit1 通用可用、bit2 孵化等级标记
- flags 位：bit0 绑定、bit1 限时、bit4-7 颜色（0-15）

| type | 类 | 追加字段 |
|---|---|---|
| 0 | RoleOutfit 装备 | u8 最大孔, u8 已开孔, u8 强化等级, u8 星数 + 星数×u8 星类型, i32 装备评分, u8 耐久损耗, i16 imageId |
| 3 | RoleQuestGood | i32 questId |
| 4 | RoleMisc | u8 skillOn + (skillOn ? i16 图标), u8 hasPos + (hasPos ? u8 n + n×u8) |
| 5 | RoleFate 命格 | i32 curexp, i32 levelneedexp, i32 veilivalue |
| 6 | PetOutfit 宠装 | 与 0 相同（PetOutfit extends RoleOutfit） |
| 1/2/7 | 药品/材料/魂装 | 无追加 |

### 13.3 其它角色子系统

| cmd | 请求 | 回包 |
|---|---|---|
| 643 | `i32 roleId` | `bool ok` + 15 × (`bool has` + RoleFate) |
| 594 | `i32 roleId` | `u8 n` + n × (`i32 skillId` + `i16 icon` + str 名 + `u8 当前级` + `u8 满级`) |
| 514 | `i32 roleId` | `bool ok` + 宠物资料（见 13.4） |
| 668 | `i32 roleId | i32 0` | `bool ok` + `u8 n × Icon` + `u8 m × str`（坐骑加成文本） |
| 601 | `i32 roleId | i16 skillId` | 文本（形如 `宠物气血上限+1000。`，首字节为标志） |

### 13.4 cmd514 宠物完整结构

```
bool ok | i16 objectId | u8 imgCnt + imgCnt x i16 | str 原型 | str 昵称
u8 性别 | u8 等级 | i32 品类 | str 潜质 | i32 成长率(×100) | u8 领悟力 | u8 快乐度
i32 经验 | i32 经验上限 | i32 气血 | i32 气血上限
22 x (i32 属性值, i32 增减值)
i32 roleId | i32 petId | u8 装备件数 x (u8 槽位-16, RoleGoods)
```

22 项属性下标（`ClientConstants.PET_PROP_SHOW_LIST`）：

```
0力道 1身法 2根骨 3悟性 4意志 32外功强度 44外功命中率 26外功暴击率 27迅疾
53内功伤害 63治疗效果加成 45内功命中率 29内功暴击率 10内力回复 33总护甲
16躲闪率 12拆招率 13卸力率 14卸力值 11韧性 9气血回复 62通用内功抗性
```

解析校验：11 只宠物（Lv47-60）全部 `left=0`；宠物装备固定 5 槽，id `10000001`-`10000005`。

### 13.5 cmd43 饰品/背饰模板

`ctx=4 / type=0` 同样能查 7xxx 段：

| 位置 | id | 属性 |
|---|---|---|
| 背饰 | 732656/732671/732672/732680/732683 | 力道 35 / 身法 35 / 最大外功 46 / 最小外功 31 / 外命中等级 20 / 外暴击等级 12 |
| 背饰（带移速） | 732839/752009 | 同上 + 移动速度 +3% |
| 腰饰1 | 730063/733002/733066 | 力道 28 / 身法 28 / 最大外功 37 / 最小外功 25 / 外命中 16 / 外暴击 10 |
| 腰饰2 | 730064/733003 | 同腰饰1 |

同位置模板数值完全一致，差异只在名字与图标；`type=6` 查宠装返回空。

### 13.6 采样约束

`cmd54` 只对在线角色返回正文，离线一律 10 字节 `status=0`。本轮及前几轮累计 500+ 请求中
329 次命中离线。因此角色资料必须按“榜单 id × 多时段”重复采样，单次全量不可能拿全。
"""


def main() -> int:
    s = open(PATH, encoding="utf-8").read()
    if "## 13. 第七轮" in s:
        print("already appended")
        return 0
    with open(PATH, "a", encoding="utf-8", newline="\n") as f:
        f.write(TEXT)
    print("appended", len(TEXT), "chars")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
