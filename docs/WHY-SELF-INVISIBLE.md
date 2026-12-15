# 玩家自身模型不绘制根因定位（反编译源码审计）

> 审计范围：`E:\dev\game\醉江湖\work\decompiled\sources\com\t4game\`，并对照当前私服实现 `server/zjh/role.py`、`server/zjh/game_server.py`、`server/zjh/constants.py` 及资源 `1001.scn` / `117.obj` / `128.obj` 与实测截图（`work/shots/b1.png`、`c1.png`、`c2.png`、`d1.png`）。

## 核心结论速览

1. **客户端渲染链路本身无结构性缺陷，无需改包（APK）**。`GScene.setUser -> addSprite -> addToStore` 确实把 `this.user` 挂入 `storeHeads[1]` 每帧遍历链，且**左上血条正常**已由 `GSprite.drawSelected()`（`GSprite.java:765`）反证：`this.user.initState == INIT_STATE_INITED (4)` 且 `objectData.isReady() == true`。
2. **两类现象必须区分**：
   - **现象 A（真正不绘制，对应历史截图 `b1.png` / `s15.png`：无左上血条、无模型、无名字、但脚底有绿色选中箭标）**：`user` 已通过 `addToView` 进入 `objheads[1]`（`visible == true` 且 `visibleReady == true`，故 `GBaseSprite.drawButtom()` `239-250` 画出选中箭标），但**卡死在 `GBaseSprite.updateData()`（`GBaseSprite.java:831`）**：`objectData == null`（或未就绪）导致 `initState` 停在 `0`，`animDataIndex` 停在 `-1`，最终在 `GSprite.draw()`（`GSprite.java:535`）、`GSprite.drawName()`（`GSprite.java:677`）、`GSprite.drawSelected()`（`GSprite.java:765`）三处同时提前 `return`。最直接的协议诱因是 **`supportChangeImage = true`（`outlineFlag` bit0=1）时 `GUser.changeObject()`（`GUser.java:131,134`）查 `Defaults.PlayerObj` 命中 `-1`（空手 `weaponType` 应为 `-1/0xFF`，误发 `0` 会让 job 1/2/3/5 全查到 `-1`）或越界**。
   - **现象 B（当前最新状态，对应 `c1.png` / `c2.png` / `d1.png`：左上血条正常、镜头可移，看似「不绘制」）**：**角色其实已经绘制出来了**！`1001.scn` 地图实际尺寸仅为 **`45×42` 格 = `900×840` 像素**；当前角色坐标 `(868, 439)`（右上角显示 `43, 21`）距离地图右边界仅 `32px`。`GScene.setWinPos()`（`GScene.java:1558`）将视口钳制在 `map_w - WW - 1`，玩家被推到**屏幕最右边缘（距右边 ~31px）**而非屏幕中央（屏幕中央是莲花池），正好与右侧圆形「目标」UI 按钮及红枫树重叠；加上 `role.py:42-46` 仅填了 slot 0（发）与 slot 11（脸）、衣服槽全 `-1`，造成视觉上极易误判为“自身未绘制”（在 `c1.png` 右侧清晰可见带红发和名字「侠客4」的自身模型，在 `d1.png` 中恰好藏在「目标」按钮正下方）。

---

## 一、`GUser.visible`、`GBaseSprite.update`、`GMapObject.update` 与 `storeHeads` 链表

### 1.1 `GUser.visible` 从 `false` 变 `true` 的全部路径

全量扫描 `com/t4game/*.java` 后，对 `GUser.visible` 赋 `true` 的代码点共 5 处，分为两类：

| 类别 | 文件:行号 | 代码 | 是否挂入 `GScene.objheads[1]` 绘制链 |
|---|---|---|---|
| **正规场景渲染入口（唯一）** | `GScene.java:483-535`（485 行） | `addToView(GMapObject, boolean)` 内 `gMapObject.visible = true;` | **是**，按 `(visualY, visualX)` 插入 `objheads[1]` 链表，随后由 `GScene.drawLayer1` / `drawLayer1Name` / `drawShadow` 绘制（`GScene.java:715-729, 756-760`） |
| 选角预载临时置位 | `RoleLogin.java:1697-1702`（1700 行） | `saveSelectedRes()` 内 `this.gameWorld.user.visible = true;` | **否**。仅用于骗过 `GSprite._setImageData`（`GSprite.java:427`）立即加载贴图；未在本方法置回 `false`，依赖后续 cmd 7 归零 |
| 进服 cmd 7 临时置位 | `GameWorld.java:3331-3342` | `3331: this.user.visible = true;` 加载贴图后，`3342: this.user.visible = false;` 立即归零 | **否**。归零后等待进场景首帧 `update()` 调 `addToView` |
| 非主角预览对象 | `GameWorld.java:2926`、`GameScreen.java:5765`、`RoleInfoView.java:541` | 分别作用于独立 `new GUser()` / `tmpUser` / `viewUser` | **否**（与 `scene.user` 无关） |

> **隐藏死锁风险**：`GBaseSprite.java:803` 是 `else if (!this.visible) { this.scene.addToView(this, true); onVisible(); }`。若客户端走完 `RoleLogin.saveSelectedRes()`（`visible = true`）后，cmd 7 报文解析异常提前退出而**未执行到 `GameWorld.java:3342` 的 `this.user.visible = false`**，则进入场景后 `!this.visible` 恒为 `false`，`addToView` 永远不会执行，`user` 永远不在 `objheads[1]` 中（直到移出视口触发 `removeFromView`）。正常走通 cmd 7 时 3342 行会清零；切图时 `GScene.release()`（`GScene.java:1320-1321`）调 `user.releaseMainHero()`（`GUser.java:735`）也会清零。

### 1.2 `GBaseSprite.update()`（`GBaseSprite.java:793-814`）的 `addToView` 是否一定执行？

源码如下（`GBaseSprite.java:793-814`）：

```java
public byte update() {
    if (super.update() == 0) {                          // [794] GMapObject.update()
        return (byte) 0;
    }
    commonUpdate();                                     // [797]
    if (PeerMovement.boundX2(this) < this.scene.win_x   // [798] 视口裁剪
        || PeerMovement.boundX1(this) >= this.scene.win_x2
        || PeerMovement.boundY2(this) < this.scene.win_y
        || PeerMovement.boundY1(this) >= this.scene.win_y2) {
        if (this.visible) {
            this.scene.removeFromView(this);
            onInvisible();
        }
    } else if (!this.visible) {                         // [803]
        this.scene.addToView(this, true);               // [804]
        onVisible();                                    // [805]
    }
    if (!updateData()) {                                // [807] 资源与模型门禁
        return (byte) 0;
    }
    if (this.visible && this.visibleReady) {            // [810]
        visibleReadyUpdate();
    }
    return (byte) 1;
}
```

`addToView` **不一定**执行，需要同时满足 4 个条件：
1. `super.update()` 不返回 `0`（见 1.3）。
2. `commonUpdate()` 不抛异常（否则被 `GScene.update()` `GScene.java:1632` 的 `catch (Exception e)` 吞掉，直接跳出整个 `updateSprites()`）。
3. 包围盒与 `[win_x, win_x2) × [win_y, win_y2)` 相交：对主角（`isMainHero == true`），`PeerMovement.active(this)` 返回 `null`（`PeerMovement.java:144-155`），且 `update` 阶段 `LocalMotion.drawing == false`（`LocalMotion.java:52-64`），因此直接比较 `this.boundX1..boundY2`。在 `objectData` 就绪前 `bx1=bx2=by1=by2=0`，即直接比较 `mapX`/`mapY`；若服务端发的 `(x, y)` 越出地图范围 `[0, map_w) × [0, map_h)`（如 `x >= map_w`）或 `setWinPos` 未成功更新 `win_x2/win_y2`，则被 798 行裁剪掉。
4. `this.visible` 此时确实为 `false`（`803` 行）。

**更关键的是：即便 `addToView` 执行了，后续 807 行 `updateData()` 与绘制门禁仍可直接阻断渲染**：
- `GUser.updateData()`（`GUser.java:1126-1131`）先执行 `if (this.objectChange) changeObject();`，再调 `GSprite.updateData()`（`GSprite.java:1488-1538`）-> `GBaseSprite.updateData()`（`GBaseSprite.java:830-837`）。
- 若 `objectData == null` 或 `!objectData.isReady()`：
  - `initState` 永远停留在 `INIT_STATE_INITING0 (0)`，不执行 `changeAnimationIndex()`，故 **`animDataIndex` 永远是 `-1`**（`GBaseSprite.java:71`）；
  - `GSprite.draw()`（`GSprite.java:535`）：`if (this.deadFlash == 0 || this.animDataIndex == -1) return;` -> **完全不画模型**；
  - `GSprite.drawName()`（`GSprite.java:677`）：`if (this.initState != INIT_STATE_INITED) return;` -> **不画名字**；
  - `GSprite.drawSelected()`（`GSprite.java:765`）：`if (this.initState != INIT_STATE_INITED) return;` -> **不画左上血条和头像**；
  - 仅 `GBaseSprite.drawButtom()`（`GBaseSprite.java:239-250`）不查 `initState`/`animDataIndex`，仍会画脚底影子与绿色选中箭标。
- 若 `objectData` 已就绪（`initState == 4`），但 `imageDataIdList` 中有任一非 `-1` 的 `imgId` 无法就绪（`imageDataList[i] == null || !imageDataList[i].isReady()`），`GSprite.updateData()`（`GSprite.java:1500-1505`）返回 `false`，导致 `visibleReadyUpdate()` 不跑（动画定帧，但第 0 帧仍可绘制）。

### 1.3 `GMapObject.update()` 在什么条件返回 `0` 提前退出？

`GMapObject.java:62-68`：

```java
public byte update() {
    if (this.renderFrame == this.scene.renderFrame) {
        return (byte) 0;
    }
    this.renderFrame = this.scene.renderFrame;
    return (byte) 1;
}
```

- **唯一提前返回 `0` 的条件**：`this.renderFrame == this.scene.renderFrame`。
- **不会导致首帧永久卡死**：对象构造时 `renderFrame` 默认 `0`（`GMapObject.java:15`），`GScene.renderFrame` 初始 `0`（`GMap.java:62`）；但 `GScene.update()`（`GScene.java:1622-1629`）**先执行 `this.renderFrame++` 再调 `updateSprites()`**，故首帧 `scene.renderFrame == 1 != 0`。只有两种情况返回 `0`：
  1. 同帧重复调用 `update()`（例如重复 `addToStore` 防重入）；
  2. `scene.renderFrame` 满 `Short.MAX_VALUE (32767)` 归 `0`（`GScene.java:1623-1624`）时恰好撞上某长期未更新对象的 `0`，仅跳过 1 帧，下帧即恢复。
- **附加风险**：若 `this.scene == null` 则 63 行直接抛 `NullPointerException`（`loadScene` 在 `GameWorld.java:11434` 已设 `this.user.scene = this.scene;`）。

### 1.4 `GMapObject.store` 与 `storeHeads` 链表机制

- **链表数组**：`GScene.java:78` `private GMapObject[] storeHeads = new GMapObject[2];`；枚举见 `GMap.java:14-16`：`STORE_COMMON = 0`、`STORE_SPRITE = 1`、`STORE_NUM = 2`。
- **默认值**：`GMapObject.java:26` `public byte store = 0;`。
- **全部赋值点**：
  - `store = 1`（精灵/建筑/单图物件）：`GBaseSprite.<init>`（`GBaseSprite.java:94`）、`GUser.<init>`（`GUser.java:105`）、`GSpriteBuilding.<init>`（`GSpriteBuilding.java:26`）、`GSingleClipObject.<init>`（`GSingleClipObject.java:14`）。
  - `store = 0`（地表装饰）：`GDoodadObject.<init>`（`GDoodadObject.java:15`）、`GSingleTileObject.<init>`（`GSingleTileObject.java:17`）。
  - `GMapObject.release()`（`GMapObject.java:48-60`）、`GUser.release()`（`GUser.java:697-718`）、`GUser.releaseMainHero()`（`GUser.java:720-737`）**均不修改 `store`**，对象池复用不会破坏该字段。
- **越界后果**：`addToStore()`（`GScene.java:473-480`）、`removeFromStore()`（`GScene.java:1420-1432`）、`updateStore()`（`GScene.java:1718`）**均未做数组边界检查**。若 `store < 0 || store >= 2`，直接抛 `ArrayIndexOutOfBoundsException`。对 `GUser` 而言 `store` 恒为 `1`，不会越界。

---

## 二、`GScene.setUser -> addSprite -> addToStore` 是否真的进入每帧 `update` 遍历链？

**是的，必然进入。** 完整链路逐行核验：

1. **进场触发**：cmd 10 `GameWorld.processRoleEnterSceneReadyMessage()`（`GameWorld.java:6750-6799`）：
   - `6765`：`this.user.visibleReady = true;`（`isDead == false` 时）
   - `6768`：`this.user.setPos(x, y, true);` -> `GUser.setPos1`（`GUser.java:1022-1030`）同步调用 `this.scene.setWinPos(...)` 更新视口
   - `6770`：`this.user.setAction((byte) 0, (byte) 2);`
   - `6785`：`this.scene.setUser(this.user);`
2. **挂表与挂链**：
   - `GScene.setUser(GUser)`（`GScene.java:1548-1551`）-> `this.user = gUser; addSprite(gUser);`
   - `GScene.addSprite(GBaseSprite)`（`GScene.java:458-470`）-> `this.users.put(gUser.f1545id, gUser);`（`463`）-> `addToStore(gUser);`（`469`）
   - `GScene.addToStore(GMapObject)`（`GScene.java:472-481`）-> 取 `b = gUser.store = 1`，**头插法**挂入 `this.storeHeads[1]`。
3. **每帧遍历**：
   - `GameWorld.update()`（`GameWorld.java:16683-16685`）-> `this.scene.update()`
   - `GScene.update()`（`GScene.java:1618-1634`）-> `if (this.ready)`（`1620`，`GScene.init` 1122 行置 `true`）-> `updateSprites()`（`1629` -> `GScene.java:419-421`）-> `updateStore((byte) 1)`（`GScene.java:1717-1724`）沿 `gnext` 遍历 `storeHeads[1]` 逐个调用 `gMapObject.update()`。
4. **反证**：
   - 摇杆能带镜头移动，说明 `GUser.commonUpdate()` -> `moveByDir()` -> `setPos1()` -> `scene.setWinPos()` 每帧都在运行；
   - 左上血条正常（`GameScreen.java:16440` `gameworld_user.drawSelected((short)40, (short)10, graphics)`），而 `GSprite.drawSelected()`（`GSprite.java:765`）首行就是 `if (this.initState != INIT_STATE_INITED) return;`——因此 `user.update()` 与 `user.updateData()` **已确认成功跑通**。
5. **链上隐藏风险（头插顺序 + 异常吞没）**：
   - 因为 `addToStore` 采用**头插法**，cmd 10 先挂入 `this.user`，后续 cmd 132 挂入的 4 个 NPC 排在 `storeHeads[1]` **链表头部**、`this.user` 在**链表尾部**。`GScene.update()`（`GScene.java:1621-1634`）用外层 `try/catch` 包住 `updateSprites()`，一旦前面任一 NPC/精灵在 `update()` 中抛异常，`this.user.update()` 就会被整帧跳过。

---

## 三、cmd 132 `type=3` 分支分析与 `type=2` 分支对比

### 3.1 是否缺少官服配套包导致 `visible` 未恢复？

**否。**
- `visible` 纯属客户端本地视口状态，服务端没有任何协议字段或配套包直接把场景内角色的 `visible` 置 `true`。
- 官服的 `cmd 248`（`SPRITE_OUTLINE_CHANGED_MESSAGE`，`GameWorld.java:7684-7701`）和 `cmd 135`（`SPRITE_OUTFIT_CHANGE_MESSAGE`，`GameWorld.java:6570-6590`）仅用于进场后的换装/换武器同步，**进场首次显示不依赖它们**。
- 事实上，**真实服务器进场景时 `this.user` 并不依赖 `cmd 132 (self)` 才能显示**：`cmd 7`（`GameWorld.java:3267-3342`）已初始化 `user` 的 `job/sex/name/hp/mp/speed/grade/outlineFlag/objectDataId/imageDataList`，`cmd 10`（`GameWorld.java:6750-6799`）已设 `visibleReady=true`、`setPos`、`setAction(0,2)`、`scene.setUser(this.user)`。相反，若 `cmd 10` 后立刻补发 `self 132`，一旦字段值与 `cmd 7` 或客户端规则冲突，反而会把原本正常的 `this.user` 覆盖坏。

### 3.2 `cmd 132 type=3`（`GameWorld.java:8362-8440`）vs `type=2`（`GameWorld.java:8441-8490`）核心差异

| 维度 | `type=3` 玩家（`8362-8440`） | `type=2` NPC/怪（`8441-8490`） | 关键影响 |
|---|---|---|---|
| **对象查找与分身风险** | `8361-8372`：以 `String.valueOf(i)` 查 `scene.users`。`this.user` 的 key 来自 **`Defaults.playerInfo[0]`**（`GameWorld.java:3277-3278`），**不从 cmd 7 读 roleId** | `8442-8449`：查 `scene.npcs`，找不到就从池创建新 `GNPC` | 若客户端快速登录发 `cmd 6 role_id=0`，服务端 `game_server.py:226-229` 静默回退到角色 `id=3` 并下发 `cmd 132 (id=3)`，客户端查不到 `this.user`（key=`"0"`），会新建一个 `isMainHero=false` 的假分身，真正的 `this.user` 不会更新 |
| **坐标更新 `setPos`** | `8398-8400`：`if (z \|\| gUser != this.user) { gUser.setPos(i2, i3, true); }` —— **已存在的 `this.user` 直接跳过 `setPos`** | `8477`：**无条件** `gnpc.setPos(s4, s5, true)` | 自身坐标完全由 `cmd 10`（`6768`）决定，后续 `self 132` 改不动自身坐标 |
| **模型 ID 决定方式** | `8401-8406`：读 `s3` -> `setOutlineFlag(flag)` -> `setWeaponType(w)` -> **仅当 `!gUser.supportChangeImage` 才调 `gUser.setObjectDataId(s3)`** | `8478`：**无条件** `gnpc.setObjectDataId(readBuffer.getShort())` | **最核心差异**：`type=2` 永远直接加载包里的 `objId`；`type=3` 一旦 `outlineFlag` bit0=1，就**忽略 `s3`**，改走 `GUser.changeObject()` 查 `PlayerObj` 表 |
| **换装贴图依赖** | 玩家 `.obj`（如 `117.obj`/`128.obj` 为 `objectType=4, nImg=13`）内置 `imageDatas` 仅 `slot 6=101`（男裸身）和 `slot 5`（武器），其余 11 槽全 `-1`；`readSpriteView1`（`9608-9612`）写入 `imageDataIdList`；`GSprite.updateData()`（`1500-1514`）校验所有非 `-1` 槽必须 `isReady()` | `role.py:284` 发 `imgCnt=0`，`117.obj` 直接用内置 `imageDatas[6]=101` 绘制 | `type=3` 若发了不存在的 `imgId`，`updateData()` 卡 `false`（动画定帧）；若只发发/脸（0/11）不发衣裤，模型单薄极易被红树/按钮遮挡 |
| **`readSpriteView1` 专属字节** | `9624-9630`：`if (gSprite.type == 3 && readBuffer.getBoolean())` 多读 1 字节双人骑乘标记 | 不读该字节 | 若遗漏会导致后续 `buffCnt`/称号/`petId` 错位（当前 `role.py:342` 已对齐） |
| **`horse` 字段与 `actionState` 副作用** | `9622-9623`：`b7 = getByte(); setHorse(b7, b7 >= 0 ? getShort() : -1)` | 同左 | 当前 `role.py:340-341` 发 `b7=0, horseObj=-1`，虽安全但无必要地触发 `setHorse` 中的 `onActionStateChanged` -> `objectChange=true`；官服无坐骑应发 `b7=-1 (0xFF)`（不跟 `short`） |
| **死亡/HP 隐藏** | `readSpriteView1`（`9616-9621`）`b4 == 2` 时设 `visibleReady = false`；`GSprite.draw`（`545-561`）对主角不因 `hp<=0` 强制置 `visibleReady=false` | `8480-8482` 额外查 `state==2 \|\| attr_baseHP<=0` 置 `visibleReady=false` | 确保 `cmd 10` `isDead=0` 且 `cmd 132` `state=0` |

---

## 四、`RoleLogin` 选角模型决策与 `GUser.changeObject()` 索引边界分析

### 4.1 `RoleLogin.processGET_ROLELIST_RSP_MESSAGE` / `initHadMiniPlayer` 如何决定 `objDataId`

调用链：`RoleLogin.processGET_ROLELIST_RSP_MESSAGE()`（`RoleLogin.java:1125-1160`）-> `initHadMiniPlayer()`（`1458-1465`）-> `readRoleInfo()`（`1286-1298`）-> `MiniPlayer.readAnim()`（`MiniPlayer.java:83-90`）-> `MiniPlayer.setObjectDataId(short s, byte b)`（`MiniPlayer.java:157-176`）：

```java
// MiniPlayer.java:157-165
public void setObjectDataId(short s, byte b) {
    if (s == -1) {
        return;
    }
    if (this.supportChangeImage) {
        this.objectDataId = Defaults.PlayerObj[(this.job << 1) + this.sex][b + 1];
    } else {
        this.objectDataId = s;
    }
    ...
}
```

- 当 `supportChangeImage == true` 时：
  1. 先检查 `s == -1`（**即使开启换装，第一个 `short` 也不能发 `-1`，否则直接 `return` 导致 `objectData == null`**）；
  2. 非 `-1` 时忽略 `s`，直接用第二个 `byte`（`weaponType`）计算 `col = b + 1`，查 `Defaults.PlayerObj[(job << 1) + sex][b + 1]`。
- **关键区分**：点击进入游戏时 `RoleLogin.saveSelectedRes()`（`RoleLogin.java:1697-1702`）**只把 `MiniPlayer.imageDataIdList` 复制给 `gameWorld.user`**，**并不传递 `objectDataId`、`supportChangeImage`、`current_weapon_type`**；并且走选角页时 `gameWorld.user.imageDataIdList != null`，会导致 cmd 7（`GameWorld.java:3332-3340`）的 `if (!z)` **跳过 cmd 7 下发的贴图槽**，沿用 cmd 20 的贴图槽；而跳过选角页（快速登录）时则使用 cmd 7 的贴图槽。场景内 `user` 的模型对象完全由 **cmd 7（`3329`）** 与 **cmd 132（`8401-8406`）** 决定。

### 4.2 `GUser.changeObject()`（`GUser.java:119-140`）索引、初值、`-1` 与越界全表

核心代码（`GUser.java:119-140`）：

```java
private void changeObject() {
    short s;
    if (!this.supportChangeImage) {
        this.objectChange = false;
        return;
    }
    if (Defaults.isCommAction(this.actionId)) { // actionId ∈ {2,4,5,16,17,18,19}, Defaults.java:760-762
        s = this.sex == 0 ? (short) 148 : (short) 151;
        if (this.actionState == 2 && this.actionId == 16) {
            s = this.sex == 0 ? (short) 148 : (short) 104;
        }
        if (this.objectData == null || s == this.objectData.intId) {
            s = Defaults.PlayerObj[(this.job << 1) + this.sex][((this.actionState - 1 == -1 ? 0 : this.actionState - 1) * 7) + getWeaponType() + 1];
        }
    } else {
        s = Defaults.PlayerObj[(this.job << 1) + this.sex][((this.actionState - 1 == -1 ? 0 : this.actionState - 1) * 7) + getWeaponType() + 1];
    }
    if (this.objectData == null || s != this.objectData.intId) {
        setObjectDataId(s);
    }
    this.objectChange = false;
}
```

#### 初值与状态流转
- **`actionState`**（`GSprite.java:63`）：初值 **`0`**（步行态），`GSprite.release()`（`980`）重置为 `0`。
  - 仅在上马加载完成时由 `GSprite.updateData()`（`GSprite.java:1524`）改为 `horseType + 1`；下马 `setHorse(..., -1)`（`GSprite.java:1169`）恢复为 `0`。
  - `group = (actionState - 1 == -1) ? 0 : (actionState - 1)`：`actionState ∈ {0, 1}` -> `group = 0`（步行组，列 `0..6`）；`actionState == 2` -> `group = 1`（骑乘组，列 `7..13`）。
- **`weaponType`（`current_weapon_type`）**（`GSprite.java:88`）：初值 **`-1`**（**协议约定的「空手」值**！），`GSprite.release()` 不重置。
  - 在 `cmd 7`（`GameWorld.java:3329`）调 `user.getFitObject(s, outlineFlag)`（`GUser.java:387-394`）：仅当 `outFitOn[4] != null`（穿了武器）才调 `setWeapon(...)`，空手时保持 `-1`。
  - 在 `cmd 132 type=3`（`GameWorld.java:8402-8403`）：`gUser.setOutlineFlag(flag); gUser.setWeaponType(w);` 直接用报文里的 `w` 覆盖 `current_weapon_type`（注意 `setWeaponType` 本身不设 `objectChange`，但前一行 `GUser.setOutlineFlag` 在 `supportChangeImage == true` 时已设 `objectChange = true`，见 `GUser.java:984-989`）。

#### 完整 `Defaults.PlayerObj[12][14]` 还原表（`Defaults.java:462` + `Constants.java` + `GameScreen.java:73,75`）

| `row = (job<<1)+sex` | 职业/性别 | 步行组 `group=0`：`col 0..6`（对应 `weaponType = -1, 0, 1, 2, 3, 4, 5`） | 骑乘组 `group=1`：`col 7..13`（对应 `weaponType = -1, 0, 1, 2, 3, 4, 5`） |
|---|---|---|---|
| 0 | job 0 男 | **`117`**, `128`, `-1`, `-1`, `-1`, `-1`, `115` | `147`, `121`, `-1`, `-1`, `-1`, `-1`, `123` |
| 1 | job 0 女 | **`116`**, `127`, `-1`, `-1`, `-1`, `-1`, `114` | `104`, `118`, `-1`, `-1`, `-1`, `-1`, `122` |
| 2 | job 1 男 | **`117`**, **`-1`**, `120`, `-1`, `113`, `-1`, `-1` | `147`, `-1`, `138`, `-1`, `139`, `-1`, `-1` |
| 3 | job 1 女 | **`116`**, **`-1`**, `102`, `-1`, `119`, `-1`, `-1` | `104`, `-1`, `140`, `-1`, `141`, `-1`, `-1` |
| 4 | job 2 男 | **`117`**, **`-1`**, `146`, `106`, `-1`, `-1`, `-1` | `147`, `-1`, `143`, `142`, `-1`, `-1`, `-1` |
| 5 | job 2 女 | **`116`**, **`-1`**, `145`, `105`, `-1`, `-1`, `-1` | `104`, `-1`, `152`, `144`, `-1`, `-1`, `-1` |
| 6 | job 3 男 | **`117`**, **`-1`**, `-1`, `-1`, `-1`, `124`, `109` | `147`, `-1`, `-1`, `-1`, `-1`, `134`, `135` |
| 7 | job 3 女 | **`116`**, **`-1`**, `-1`, `-1`, `-1`, `107`, `108` | `104`, `-1`, `-1`, `-1`, `-1`, `136`, `137` |
| 8 | job 4 男 | **`117`**, `103`, `-1`, `-1`, `-1`, `130`, `-1` | `147`, `131`, `-1`, `-1`, `-1`, `125`, `-1` |
| 9 | job 4 女 | **`116`**, `101`, `-1`, `-1`, `-1`, `129`, `-1` | `104`, `133`, `-1`, `-1`, `-1`, `132`, `-1` |
| 10 | job 5 男 | **`117`**, **`-1`**, `-1`, `111`, `112`, `-1`, `-1` | `147`, `-1`, `-1`, `153`, `154`, `-1`, `-1` |
| 11 | job 5 女 | **`116`**, **`-1`**, `-1`, `110`, `126`, `-1`, `-1` | `104`, `-1`, `-1`, `155`, `156`, `-1`, `-1` |

#### 何时命中 `-1`（隐身）或越界（抛 `ArrayIndexOutOfBoundsException`）
1. **命中 `-1` 导致隐身**：
   - 只要 `supportChangeImage == true` 且 `weaponType` 落在上表 `-1` 格子（典型陷阱：服务端把空手 `weaponType` 填成了 `0` 而不是 `-1/0xFF`，如当前 `server/zjh/role.py:329` 的 `w.u8(0)`），**job 1/2/3/5 会查出 `s = -1`** -> `GBaseSprite.setObjectDataId((short)-1)`（`GBaseSprite.java:713`）直接 `return` -> 若此前未加载过有效 `objectData`，则 `objectData` 永为 `null` -> `initState` 永为 `0`、`animDataIndex` 永为 `-1` -> 彻底不绘制！
2. **数组越界**：
   - `row` 越界：`job < 0 || job >= 6` 或 `sex < 0 || sex > 1`（第一维长度 12）。
   - `col` 越界：
     - `actionState < 0` 或 `actionState >= 3`（即 `horseType >= 2`，`group * 7 >= 14` 必然越界）；
     - `weaponType < -1`（`group == 0` 时 `col < 0`）；
     - `weaponType >= 6` 且 `group == 1`（`7 + weaponType + 1 >= 14`）；`weaponType >= 13` 且 `group == 0`；而 `group == 0` 且 `weaponType ∈ [6, 12]` 会错位串读到骑乘组。
   - 一旦越界，异常在 `GUser.updateData()` 抛出并被 `GScene.update()`（`GScene.java:1632`）吞掉，导致每帧 `updateSprites()` 在该角色处中断，角色永远停在 `initState == 0` 无法绘制。

---

## 五、最终判断与「服务端可执行修复清单」

### 5.1 最可能卡在哪一行？

区分两种复现场景：
1. **若左上血条正常（如最新 `c1.png` / `c2.png` / `d1.png`）**：客户端**没有卡在任何不绘制判断**（`initState == 4` 已通过 `GSprite.java:765`），而是卡在 **`GScene.setWinPos()`（`GScene.java:1558`）的右边界镜头钳制** + **`1001.scn` 仅 `900×840`** + **角色坐标 `(868, 439)` 紧贴右边界 32px**，把仅穿头/脸贴图的自身模型推到屏幕最右边缘、正好藏在「目标」按钮和红枫树下面。
2. **若左上血条也消失但脚下有绿箭标（如历史 `b1.png` / `s15.png`）**：精确卡死在 **`GBaseSprite.updateData()`（`GBaseSprite.java:831`）** -> `initState` 无法变为 `4` -> `animDataIndex == -1` -> **`GSprite.draw()`（`GSprite.java:535`）直接 `return`**；根因是 `objectData == null`（例如 `supportChangeImage = true` 时 `GUser.changeObject()` `GUser.java:134` 查 `PlayerObj` 返回 `-1` 被 `GBaseSprite.java:713` 丢弃，或越界异常被 `GScene.java:1632` 吞掉）。
3. **结论**：**纯服务端报文与出生点问题，无需改客户端 APK**。

### 5.2 服务端可执行修复清单（按可能性与优先级排序）

| 优先级 | 问题根因 | 目标文件与涉及报文 | 具体报文/代码改动 |
|---|---|---|---|
| **P1（最高，立即可验证当前 `d1.png` 现场）** | `1001.scn` 仅 `900×840`，`(868, 439)` 贴右边界 32px、`setWinPos`（`GScene.java:1558`）钳制镜头导致玩家被压在右侧「目标」按钮下；且仅发头/脸槽位缺少身体衣服易与背景混色 | `server/zjh/store.py`（建角初始坐标）、`server/data/zjh.db`（已有测试角色 `x,y`）、`cmd 10`（`role.py:236-245`） | 1. 将 1001 初始出生点与 DB 中测试角色坐标改到地图中央可走区（如 **`x=440, y=420`**，远离 `0..WW/2` 和 `map_w-WW/2..map_w` 边界），确保 `cmd 10` 下发 `(440, 420)`，角色立刻出现在屏幕正中央。<br>2. （可选增强辨识度）验证客户端中存在的衣服/裤子 `.img` ID，填入 `_slot_images()` 对应部位，不再全 `-1`。 |
| **P2（高危隐身根因，全职业换装必改）** | `cmd 7`（`role.py:145`）与 `cmd 132 type=3`（`role.py:328`）发 `outlineFlag = 0`（关闭换装），与 `cmd 20`（`role.py:72` `supportChangeImage=1`）不一致；且 `cmd 132`（`role.py:329`）把空手 `weaponType` 写死为 `0`。一旦启用换装（`outlineFlag = 1`），job 1/2/3/5 在 `GUser.java:134` 查 `PlayerObj` 必得 `-1` 永久隐身 | `cmd 7`（`role.py:145`）、`cmd 132 type=3`（`role.py:327-329`）、`cmd 20`（`role.py:49-56`） | **统一按官服换装契约下发**：<br>- `cmd 7`（`role.py:145`）：`w.u8(1)`（`outlineFlag` bit0=1，启用 `supportChangeImage`）；<br>- `cmd 132 type=3`（`role.py:327-329`）：`objDataId = BODY_OBJ[idx]`（绝不为 `-1`），`outlineFlag = w.u8(1)`，**空手时 `weaponType = w.u8(0xFF)`（即 signed byte `-1`，命中 `PlayerObj[row][0] = 117/116`）**，持武时发 `BODY_WEAPON_IDX[idx]`；<br>- `cmd 20`（`role.py:52-53`）：若角色空手，同样发 `weaponIdx = 0xFF (-1)`，与进服后形象完全一致。 |
| **P3（避免 `self 132` 误覆盖或破坏 `this.user`）** | `cmd 10` 已通过 `setUser` 完成主角挂链与 `visibleReady=true`；紧接下发的 `self 132` 既不会修正主角坐标（`GameWorld.java:8398` 跳过 `setPos`），还因 `horseFlag=0 + horseObj=-1`（`role.py:340-341`）多触发一次 `onActionStateChanged`，一旦任意字段（如 `state=2`、`weaponType`、非法 `imgId`）出错就会把正常主角搞隐身 | `server/zjh/game_server.py:250-256`、`cmd 132 type=3`（`role.py:340-347`） | 1. **最小对照验证**：`on_scene_ready()` 仅发 `cmd 10` + 4 个 NPC `132`，暂不发 `self 132`（确认仅靠 `cmd 7 + cmd 10` 主角即可完整渲染）。<br>2. 若保留 `self 132`：将无坐骑编码改为 `w.u8(0xFF)`（`-1`，**删掉紧跟的 `w.i16(-1)`**，对齐 `GameWorld.java:9622-9623`），尾部同样改为 `w.u8(0xFF)`（删掉 `w.i16(0)`，对齐 `GameWorld.java:9643-9645`），且保证 `state = 0`、所有非 `-1` `imgId` 均存在于 `data/img/`。 |
| **P4（快速登录 ID 错位防护）** | 客户端 `processJoinGameRspMessage`（`GameWorld.java:3277-3278`）直接从 `Defaults.playerInfo[0]` 取 `this.user.intId`；`game_server.py:226-229` 在 `role_id=0` 时静默回退为账号下首个角色，会导致 `scene.users` 中 `this.user` 的 key 与 `self 132` 的 `role["id"]` 不一致，触发 `GameWorld.java:8365-8372` 创建假分身 | `server/zjh/game_server.py:222-233` | 当客户端 `cmd 6` 传入的 `role_id <= 0` 或不属于当前 `uid` 时，不要静默替换为别的 `role_id` 强行进服，应返回 `cmd 7 result=3`（`join_error_payload(3)`），引导客户端先走 `cmd 20` 选角写入 `Defaults.playerInfo[0]`；若保留兜底，禁止再向客户端发送 ID 不一致的 `self 132`。 |
| **P5（前置 NPC 异常防护）** | `GScene.addToStore` 采用头插法，`this.user` 在 `storeHeads[1]` 末尾；若 NPC 的 `132` 报文导致其 `update()` 抛异常，会被 `GScene.java:1632` 吞掉并跳过 `this.user.update()` | `cmd 132 type=2`（`role.py:288-294`） | 同样把 NPC 无坐骑字段改为 `w.u8(0xFF)`（删 `w.i16(-1)`），尾部改为 `w.u8(0xFF)`（删 `w.i16(0)`），并确认所有 NPC `obj_id` 在 `data/obj/` 中真实存在。 |
