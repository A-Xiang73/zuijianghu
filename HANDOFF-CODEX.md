# 醉江湖 · 碧桃山 0.2 本地 Codex 交接

**本轮先让 Unity 6 在本机跑通碧桃山，再构建 Android 开发包。** 以仓库中的离线试玩作为操作和视觉参照。完成后要能说清楚哪些结果来自浏览器，哪些来自 Unity 编辑器，哪些来自安卓真机。

- 仓库为 [A-Xiang73/zuijianghu](https://github.com/A-Xiang73/zuijianghu)，交接分支为 [codex/unity-bitao-v0.2](https://github.com/A-Xiang73/zuijianghu/tree/codex/unity-bitao-v0.2)。
- 原项目基线为 `709517740373dbd4d4b7494f2ad4106bb0ea1a77`。`66b515d` 为首版原型，`724430d` 为视距和清晰度升级，`8f8fada` 补齐设计资料、重建工具及离线测试。
- **工程入口**为 `ClientNext/Unity`。主场景为 `Assets/Scenes/Bitao.unity`。旧客户端、服务端、旧资源和历史安装包都留在原位置。
- **可运行参照**为 `ClientNext/Offline/Bitao.html`。它运行共享的 C# 逻辑，网页宿主使用 .NET 8 WebAssembly、WebGL 2 和 Canvas 2D。Unity 编辑器、安卓包和网络存档仍待本地验证。

## 1. 可直接交给本地 Codex 的任务

> 请按本文件第 2 至 6 节继续执行。先确认工作区和版本，保留已有改动。运行共享 C# 测试，再用指定 Unity 编辑器导入 ClientNext/Unity。检查并修复包解析、C#、场景引用、字体、Shader 和输入问题。按验收表在 Play 模式走通碧桃山，再构建 Android 开发 APK，有可用测试设备时做真机验收。保留原界面布局、三档视距和原地图碰撞。把实际执行的命令、结果、日志位置、截图、改动及阻塞写入 ClientNext/Docs/LocalAcceptance.md。某项工具不可用时继续完成独立检查，并明确哪些项目没有实际执行。本轮聚焦 0.2 的 Unity 落地，第 7 节供下一轮安排。

## 2. 取得正确的分支

所有命令默认从仓库根目录运行。首次下载可以使用以下命令。目录名可按本机情况调整。

~~~bash
git clone --branch codex/unity-bitao-v0.2 https://github.com/A-Xiang73/zuijianghu.git zuijianghu-bitao
cd zuijianghu-bitao
git status --short --branch
git log -4 --oneline
~~~

已有旧仓库时，先看 `git status --short --branch`。如希望保留旧工作目录，可从旧仓库根目录新建相邻工作树。即使旧仓库只跟踪 main，也可以用下面的完整引用获取交接分支。

~~~bash
git fetch origin refs/heads/codex/unity-bitao-v0.2:refs/remotes/origin/codex/unity-bitao-v0.2
git worktree add -b local/bitao-unity ../zuijianghu-bitao origin/codex/unity-bitao-v0.2
cd ../zuijianghu-bitao
git status --short --branch
git rev-parse HEAD
~~~

如果同名工作树或本地分支已存在，先检查并复用合适的工作树，保留尚未提交的工作。核对是否包含 `8f8fada` 之后的资料与本交接文档。仓库根目录的 `docs/` 主要记录旧工程历史，当前新客户端资料在 `ClientNext/Docs/`。

## 3. 建立对照组

| 目标 | 本机依赖 | 首个检查 |
| --- | --- | --- |
| 打开随仓库提供的试玩 | Python 3.10+，支持 WebGL 2 和 WebAssembly 的浏览器 | 在本机 HTTP 服务中进入碧桃山 |
| 共享逻辑及重建网页 | .NET 8 SDK，本次使用 8.0.428 | `dotnet --list-sdks` 应能找到 8.0。首次构建可能需要 NuGet |
| Unity 编辑器 | Unity Hub、已激活的 `6000.3.10f1`、UGUI 2.0.0 | 版本见 `ProjectSettings/ProjectVersion.txt`，包见 `Packages/manifest.json` |
| 安卓 | 同版本 Android Build Support、SDK、NDK、OpenJDK | Build Profiles 能切换到 Android |
| 可选的网页自动化 | Node.js、Playwright、Chromium | 浏览器可启动并支持 WebGL 2 |

先运行下面两条命令。若本机没有 .NET，仍可独立运行第二条打开现成试玩。Windows 如果只有 `py`，可把 `python` 替换为 `py -3`。

~~~bash
dotnet run --project ClientNext/Checks
python -m http.server 8000 --bind 127.0.0.1 --directory ClientNext
~~~

保留服务进程，在浏览器中打开以下本机地址。端口被占用时可换一个空闲端口，同步修改下方链接。

- [0.2 离线试玩](http://127.0.0.1:8000/Offline/Bitao.html)
- [同位置视距和清晰度对比](http://127.0.0.1:8000/Docs/Camera/index.html)
- [主界面热区与菜单](http://127.0.0.1:8000/Design/Studies/jianghu-layout.html)
- [地图、人物和出生点设计对照](http://127.0.0.1:8000/Design/Studies/bitao-art-compare.html)

**最短验收路线**　点击左上任务条，走近碧桃，接取并交付。按数字 3 演示玄冰诀，再点「前往山口」。到达东南出口后点「再走一次」。试炼进度只保存在内存中。

云端从干净工作树执行过共享逻辑测试、网页重建、Chromium 桌面及模拟触控测试、单文件页面加载后断网通关。再次导出关卡和五张清单后没有产生 Git 差异。单文件按 HTTP 方式验证，未验证各系统双击 HTML 的兼容性。旧服务端基线曾有 339 项通过、1 条告警，尚未与新客户端联调。

## 4. 首轮工作 · Unity 导入、运行、安卓构建

1. 记录操作系统、Unity 版本、SDK 版本和初始工作区状态。用 Unity Hub 打开 `ClientNext/Unity`。项目使用内置渲染管线、UGUI 和传统输入，Active Input Handling 选择 `Input Manager (Old)` 或 `Both`。URP 属于后续评估项。
2. 等待包解析和首次导入。先处理第一条编译错误或资源引用错误。保留已提交的 .meta 和 GUID。记录 Unity 自动生成的设置差异，区分必要改动与本机缓存。
3. 在菜单选择 `Jianghu → Open Bitao`，再执行 `Jianghu → Verify Bitao`。检查日志中的 `Bitao resource and scene inspection passed.`。该命令只检查资源、入口组件和路线。场景打开时只有启动对象，按 Play 后才动态生成世界、人物和界面。
4. 按第 5 节在 Game 视图实测。若画面空白，先看 Console，再查 BitaoClient、Resources、字体、人物第 28 层、透明 RenderTexture 和两个 Shader。确认界面能点、人物可见、中文无缺字后再切换移动平台。
5. 在 Build Profiles 切换至 Android，执行 `Jianghu → Build Android APK`。预期输出 `ClientNext/Unity/Build/Bitao.apk`，试验包名为 `com.jianghu.bitao.trial`。仓库 `dist/` 中已有两个旧 APK，它们与本次构建无关。
6. 有可用测试机时，在横屏测试设备上完成同一路线，记录设备型号、安卓版本、分辨率、帧率、内存、触控与切后台表现。没有设备时单列真机待验证。

### 可选批处理入口

关闭占用该项目的 Unity 编辑器后执行。以下为 Windows PowerShell 示例，按实际安装位置修改第一行。日志写入已忽略的 Build 目录。若只进行编辑器验证，运行到首次成功检查即可。

~~~powershell
$editor = 'C:\Program Files\Unity\Hub\Editor\6000.3.10f1\Editor\Unity.exe'
$project = (Resolve-Path 'ClientNext/Unity').Path
$logs = Join-Path $project 'Build'
New-Item -ItemType Directory -Force -Path $logs | Out-Null
if (-not (Test-Path -LiteralPath $editor)) { throw '请确认 Unity 编辑器安装位置' }

& $editor -batchmode -quit -projectPath $project -executeMethod Jianghu.EditorTools.BitaoTools.Verify -logFile "$logs/verify.log" | Out-Host
if ($LASTEXITCODE -ne 0) { throw 'Unity 检查失败，请查看 verify.log' }
if (-not (Select-String -Path "$logs/verify.log" -SimpleMatch 'Bitao resource and scene inspection passed.')) { throw '未找到验证成功记录' }

& $editor -batchmode -quit -projectPath $project -buildTarget Android -executeMethod Jianghu.EditorTools.BitaoTools.BuildAndroid -logFile "$logs/android.log" | Out-Host
if ($LASTEXITCODE -ne 0) { throw 'Android 构建失败，请查看 android.log' }
Get-FileHash -Algorithm SHA256 -LiteralPath "$logs/Bitao.apk"
~~~

macOS 和 Linux 可用对应 Unity 可执行文件运行相同的 `-projectPath`、`-executeMethod` 和 `-buildTarget` 参数。批处理成功后仍需 Play 或真机画面证据。云端只用旧版 Unity 托管参考程序集检查过运行时脚本，没有编译 Unity 6 编辑器扩展或着色器。

## 5. 验收记录应覆盖的项目

| 检查点 | 预期结果 |
| --- | --- |
| 出生与人物 | 场景 1001 碧桃山，出生 (121,163)。6 名 NPC 可寻路接近。碧桃的解析落点是 (290,170)，对象号 1031，场景实例号 910015。 |
| 地图和移动 | 网格 45 × 42，每格 20，687 个整格可通行。点地移动，方向盘或 WASD 打断自动寻路。复测 (730,330) 到 (710,410) 及 (290,430) 到 (170,550)。 |
| 视距和背景 | 近景 1.31、标准 1.00、远景 0.84。默认标准档。用小地图、滚轮或加减键切换。角色、脚圈和技能同步缩放，HUD 热区不跟随镜头缩小。到 (425,672) 核对花丛、石阶、瀑布与水车。 |
| 任务 | 883000「初入试炼访碧桃」可接取、关窗、再交付。经验 +100、铜钱 +35、金创药 ×2，重复交谈不多发。 |
| 施法 | 第 3 格玄冰诀扣 14 点内力，冷却 4 秒。该效果只做本地演示，目前没有完整的战斗伤害结算。 |
| 山口与重开 | 进入东南 12 个触发格之一出现结算。重开返回出生点并清空奖励。0.2 到此结束，尚未切入 1002 鹤渡镇。 |
| UI 和触控 | 保留头像、任务条、方向盘、底边与右侧合计八个技能键。测试翻页、切目标、确认、弹窗拦截、安全区、多点触控、失焦后停止移动。 |
| 构建结果 | 分别记录 C#、浏览器、Unity 导入、Play、安卓构建、真机的通过或阻塞情况。注明日志位置、截图路径、产物大小与 SHA-256。 |

### 可直接使用的本地结果模板

将以下栏目写入 `ClientNext/Docs/LocalAcceptance.md`。仓库已忽略的 Build 目录适合本机日志与 APK。可复用的截图和验证结论请另存到 Docs。

~~~text
测试日期、机器、设备、分支与提交
Unity、.NET、Android 模块与 SDK 版本
各项检查、实测结果、证据文件、未通过原因
修改了哪些文件，修复了什么，如何复测
APK 路径、大小和 SHA-256，或具体阻塞
待办问题、复现步骤及下一项建议
~~~

## 6. 修改后的回归与资料导航

需要从源码重建网页时，在仓库根目录执行以下命令。保留第 3 节的 HTTP 服务，再从另一个终端执行。先生成到 Build 目录，便于与已交付文件比较。

~~~bash
python ClientNext/Tools/preview.py
python ClientNext/Tools/standalone.py ClientNext/Build/Web/wwwroot ClientNext/Build/Bitao.html
~~~

重建后的网址为 [本机 WebAssembly 版本](http://127.0.0.1:8000/Build/Web/wwwroot/)。`preview.py` 会把 Unity 地形采样内核嵌入网页并复制资源，直接运行 `dotnet publish` 会漏掉这一步。不同检出路径或 SDK 版本可能使程序集和启动清单的哈希不同，需按行为验证。

可选的自动化测试需要 Node、Playwright 及 Chromium。可在 `ClientNext` 中执行 `npm install --no-save --no-package-lock playwright` 和 `npx playwright install chromium`。如果采用已安装的 Chromium，将环境变量 `CHROMIUM` 设为其完整路径。以下命令在 `ClientNext` 中执行。

~~~bash
node Checks/Playthrough.cjs http://127.0.0.1:8000/Build/Web/wwwroot/
node Checks/Offline.cjs http://127.0.0.1:8000/Offline/Bitao.html
~~~

| 入口 | 用途 |
| --- | --- |
| [新客户端说明](ClientNext/README.md) · [架构](ClientNext/Docs/Architecture.md) · [验证记录](ClientNext/Docs/Verification.md) | 工程依赖、运行方法和既有证据 |
| [C# 共享层](ClientNext/Unity/Assets/Scripts/Core) · [Unity 渲染层](ClientNext/Unity/Assets/Scripts/View) · [编辑器入口](ClientNext/Unity/Assets/Editor/BitaoTools.cs) | Level、Session、ScreenModel、Figure、BitaoClient 与构建菜单 |
| [浏览器宿主](ClientNext/Preview) · [自动检查](ClientNext/Checks) · [工具](ClientNext/Tools) | 共享同一组 C# 文件。修改 Core 后同步回归两个环境 |
| [全游戏方案](ClientNext/Docs/Migration.md) · [PDF](ClientNext/Docs/Zuijianghu-Migration-v1.pdf) · [Word](ClientNext/Docs/Zuijianghu-Migration-v1.docx) | 全量迁移规划与验收阶段。文档中的原型截图来自 0.1 |
| [美术规范 PDF](ClientNext/Docs/Zuijianghu-Art-Guide-v1.pdf) · [Word](ClientNext/Docs/Zuijianghu-Art-Guide-v1.docx) · [设计索引](ClientNext/Design/README.md) | 场景地标、造型、图标、布局、原始资料及探索稿 |
| [0.2 实拍](ClientNext/Docs/Screens-v0.2) · [镜头对照](ClientNext/Docs/Camera) · [地图与 UI 基线](ClientNext/Docs/Bitao-1001-v1.json) | 当前画面优先参考 0.2 实拍。JSON 中的布局是早期设计依据 |
| [迁移清单](ClientNext/Docs/Inventory) | 183 张场景、312 条有向连接、243 条任务、243 个游戏服命令号、39 个功能入口。数量代表盘点范围 |

读取旧配置并重新导出时，在 `ClientNext` 运行 `python Tools/export.py` 和 `python Tools/inventory.py`。这两个命令会写入 Bitao.txt 和五张 CSV，执行后检查差异。原图复原工具有一条 `800:10` 未匹配记录，详见设计索引，仅影响旧图参考。新增中文文案后检查字体子集。原始手绘底图为 1299 × 1211，当前增强采样有清晰度上限。

## 7. 后续开发顺序

1. Unity 真机验收后，完善少侠和碧桃的正式模型、动作与分层场景。保持当前固定视角、UI 位置和原地图逻辑坐标。根据真机数据再评估 URP。
2. 对接仓库内 `server/` 的独立测试实例，先跑通登录、建角、进图及 1001 与 1002 双向切换。验证断线恢复、重登位置和旧场景移动消息隔离。
3. 将正式任务推进至 883000–883007，按旧服状态处理奖励、背包、换装、快捷键、战斗和礼包。试玩末段的玄冰诀与山口指引是额外演示，不能替代原任务链。
4. 两张地图和新手链通过后，按 Inventory 分批迁移。每批保留修复记录、回归用例和素材来源。
