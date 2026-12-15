按 docs/PLAN-ANTIGRAVITY.md 第 3 节 M4 实施战斗与背包闭环，扩展现有 Python 服务端。

约束：
- 只改 `server/`、`tools/`、`docs/`；不改 `work/decompiled`、不改 APK。
- 不要重启 29001/29002 上的在线进程，只给出重启命令。
- 现有 21 个测试必须保持全绿（`python -m pytest server/tests -q`）。

必做：
1. 战斗：实现上行 `136 SPRITE_SKILL_MESSAGE`（`GameWorld.java:9862-9906` 发送、
   `7707-7756` 解析）→ 服务端扣血 → 下行
   `137 SPRITE_SKILLRESULT_MESSAGE`、`140 SPRITE_HPMP_MESSAGE`（int spriteId, byte type,
   int curHp, int curMp）、`109 AFTER_FIGHT_RSP_MESSAGE`（int64 totalExp）、
   `139 SPRITE_REWARD_MESSAGE`（mask 位域，见 `GameWorld.java:9350-9394`）。
   怪物 hp 归零后发 `132` action=1（离场），若干秒后重生于原位。
   实现 `143 SPRITE_SKILL_LEAD_MESSAGE`（客户端起手动作，服务端可只记录）。
   实现 `40 ROLE_RELIVE_REQUEST_MESSAGE`（原地满血复活，回 `byte 1`）。
2. 怪物：`push_scene_npcs` 分成 NPC（canHit=0）与可打怪（canHit=1, hp>0），
   怪物 objDataId 必须是 `work/res/resources/data/obj/` 下真实存在的 id；
   坐标围绕出生点分布，数量 3~5。
3. 背包：`68 ROLE_UPDATE_GOODSITEM_MESSAGE` 的 4 种 op（新增/改数量/删除/静默新增），
   `28/29/30/31/44` 空包与带物品包都要能被客户端解析（RoleGoods 布局见
   `GameWorld.functionReadRoleGoods` `10861-10867`、`AbstractRoleGoods.readDefault`
   `29-41`、`RoleOutfit.readMore` `96-111`）。
   击杀掉落写进 SQLite `roles.equip` 或新增 `bag` 表，重启后仍在。
4. 任务：`120 NPC_FUNC_LIST_MESSAGE`、`121 NPC_QUEST_TALK_MESSAGE`、
   `122 ACCEPT_QUEST_MESSAGE`、`123 DELIVER_QUEST_MESSAGE`、`125 ROLE_QUEST_LIST_MESSAGE`、
   `42 ROLE_QUEST_UPDATE_MESSAGE` 的最小闭环（一个杀怪任务即可）。
5. 测试：新增 `server/tests/test_combat.py`、`test_bag.py`，覆盖攻击扣血/死亡重生/
   掉落入库/背包读回；扩 `tools/mock_client.py` 跑通"进服 → 打怪 → 掉血 → 死亡 → 得经验"。
6. 完成后写 `docs/CODEX-M4.md`：改动文件、每个字段依据的 `文件:行号`、未验证项。

现在开始，直接改代码。
