读 E:\dev\game\醉江湖\work\decompiled\sources 下的反编译源码，回答一个定点问题并写结论到 E:\dev\game\醉江湖\docs\WHY-SELF-INVISIBLE.md。

现象：私服已能进服（277/20/6/609/2/27/33/32/10 全走通），客户端进入 1001 场景、镜头可跟随摇杆移动、左上血条正常、NPC（cmd 132 spriteType=2）能显示模型和名字，但玩家自己的角色模型（cmd 132 spriteType=3）始终不绘制。

已排除：资源存在（data/obj/117,128、data/img/3067 等都在）；Device.sceneX2WorldX 与 worldX2SceneX 是恒等函数（Device.java:116-127）；cmd 132 type=3 字段顺序已按 GameWorld.java:8362-8440 逐字节对齐；cmd 10 READY 按 GameWorld.java:6750-6799 对齐；服务端在 10 之后立刻发 self 132 与 4 个 NPC 132。

请精确定位：

1. GUser.visible 从 false 变 true 的所有路径；GBaseSprite.update 798-806 的 addToView 是否一定执行；GMapObject.update 在什么条件返回 0 提前退出；GMapObject.store 决定挂在哪个 storeHeads 链表，赋值点在哪、默认值多少、越界会怎样。
2. GScene.setUser -> addSprite -> addToStore 之后 user 是否真的进入每帧 update 的遍历链。
3. cmd 132 type=3 分支（GameWorld.java:8362-8440）是否缺少只有真实服务器才发的字段或配套包，导致 visible 未恢复；与 type=2 分支（8441-8490）的差异。
4. RoleLogin.processGET_ROLELIST_RSP_MESSAGE / initHadMiniPlayer 在 supportChangeImage=true 时如何决定 objDataId；GUser.changeObject（GUser.java:119-140）索引 PlayerObj[(job<<1)+sex][group*7+weaponType+1] 中 actionState 与 weaponType 的初值、何时为 -1 或越界。
5. 结论：最可能卡在哪一行判断；服务端要补发什么（具体 cmd + 字段），还是必须改包。

要求：每条结论给 文件:行号 证据，不要泛泛而谈；最后给「服务端可执行修复清单」，按可能性排序，每条含具体报文改动。
