# 2026-12-03 醉江湖 方案 A UI 实机 6 项 Bug 交接单

> 来源会话：已落地方案 A（原游戏水玉 HUD + 原生冰青回纹祥云宫格菜单 + 36 张 `ui/v3_native/*.png`），现新开窗口集中修复实机测出的 6 个具体 Bug。
> **严禁操作 `emulator-5554`**，只操作 `emulator-5556`；不覆盖原 `zjh-2.1-online-update.apk`；不主动 `git commit`；`29001/29002` 服务端正在运行且已有最新 6 分类菜单树（无需改动服务端除非查到服务端问题）。

## 待修复的 6 个 Bug（附用户实机截图）

1. **Bug 1（顶部按钮文字未居中 + 新手引导遮挡下方按钮）**
   - 截图：`C:/Users/郭/.gemini/antigravity/brain/d5b140d4-b26d-4d76-87df-c9905fd27dc9/.user_uploaded/media_1796277463795_b1feafda.jpg`
   - 现象：顶部「聊天 / 交互 / 功能」水玉按钮压薄到 `y=6, h=22` 后，文字图 `qu_talk_n/qu_lmenu_n/qu_rmenu_n`（高 13px）偏下未垂直居中（`y=16` 没同步改到位，应垂直居中在 `6 + (22-13)/2 = 10`）；且「新手引导」气泡仍遮挡下方按钮（如首充/交互下方区），需排查「新手引导」气泡坐标或将它微调/避让。
   - 相关位置：`work/apk/smali/com/t4game/GameScreen.smali`（约 `106515–106650` 行 `TOPMENU_X` 附近）及同步 `work/apk/hot_smali/com/t4game/GameScreen.smali`。

2. **Bug 2（宫格 4 字标题严重重叠）**
   - 截图：`C:/Users/郭/.gemini/antigravity/brain/d5b140d4-b26d-4d76-87df-c9905fd27dc9/.user_uploaded/media_1796277519308_da36b187.jpg`
   - 现象：交互菜单里「江湖排行 / 队伍成员 / 附近大侠 / 江湖好友」4 字名称横向全部叠在一起。
   - 根因：`UI_Menu.smali` 中 `drawVectorMenu` 卡片横向步长 `0x3e`(62px) 仍小于 4 个 17 号汉字宽度（约 68–72px）。
   - 修复思路：增大横向步长到 `76–80px`（`0x4c`/`0x50`）、面板宽度放宽到 `320–340px`（或改用小字号 `sfMicro` / 每行改 3 列），同步更新 `initMenuVector` / `drawVectorMenu` / `pointerVectorMenu`。

3. **Bug 3（点击卡片下方文字区域没有反应）**
   - 截图：`C:/Users/郭/.gemini/antigravity/brain/d5b140d4-b26d-4d76-87df-c9905fd27dc9/.user_uploaded/media_1796277555293_1df0ba35.jpg`
   - 根因：`UI_Menu.smali::pointerVectorMenu` 命中判断只判定了上方 `46×42` 卡片框或行高/列宽截断过严，未把卡片下方文字区域（`y` 延伸到 `+58px`，`x` 覆盖整个步长格）纳入点击热区。

4. **Bug 4（二级菜单点击无反应）**
   - 截图：`C:/Users/郭/.gemini/antigravity/brain/d5b140d4-b26d-4d76-87df-c9905fd27dc9/.user_uploaded/media_1796277587850_d0cce0f6.png`
   - 现象：进入二级子菜单（如「侠客排行（返回）」）后点击没有反应。

5. **Bug 5（交互菜单点其他项全部跳转「侠客排行」）** & **Bug 6（功能的二级菜单全部跳转同一界面）**
   - 截图：
     - `C:/Users/郭/.gemini/antigravity/brain/d5b140d4-b26d-4d76-87df-c9905fd27dc9/.user_uploaded/media_1796277630663_95930bee.jpg`
     - `C:/Users/郭/.gemini/antigravity/brain/d5b140d4-b26d-4d76-87df-c9905fd27dc9/.user_uploaded/media_1796277697452_3be45dfb.png`
   - **高度疑似共因（Bug 3/4/5/6 同源！）**：
     - 重点检查 `UI_Menu.smali::pointerVectorMenu`（2257 行起）的**返回值与 `this.index` / `this.isConfirmed` / `this.command` 更新逻辑**！
     - 原 `UI_Menu` 中 `FunctionMenuManager.pointer()` 依赖 `treeMenu.pointer()` 修改 `index` 后返回 `-5`（确认）或触发选中；当前重写的 `pointerVectorMenu` 极有可能：
       1. 命中时没有把 `v12` 写入 `this.index`，导致 `index` 始终停在 `0`（交互菜单第 0 项就是「江湖排行」→ 无论点哪一格都跳「侠客排行」！功能菜单第 0 项都是同一个 → 二级菜单永远打开第 0 项！）；
       2. 或者 `pointerVectorMenu` 末尾 `:pv_idx_ok` 分支也有 Dalvik 跳转写反导致直接 return `index=0` 或未写入 `index`；
       3. 且建议改为**单击直接选中并确认**（或清晰高亮+双击确认），确保每一格都精确打开对应的界面！

## 构建与实机验收命令
```powershell
# 1. 编译 smali（修改 work/apk/smali 与 work/apk/hot_smali 双同步）
java -Xmx4g -cp tools/bin/jadx/lib/jadx-1.5.1-all.jar com.android.tools.smali.smali.Main a work/apk/smali -o work/apk/classes_ui_v2.dex

# 2. 打包 + 对齐 + 签名（不覆盖 zjh-2.1-online-update.apk）
python work/apk/_build_v2.py
& 'E:/dev/evn/as-sdk/build-tools/34.0.0/zipalign.exe' -f 4 work/apk/zjh-ui-v2-unaligned.apk work/apk/zjh-ui-v2-aligned.apk
& 'E:/dev/evn/as-sdk/build-tools/34.0.0/apksigner.bat' sign --ks tools/zjh.keystore --ks-key-alias zjh --ks-pass pass:zjh123456 --key-pass pass:zjh123456 --out dist/zjh-ui-v2-signed.apk work/apk/zjh-ui-v2-aligned.apk

# 3. 安装到 emulator-5556 并实机逐项验证 + 截屏 + 查 0 崩溃
adb -s emulator-5556 install -r dist/zjh-ui-v2-signed.apk
```
