## HToolKits 2.0.0

HToolKits 2.0.0 是一次面向 Forge 1.12.2、Forge 1.20.1 和 NeoForge 1.21.1 的功能整理与模块化更新。请按 Minecraft / 加载器版本选择对应的一份 JAR 放入 `mods`，不要混装三种版本。

### 下载

| Minecraft | 加载器 | 文件 |
| --- | --- | --- |
| 1.12.2 | Forge | `HToolKits-forge-1.12.2-2.0.0.jar` |
| 1.20.1 | Forge | `HToolKits-forge-1.20.1-2.0.0.jar` |
| 1.21.1 | NeoForge | `HToolKits-neoforge-1.21.1-2.0.0.jar` |

### 主要更新

- **配置与模块化**：统一 Gamma、夜视、FreeLook、粒子控制、TabTPS、Xaero 和 AntiBoom 的模块生命周期与可选集成状态；保留原有命令和配置兼容性。
- **现代配置首页**：F8 首页改为深色渐变导航，支持中文/英文、全拼与简拼关键词搜索、分类卡片、滚动条和平滑滚动。分类调整为客户端 - 视觉、客户端 - 实用、客户端 - HUD、客户端 - 聊天、服务端 / 客户端、服务端和杂项；副标题显示设置入口数与功能数。
- **客户端视觉**：Gamma 首次配置默认值为 16；另有纯视觉夜视、去除迷雾、方块轮廓及动态 RGB、Iris/Oculus 夜视兼容、状态效果粒子隐藏和雨雪粒子隐藏。
- **客户端实用**：自动重连、Xaero 地图增强、指定文本屏蔽、脚下位置/群系/结构查询、容器悬停物品注册名 Ctrl+C 复制，以及地狱门加载期间保持物品栏的可选开关。
- **HUD 与聊天**：新增/整理 FPS、坐标和可选拔刀剑杀敌数/耀魂数 HUD；默认仅为 HToolKits 自己发送的聊天消息添加 `#00BFFF` 色 `[HToolKits]` 前缀。
- **TabTPS**：支持客户端估算与服务端实测，并可在 Tab、BossBar、ActionBar 中分别显示 TPS、MSPT、Ping、内存、CPU 和玩家数等模块。
- **AntiBoom**：保留爆炸、装饰实体、支撑方块、XYZ 区域及 NeoForge 风弹保护配置；服务端功能需要服务端安装，远程服务器仅安装客户端不会生效。
- **Forge 1.12.2**：保留 No Unicode 中文字体修复、旧版 FreeLook、粒子控制和对应命令/配置适配；旧版没有统一结构注册表时会明确显示结构未知，不伪造现代结构 ID。

### 常用命令

原版“统计信息”界面右上角新增搜索框，可按显示名称筛选当前页，切换页签保留关键词，清空后恢复完整列表；仅影响界面显示，不修改统计数据。

- `/htk ...`：打开/修改客户端设置。
- `/htkwhere`、`/hw`、`/htk where`：查询脚下坐标、群系和现代服务端提供的当前位置结构。
- `/htk chat prefix on|off`：切换聊天栏 `[HToolKits]` 前缀。
- `/htk gui portal on|off`：切换地狱门加载时保持物品栏。
- `/htk hud fps|coords|kills|souls <位置|off>`：设置 HUD 位置。
- `/htk reconnect ...`、`/htk filter ...`、`/htk particles ...`、`/htk outline ...`：分别配置自动重连、文本屏蔽、粒子和方块轮廓。

### 兼容性与限制

- YACL、Xaero World Map、Iris/Oculus、SlashBlade/Resharped 均为可选依赖；缺少可选 Mod 不会关闭无关功能。
- 现代结构查询需要服务端安装 HToolKits；纯客户端没有服务端结构数据时会显示未知。
- 结构名称不内置硬编码翻译表，优先使用当前语言资源；没有翻译时按注册名生成英文名称。
- AntiBoom 仅在服务端安装后保护对应服务器世界；单独安装客户端不能改变远程服务器规则。
- 地狱门物品栏保持默认关闭，需要在配置页或命令中启用；聊天前缀默认开启，仅标记 HToolKits 自己发送的聊天消息，可通过配置页或命令关闭。

### 验证状态

搜索追加通用全拼、首字母简拼和中英文混合匹配，使用随包离线读音表，不要求额外安装拼音库；逐字读音不提供词语级多音字消歧。聊天前缀仅添加到 HToolKits 自己发送的聊天消息，不影响玩家、服务器或其他 Mod 消息。Gamma 首次配置默认值调整为 16，已有配置值保留。

三个正式 JAR 使用 Java 8 / 17 / 21 分别构建；本地离线构建、JUnit 测试和静态产物检查通过后才准备发布。**没有启动 Minecraft 或服务器，构建通过不等于游戏内、服务器或整合包兼容性验收通过。**

### 来源与许可

JAR 内保留 `LICENSE`、`THIRD_PARTY_NOTICES.md` 和 `licenses/` 原文。AntiBoom 作者已于 2026-12-12 对用户明确授权“随便用”；该直接授权不等于标准 MIT/Apache/GPL 许可证。FreeLook 与 No Unicode 已由项目作者于 2026-12-13 确认为原创并持有相关权利。详情见本次标签中的 `THIRD_PARTY_NOTICES.md`，不应把整个分发包一概视为 MIT 授权。
