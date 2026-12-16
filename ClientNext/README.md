# 醉江湖 · 碧桃山 0.2

**本地继续开发请先读 [Codex 交接文档](../HANDOFF-CODEX.md)。** [设计资料](Design/README.md) · [0.2 走查截图](Docs/Screens-v0.2/) · [技术架构](Docs/Architecture.md) · [验证记录](Docs/Verification.md)

本目录为独立新客户端，基线是 A-Xiang73/zuijianghu 的 709517740373dbd4d4b7494f2ad4106bb0ea1a77。旧项目目录与数据库没有被修改。

## 0.2 的视距与清晰度

默认使用标准镜头。点击右上地图，选近景、标准或远景。电脑上可用滚轮、键盘加减键或网页上方的视距按钮。人物、脚圈和技能随镜头缩放，方向盘和技能按钮维持原大小。地图上的白框表示当前取景范围。

- 近景保留原来约 489 × 275 的地图范围。
- 标准能看到 640 × 360，可见面积增加约 72%。
- 远景能看到约 762 × 429，可见面积约为原来的 2.43 倍。

网页按设备像素绘制，最高 2560 × 1440。使用原手绘图，在进场时对地形单独进行插值和边缘增强。未增加原画细节，近看仍会受到素材本身的限制。低内存设备或不支持该渲染步骤时直接使用原图。

Docs/Camera 包含新旧版同位置截图。改造方案与美术规范为原版设计记录，当前实现与验收状态以本说明、Architecture.md 和 Verification.md 为准。

## 从试玩开始

仓库中的 Offline/Bitao.html 已内嵌 C# 编译产物、.NET 浏览器运行时、3D 渲染代码、文字和图片。建议使用近期桌面 Chrome 或 Edge 打开，需启用 WebAssembly 和 WebGL 2。浏览器限制本地页面时可在 Offline 目录中运行以下命令，然后访问 http://127.0.0.1:8000/Bitao.html 。

    python -m http.server 8000 --bind 127.0.0.1

这份文件在本地 HTTP 环境加载后，阻断所有后续网络请求仍可通关。云机浏览器策略限制了 file 直接访问，未验证双击打开。使用手机时建议横屏。

1. 点左上「与碧桃交谈」，或直接点击紫衣的碧桃。接取，再交付。
2. 按数字 3，或点底部第 3 个冰晶图标。消耗 14 点内力，冷却 4 秒。
3. 点左上「前往山口」，等待自动寻路。进入东南出口格会出现结算页。可重开或关闭结算继续探索。
4. 点地面、拖方向盘或用 WASD 和方向键移动。目标键切换人物，确定键或回车走近并交谈，Esc 关窗。小地图打开全图，点 NPC 名字会自动寻路，也可切换通行格。头像里能看属性和操作说明。

首个任务 883000 及三项奖励来自原配置。后续施法和山口指引仅供演示。8 个技能键有本地反馈，未做伤害结算。菜单尚未全部实现，角色为程序生成的简模。鹤渡镇尚未加载。刷新清空试玩进度，无登录、联网或存档。

## Unity 工程

1. 用 Unity Hub 安装 Unity 6000.3.10f1。安卓构建还需匹配的 Android Build Support、SDK、NDK 和 OpenJDK。
2. 选择本目录中的 Unity 子目录，等待 UGUI 包解析与资源导入。项目使用内置渲染管线和传统输入，Active Input Handling 选 Input Manager (Old) 或 Both。
3. 打开 Assets/Scenes/Bitao.unity 或使用菜单 Jianghu → Open Bitao。运行 Jianghu → Verify Bitao 检查脚本、场景、资源及路线，再按 Play。角色和界面在运行时生成，编辑视图只有启动对象。
4. 在 Build Profiles 切换至 Android。菜单 Jianghu → Build Android APK 生成本地开发包 Unity/Build/Bitao.apk。当前应用 ID 为独立试验值 com.jianghu.bitao.trial。
5. 如使用批处理，在 Unity 子目录中执行下列命令。将 Unity 替换成所装编辑器的实际路径。

    Unity -batchmode -quit -projectPath . -executeMethod Jianghu.EditorTools.BitaoTools.Verify -logFile verify.log
    Unity -batchmode -quit -projectPath . -buildTarget Android -executeMethod Jianghu.EditorTools.BitaoTools.BuildAndroid -logFile android.log

本次环境没有 Unity 编辑器、安卓工具链与真机。运行时脚本使用旧版 Unity 托管参考程序集通过基础编译检查，无法替代 Unity 6 包解析、编辑器脚本、Shader 编译、运行、真机画面或 APK 验收。尚未产出 APK。

## 从源码复现

以下命令均在 ClientNext 中运行。需要 .NET SDK 8、Python 3.10+。首次发布从 NuGet 还原浏览器运行时。本次使用 .NET SDK 8.0.428。

    dotnet run --project Checks
    python Tools/preview.py
    python Tools/standalone.py Build/Web/wwwroot Build/Bitao.html
    python -m http.server 8000 --bind 127.0.0.1 --directory Build/Web/wwwroot

独立网页与 Unity 直接编译同一组 Core 源文件。浏览器端是 .NET WebAssembly 加 WebGL 2 的独立宿主。单文件生成脚本按 .NET 8 发布目录编写，升级 SDK 后需复测。浏览器端到端回归需 Node、Playwright 和 Chromium，环境变量 CHROMIUM 可指定可执行文件。

    node Checks/Playthrough.cjs http://127.0.0.1:8000/

如有完整 7095177 仓库，可将本目录放在 server 同级后重新导出数据。独立试玩和 Unity 的加载不依赖旧仓库。

    python Tools/export.py
    python Tools/inventory.py

界面增加汉字后，使用 fonttools 和 Noto Sans CJK Bold 字体集合重建字形。脚本按原字体集合的简中索引 2 读取。

    python Tools/font.py /usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc

## 交付目录

- Unity 包含项目设置、场景、核心逻辑、立体角色、UI 图集和着色器。
- Preview 包含 WebAssembly 桥接和浏览器视图。Checks 包含 C# 回归与浏览器点击测试。
- Docs 包含改造方案、技术说明、验收记录及五张 UTF-8 CSV 清单。
- Offline 为随仓库附带的独立试玩文件，内含运行时及字体许可说明。Unity 工程使用的字体许可见 Assets/Resources/FontLicense.txt。

新图、图集及角色为本项目的重制样稿。公开发行前需逐项核对原始素材、商标、音乐、字体和第三方组件的使用范围。
