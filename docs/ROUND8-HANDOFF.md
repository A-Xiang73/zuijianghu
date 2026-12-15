# 第八轮任务交接 · 未完成清单

生成：2026-12-03　交接人：第七/八轮执行者
上下文：`work/out/zjh_live/`（live 采集）已与本机 `server/config/` 完成比对，缺口矩阵见
`work/out/zjh_live/gap_report.md` 与 `gap_matrix.json`。本文件只列**还没做完**的事。

> **执行状态（2026-12-04 01:00）**：T1 / T2 / T5 / T7 已完成；T3 服务端不回包（有记录，勿重试）；
> T6 全池 617 个候选已扫完（13 批，仅 4 命中，档案 205→208），剩余为离线幽灵条目；
> T8 客户端全资源复核无路径、无玩家穿戴 4-8 档；T9 已探明任务 id 段（166 个存在，全部条件未满足）；
> T4 已按方案 C 落地（by_job_live 54 技能 × 9 级，277 测试通过）。明细见 `docs/ROUND8-EXECUTION.md`。

---

## 0. 开工前必读（硬约束，踩过的坑）

1. 工作目录 `E:\dev\game\醉江湖`，**必须用 powershell**（bash 下中文路径 GBK 乱码）。
2. Python：`D:\dev\evn\python\python.exe`，每次先 `$env:PYTHONIOENCODING='utf-8'`。
3. 游戏会话锁约 **75 秒**，两次连接间隔 **≥80 秒**。
4. `zjh_game_client.save(name, obj)` **只接受文件名**，输出自动落到 `work/out/zjh_live/`；
   传完整路径会拼成双路径报 `FileNotFoundError`。
5. PowerShell `>` 重定向写 UTF-16；写文件用 python 或 `[IO.File]::WriteAllText`。
6. `protocol.md` §8/§9 是早期乱码段，**不要碰**；§13 已按 UTF-8 追加。
7. 账号：`tongtong` / `guo200173`，ACC = ROLE = `1131608296`（Lv1 飘渺宫）。
8. 只读采集：不改 apk、不动模拟器、不刷兑换码、不发 cmd402（学技能）。
9. 协议已定论（`protocol.md` §1-§13）：月卡在认证服务端、`cmd6` 不能顶号、4-8 档装备名
   客户端无路径。**不要再重复验证这些结论**，直接做下面清单。

---

## 1. 任务清单（按优先级 / 可执行性）

| # | 任务 | 类型 | 预估 | 依赖 |
|---|---|---|---|---|
| T1 | ✅ 137 条 live 商城商品并入服务端配置 | 离线 | 完成 | — |
| T2 | ✅ 87 个新手 II/III 套装模板属性（79x1xx/2xx） | 在线 | 完成（3 批） | — |
| T3 | ⛔ 商城「充值中心」menuId=5 重试 | 在线 | 服务端无回包 | — |
| T4 | ✅ 另 5 门派技能明细（45 技能 × 9 级） | 本地生成 | 完成（方案 C） | 飘渺宫实测 + 门派系数推导 |
| T5 | ✅ 排行榜剩余页（type1 剩 42 页、type2 92 页、type8-15） | 在线 | 完成 | — |
| T6 | ⚠ 角色资料补采（617 个全扫完，208/825；余为离线） | 在线 | 需峰值时段重扫 | 新 id 来源 |
| T7 | ✅ 宠物技能效果补采（12 只 × 7301） | 在线 | 完成 | — |
| T8 | 4-8 档装备名 330 条 | 阻塞 | — | 等玩家穿戴/上架（客户端 0 路径） |
| T9 | 任务正文 / NPC 功能 | 阻塞 | — | 养号（已探明 166 个任务 id） |

---

## 2. 逐条执行说明

### T1（离线，先做）

输入：`server/config/items_live_shop.json`（137 条，含名称/类型/价格/菜单/描述）
目标：并入 `server/config/items.json`，保持现有 15 条不动。
要求：
- 键用字符串 id；字段至少 `id/name/type/price/desc`，`type` 沿用官方 shop_type（0 装备 / 2 材料 / 4 杂物类），
  与本机 `items.json` 的 type 语义不一致的，写进 `_map` 备注而不是硬改。
- 先备份：`Copy-Item server\config\items.json server\config\items.json.bak_r8`。
- 脚本原子写（temp → `os.replace`）。

验收：
```powershell
$env:PYTHONIOENCODING='utf-8'
& D:\dev\evn\python\python.exe -c "import json;d=json.load(open(r'server/config/items.json',encoding='utf-8'));print(len(d))"
& D:\dev\evn\python\python.exe -m pytest server\tests\test_store.py server\tests\test_menus.py -q
```
期望：条目数 ≥ 152，pytest 全绿。

### T2（在线，模板查询，不涉及他人角色）

87 个 id 清单：`work/out/zjh_live/gap_report.md` §2.2，或
`equip_missing_names.csv` 里 `79x1xx/2xx` 部分。

```powershell
$env:PYTHONIOENCODING='utf-8'
& D:\dev\evn\python\python.exe -u tools\_probe_round7.py --out round8_tpl.json --types 0 `
  --equip-ids 790101,790108,790110,790200,790201,790202,790203,790204,790205,790206,790207,790208,790210,790212,791108,791110,791200
```
（一次最多 30 个 id，超了分批，间隔 ≥80s。）
验收：`round8_tpl.json` 里每个 id 有 9 行属性文本；0 个 `error`。
产出后跑离线重建：
```powershell
& D:\dev\evn\python\python.exe tools\_build_equip_named.py
& D:\dev\evn\python\python.exe tools\_gap_report.py
```

### T3（在线）

```powershell
& D:\dev\evn\python\python.exe -u tools\_probe_shop_full.py --max-pages 5
```
若仍 timeout，单独用 cmd174(`menuId=5,page=0`) 直发，记录回包长度与错误码到 `round8_shop5.json`。
验收：`shop_full.json` 中 menuId=5 的 `error` 为空且 `count` 有值。

### T4（在线，条件任务）

现状：`skill_levels.json` 只有飘渺宫 1001-1009 的 81 条（Lv1-9）。其余门派 45 个技能需要
**该门派角色**才能让服务端下发等级明细（cmd340 只回技能表，不回逐级数值）。
可选路径：用 GM 面板在本机复刻服造角 → 但原服仍需对应门派角色在线。
本项若无法造角，标记为「阻塞·需门派角色」，不要反复试。

### T5（在线，纯翻页）

```powershell
& D:\dev\evn\python\python.exe -u tools\_probe_ranking_pages.py --type 1 --pages 50-91 --out ranking_pages_t1c.json
& D:\dev\evn\python\python.exe -u tools\_probe_ranking_pages.py --type 2 --pages 0-91 --out ranking_pages_t2.json
```
type8-15 同理，先 `--pages 0-9` 探页数。
验收：每份 JSON 页数与 `pageMax` 一致，无空页。

### T6（在线，滚动采样）

候选池：`work/out/zjh_live/_cand_ids.json`（336 个），已采 200。
生成剩余 id：
```powershell
& D:\dev\evn\python\python.exe -c "import json,csv;c=json.load(open('work/out/zjh_live/_cand_ids.json',encoding='utf-8'));col={r['roleId'] for r in csv.DictReader(open('work/out/zjh_live/role_profiles.csv',encoding='utf-8-sig'))};left=[str(x[0]) for x in c['candidates'] if str(x[0]) not in col];print(','.join(left[:110]))"
```
然后：
```powershell
& D:\dev\evn\python\python.exe -u tools\_probe_role_info.py --out role_info_probe_k.json --ids "<上一步输出>" --gap 0.12
```
每批 ≤110，批间隔 ≥80s。Lv50+ 优先（無、云、随风、呼啦啦、芒果、哦啦啦、大梦催白发、Gie）。
验收：新文件解析成功数 ≥ 20/批，`offline_hits` 记录进 `coverage_matrix.json`。

### T7（在线）

`cmd601` 需要 `petId:skillId`。已知 11 只宠物 id 在 `role_pets.json`，skill 表在 `pet_details.json`。
一次连 10-15 个：
```powershell
& D:\dev\evn\python\python.exe -u tools\_probe_round7.py --out round8_pet.json --pet-skills 483725939:7301,<petId>:<skillId>
```
验收：回包正文非空，落 `pet_skill_effects.json`。

### T8（阻塞，只记录）

330 条 4-8 档名字：`equip_missing_names.csv`。客户端 DEX 0 命中、拍卖行无、商店无。
唯一触发条件：有玩家穿上/上架 → 再跑一次 `cmd54`/拍卖行采集即可自动补。
**不要为这条去改包或猜名字。**

### T9（阻塞，养号）

任务正文（仅 883000）、NPC 功能（仅 701001-701006）、经脉/家族天赋/七日/副本（Lv1 被门槛挡）。
需要把角色练到对应等级并走到对应场景，属游戏内进度，不是协议问题。

---

## 3. 明确不做的部分

- 不注册新账号（`tongtong` 已存在，account 1131608296）。

---

## 4. 新窗口开工第一句（可直接粘贴）

> 读 `docs/ROUND8-HANDOFF.md` 和 `work/out/zjh_live/gap_report.md`，从 T1 开始执行；
> 严格按第 0 节约束（powershell、python 路径、UTF-8、80s 连接间隔），
> 每完成一条更新 gap_report.md 并在回复里给验收命令的输出。不要重复验证 protocol.md 已有结论。

---

## 5. 现有产物索引

| 文件 | 内容 |
|---|---|
| `work/out/zjh_live/gap_report.md` | 本轮比对报告（商城/武器/技能/任务/角色） |
| `work/out/zjh_live/gap_matrix.json` | 机器可读缺口矩阵 |
| `work/out/zjh_live/equip_missing_names.csv` | 330 条缺名装备 id |
| `server/config/items_live_shop.json` | 137 条 live 商城商品（待并入） |
| `work/out/zjh_live/round7_report.md` | 第七轮报告（数字已校正 200/3058/341） |
| `work/out/zjh_live/protocol.md` | 协议全文（§13 为最新） |
| `tools/_gap_report.py` | 缺口比对脚本（可重跑） |

