# 碧桃山设计资料

打开这些网页时，从仓库根目录执行以下命令。服务只监听本机，按 Ctrl+C 停止。

    python -m http.server 8000 --bind 127.0.0.1 --directory ClientNext

| 文件 | 用途 |
| --- | --- |
| [人物设定](Concepts/Characters.png) · [出生区目标](Concepts/Spawn.png) | 少侠的棕色衣装、碧桃的紫纱与花饰、比例、材质和明暗关系。当前试玩仍使用简模。 |
| [地图](../Unity/Assets/Resources/Mountain.png) · [技能及功能图标](Concepts/Skill-Menu-Icons.png) | 运行时地图与原始图标稿。HUD 成品图集在 Unity 的 Resources 目录。 |
| [场景及角色对照](Studies/bitao-art-compare.html) | 原图和重绘概念图之间可拖动分隔线。 |
| [投影与通行格研究](Studies/bitao-projection.html) | 查地标及投影视角。实际通行规则见 Level.cs 与导出的 Bitao.txt。 |
| [操作区前后对照](Studies/jianghu-ui.html) · [新版布局与热区](Studies/jianghu-layout.html) | 功能菜单、方向盘与八个快捷键的设计样稿。样稿中的首充等入口没有在试玩中启用。 |
| [视距与清晰度对照](../Docs/Camera/index.html) | 对照 0.1 和 0.2 的同场景截图，包含近景、标准、远景三档。 |
| [原版地图](Legacy/bitao-original.png) · [六职业](Legacy/cast-six.png) · [NPC](Legacy/cast-npc.png) | 仓库内原素材的离线复原，用于对照原地图、服装和角色轮廓。 |
| [原界面热区](HUD/oldhit.png) · [优化后热区](HUD/hit.png) | 静态界面及命中区域参考。 |
| [早期探索](Exploration/) | 备选造型和场景构图。以美术规范、正式概念稿和当前代码为准。 |

## 复现原素材参考和界面图集

这些步骤均为可选项，结果写入已忽略的 Build 目录。请在 ClientNext 目录下执行。需要完整旧仓库、Python、Playwright 和 Chromium。使用自有 Chromium 时设置 CHROMIUM 环境变量。

    python Tools/legacy_scene.py
    node Tools/legacy_frames.cjs
    node Tools/hud_atlas.cjs

首两条读取仓库中的旧场景、人物配置和图形资源，输出到 Build/Legacy。原始素材 800 的第 10 个片段未匹配，脚本会报告并跳过该片段。该导出只供视觉比对。实际碰撞和人物落点使用 Tools/export.py 输出的数据。

第三条从新版布局样稿生成 Build/HUD/Hud.png。比较后再决定是否更新 Unity 资源。字体、Chromium 版本和渲染后端会影响位图结果。既有参考素材及图标的发行授权须由项目方在正式发行前确认。
