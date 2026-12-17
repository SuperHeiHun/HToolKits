# HToolKits

## 功能列表及描述

HToolKits 是面向 Minecraft 客户端和服务端的工具集，当前维护 Forge 1.12.2、Forge 1.20.1 与 NeoForge 1.21.1 三个版本，统一版本号为 **2.0.0**。

### 客户端 - 视觉

| 功能 | Forge 1.12.2 | Forge 1.20.1 | NeoForge 1.21.1 | 描述 |
| --- | --- | --- | --- | --- |
| 亮度与夜视 | ✅ | ✅ | ✅ | Gamma 范围 `[-500, 500]`；纯视觉夜视不添加真实药水、状态图标或粒子。现代版支持修改配置模式与锁定。实际效果受渲染流程和光影包影响。 |
| FreeLook 自由视角 | ✅ | ✅ | ✅ | 默认 V 键切换独立镜头。可设置摄像机碰撞、距离与灵敏度；遇墙时自动缩短距离。 |
| 去除迷雾 | ✅ | ✅ | ✅ | 默认关闭。`/htk nofog enabled on|off` 切换原版距离雾、下界雾和水下等环境雾；不增加区块加载距离，光影包自带的雾可能仍然可见。 |
| 方块选中轮廓 | ✅ | ✅ | ✅ | 默认保留原版。`/htk outline color FF0000` 设置颜色；支持 `RRGGBB` / `RRGGBBAA` 不透明度及 `/htk outline rgb on|off` 动态 RGB。 |
| Iris / Oculus 夜视兼容 | ➖ | 可选 Oculus | 可选 Iris | 对接支持 `nightVision` 的光影包；需另外安装对应光影 Mod。 |
| 粒子 - 药水效果 | ✅ | ✅ | ✅ | 可隐藏本地玩家指定状态效果粒子，不移除效果本身。现代版 YACL 支持全局、按 Mod 批量或逐项设置；命令 `/htk particles all on|off`。 |
| 粒子 - 雨雪 | ✅ | ✅ | ✅ | `/htk weather hide on|off` 隐藏客户端雨雪及落雨粒子，保留天气音效和世界天气。默认关闭。 |

### 客户端 - 实用

| 功能 | Forge 1.12.2 | Forge 1.20.1 | NeoForge 1.21.1 | 描述 |
| --- | --- | --- | --- | --- |
| 自动重连 | ✅ | ✅ | ✅ | 默认关闭；可设置次数（-1 无限、0 不重试）和间隔秒数。普通多人服务器掉线后开始倒计时，返回服务器列表可取消。 |
| 地图 | 可选 | 可选 | 可选 | Xaero World Map 双击传送目标识别，不绕过服务器权限；可设置传送安全模式及不可用提示音。需另外安装 Xaero World Map。 |
| 指定文本屏蔽 | ✅ | ✅ | ✅ | `/htk filter <actionbar/title/subtitle/chat> <关键词>`，包含任一关键词即隐藏整条消息，忽略大小写和颜色代码；关键词以 `|` 分隔，`clear` 清空。 |
| 位置群系与结构查询 | 群系 | ✅ | ✅ | `/htkwhere`、`/hw` 或 `/htk where`，查询脚下方块坐标、群系和当前位置结构。注册名绿色且点击可复制；名称使用语言资源，缺少翻译时由注册名生成英文。现代版需服务端安装；1.12.2 无统一结构注册表，明确显示结构未知。 |
| 复制物品注册名 | ✅ | ✅ | ✅ | 在物品栏或容器内悬停物品并按 Ctrl+C。文本输入框聚焦时保留原生复制行为。 |
| 统计信息搜索 | ✅ | ✅ | ✅ | 原版统计信息右上角增加搜索框，按当前语言显示名称筛选常规、物品/方块和实体统计；切换页签保留关键词，清空恢复完整列表。不修改玩家统计数据。 |
| GUI - 地狱门物品栏 | ✅ | ✅ | ✅ | 可选允许在地狱门传送加载期间保持已打开的物品栏；默认关闭。可在 `/htk gui portal on|off` 或对应配置中切换。 |

### 客户端 - HUD

| 功能 | Forge 1.12.2 | Forge 1.20.1 | NeoForge 1.21.1 | 描述 |
| --- | --- | --- | --- | --- |
| FPS 与坐标 | ✅ | ✅ | ✅ | `/htk hud fps|coords <位置|off>` 设置四角位置；同角自动分行，F1 同步隐藏，精简调试模式下隐藏方块坐标。 |
| 拔刀剑 HUD | 可选 SlashBlade | 可选 Resharped | 可选 Resharped | `/htk hud kills|souls <位置|off>` 显示杀敌数和耀魂数；优先主手，其次副手，未持刀或未安装依赖时隐藏。 |

### 客户端 - 聊天

| 功能 | Forge 1.12.2 | Forge 1.20.1 | NeoForge 1.21.1 | 描述 |
| --- | --- | --- | --- | --- |
| 聊天栏前缀 | ✅ | ✅ | ✅ | 默认开启，仅为 HToolKits 自己发送到聊天栏的消息添加 `[HToolKits]` 前缀；支持开关 `/htk chat prefix on|off`。现代版使用 `#00BFFF`；当消息包含换行时，前缀单独占一行。1.12.2 使用最接近的原版青色文本色。 |

### 服务端 / 客户端

| 功能 | Forge 1.12.2 | Forge 1.20.1 | NeoForge 1.21.1 | 描述 |
| --- | --- | --- | --- | --- |
| TabTPS 客户端估算 | ✅ | ✅ | ✅ | 仅客户端安装即可估算 TPS；无法取得服务端数据时显示相应的 `N/A`。 |
| TabTPS 服务端实测 | ✅ | ✅ | ✅ | 双端安装后提供 TPS、MSPT、堆内存和 CPU 等实测数据。 |
| Tab / BossBar / ActionBar | ✅ | ✅ | ✅ | 三种性能显示可分别开关，并标记客户端估算或服务端实测来源。 |

### 服务端

| 功能 | Forge 1.12.2 | Forge 1.20.1 | NeoForge 1.21.1 | 描述 |
| --- | --- | --- | --- | --- |
| AntiBoom 爆炸保护 | ✅ | ✅ | ✅ | 保护爆炸、装饰实体和 XYZ 区域；仅客户端安装对远程服务器无效。 |
| AntiBoom 风弹保护 | ➖ | ➖ | ✅ | 仅 NeoForge 1.21.1 有风弹实体，旧版保留兼容配置但没有对应实体。 |

### 杂项

| 功能 | Forge 1.12.2 | Forge 1.20.1 | NeoForge 1.21.1 | 描述 |
| --- | --- | --- | --- | --- |
| 模块与集成 | ✅ | ✅ | ✅ | 显示内建模块、可选集成及扩展状态；模块状态入口为只读，不伪装热卸载。 |
| F8 配置入口 | 原生界面 | YACL / 原生界面 | YACL / 原生界面 | 安装可选 YACL v3 后使用图形配置；F8 首页提供拼音搜索、分组卡片与平滑滚动。 |
| `/htk` 配置命令 | ✅ | ✅ | ✅ | 可调整常用客户端设置、TabTPS、Gamma、夜视、地图、聊天前缀及地狱门 GUI；不要求 OP。 |
| No Unicode 中文字体修复 | ✅ | ➖ | ➖ | 仅 Forge 1.12.2；中文保持正常回退，英文和数字不被强制使用 Unicode 字体，手动选项仍有效。 |

统计信息及配置主页搜索支持通用汉字全拼、首字母简拼和中英文混合输入，例如 `zuanshigao`、`zsg`、`钻shi镐`。使用随包离线读音表，无需额外依赖；逐字读音不提供词语级多音字消歧，未收录字符仍可按原文搜索。

聊天前缀仅在 HToolKits 自己发送聊天消息时添加；玩家聊天、服务器消息、其他 Mod 消息和状态栏提示不受影响。切换开关不改写聊天历史、签名或文本屏蔽规则。

编译、单元测试和静态产物审计不代替实际游戏、服务器和整合包验收。

## 项目架构

```text
HToolKits/
├─ build.ps1                         # PowerShell 统一构建入口
├─ gradlew / gradlew.bat             # Forge 1.20.1 / NeoForge 共用 Gradle 8.8
├─ gradle/wrapper/                    # Gradle 8.8 Wrapper
├─ targets/
│  ├─ shared/src/main/               # 新版共用逻辑、资源与 Java 兼容核心
│  │  ├─ module/                     # 内建模块生命周期与运行态门控
│  │  ├─ integration/                # Loader-neutral 可选集成状态模型
│  │  └─ extension/                  # 实验性 Extension SPI（非稳定 SDK）
│  ├─ forge-1.12.2/
│  │  ├─ src/main/                   # 旧版 Forge 适配、No Unicode 与资源
│  │  ├─ src/test/                   # Java 8 / JUnit 4 测试
│  │  ├─ gradle/wrapper/              # 独立 Gradle 4.9 Wrapper
│  │  └─ build/libs/                  # Forge 1.12.2 生产 JAR
│  ├─ forge-1.20.1/
│  │  ├─ src/main/                   # Forge 适配、Mixin 与现代客户端功能
│  │  ├─ src/test/                   # JUnit 5 与字节码静态审计
│  │  └─ build/libs/                  # Forge 1.20.1 生产 JAR
│  └─ neoforge-1.21.1/
│     ├─ src/main/                   # NeoForge 适配与 Mixin
│     ├─ src/test/                   # JUnit 5 与字节码静态审计
│     └─ build/libs/                  # NeoForge 1.21.1 生产 JAR
├─ .github/
│  ├─ workflows/build.yml             # 三版本构建、测试和产物审计
│  ├─ workflows/release.yml           # 手动触发的构建后 Release 流程
│  └─ scripts/                        # CI 代理清理、产物校验与测试脚本
├─ LICENSE                            # 项目根许可证
├─ THIRD_PARTY_NOTICES.md             # 来源、许可证与分发注意事项
└─ licenses/                          # 随包保留的许可证原文与索引
```

三个 target 是相互独立的 Gradle 工程，避免旧版 Gradle 4.9 与现代版 Gradle 8.8、Java 8/17/21 之间的兼容性冲突。`targets/shared/` 只存放可跨加载器复用的逻辑和资源；加载器事件、Mixin、通信和游戏 API 适配留在对应 target。生产 JAR 会复制到被忽略的根目录 `output/`，本地 `MEMORY.md` 和推送/发布辅助脚本不会进入仓库或 JAR。

内建功能由 Module Manager 以最小 adapter 逐步接管：Gamma、夜视、粒子、FreeLook 和 TabTPS 使用运行态 gate；Xaero、AntiBoom 与旧版 No Unicode 保留 `STARTUP_ONLY` 语义，不伪造热卸载，AntiBoom 初始化失败按保护关键策略 fail-fast。Phase 5 的 Integration Manager 只负责 Loader-owned 的可选 Mod presence/version/state/message，不加载第三方 API 类或改变既有 Mixin/反射边界。Phase 6 的 Extension SPI 仅允许普通 Forge/NeoForge Mod 通过 `ExtensionRuntime.register` 接入，禁止任意 JAR 加载，也不提供安全沙箱；接口仍是实验性、非稳定 SDK。详见 [`EXTENSION_SPI.md`](docs/architecture/EXTENSION_SPI.md)。

## 构建说明

### 本地构建

环境要求：

| Target | Minecraft / 加载器 | Java | Gradle |
| --- | --- | --- | --- |
| `forge-1.12.2` | Forge 14.23.5.2860 | 8 | 4.9 |
| `forge-1.20.1` | Forge 47.4.0 | 17 | 8.8 |
| `neoforge-1.21.1` | NeoForge 21.1.265 | 21 | 8.8 |

Windows PowerShell：

```powershell
# 默认构建 Forge 1.20.1，并执行其编译、测试和打包任务
.\build.ps1

# 依次构建全部版本；不启动 Minecraft、服务器或 Attach
.\build.ps1 -Target all -Tasks @('build', '--max-workers=1')

# 构建单个版本
.\build.ps1 -Target forge-1.12.2
.\build.ps1 -Target forge-1.20.1
.\build.ps1 -Target neoforge-1.21.1
```

本地脚本会按项目约定通过 HTTP 代理 `127.0.0.1:9090` 下载依赖，并在退出时恢复环境变量。构建完成后，正式 JAR 位于对应的 `targets/<target>/build/libs/` 和根目录 `output/`；`assemble` / `build` 才会复制正式 JAR，`test` / `compileJava` 不会复制。

### GitHub Actions

- [`Build`](.github/workflows/build.yml) 在 `main` 推送、Pull Request 和手动触发时运行，使用 Ubuntu runner 和 Java 8/17/21 矩阵分别构建三个 target。
- CI 会先删除工作区中仅供本地使用的 Gradle 代理属性，再下载 Wrapper 和依赖；不会使用 `127.0.0.1:9090`，不会启动游戏、服务器或执行真实 Attach。
- CI 执行 `build`、JUnit 测试和生产 JAR 审计，校验版本、Java 字节码级别、许可证原文、测试报告、`output/` 与 `build/libs/` 一致性，并拒绝测试类、第三方实现、嵌套 JAR 和本地私有文件混入。
- 每个 target 上传正式 JAR 和测试报告到 Actions Artifacts；SHA-256 仅在检查日志中显示。构建流程本身不会自动创建标签或 Release。

独立示例扩展位于 `examples/htoolkits-example-extension/`，不属于根构建流程，也不会进入正式 JAR。其离线构建需要本机缓存 ForgeGradle 及其传递依赖；缺少缓存时应在联网环境单独构建，不要把示例依赖加入生产 target。

### Actions 发布 Release

在 GitHub 仓库的 **Actions → Release → Run workflow** 中选择 `main`，填写当前版本对应的标签 `v2.0.0`。正式发布时将 `draft` 设为 `false`；需要先审阅资产时保持草稿，预发布版本可开启 `prerelease`。

Release 工作流会依次验证标签和版本、确认标签及 Release 不会覆盖其他提交、调用三版本 Build 工作流、重新校验三个 JAR，然后发布：

```text
HToolKits-forge-1.12.2-2.0.0.jar
HToolKits-forge-1.20.1-2.0.0.jar
HToolKits-neoforge-1.21.1-2.0.0.jar
```

Release 只会使用本次 Actions 运行产生并再次校验的资产，不读取本机 `output/`。AntiBoom 已取得作者直接授权；用户于 2026-12-13 确认 FreeLook 与 No Unicode 为其原创并持有相关权利。自动化构建通过不代表完成游戏内验收或取得所有第三方授权。

## 致谢

本项目保留来源、版权、许可证和免责声明；以下项目只在表中所述范围内使用，根目录 MIT 许可证不会替第三方补充授权。

- [TabTPS](https://github.com/jpenilla/TabTPS)：统计工具与相关功能适配，保留 MIT 许可证、Jason Penilla 及继承的 Paper 工具作者署名。
- FreeLook：用户于 2026-12-13 确认 HToolKits 三个普通 target 的实现为其原创并持有相关权利；不改编自曾提供的本地 FreeLook 项目。该项目的 MIT / `com.example` 元数据只保留为历史记录，不适用于 HToolKits 实现。
- [AntiBoom](https://github.com/Minecraft-InCraftTime-Server/antiboom)：爆炸保护规则和默认配置文本的参考来源；参考仓库没有标准 LICENSE，但 2026-12-12 已取得作者对用户“随便用”的直接授权。保留来源和作者信息，不将该私信授权改写成 MIT 或其他标准开源许可证。
- No Unicode：用户于 2026-12-13 确认 HToolKits Forge 1.12.2 字体修复实现为其原创并持有相关权利；不改编自曾提供的本地 No Unicode 项目。
- [YetAnotherConfigLib](https://github.com/isXander/YetAnotherConfigLib)：现代版本的可选配置 API，参考版本为 LGPL-3.0-or-later，不内嵌实现。
- [Iris](https://github.com/IrisShaders/Iris) / [Oculus](https://github.com/Asek3/Oculus)：可选夜视接口兼容，参考版本为 LGPL-3.0-only，不内嵌实现或光影资源。
- [Xaero's World Map](https://modrinth.com/mod/xaeros-world-map)：可选地图接口兼容；参考现代版本为 All Rights Reserved，不内嵌其实现。

完整来源版本、许可证原文、作者授权记录和仍待确认事项见 [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) 与 [`licenses/README.md`](licenses/README.md)。
