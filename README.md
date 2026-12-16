# HToolKits

## 功能列表及描述

HToolKits 是面向 Minecraft 客户端的 Gamma、夜视、FreeLook、TabTPS、地图增强和防爆工具集，当前维护 Forge 1.12.2、Forge 1.20.1 与 NeoForge 1.21.1 三个版本，统一版本号为 **2.0.0**。

| 功能 | Forge 1.12.2 | Forge 1.20.1 | NeoForge 1.21.1 | 描述 |
| --- | --- | --- | --- | --- |
| Gamma 调整 | ✅ | ✅ | ✅ | 客户端亮度调整，范围 `[-500, 500]`；实际效果受渲染流程和光影包影响。 |
| Gamma 修改配置模式 / 锁定 | ➖ | ✅ | ✅ | 运行时修改游戏 Gamma 选项并可定期恢复；旧命令名仍使用 `enhanced` / `lock`。 |
| 纯视觉夜视 | ✅ | ✅ | ✅ | 只修改本地视觉，不添加真实药水、状态图标或粒子。 |
| 去除迷雾 | ✅ | ✅ | ✅ | 默认关闭。`/htk nofog enabled on` 去除原版距离雾、下界雾和水下等环境雾，`/htk nofog enabled off` 恢复。现代版安装 YACL 后可在 F8 → 视觉设置 → 亮度与夜视中切换。不会增加区块加载距离，光影包自带的雾可能仍然可见。 |
| 方块选中轮廓颜色 | ✅ | ✅ | ✅ | 默认保留原版。`/htk outline color FF0000` 启用红色，`/htk outline color 00FFFF80` 设为半透明青色。末两位为不透明度（`00` 全透明，`FF` 不透明）。`/htk outline enabled off` 恢复原版，`on` 重新使用已保存的颜色。现代版安装 YACL 后可在 F8 → 视觉设置中开启并选色。 |
| Iris / Oculus 夜视兼容 | ➖ | 可选 Oculus | 可选 Iris | 对接支持 `nightVision` 的光影包；需要另外安装对应光影 Mod。 |
| 方块轮廓动态 RGB | ✅ | ✅ | ✅ | `/htk outline rgb on` 自动开启轮廓并每 6 秒循环一圈，保留选定的不透明度。`/htk outline rgb off` 恢复固定颜色。直接指定 `color` 也会退出动态模式。 |
| 指定状态效果粒子隐藏 | ✅ | ✅ | ✅ | 仅隐藏本地玩家的效果粒子，不移除效果本身。现代版 YACL 的 F8 → 粒子可全局或按 Mod 批量启用、禁用屏蔽，保存前可逐项调整。`/htk particles all on` 打开总开关并屏蔽所有已注册效果，`/htk particles all off` 清除当前已注册效果的屏蔽选择。仅临时暂停并保留选择用 `/htk particles enabled off`。 |
| FreeLook 自由视角 | ✅ | ✅ | ✅ | 默认 V 键切换独立镜头。F8 的 FreeLook 页面或 `/htk freelook collision on` 可禁用摄像机穿墙，遇墙时自动缩短距离。默认 `off`。 |
| 杂项：自动重连 | ✅ | ✅ | ✅ | 默认关闭。`/htk reconnect enabled on` 开启，`off` 关闭。`/htk reconnect attempts 3` 设置最大次数（-1 无限、0 不重试、上限 10000），`/htk reconnect delay 5` 设置每次等待秒数（1～86400）。默认 3 次、5 秒。现代版安装 YACL 后可在 F8 → 杂项设置。进入普通多人服务器后掉线才开始倒计时，返回服务器列表可取消，重新进服后重置次数。 |
| 杂项：拔刀剑 HUD | 可选 SlashBlade | 可选 Resharped | 可选 Resharped | `/htk hud kills top_left` 显示杀敌数，`/htk hud souls top_left` 显示耀魂数。与 FPS、坐标共用四角布局，同角自动分行。两项默认 `off`，现代版也可在 F8 → 杂项中设置。优先主手，其次副手，未持刀或未安装拔刀剑时隐藏。 |
| 杂项：隐藏雨雪 | ✅ | ✅ | ✅ | `/htk weather hide on` 隐藏客户端雨雪及落雨粒子，保留天气音效和世界天气。用 `off` 恢复。默认关闭。 |
| 杂项：FPS 和坐标 HUD | ✅ | ✅ | ✅ | 例如 `/htk hud fps top_left`、`/htk hud coords bottom_right`。两项独立选择 `top_left`（左上）、`top_right`（右上）、`bottom_left`（左下）、`bottom_right`（右下）或 `off`（默认）。同角自动分行，F1 同步隐藏，精简调试模式下隐藏方块坐标。现代版安装 YACL 后可在 F8 → 杂项设置 HUD 和雨雪。 |
| 杂项：指定文本屏蔽 | ✅ | ✅ | ✅ | 现代版安装 YACL 后可在 F8 → 杂项分别设置 ActionBar、主标题、副标题和聊天框。三版本均可用 `/htk filter <actionbar/title/subtitle/chat> <关键词>`。例如 `/htk filter chat 广告\|抽奖` 将替换聊天框规则，包含任一关键词就隐藏整条新消息，忽略大小写和颜色代码。留空或 `/htk filter chat clear` 清空该项。 |
| F8 配置入口 | 原生界面 | YACL / 原生界面 | YACL / 原生界面 | 现代版本安装 YACL 后使用图形配置，未安装时保留原生 FreeLook 配置页。 |
| YACL 图形配置 | ➖ | 可选 YACL v3 | 可选 YACL v3 | F8 首页提供拼音关键词搜索、分组卡片和鼠标滚轮平滑滚动；点击分类进入原有 YACL 设置页。入口涵盖视觉、TabTPS、FreeLook、AntiBoom、模块、地图、粒子和杂项。 |
| `/htk` 配置命令 | ✅ | ✅ | ✅ | 修改常用客户端设置、TabTPS、Gamma、夜视、地图和 FreeLook 参数；不要求 OP。 |
| 位置群系与结构查询 | 群系 | ✅ | ✅ | `/htkwhere`、`/hw` 或 `/htk where`，以脚下方块为坐标基准。群系和结构注册名显示为绿色，点击复制；名称使用语言资源，缺少翻译时由注册名生成英文，不内置结构名称表。现代版需服务端安装才能查询结构，纯客户端明确显示未知；1.12.2 无统一结构注册表，显示群系及结构未知提示。 |
| 复制物品注册名 | ✅ | ✅ | ✅ | 在物品栏或容器中悬停物品并按 Ctrl+C，将注册名复制到剪贴板。文本输入框聚焦时保留文本复制，不修改物品或容器。 |
| TabTPS 客户端估算 | ✅ | ✅ | ✅ | 仅客户端安装即可估算 TPS；无法取得服务端数据时显示相应的 `N/A`。 |
| TabTPS 服务端实测 | ✅ | ✅ | ✅ | 双端安装后提供 TPS、MSPT、堆内存和 CPU 等实测数据。 |
| Tab / BossBar / ActionBar 显示 | ✅ | ✅ | ✅ | 三种性能显示可分别开关，并标记客户端估算或服务端实测来源。 |
| Xaero 大地图增强 | 可选 | 可选 | 可选 | 支持地图地形与路径点双击传送目标识别；需另外安装 Xaero World Map，不绕过服务器权限。 |
| Xaero 传送不可用提示音 | ✅ | ✅ | ✅ | `/htk map sound minecraft:ui.button.click` 设置本地提示音，支持已注册的 Mod 音效和 Tab 补全。使用 `off` 静音、`default` 恢复默认。现代版安装 YACL 后可在 F8 → 地图中选择。 |
| No Unicode 中文字体修复 | ✅ | ➖ | ➖ | 仅 Forge 1.12.2；中文保持正常回退，英文和数字不被强制使用 Unicode 字体，手动选项仍有效。 |
| AntiBoom 爆炸保护 | ✅ | ✅ | ✅ | 服务端保护爆炸、装饰实体和 XYZ 区域；仅客户端安装对远程服务器无效。 |
| AntiBoom 风弹保护 | ➖ | ➖ | ✅ | 仅 NeoForge 1.21.1 有风弹实体，旧版保留兼容配置但没有对应实体。 |

Gamma、夜视、粒子隐藏、FreeLook 和 Xaero 增强主要在客户端运行；TabTPS 与 AntiBoom 可按功能选择单端或双端安装。编译、单元测试和静态产物审计不代替实际游戏、服务器和整合包验收。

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
