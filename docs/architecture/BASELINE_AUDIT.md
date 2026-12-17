# HToolKits 基线审计

> 审计日期：2026-12-12
>
> 审计基线：`main` / `ee4251d53a1211b363a83edd49646243e2d580dc`
>
> 范围：当前仓库中的三个普通 Mod Target、`targets/shared`、测试、CI、构建和现有生产产物。
> 结论性质：源码/配置/归档静态检查及现存 JUnit XML 核对；**不是 Minecraft、服务器、Mixin 实际启动或游戏内验收**。

## 1. 审计方法与工作区状态

- 检查了三个 Gradle 工程、共享源码、Java 测试/开发 smoke 源、资源、Mixin/coremod 注册、配置、命令、按键、网络协议、CI 工作流、产物校验脚本、许可证索引和三个正式 JAR。
- 读取已有三个 Target 的 JUnit XML；**没有重新运行 Java/JUnit 测试**。另外运行现有 `.github/scripts/test_*.py`，29 项通过。
- 只读核验 ZIP/JAR、版本、字节码、校验和及资源；未运行 Gradle 构建，未改动生产 JAR、配置、版本、Mixin 或 Gradle 文件；未启动 Minecraft/服务器、未执行游戏 smoke 或 Attach。
- 当前分支为 `main`，HEAD 与 `origin/main` 同步于上述提交。审计开始时工作区有一项既存本地修改：`.gitignore` 增加 `/Local`。本审计保留该修改，不暂存、不提交；`Local/Prompt.md` 因此不会进入提交。`MEMORY.md` 和 `publish.ps1` 继续本地忽略。
- 审计开始前不存在 `docs/architecture/`；本报告、迁移计划和架构建议是 Phase 0 唯一新增的仓库文件。
- 公开 `v1.0.2` Release 的目标提交为 `9a42343ada182799d3ca39f6d94a7c1bf27e4156`，早于当前 `ee4251d` 的 AntiBoom 授权说明文档更新。该 Release 未被本轮修改。

## 2. Target、工具链与构建边界

| Target | Minecraft / Loader | Java class 上限 | 构建插件与映射 | Wrapper 实况 |
| --- | --- | ---: | --- | --- |
| `targets/forge-1.12.2` | 1.12.2 / Forge 14.23.5.2860 | 52（Java 8） | ForgeGradle 3.0.197；`snapshot_20171003-1.12` | 目标目录内独立 Gradle 4.9 Wrapper |
| `targets/forge-1.20.1` | 1.20.1 / Forge 47.4.0 | 61（Java 17） | ForgeGradle 6.0.54；官方 Mojang mappings；MixinGradle 0.7.38 | 使用仓库根目录 Gradle 8.8 Wrapper |
| `targets/neoforge-1.21.1` | 1.21.1 / NeoForge 21.1.265 | 65（Java 21） | ModDevGradle 2.0.148；Mojang 名称 | 使用仓库根目录 Gradle 8.8 Wrapper |

三套是独立 Gradle project（各自 `settings.gradle`），但目前**并非每个 Target 都有自己的 Wrapper**：现代两套共用根 `gradlew`；旧版使用 `targets/forge-1.12.2/gradlew`。这与新任务文档中“保留各自 Wrapper”的文字存在结构差异，Phase 0 未新增 Wrapper，也不建议仅为符合目录示例而改变既有 CI/构建入口；若之后确需三个 Wrapper，应先明确其兼容性和维护决策。

根 `build.ps1` 顺序委派至各 Target 的脚本。Target 脚本选择 Java 8/17/21 并处理本地代理环境；Forge 1.12.2 `jar` 经 `reobfJar` 后由 `copyReleaseJar` 汇总，现代 Forge 等待 `reobfJar`，NeoForge 复制其 production JAR。仅 `assemble`/`build` 汇总至被忽略的根 `output/`；smoke source set 与生产 JAR 分离。

Forge 1.12.2 的共享源码采用显式 `include` 白名单，避免误编译现代 Minecraft/YACL 类型；Forge 1.20.1 和 NeoForge 将 `targets/shared/src/main/java` 与共享资源加入各自 main source set。NeoForge 的测试 source set 只选入需要的共享/Forge 合约和一个 NeoForge AntiBoom wiring 测试，而不是复制整套 Forge 工程。

## 3. 源码、资源和测试盘点

| 路径 | 当前跟踪 Java 文件 | 实际职责概览 |
| --- | ---: | --- |
| `targets/shared/src/main/java` | 51 | 可复用领域逻辑、部分 Minecraft 客户端 frontend、命令、Mixin、YACL screen 和配置草稿 |
| `targets/forge-1.12.2/src/main/java` | 23 | 旧版入口、客户端/服务端适配、coremod/ASM 变换器、旧版 GUI 和遥测 |
| `targets/forge-1.20.1/src/main/java` | 15 | Forge 入口、事件、配置、Mixin、遥测和 AntiBoom runtime |
| `targets/neoforge-1.21.1/src/main/java` | 15 | NeoForge 入口、事件、配置、Mixin、payload 遥测和 AntiBoom runtime |
| 三 Target 合计 | **104** | 不含测试、测试 fixture 和 smoke source |

仓库另有 49 个跟踪测试 Java 文件（shared 6、Forge 1.12.2 为 13、Forge 1.20.1 为 29、NeoForge 单独 1 个），以及 Forge 1.20.1 一个开发用 `src/smoke` 文件。资源含 `assets/htoolkits/lang/` 双语文件（1.12.2 `.lang`，现代 JSON）、三个 Target 元数据、`pack.mcmeta` 和两份现代 Mixin JSON。现代中英文资源均为 108 个相同键；1.12.2 中英文资源为 20 个相同键。

### 3.1 现有类与功能边界

| 功能/子系统 | 可复用实现与测试焦点 | Target 专属接线 |
| --- | --- | --- |
| Gamma / 夜视 | `client/GammaValues`、`ClientState`、`EnhancedGammaController`、`GammaLockTimer`、`ShaderNightVision`、`ClientCommands` | 1.12.2 `LegacyState`/`LegacyCommand`/`LegacyTransformer`；现代 `ClientConfig`、`LightTextureMixin`、`FogRendererMixin`、`OptionInstanceAccessor`；Iris/Oculus 字符串目标 Mixin |
| 粒子隐藏 | `particles/EffectParticleSettings`、`EffectParticleFilter` | Target 注册表枚举和 `EffectParticlesClient`；现代 `EffectParticlesMixin`；旧版 `EffectParticleTransformer`；仅影响本地玩家标准状态粒子路径 |
| FreeLook | `freelook/FreeLookController`、`FreeLookSettings`、`FreeLookKeyLatch` | 现代 `FreeLookClient` 与 Camera/Mouse/Options mixins；旧版 `LegacyFreeLook`、原生 screen、`FreeLookTransformer` |
| TabTPS | `MetricsSample`、`MetricsWire`、`RollingAverage`、`TickTimes`、`ClientMetrics`、`ServerMetrics`、`TpsSettings`、`TpsFormatter`、`TelemetryInbox` | Forge `ForgeTelemetry` / NeoForge `NeoTelemetry`；旧版 `LegacyTelemetry`；各自客户端 footer/time hook 和旧版变换器 |
| Xaero | `compat/xaero/DoubleClickTracker`、`XaeroMapClicks`、`XaeroMapAccess` | 现代 `XaeroMapMixin`；旧版 `XaeroMapTransformer`；全部通过可选依赖的延迟接口/原生菜单路径 |
| AntiBoom | `ProtectionMode`、`RegionProtectionRule`、`ExplosionSettings`、`AntiBoomYaml`、`AntiBoomStore`、`AntiBoomDraft` | Forge/NeoForge `AntiBoomServer` event handlers；Forge 1.12.2 `AntiBoomHook`/`AntiBoomTransformer` |
| No Unicode | — | 只在 1.12.2：`UnicodePolicy`、`LanguageManagerTransformer`，由现有 `LegacyLoadingPlugin` 客户端注册 |
| YACL 配置入口 | `ClientConfigDraft`、`OptionalConfigScreens`、`YaclConfigScreen` | 两个现代 Target 分别注册 Loader config screen factory；1.12.2 使用原生 FreeLook 页面，无 YACL |

`targets/shared` 是共享 source directory，不等价于完整隔离的“纯 Java core”：其中 FreeLook/controller、Gamma 数值、TabTPS wire/model、粒子设置、AntiBoom 规则、Xaero 追踪器等领域对象大多可脱离 Loader；但 `client/*`、`MinecraftText`、Mixin、YACL screen 等直接链接 Minecraft 或可选 API。旧版通过白名单仅复用 Java 8 可编译片段，并由 Target adapter 实现不同游戏 API。不能把整个 shared 源码目录原样编译到旧 Target。

## 4. 当前可见行为合约

### 按键

| 按键 | 行为 | 支持范围 |
| --- | --- | --- |
| G | Gamma 开关 | 三 Target |
| N | 纯视觉夜视开关 | 三 Target |
| V | FreeLook 开关 | 三 Target |
| F8 | FreeLook 配置页；现代版有 YACL 时可走 YACL，否则原生页面 | 三 Target |

### 命令

- 客户端 `/gamma`：数值、`on|off|toggle|status`；现代版另外 `enhanced [on|off|toggle]`、`lock [on|off|toggle]`。1.12.2 不支持 enhanced/lock。
- 客户端 `/nightvision [on|off|toggle|status]`；现代和旧版裸命令行为沿用各自注册实现。
- `/htk`：`gamma`、`nightvision`、`map`、`freelook`、`tabtps`、`particles` 配置；粒子支持 `list` 和动态注册 ID。旧版 `/htk` 实现 `IClientCommand` 且不要求权限。
- 客户端 `/tabtps tab|bossbar|actionbar on|off`。
- 服务端 TabTPS 查询包括 `/tabtps [status|reload]`、`/htktps [status|reload]`、`/tickinfo`、`/mspt`、`/memory`、`/mem`、`/ram`、`/ping`、`/ping <player>`、`/pingall`；`reload` 为 OP level 2。是否开放遥测、operator-only、CPU/memory 是否共享由服务端配置决定，客户端没有更改服务端策略的数据包。
- `/antiboom reload` 保留在三个 Target 的服务端侧，按当前实现检查服务端权限。

### 配置路径与持久化责任

| 配置 | 现有路径 | 现有实现/默认关键字段 |
| --- | --- | --- |
| Gamma / 夜视 / 地图 | 现代 `config/gamma-client.toml`；旧版 `config/gamma.cfg` | Forge `ForgeConfigSpec` / NeoForge `ModConfigSpec` 对应 modern；旧版 Forge `Configuration`。Gamma enabled 默认 false、value 16；夜视默认 false；地图 safemode 默认 true。旧版不包含 enhanced/lock。 |
| TabTPS client | `config/htoolkits-tabtps-client.properties` | 三种显示默认关闭；默认模块/分隔符/颜色由 `TpsSettings` 补齐；`source.enabled` 默认 true；未知属性通过快照/应用保留。 |
| TabTPS server | `config/htoolkits-tabtps-server.properties` | `enabled=true`、`operatorOnly=false`、`shareMemory=true`、`shareCpu=true`；损坏文件的 runtime fallback 会关闭推送、限 OP 并隐藏私有指标。 |
| FreeLook | `config/htoolkits-freelook.properties` | `enabled=true`、`cameraDistance=4`、`sensitivity=1`；范围 0.5–16 / 0.05–5；存储由共享 `FreeLookSettings` 管理。 |
| Particle Control | `config/htoolkits-effect-particles.properties` | 全局 enabled 默认 true，但隐藏 ID 集合默认空；效果以注册 ID 储存，未知/卸载 Mod ID 可保留。 |
| AntiBoom | `config/antiboom.yml` | 默认配置源在 `AntiBoomStore.DEFAULT_CONFIG`；存储由独立 YAML 子集 parser、snapshot 和原子写入管理。 |
| YACL UI | **无新配置文件** | GUI 通过现存 Store/Config 写入，不把 YACL 设为运行依赖。 |

目前没有集中式 `ConfigManager`、统一 Schema/Registry/Migration 层；各 store 的容错、未知键处理、原子落盘和 draft 行为并不完全一致。因此 Phase 2 应先建立访问抽象再复用现存后端，不能将配置迁入新路径或统一改写格式。

## 5. 网络、Mixin 与可选集成

### TabTPS 协议

| Target | 自定义通道/类型 | 协议 |
| --- | --- | --- |
| Forge 1.12.2 | `htk_tabtps_v1` | SimpleNetworkWrapper，server -> client |
| Forge 1.20.1 | `htoolkits:tabtps_v1` | Forge SimpleChannel，protocol string `1`，接收侧允许缺席 peer |
| NeoForge 1.21.1 | `htoolkits:tabtps_v1` | CustomPayload，registrar `1`，optional play-to-client |

三者共享 `MetricsWire.VERSION=1` / `LENGTH=148` 固定长度数据：4 个 TPS double、3 个窗口的 MSPT average/min/max、heap used/committed/max、CPU、players/maxPlayers。收包先校验长度和版本，并通过 `TelemetryInbox` 绑定当前网络连接，旧连接数据不会覆盖新连接状态。此协议、通道名、顺序和隐私语义为硬兼容边界。

### Mixin/coremod 注册

- Forge 1.20.1：`htoolkits.mixins.json` 注册 11 个 client mixins（粒子、Iris、Xaero、TabTPS 两项、OptionInstance access、FreeLook 三项、LightTexture、FogRenderer），refmap `htoolkits.refmap.json`。配置 required，默认 injector require=1；个别可选集成 mixin 自身采用字符串目标/`@Pseudo`/`require=0`。
- NeoForge 1.21.1：`htoolkits.neoforge.mixins.json` 同样是 11 个 client mixins，Java 21/Mojang 名称，不生成 Forge SRG refmap。
- Forge 1.12.2：`LegacyLoadingPlugin` 是唯一 coremod 入口。客户端加载 Gamma/TabTPS/Xaero `LegacyTransformer`、Unicode、FreeLook、粒子和 AntiBoom 变换器；专用服务器列表只包含既有通用 transformer 与 AntiBoom transformer。变换器会核对目标名称/描述符/命中数，未知结构可能显式拒绝启动；Mixin/coremod 注入不是可安全热卸载功能。

### 可选依赖

- `xaeroworldmap`：三个版本元数据均为 optional；旧版仅 `after:xaeroworldmap`。桥接不可用时应隔离地图增强，不影响其他功能。
- `yet_another_config_lib_v3`：两个现代 Target optional、client-only，`compileOnly`/`transitive=false`；1.12.2 无依赖。
- Forge 1.20.1 `oculus` optional client；NeoForge 1.21.1 `iris` optional client。仅以字符串目标 Mixin 接入 uniform，不打包第三方实现。

当前已有可选依赖 presence gate 和若干局部异常隔离，但没有可枚举所有 Integration 的统一 manager/status API。

## 6. 生命周期/模块/扩展基线

全仓 Java 源检索未发现 `ModuleManager`、`ModuleDescriptor`、`ConfigManager`、`ConfigRegistry`、`IntegrationManager`、通用 `EventBridge` 或 `HtkExtension`/扩展 Registry。现有生命周期分散于 `GammaMod`/`GammaLegacyMod` 构造器、Loader event subscribers、`LegacyLoadingPlugin`、Mixin 和静态服务对象；功能通过原生事件直接接线，并未实现统一模块状态机、模块依赖解析、可卸载事件注册或外部扩展 SPI。YACL 的 `ClientConfigDraft` 是现代视觉/TabTPS 的局部草稿，不是通用配置中心。

这意味着架构升级应先添加薄层并平行验证；不能假设现在已有模块启停、统一依赖注册、运行时热卸载或可复用扩展 API。

## 7. CI、测试和产物检查结果

### CI 结构

- `.github/workflows/build.yml`：main push、PR、手动和 `workflow_call`；Java 8/17/21 矩阵；Actions 以固定 SHA 引用；先跑 Python 静态审计测试，清理 runner checkout 内本地 proxy properties，再执行目标 `build`、JAR 审计并上传 JAR/checksum 和测试报告。
- `.github/workflows/release.yml`：仅 main 手动触发；验证标签与三个 Gradle 版本、拒绝同名 Release/异提交标签；调用 Build workflow；只下载本次运行资产并复审六件资产后才创建/发布 Release。
- Python 校验器覆盖 Mod/manifest/version、字节码上限、许可证/Notice、JAR 和 output 一致性、JUnit 结果及私有/测试/第三方实现排除；Release 校验器要求正好三个 JAR 加三个 SHA-256。
- Actionlint 本轮检查 build/release 两份工作流通过；五个 PowerShell 构建/本地发布脚本 parser 语法检查通过；JSON 元数据/混入配置/双语 JSON 解析通过。

### 测试状态

| Target | 读取到的现存 JUnit XML | 失败 / 错误 / 跳过 |
| --- | ---: | ---: |
| Forge 1.12.2 | 83 | 0 / 0 / 0 |
| Forge 1.20.1 | 188 | 0 / 0 / 0 |
| NeoForge 1.21.1 | 59 | 0 / 0 / 0 |
| 合计 | **330** | **0 / 0 / 0** |

这些 XML 与此前成功的 `v1.0.2` Release Actions 日志统计一致；本轮未重跑 Java 测试。29 项 GitHub CI Python 脚本测试则在本轮实际运行并通过。测试主要覆盖 Java 纯逻辑合约、配置 draft/持久化、协议、Loader 注册字节码/静态接线、旧版 transformer/idempotence/ASM verifier 和 AntiBoom 规则；没有游戏内运行覆盖。

### JAR 静态检查

| Target | 本地 `output/` SHA-256 | class 数 / 最大 major | ZIP 条目 | 正式 Release SHA-256 |
| --- | --- | ---: | ---: | --- |
| Forge 1.12.2 | `1f8b278bb26ac9a8e3b85ee6d4a2ffba5b3e0445286d79d93b265b6faf1dbebf` | 82 / 52 | 114 | `180e73178107366257ebe2284539178608b82b854705092dd2e26966067a9a3c` |
| Forge 1.20.1 | `ba21c4ccc333b7dd7d660d155f08bab2177badbe31b2857db1ea6dd551c9fb86` | 91 / 61 | 129 | `8137ae45f29928a477003ea9f6222c29990663a8dfe171ed54b8df2fea32ab77` |
| NeoForge 1.21.1 | `10f2528e5894e99f3ed09b54de8f6dfc301bacaf04c1ce59d77fb401c9302384` | 92 / 65 | 129 | `6459cabac5bf6b0b0097a24b29bfedfae3bc158a71d3fa117e19b7bfcf1467ff` |

本轮只读核验确认：三个本地 `output/` JAR 与各自 `build/libs/` 逐字节相同；`.sha256` sidecar 正确；ZIP 无损/无重复条目；版本及字节码上限正确。云端 Release 六个下载资产及校验和按 Release 源提交再次通过 `release_assets.verify_assets`。本地 JAR 与 GitHub Linux Release JAR 条目集合相同，差异仅为文本归档中的 CRLF/LF 表示，class 文件没有差异。

**产物新鲜度发现：** 当前 `main` 比 v1.0.2 tag 多四份文档提交（`README.md`、`THIRD_PARTY_NOTICES.md`、`licenses/README.md`、`.github/release-notes.md`）。本地 JAR 与 GitHub 已发布资产仍包含 `9a42343` 时的旧 `THIRD_PARTY_NOTICES.md` 与 `licenses/README.md`；它们没有 AntiBoom 作者直接授权说明。源码在 `ee4251d` 已更新，但 Phase 0 不重打包或修改 Release。因此当前公开 main 的文档状态与既有 v1.0.2 JAR 内文档版本不同；如以后要更新发行包，应另行获得用户明确 Release 授权。

## 8. 许可证/来源记录状态

- 根 LICENSE 与 `licenses/` 现有文本必须保留；第三方可选 API 不等同于内嵌实现。
- AntiBoom 参考仓库没有标准 LICENSE，但作者已向用户直接回复可使用。源码通知文件已如实记录该直接授权、作者 `MinesunshineOne`、参考提交与默认配置来源；这不是 MIT/Apache/GPL 等标准许可证。该记录在当前公开 main 中，但未进入 `v1.0.2` JAR。
- Phase 0 时 `THIRD_PARTY_NOTICES.md` / `licenses/README.md` 将 FreeLook 描述为源于本地带 MIT 元数据项目，并将 No Unicode 描述为本地来源、许可未核实。用户于 2026-12-13 确认 HToolKits 两项实现均为其原创并持有相关权利，且未改编自对应本地项目。Phase 7 已据此更正现行来源/权属说明；既有许可证原文与历史核查资料保留，FreeLook-MIT 历史文本不作为 HToolKits FreeLook 的许可依据。
- YACL、Iris/Oculus、Xaero 以可选 API/接口集成记录，不是打包的第三方代码；构建插件/ASM/JUnit 也不进入普通生产 JAR。

## 9. 已知风险与待处理

1. **尚无模块架构。** 生命周期目前分散；启动期 coremod/Mixin 无法诚实地支持热卸载。保护性 AntiBoom 不能按普通视觉功能的异常隔离策略故障关闭。
2. **配置后端多套并存。** TOML、Forge CFG、properties、YAML 均有现存用户文件。没有必要的路径迁移；如果将来迁移，需映射、备份、未知键保留、重复启动幂等、失败回滚测试。
3. **共享目录混合抽象层。** Java 8 兼容复用片段与现代 Java17/21 Loader API 不可混编；修改共享包或 include 白名单可能导致旧版编译/字节码回归。
4. **Mixin/refmap/coremod 风险高。** 修改注入点、映射、注册顺序或变换器可能引入加载失败；当前测试大多是字节码/fixture 检查而不是实际游戏加载。
5. **TabTPS 协议是硬兼容面。** 通道 ID、148 字节字段顺序、协议版本、连接绑定、隐私过滤均不得随“模块化”顺手改动。
6. **发行产物文档落后当前源码。** 已发布 v1.0.2 没包含 AntiBoom 授权文档；现在不重发、不覆盖 tag/release。
7. **来源文档权属说法曾不一致，现已更正。** 用户于 2026-12-13 确认 FreeLook / No Unicode 为其原创并持有相关权利；当前 `THIRD_PARTY_NOTICES.md`、README 与许可证索引已更新，并保留旧许可文本和历史来源核查材料。
8. **开发 smoke 源码包含过时断言。** `ClientSmokeMod` 对 `/gamma -1` 仍期待拒绝，但 Gamma 合约允许 `[-500,500]`；它只被编译、不应启动。若以后改动 smoke 源，先调整断言；本轮不运行 smoke。
9. **原 Gamma 捕获范围限制。** `ClientState.captureOriginalGamma` 仅接受 vanilla `[0,1]`；若其他 Mod 已把游戏选项改到该范围外，enhanced mode 首次捕获可能抛异常。记为既有风险，不在 Phase 0 修复。
10. **游戏内验收仍未完成。** 全部渲染、实际服务端保护、YACL GUI、Xaero 传送、可选依赖共存及整合包测试均为 `WAITING_FOR_USER_ACCEPTANCE`。

## 10. Phase 0 验收结论

- 已完成基线盘点和 `MIGRATION_PLAN.md`、`PROPOSED_ARCHITECTURE.md`。
- 未修改生产 Java、Gradle、配置、Mixin、元数据或 JAR；未启动任何游戏/服务端；未进行远程发布操作。
- 本地 Python 29 项、Actionlint、PowerShell parser、JSON/翻译资源静态检查通过；现存 JUnit XML 与归档状态已核实并明确区分“已有报告”和“本轮实际运行”。
- Phase 0 到此结束。**Phase 1 不自动开始，等待用户明确批准。**
