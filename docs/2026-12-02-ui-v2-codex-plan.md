# 2026-12-02 《醉江湖》经典 OL 风格 UI 改造方案（交接 Codex 执行）

> **设计依据**：参考《忘仙2》《诸神OL》《仙境OL》《世界OL》经典手机网游布局，经用户审核通过的 v3 原型定稿。
> **核心底线**：**旧布局全部 36 项功能 100% 完整保留，不得遗漏任何入口或操作键**；右下角按键严禁重叠。
> **工程约束**：严禁操作 `emulator-5554`；严禁重启运行中的 `29001/29002` 进程；不主动 `git commit`；不覆盖原 `zjh-2.1-online-update.apk`。

---

## 一、已补齐的缺失 UI 素材清单（已生成就绪）

所有缺失素材已按原《醉江湖》640×360 逻辑像素 + 青玉墨金鎏金风格生成完毕，位于：
`work/res/resources/ui/v2_ol/`（共 35 张透明 PNG，预览图见 `work/shots/ui_v2_assets_preview.png`）：

- **基础容器与控件（12 张）**：
  - `panel_ol_9patch.png` (64×64)：深靛青 + 暗流金双线角花主面板底板
  - `card_slot_bg.png` / `card_slot_hl.png` (46×42)：宫格功能卡片常态/选中高亮底板
  - `btn_round_normal.png` / `btn_round_press.png` (30×30)：右侧功能/交互圆钮常态/按下态
  - `btn_fold_left.png` / `btn_fold_right.png` (14×26)：忘仙2式折叠耳标（左/右）
  - `tracker_tab_on.png` / `tracker_tab_off.png` (52×16)：左侧「任务 | 队伍」双标签页签
  - `exp_bar_bg.png` / `exp_bar_fill.png` (64×6)：底部贯通细经验条底轨与填充
  - `red_dot.png` (8×8)：朱砂红高光红点
- **全套 23 枚 20×20 功能小图标**：
  `ic_role.png`, `ic_skill.png`, `ic_bag.png`, `ic_equip.png`, `ic_drug.png`, `ic_mat.png`, `ic_misc.png`, `ic_quest.png`, `ic_map.png`, `ic_world.png`, `ic_shop.png`, `ic_act.png`, `ic_chat.png`, `ic_friend.png`, `ic_team.png`, `ic_near.png`, `ic_rank.png`, `ic_set.png`, `ic_key.png`, `ic_relog.png`, `ic_exit.png`, `ic_firstpay.png`, `ic_xiaorou.png`。

---

## 二、任务 1：服务端菜单树归类重构（零遗漏，必做）

### 目标文件
- `server/config/menus.json`
- `server/zjh/menus.py`（同步更新 `DEFAULT_TREES` 兜底表）
- `server/tests/`（新增菜单零遗漏单元测试）

### 改动要求
1. 将 `tree 0（功能）` 原 12 列扁平列表重组为 **6 个经典 OL 一级大类（二级树）**，保留每一个原有 `id` 与 `function_id`，不删不改任何 ID：
   - **角色**（容器 id 可用未占用正整数如 `201`，带 `items`）：
     - `{"id": 21, "name": "人物属性"}`
     - `{"id": 32, "name": "武功技能"}`
   - **包裹**（容器 id `202`）：
     - `{"id": 26, "name": "装备"}`
     - `{"id": 27, "name": "药品"}`
     - `{"id": 28, "name": "材料"}`
     - `{"id": 25, "name": "宝物"}`
   - **历练**（容器 id `203`）：
     - `{"id": 4, "name": "任务明细"}`
     - `{"id": 5, "name": "当前地图"}`
     - `{"id": 6, "name": "世界地图"}`
   - **商活**（容器 id `204`）：
     - `{"id": 60, "name": "江湖商城", "function_id": 1}`
     - `{"id": 9, "name": "精彩活动"}`
   - **社交**（容器 id `205`）：
     - `{"id": 18, "name": "聊天查看"}`
     - `{"id": 13, "name": "江湖好友"}`
     - `{"id": 11, "name": "队伍成员"}`
     - `{"id": 10, "name": "附近大侠"}`
     - `{"id": 17, "name": "江湖排行"}`
   - **设置**（保留原 `id: 8`）：
     - `{"id": 35, "name": "常规设定"}`
     - `{"id": 36, "name": "设置按键"}`
     - `{"id": 40, "name": "重选角色"}`
     - `{"id": 41, "name": "退出游戏"}`
2. **重要核对**：检查客户端 `FunctionMenu.java` / `FunctionMenuManager.java` 对父节点 `id` 的限制（如 `standard=0` 时 `id` 是 `u16`，且点击父节点时 `hasChildren` 展开子菜单而不是发给 `process(short)`），确保 6 个一级分类节点点击展开子菜单完全正常工作、不会触发未知 ID 报错！
3. **`tree 1（交互）`、`tree 2（其他玩家）`、`tree 3（聊天物品）`、`tree 4（玩家社交）` 全部完整保留**，确保旧交互入口和右键/点击玩家菜单 100% 兼容。
4. 编写单元测试：递归收集 `menus.json` 所有叶子节点 ID，断言 `{21, 32, 26, 27, 28, 25, 4, 5, 6, 60, 9, 18, 13, 11, 10, 17, 35, 36, 40, 41}` 与 `tree 1..4` 全部存在、无遗漏，且 `menus.py` 编码后可被客户端协议格式正常解包。

---

## 三、任务 2：客户端 UI 重构与素材集成（640×360 逻辑画布）

### 准备工作与备份
1. 先备份 `work/apk/hot_smali`（如 `work/apk/hot_smali_bak_ui_v2`），查阅 `work/apk/`、`tools/repack_apk.py`、`tools/bin/smali/` 确认现有 dex 组装与 APK 打包/签名命令。
2. 将 `work/res/resources/ui/v2_ol/*.png` 同步打入客户端资源包（`ui/v2_ol/*.png`），确保客户端 `UtilGraphics` / `Image.createImage("/ui/v2_ol/...")` 可直接加载。

### 客户端 UI 改造项（全部在 640×360 逻辑坐标系下实现，保留全部旧功能）

1. **改造 `UI_Menu`（`STYLE_MENU`, `type == 0`）为经典 OL 宫格卡片面板**：
   - 参考 `work/decompiled/sources/com/t4game/UI_Menu.java` 与 `FunctionMenuManager.java`；
   - 原 `STYLE_MENU` 是单行水平竖排文字（每列竖写），改为 **经典 OL 横排宫格图标卡片**（每行最多 4–5 张卡片，卡片尺寸 `46×42`，间隙 `6px`，居中弹窗底板使用 `panel_ol_9patch.png`，卡片底使用 `card_slot_bg.png` / `card_slot_hl.png`，顶部带标题栏，内绘对应 `ic_*.png` + 底部横排中文短名）；
   - 同步更新 `UI_Menu` 的触控命中（`pointer()` / `getIndex()`）与方向键导航，确保每一格（含「返回」）点击精准无偏移。

2. **升级 `GameScreen` 主界面 HUD（经典 OL 四角 + 经验条 + 折叠追踪窗）**：
   - **底部贯通经验条**：在主界面绘制最底沿（`y = CANVAS_H - 6`, `w = CANVAS_W`, `h = 6`）绘制 `exp_bar_bg.png` + 按 `user.exp / user.maxExp` 比例裁切绘制 `exp_bar_fill.png`；
   - **左上「任务 | 队伍」可折叠追踪窗**：在左上角角色状态卡下方（约 `x=6, y=42, w=108, h=52`）绘制半透明青靛追踪小窗，支持点击顶部 `任务/队伍` 标签切换、点击右侧折叠耳标（`btn_fold_left/right.png`）收起/展开，点击内容区直接呼出原任务明细（`id=4`）或队伍成员（`id=11`）；
   - **右上可收缩运营栏**：在右上角小地图左侧为高频运营入口（首充/活动/商城/小柔）提供一键折叠耳标，收起后释放主视野；
   - **右下角按键防重叠校验**：检查并确保 `1–5` 快捷槽、`翻页`、`6–8` 快捷槽、`目标`、`确定` 在 640×360 逻辑画布上**全部完整保留且相邻按钮边缘净间隙 ≥ 6px（对应 720p ≥ 12px），绝不重叠**（特别注意 `8` 号槽与 `目标` 按钮的间距）。

3. **编译打包与校验**：
   - 用 `tools/bin/smali` 将修改后的 smali 编译为新 dex（确认零语法/寄存器报错）；
   - 使用 `tools/repack_apk.py` 与 `tools/zjh.keystore` 输出全新安装包到 `dist/zjh-ui-v2-signed.apk`（以及同步更新热更 zip 若客户端走热更加载，保留原文件备份）；
   - 验证 APK zip 内包含 `ui/v2_ol/*.png`（35 张）与更新后的 dex，签名校验通过。

---

## 四、验收标准
1. `python -m pytest server/tests -q` 全量通过（含新增的菜单树 36 项零遗漏测试）。
2. 新 APK `dist/zjh-ui-v2-signed.apk` 构建与签名成功（且原 `zjh-2.1-online-update.apk` 未被覆盖）。
3. 输出清晰的中文执行报告：
   - 服务端改动文件与测试结果；
   - 客户端改动类/方法、资源集成情况与 APK 产物路径；
   - 如某项客户端细化因 smali 复杂度做了等效实现或简化，如实说明。
