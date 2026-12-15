## 醉江湖 客户端 UI v2 改造与 APK 打包报告

### 1. 备份与链路核查

- 备份：`work/apk/hot_smali_bak_ui_v2/`，共 **370** 个文件，为改造前的 `hot_smali` 快照。
- 基线包：`work/apk/base.apk`（59,464,708 字节）与根目录 `zjh-2.1-online-update.apk` 完全一致，MD5 均为 `D8DD4A1223FA952D946D948EA5FCFF0A`，mtime `2026-11-28 23:05:22`，本轮未改动。
- 打包链路核查结果（如实说明）：`tools/bin/smali/` 是**空目录**，其中没有可执行文件；smali/baksmali 主类实际位于 `tools/bin/jadx/lib/jadx-1.5.1-all.jar`
  （`com.android.tools.smali.smali.Main` / `com.android.tools.smali.baksmali.Main`），因此汇编改用
  `E:/dev/evn/jdk17/bin/java.exe -Xmx6g -cp tools/bin/jadx/lib/jadx-1.5.1-all.jar com.android.tools.smali.smali.Main a <dir> -o <dex>`，退出码 0。
- 其余链路可用：`tools/repack_apk.py`（替换 `classes.dex` + `--add` 追加条目）、
  `E:/dev/evn/as-sdk/build-tools/34.0.0/zipalign.exe`、`apksigner.bat`、`tools/zjh.keystore`（alias `zjh`）。

### 2. 素材集成

- 源目录 `work/res/resources/ui/v2_ol/*.png` 共 **35** 张（面板 64×64、卡片 46×42、经验条 64×6、图标 20×20、按钮 30×30、折叠条 14×26、红点 8×8、追踪页签 52×16）。
- 全部以 `ui/v2_ol/<name>.png` 条目写入 APK；运行时通过 `UI_Menu.getImg()` / `Util.createImage("/ui/v2_ol/…")` 按绝对路径加载，路径与 APK 内条目一一对应。

### 3. UI_Menu 改造（必做 A）

文件：`work/apk/smali/com/t4game/UI_Menu.smali`（57,280 字节）与 `work/apk/hot_smali/com/t4game/UI_Menu.smali` 内容一致。

- 新增静态缓存字段 `sImgCache:Ljava/util/Hashtable;`，`getImg(String)` 惰性建表、命中返回、**仅在加载成功时写入缓存**（避免原版 null 入缓存导致永久白块）。
- 新增助手：`iconPath(String)`（30 个中文关键词映射到 `ic_*.png`，未命中回落 `ic_misc`）、`tile(...)`（包装 `UtilGraphics.fillTile`）、`draw9(Graphics,Image,x,y,w,h,border)`（九宫格平铺，退化整图 tile）。
- `drawVectorMenu`（`UI_Menu.smali:1534`）重写：
  - 背景 `panel_ol_9patch.png`，`draw9` border=12，面板固定宽 `0xf0`=240；
  - 卡片宫格 **每行 4 格**：卡 46×42，横向步长 54（8px 间隙），行高 64；每行按实际列数居中；
  - 选中项用 `card_slot_hl.png`，其余 `card_slot_bg.png`；图标 20×20 画在卡片内 `(+13,+10)`，文字 `17` 号字体在卡片下方横排居中（`(+23,+44)`，anchor 0x11）；
  - 底部 20px 圆角返回条，选中态 `0x4a6a8a`、常态 `0x2a3444`，文字「返回」；结尾 `iput-boolean true → isVisable`。
- `pointerVectorMenu`（`UI_Menu.smali:2256`）重写：先判返回条命中（选中/再次点击 = `-5` 确认）；再按 `row=relY/64`、行内 `relX/54` 反推 index，校验 56px 行高上限、46px 卡宽、末行不满与越界，命中同项返回 `-5`。
- `initMenuVector`（`UI_Menu.smali:519`）：`lineOfOneScreen`=行数（`(leng-1+3)/4`，下限 1），面板高 = 行数×64+44，垂直居中（修正原 `if-gez` 边界判断，改 `if-gtz`，y 下限 4）。

### 4. GameScreen 经验条（必做 B）

文件：`work/apk/smali/com/t4game/GameScreen.smali`（与 `hot_smali` 同步）。

- `drawExp(IILjavax/microedition/lcdui/Graphics;)V` 位于 `GameScreen.smali:18020`，调用点 `GameScreen.smali:52181`（`paintQuickUse` 内，签名未变，旧调用方零改动）。
- 底条：`y = CANVAS_H - 6`（640×360 下 y=354，高 6，全宽），背景 `fillTile(exp_bar_bg)`。
- 填充：宽 `= CANVAS_W * exp / nextExp`，`nextExp<=0`、`exp<0`、`gameWorld/user` 为空直接返回；超宽截断到 `CANVAS_W`。
- **本轮修掉一个真实缺陷**：上一版裁剪分支判断写反（`if-le v8, v6, :de_clamp` → 导致宽度恒等于满宽）。已改为 `if-gt`，反汇编终版 dex 验证为：
  `if-gt v8, v6, :cond_70` → `move v8, v6`，其余走绘制分支，即「超宽才压到满宽」。
- 布局核验（按 `Defaults.setResolutionRatio` 实算坐标，canvas 640×360）：快捷技能 1–5 与翻页（slot 8）y=307，6–8 三个右侧槽位 y=285/250/240，图标 25px + 选中环 35px，最低边 ~342px；经验条占 354–360px，**不重叠**。条在 `paintQuickUse` 起始处绘制，先于全部快捷图标，图标始终覆盖其上。`PointerUtil` 全部命中常量未改，按键功能与命中区保持原样。

### 5. 可选 C

左上角「任务/队伍」折叠追踪条**未实现**：判断为可选增强，需新增状态字段与折叠命中区，收益低于对现有 UI 与触控的风险，故本轮不做。

### 6. 编译、打包、签名

```
# 汇编（0 错误，退出码 0）
java -Xmx6g -cp tools/bin/jadx/lib/jadx-1.5.1-all.jar com.android.tools.smali.smali.Main a work/apk/smali -o work/apk/classes_ui_v2.dex
# 3,185,112 字节，MD5 b7083348fa648b75622b8f374702b9aa（上一版 20827910…e58be0c0… 已留档 classes_ui_v2_prev.dex）

python work/apk/_build_v2.py   # 调 tools/repack_apk.py base.apk + 新 dex + 35 个 --add ui/v2_ol/*.png
  → work/apk/zjh-ui-v2-unaligned.apk
zipalign -f 4 … work/apk/zjh-ui-v2-aligned.apk      # rc=0，zipalign -c 4 校验 rc=0
apksigner sign --ks tools/zjh.keystore --ks-key-alias zjh --ks-pass pass:zjh123456 --key-pass pass:zjh123456 \
  --out dist/zjh-ui-v2-signed.apk work/apk/zjh-ui-v2-aligned.apk    # rc=0
```

产物：`dist/zjh-ui-v2-signed.apk`，59,475,289 字节，MD5 `27D445F0E0BF295CB37763076ACBAE64`。

### 7. 验证结果（均为实测）

- 条目 **9936**，`ui/v2_ol/` **35** 项，与源目录文件名集合完全一致（missing=[]，extra=[]）。
- APK 内 `classes.dex` = 3,185,112 字节，MD5 `b7083348fa648b75622b8f374702b9aa`，与本地编译产物一致。
- 反汇编该 dex 复核：`drawExp` 存在 `expBarBg/expBarFill` 双缓存分支、`if-eqz` 单次加载、`if-gt` 正确截断；字符串含 `/ui/v2_ol/exp_bar_bg.png`、`exp_bar_fill.png`、`panel_ol_9patch`、`ic_misc`。
- `apksigner verify --verbose --print-certs`：v1/v2/v3 全 `true`；证书 `CN=zjh-offline, OU=dev, O=zjh, L=CN`，SHA-256 `77e4fa71295c0f005b346331767c8f06a97537a78bb19f3fe150ce03ee085edd`（RSA 2048）。
- `python -m pytest server/tests -q`：**212 passed, 1 warning in 20.15s**（warning 仅 `.pytest_cache` 目录不可写，不影响用例）。

### 8. 约束遵守

- 未连接/未操作 `emulator-5554`。
- 未重启 29001/29002 任何进程。
- 未执行任何 git 写操作（无 commit）。
- 未覆盖 `zjh-2.1-online-update.apk`：其 MD5 仍为 `D8DD4A1223FA952D946D948EA5FCFF0A`，mtime 保持 2026-11-28。

复核命令：
```
& 'E:/dev/evn/as-sdk/build-tools/34.0.0/apksigner.bat' verify --verbose dist/zjh-ui-v2-signed.apk
python -c "import zipfile;print(len([n for n in zipfile.ZipFile('dist/zjh-ui-v2-signed.apk').namelist() if n.startswith('ui/v2_ol/')]))"
python -m pytest server/tests -q
```

▣ 破甲一键通 · 工作中