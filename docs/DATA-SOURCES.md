# 数据来源标注规范（`docs/DATA-SOURCES.md`）

> 适用范围：`server/config/items.json`、`server/config/quests.json`、`server/config/skills.json`、`server/config/npcs.json`、`server/config/monsters.json`。
> 目的：原服永久停服后，明确每条静态数据的可追溯来源；后续若获得老玩家缓存或原厂配置包，可按本标注精准覆盖非 `live` 条目。

## 1. 四档权威枚举

| 枚举值 | 含义 | 典型覆盖范围 | 后续是否可被原厂数据覆盖 |
|---|---|---|---|
| `live` | 原服实测（名称、数值或正文直接来自线上采集） | 198 条原服实测装备模板、137 条原服商城商品、飘渺宫 9 招实测技能、原服任务 `883000`/`883036` 等 | 仅在更高完整度实测覆盖时更新 |
| `live_stats_derived_name` | 原服实测数值 + 规则生成名称 | 330 条 4–8 档装备模板（`744xxx`–`748xxx`，属性来自 `cmd43` 实测，名称按八卦前缀规则生成） | 若拿到原厂名称表可精准替换 `name` |
| `derived` | 离线推导（按原服公式、曲线或结构推演补齐） | 66 条 790–795 新手 I/II/III 套装、5 门派 45 招推导技能、`derived_main`/`derived_side` 推演任务 | 可整体替换为原厂表 |
| `authored` | 本地自撰（为单机/私服体验手工补充的扩展内容） | 102 条自撰消耗品/材料/装备/VIP 武器、37 条 `100001`–`101203` 成长任务、87 张空场景补齐 NPC | 视单机体验保留或替换 |

## 2. 各表字段约定

### 2.1 `server/config/items.json`（833 条）
- 必选字段：`name_source` ∈ `{live, live_stats_derived_name, derived, authored}`。
- 保留字段：594 条装备模板继续保留历史 `source`（`live_equip` 264 条 / `live_stats_derived_name` 330 条）以兼容既有单测与脚本。
- 分布汇总：
  - `live`: 335 条（198 条原服装备模板 + 137 条原服商城商品）
  - `live_stats_derived_name`: 330 条（4–8 档装备）
  - `derived`: 66 条（790–795 新手套装）
  - `authored`: 102 条（本地扩展消耗品/材料/自撰装备）

### 2.2 `server/config/quests.json`（243 条）
- 必选字段：`source`（非空）、`summary`、`accept_text`、`deliver_text`、`guide_text`（均非空）。
- 细粒度 `source` 到四档规范桶的映射：
  - `live`、`live_quest_names`、`live_npc_menu` → **`live`**（50 条）
  - `derived`、`derived_main`、`derived_side` → **`derived`**（156 条）
  - `authored` → **`authored`**（37 条，`100001`–`101203`）
- 任务 `883036`（清除食肉秃鹫）：保留原服实测 `summary` 与 `source: "live"`，补齐 `accept_text`/`deliver_text`/`guide_text`。

## 3. 维护与审计命令

```powershell
$env:PYTHONIOENCODING='utf-8'
# 幂等补齐标注
& D:\dev\evn\python\python.exe -X utf8 tools\annotate_data_sources.py
# 扫描校验（预期 TOTAL MISSING/INVALID: 0，退出码 0）
& D:\dev\evn\python\python.exe -X utf8 tools\audit_data_sources.py
# 回归单测
& D:\dev\evn\python\python.exe -X utf8 -m pytest server\tests\test_static_conf.py server\tests\test_resource.py server\tests\test_derived_world_data.py -q --basetemp=work\_pytest_tmp -p no:cacheprovider
```
