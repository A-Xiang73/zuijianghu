已完成服务端菜单树重构与验证。

**客户端协议确认**
- `FunctionMenu.read` 读取带子菜单的节点时：先按 `u16 id + string name + i16 function_id` 编码（`standard=0` 显式名字分支），再读 `hasChildren + count`；父节点 `id` 会作为子节点 `parentId`，供返回上级使用。
- `FunctionMenuManager.process` 对 `getSubMenu()!=null` 的节点只展开子菜单，不触发功能；因此一级分类父节点必须 `function_id=-1`，叶子保持原 ID/function_id 不变。
- 父节点 ID 为 `u16`，201–205 在客户端 short 范围内，安全。

**改动**
- `server/config/menus.json:8`：tree 0 由 12 列竖排改为 6 个一级大类：
  - 201 角色 → 21 人物属性、32 武功技能
  - 202 包裹 → 26 装备、27 药品、28 材料、25 宝物
  - 203 历练 → 4 任务明细、5 当前地图、6 世界地图
  - 204 商活 → 60 江湖商城(function_id:1)、9 精彩活动
  - 205 社交 → 18 聊天查看、13 江湖好友、11 队伍成员、10 附近大侠、17 江湖排行
  - 8 设置 → 35 常规设定、36 设置按键、40 重选角色、41 退出游戏
- `server/zjh/menus.py:43`：`DEFAULT_TREES` 同步上述结构；tree 1 补齐为与配置一致的 5 项，tree 2–4 原样保留。
- `server/tests/test_menus.py:55`：新增/重写菜单测试，覆盖 20 个叶子 ID 零遗漏、无重复、function_id 正确、6 个分类结构与顺序、tree 1–4 完整、编码解码字节级往返、配置与默认表一致性。

**验证**
- `python -m pytest server/tests -q` → **212 passed**（21.18s）。
- 未重启 29001/29002，未操作 emulator-5554，未执行 git commit。