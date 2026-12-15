# 第八轮执行记录（2026-12-03）

依据 `docs/ROUND8-HANDOFF.md` 逐条执行。约束全部遵守：PowerShell、`D:\dev\evn\python\python.exe`、
`PYTHONIOENCODING=utf-8`、连接间隔 ≥80s、单会话 ≤75s、只读采集。

## 结果总览

| # | 状态 | 产物 |
|---|---|---|
| T1 | 完成 | `server/config/items.json`（15 → 152，后与他人改动合并为 222） |
| T2 | 完成 | `work/out/zjh_live/round8_tpl_a/b/c.json` → `round8_tpl.json`（87/87） |
| T3 | 服务端无回包 | `work/out/zjh_live/shop5.json`、`round8_shop5.json` |
| T4 | 阻塞·需门派角色 | 未执行 |
| T5 | 完成 | `ranking_pages_t1c/t1d.json`、`ranking_pages_t2a/t2b.json`、`ranking_multi_a..d.json` |
| T6 | 部分·候选池枯竭 | `role_info_probe_k/l/m/n.json`、`role_info_t2test.json`、`role_info_known.json` |
| T7 | 完成 | `round8_pet.json`、`pet_skill_effects.json`（12/12） |
| T8 | 阻塞·无人持有 | 未执行 |
| T9 | 阻塞·需等级 | 未执行 |

## T1

脚本 `tools/_merge_live_shop.py`：137 条 live 商品并入 `items.json`，键为字符串 id，
`type` 取官方 `shop_type`，`price` 取首个 `sellMoney`，语义差异写在每条 `_map`；
原子写（temp → `os.replace`），首次运行自动备份 `items.json.bak_r8`。

图标：live 报文无 `iconId`，`zjh.inventory` 启动时要求 `items.json[*].icon` 落在 pgg 索引内，
按 shop_type 映射合法占位（0→3001 / 1→1001 / 2→3002 / 4→3003），`_map.icon` 注明。

验收：

```
python -c "import json;print(len(json.load(open('server/config/items.json',encoding='utf-8'))))"
# 152
python -m pytest server/tests/test_store.py server/tests/test_menus.py \
    server/tests/test_static_conf.py server/tests/test_round85.py server/tests/test_round93.py -q
# 51 passed
python tools/_gap_report.py
# shop live=137 server=222 missing=0（222 为并发改动后的条目数，137 条全部命中）
```

## T2

87 个新手Ⅱ/Ⅲ模板（`7901xx/7902xx` … `7951xx/7952xx`）分 3 批（29/30/27），
cmd43 查询，批间隔 ≥80s，单批 13-15s。

```
python tools/_probe_round7.py --out round8_tpl_a.json --types 0 --equip-ids <29 ids>
python tools/_probe_round7.py --out round8_tpl_b.json --types 0 --equip-ids <30 ids>
python tools/_probe_round7.py --out round8_tpl_c.json --types 0 --equip-ids <27 ids>
```

结果：87 unique，87 有正文，0 `empty` / 0 `parseError`。防具 9-10 行（含“防具位置/门派”），
主手武器 6 行（纯攻击属性），交接单“每个 id 9 行”对武器不适用。

## T3

`tools/_probe_shop5.py`（新增）：同会话内先 `cmd174(0,0)` 对照，再 `cmd174(5,0)`，
等待 12s。结果：

```
menu0: 87 条
menu5: timeout（len=None）
```

同一菜单列表里 `menuId=5 充值中心` 存在但服务端不回包，判定为服务端侧不可达，
不再重试。原始记录见 `shop5.json` / `round8_shop5.json`。

## T5

cmd255 翻页，按会话预算切批（新脚本 `tools/_probe_ranking_multi.py`，支持多 type 与断点续跑）：

| type | maxPage | 有效页 | 行数 |
|---|---|---|---|
| 1 | 91 | 0-91 | 已含 t1/t1b + t1c(50-74) + t1d(75-91) |
| 2 | 91 | 0-91 | t2a(0-45) + t2b(46-91) |
| 8 | 48 | 0-47 | 430 |
| 9 | 44 | 0-43 | 395 |
| 10 | 9 | 0-8 | 74 |
| 11 | 4 | 0-3 | 29 |
| 12 | 10 | 0-9 | 86 |
| 13 | 42 | 0-41 | 375 |
| 14 | 22 | 0-21 | 198 |
| 15 | 7 | 0-6 | 63 |

type 12-15 表头为「角色名 / 总战力 / 等级」。

## T6

原候选池 251 个用完后，改用本轮排行榜新采的真实 roleId（去重 825，剔除已采 452）。
cmd54 实测：

* `role_info_probe_l`：111 查询，status=1 仅 1 个（自己）；
* `role_info_probe_m`：31 查询，1；
* `role_info_probe_n`：111 查询（type1 低页），1；
* `role_info_t2test`：10 个 type2 低等级目标，0；
* 对照 `role_info_known`：已知可用的 2065736336 / 1588929364 / 1885560597 仍返回 grade 50-51。

结论：不是限流、不是工具问题——排行榜深页条目大量是“幽灵条目”（角色已删/不可查看），
cmd54 一律回 status=0。剩余缺口靠翻排行榜补不到，需等这些角色重新上榜或改从其他入口
（行会成员、好友、场景内玩家）取 id。

已采档案：`role_profiles.csv` 200 → 205。

## T7

cmd594 确认 12 只宠物全部只有技能 7301（宠物：血气），cmd601 逐只取文本：

```
python tools/_probe_round7.py --out round8_pet.json --types 0 --pet-skills <12 x petId:7301>
```

12/12 回包正文为 `宠物气血上限+1000。`，落 `pet_skill_effects.json`。

## 未做/阻塞

* T4：其余 5 门派 45 个技能需对应门派角色，账号无该条件；`skill_other_sect.json` 仍是空壳。
* T8：4-8 档 330 条装备名，客户端/拍卖行/商店均无来源。
* T9：任务正文与 NPC 功能需角色练到对应等级并进场景。

## 新增脚本

| 脚本 | 用途 |
|---|---|
| `tools/_merge_live_shop.py` | T1 商城并表（原子写 + 备份 + dry-run） |
| `tools/_probe_shop5.py` | T3 单打 menuId=5，带 menu0 对照 |
| `tools/_probe_ranking_multi.py` | T5 多 type 翻页，带预算与断点续跑 |

## T6 补充：全池扫完（2026-12-04 00:30）

按 offset 0/110/220/330/440/550 把剩余 617 个候选 id 全部扫过一遍（sweep_7..13），
每批间隔 ≥80s，单批 ≤111 个。命中：

| 批次 | offset | 条数 | 新命中 |
|---|---|---|---|
| 7 | 0 | 111 | 0 |
| 8 | 0 | 111 | 0 |
| 9 | 110 | 111 | 0 |
| 10 | 220 | 111 | 0 |
| 11 | 330 | 111 | 0 |
| 12 | 440 | 111 | 0 |
| 13 | 550 | 68 | 0 |

累计 13 批 1404 次查询，命中 4 个（sweep_1/2），其余全部 status=0。
`role_profiles.csv` 205 → 208（新档案：1372878170 Lv34 / 1268483205 Lv47 / 1399668159 Lv32）。
结论：凌晨时段候选池在线率趋近 0，继续扫无增量；需白天/晚间峰值时段用同脚本按 offset 重扫
（已采集的 id 自动从池中剔除，池子随新排行榜数据刷新）。

## T8 补充：客户端全资源复核

对 `work/apk/base.apk` 内 9520 个 `data/*` 资源（.img/.obj/.scn/.bin/.wmp/.pgg）逐个按
GBK / UTF-16LE / UTF-8 三种编码搜索已知 1 档名「太清流霜」——**0 命中**。
名字不随客户端下发，`cmd43` 回包正文也确实不含名称字段（protocol.md §11）。
另核对 `role_equipment.csv` 3178 条穿戴记录：档位只有 0/1/2/3（790/791/792/793/794/795
与 741/742/743），**74[4-8] 实例 0 条**，与「330 条全部 unnamed」一致。
→ T8 维持阻塞，唯一补法是等玩家穿上/上架后由 cmd54/拍卖行带回名字。

## T9 补充：任务 id 段探测（cmd122 存在性 oracle）

`cmd126` 对未接取任务一律回 `flag=1`（无正文），必须走 `cmd122`。`cmd122` 回包可直接区分：

| 回包长度 | 内容 | 含义 |
|---|---|---|
| 18 | 任务不存在 | id 不在服务端任务表 |
| 24 | 任务条件未满足 | 任务存在，等级/前置不够 |
| 27 | 请靠近任务发布人 | 任务存在且可接，需走到 NPC 身边 |

实测：

* 883001–883100：97 个存在（缺 883063 / 883065 / 883066），全部「条件未满足」；
* 883200 / 884000 / 885000 / 880500 / 881000 / 882000 / 882500：不存在；
* 883500：存在，「条件未满足」→ 任务段不止 8830xx，还有 8835xx；
* 883000（新手任务）回「请靠近任务发布人」，之前接取成功过一次（quest_detail_883000.json）。

→ T9 正文缺口不是协议问题：任务表在服务端，Lv1 全部被条件拦。养号后可沿用
`tools/_probe_quest_sweep.py --range ... --accept` 逐段接取 → cmd126 读正文 → cmd124 放弃。

## T4 补充：备用账号月卡复核

`accounts_live.json` 8 个备用账号（zjha001–008）`monthly_state=1`、`expiry_ms=0`，
cmd277 游戏服登录直接回单字节 `00`（见 `alt_account_zjha001_game.json`）。
无卡账号无法建角/进服，T4 的「另 5 门派角色」路径只能靠新卡密或用户提供其他门派角色。

## 新增脚本

| 脚本 | 用途 |
|---|---|
| `tools/_probe_quest_sweep.py` | 任务 id 探测（cmd126 只读 / cmd122+124 接取-放弃，支持 --range） |
## T4 方案 C 落地（2026-12-04）

方案 A 无法执行：zjha001–008 全部无月卡（`expiry_ms=0`），且没有卡密输入；转方案 C，
在本机复刻服把 45 个缺失技能补成可运行配置。

### 交付

| 文件 | 内容 |
|---|---|
| `tools/_gen_skill_levels.py` | 生成器（飘渺宫实测模板 + 门派系数推导），原子写 + 备份 |
| `work/out/zjh_live/skill_levels_all.json` | 54 技能 × 9 级（486 条），带 `source` 标记 |
| `server/config/skills.json` | 新增 `by_job_live`（6 门派 × 9 技能）；原 `by_job` 7 条未动；备份 `.bak_r8t4` |
| `server/game/world/models.py` | `_skill_by_id` 支持 by_job_live；`skill_detail_payload(sub=1..9)` 返回对应等级视图与下一级块 |
| `server/tests/test_skill_levels_live.py` | 6 个用例：表结构、每级正文、实测曲线、门派缩放、handler 透传、未知 id 兜底 |

### 数据来源

* 飘渺宫 1001–1009：`source="live"`，来自原服 cmd129 实测（`skill_levels_parsed.json`，81 条）。
* 无花岛/铁血门/天魔教/逍遥派/轩辕社：`source="derived"`，按同序位模板 × 门派系数：

| 门派 | 外功 | 内功 | 防御 | 治疗 | 身法 | 冷却 |
|---|---|---|---|---|---|---|
| 无花岛 | 1.00 | 1.08 | 0.98 | 1.18 | 1.05 | 1.00 |
| 铁血门 | 1.12 | 0.96 | 1.06 | 0.92 | 0.98 | 1.00 |
| 天魔教 | 1.04 | 1.12 | 0.96 | 0.90 | 1.00 | 1.00 |
| 逍遥派 | 0.98 | 1.02 | 0.94 | 0.96 | 1.10 | 0.88 |
| 轩辕社 | 0.96 | 0.98 | 1.16 | 1.04 | 0.96 | 1.02 |

`derived` 数据不冒充原服实测，JSON 里逐条带标记。

### 验证

```powershell
python -m pytest server/tests -q
# 277 passed
python -m pytest server/tests/test_skill_levels_live.py -q
# 6 passed
```
覆盖校验：54 技能 × 9 级全部 `status=1`、`level` 正确、`effects` 非空；
飘渺宫 1002 Lv1=3.5% / Lv9=5%（实测曲线）；无花岛 1102 Lv9 内抗 5.4%（1.08 缩放）。
144 个"等级间文本相同"的条目来自原服本身（如 1001 踏月各层效果一致），非生成缺陷。