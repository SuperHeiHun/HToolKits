# HToolKits 渐进式架构升级迁移计划

> 本计划基于 [`BASELINE_AUDIT.md`](BASELINE_AUDIT.md) 的源码实况。用户已批准继续 Phase 1–7；每阶段独立提交、测试和复核，不自动 Push/Release。实际门槛记录见 [`VALIDATION.md`](VALIDATION.md)。

## 基本迁移原则

1. 保留三套独立 Gradle project、入口类、Mod ID、资源域、Wrapper 实际布局、构建脚本、JAR 命名和 `copyReleaseJar`。
2. 只在现有 `targets/shared/src/main/` 上增量演进，不创建第二套 shared core，不按建议树大规模搬文件。
3. 保留三个 Target 现存 Java 字节码边界：旧版 major ≤52，现代 Forge ≤61，NeoForge ≤65。共享的跨 Target 模型避免 Java 9+ API，只有经旧版 include 白名单和 Java 8 测试确认后才给 1.12.2 复用。
4. 配置第一选择是原路径、原格式的 adapter；不因 Mod ID、模块 ID 或新 API 创建平行配置。若将来必须迁移，单独设计迁移和回滚，不与普通模块迁移捆绑。
5. 按功能逐个注册到模块层，原生事件、Mixin、coremod、网络注册仍由当前 Target adapter 执行。运行态 disable 不等于撤销已注入字节码。
6. AntiBoom 是安全敏感模块：故障、配置解析失败或依赖解析失败不得静默关闭保护；必须定义安全 fallback/严重错误路径并覆盖测试。
7. 每阶段保留现有测试；不通过删测试、skip、扩大宽松 Mixin 条件或改变协议来“通过”。游戏内检查保持 `WAITING_FOR_USER_ACCEPTANCE`，Agent 不启动游戏/服务器。

## 阶段顺序

| 阶段 | 范围 | 完成门槛 | 主要回滚策略 |
| --- | --- | --- | --- |
| 0. Baseline Audit | 已完成：源码/配置/命令/键/协议/Mixin/CI/测试/JAR 基线；本目录三份文档 | 本报告确认并等待批准 | Phase 0 仅新增报告；若审计文字有误，单独修正文档，不碰生产文件 |
| 1. Module Core | **已完成**。新增 loader-free `ModuleDescriptor`、`ModuleRegistry`、`ModuleManager`、版本/依赖、side/lifecycle/failure policy、窄 `ModuleContext` 和 resource cleanup；当前尚无生产功能注册，故意不迁移/启动任何游戏模块 | 三 Target 共用同一纯 Java 契约，JUnit 为 96/201/72，均 0 失败/错误/跳过；三个完整 `build` 成功；`verify_artifacts.py` 及测试类排除审计通过 | Phase 1 可单独回退，不触及生产功能 adapter、配置和游戏注册 |
| 2. Configuration Core | **已完成**：共享 ConfigKey/Schema/Validator/Snapshot/Draft/Backend/Manager；现代 Gamma+TabTPS 编辑和 FreeLook apply 接入统一校验，保留原存储 | 完整 build 成功；JUnit 103/209/79，均 0 失败/错误/跳过；保存失败不交换 TabTPS snapshot，视觉尽力回滚；verify_artifacts 通过 | 无路径/格式迁移。多文件写入非原子事务，回滚异常附于原异常；旧命令 setter 的写盘语义未全量更改 |
| 3. Optional YACL Adapter | **已完成**：保留唯一 YACL-linked screen 和 optional boundary；新增只读 Modules、Integration status、实验性 Extension status 页面；状态桥不提供伪热卸载 | Forge/NeoForge 分别通过无 YACL class-link、optional metadata、双语状态资源和 YACL screen 静态测试；1.12.2 未增加 YACL；三 Target build 通过 | 状态页可单独移除；YACL 缺席时原命令、F8 fallback、文件配置继续工作 |
| 4. Built-in Module Migration | **已完成：Gamma、Night Vision、Particle Control、FreeLook、TabTPS、Xaero、AntiBoom、No Unicode**。No Unicode 仅 Forge 1.12.2 注册 legacy adapter；现代两个 Target 不创建占位模块 | 已迁移模块状态与 persisted config 分离；可运行模块通过 runtime gate，Xaero/AntiBoom/No Unicode 以 `STARTUP_ONLY` 表示不可热卸载；AntiBoom 使用 `PROTECTION_CRITICAL` fail-fast；三 Target build/JUnit/产物审计通过。用户提供的 1.12.2 实际日志另发现 AntiBoom Forge 事件监听器可见性错误，已修复并增加回归测试，等待用户重测 | No Unicode 保留原 LanguageManager transformer 和 core plugin 顺序；Xaero 保留可选桥；AntiBoom 保留双端 core transformer/事件/命令/配置行为；Phase 4 后续进入 Integration Manager，不把 Extension 草稿混入本提交 |
| 5. Integration Manager | **已完成静态兼容判定与入口 gate**：现代 Forge/NeoForge 按 target 注册与 Mods 元数据相符的集成；Forge 1.12.2 仅注册 Xaero。显式版本区间验证 Loader 报告版本，状态桥提供 state/version/message | YACL screen、Xaero 点击回调、Iris/Oculus shader hook 均以兼容状态为 gate；未知/不兼容版本不会触发可选入口；三 Target presence/version/side/error 测试通过。保留 optional API 无硬链接边界；数值区间预检不替代 Loader 元数据 Maven 范围解析或真实 Mod 验收 | 版本预检失败时保留 vanilla/原生行为；真实第三方 Mod 组合仍由用户验收 |
| 6. Experimental Extension SPI | **实验性声明与生命周期基础已扩展；Loader 原生消费适配仍未完成**：正常 Mod 构造入口 pending register；重复/晚到注册隔离并返回拒绝；可声明 module/config/event/command；支持 host/依赖/side 检查、reload、shutdown、反序资源清理；Forge/NeoForge 游戏关闭时 shutdown | 三 Target 静态/契约测试覆盖重复注册隔离、贡献去重/冻结、部分初始化回收、module/extension reload 与 shutdown、关闭事件接线；贡献目前只暂存，原生事件总线、命令分派、权限及配置持久化 adapter 未接入。示例编译/归档不代表 Loader 运行验收 | SPI 仍不稳定；无任意 JAR ClassLoader/安全沙箱。后续若需要，单独完成 target adapter；真实 Loader discovery 与游戏生命周期仍待用户验收 |
| 7. Documentation & Release Preparation | **文档与静态发布准备已完成（未发布）**：架构、贡献、扩展、集成、来源/权属及验证记录已更新；用户已确认 FreeLook / No Unicode 原创并持有相关权利；保留原许可证文本、版本号与发布流程 | 三目标最终 build/JUnit/JAR 审计及独立示例重建通过；来源记录已按用户确认更正。扩展的 Loader 原生事件/命令/配置适配属于后续独立范围，不作为本阶段文档门槛 | 未更新版本、标签或 Release，未 Push；真实游戏/服务端与第三方 Mod 验收仍为 `WAITING_FOR_USER_ACCEPTANCE` |

每个后续阶段完成后先提供：目标、文件变更、新接口、依赖变化、兼容性、自动测试、构建、静态 JAR 检查、残余风险。测试/构建失败不得跳过直接进入下阶段。

## 可复用类与目标归属

### Module / 配置领域 API 可先复用

- 纯逻辑候选：`GammaValues`、`GammaLockTimer`、`HtkSettingsCommand`、`FreeLookController`、`FreeLookSettings`、`FreeLookKeyLatch`、`EffectParticleSettings`、`EffectParticleFilter`、`MetricsSample`、`MetricsWire`、`TickTimes`、`RollingAverage`、`ClientMetrics`、`ServerMetrics`、`TpsFormatter`、`ProtectionMode`、`RegionProtectionRule`、`ExplosionSettings`、`AntiBoomYaml`、`AntiBoomStore`、`DoubleClickTracker`。
- 这些类是候选而非“可任意移动”清单。Phase 1 需逐一核对 imports、语法版本、测试源码集、目标 JAR 中的真实 class 和 Java 8 编译边界；不得让新 Module API 引用 Minecraft/Loader/YACL 类型。
- 适合作为初始 module descriptor 的逻辑功能：`gamma`、`night_vision`、`particle_control`、`freelook`、`tab_tps`、`xaero`、`antiboom`；`no_unicode` 只对 Forge 1.12.2 注册，不在两个现代 Target 建占位模块。不要按示例 ID 拆分同一安全边界或一个用户功能。

### 版本 Adapter 保留、不迁入纯 Java Core

| Target | 应继续担当的边界 |
| --- | --- |
| Forge 1.12.2 | `GammaLegacyMod`、`LegacyClientEvents`、`LegacyState`、`LegacyCommand`、`HtkLegacyCommand`、`LegacyLoadingPlugin`、所有 Legacy transformer/hook、旧版配置 API、`LegacyTelemetry`、原生按键/屏幕。coremod 注册是启动期、不可热卸载。 |
| Forge 1.20.1 | `GammaMod`、`ClientModEvents`、`ClientGameEvents`、Forge `ClientConfig`、`ForgeTelemetry`、`AntiBoomServer`、Forge `ConfigScreenRegistration`、Forge 1.20.1 mixin/refmap。 |
| NeoForge 1.21.1 | `GammaMod`、两种 `EventBusSubscriber` 面、NeoForge `ClientConfig`、`NeoTelemetry`、`AntiBoomServer`、NeoForge `ConfigScreenRegistration`、NeoForge mixin 目标和 payload codec。 |

`ClientCommands`、`TabTpsCommands`、`HtkCommands` 可沿用现有命令树和 parser；若增加 `CommandRegistry`，只管理 descriptor/回调组合，不替换 Brigadier/Forge ClientCommandHandler，也不改权限、命令名、补全或反馈。

### 应保持现状，除非具体阶段批准改动

- Minecraft 入口类名 `GammaMod` / `GammaLegacyMod`、`htoolkits` Mod ID、`com.heihun.toolkits` 包名、`assets/htoolkits/` 资源域。
- 三 Target Gradle 插件、Mappings、MixinGradle/refmap、Wrapper、工作流、版本 1.0.2、`output/` 汇总机制。
- 所有 Mixin/coremod 类、注册顺序和目标描述符；它们可以先被 descriptor 描述为 startup-only，而不是改造成 runtime toggles。
- `MetricsWire.VERSION/LENGTH`、所有通道名、packet direction 和 server privacy settings。
- `gamma-client.toml` / `gamma.cfg`、TabTPS client/server properties、FreeLook properties、AntiBoom YAML、particle properties 的路径、键和格式。
- 第三方来源、许可证文本、作者署名；AntiBoom 直接授权不转换为标准 License。

## 每阶段新增测试规划

1. **Module Core：** pure Java 共享 contract 测试，以 Forge 1.12 JUnit 4 和现代 JUnit 5 wrapper 运行；side/版本排序/生命周期/failure policy 全覆盖；确认无游戏 API 依赖及 Java 8 major≤52。
2. **Config Core：** 临时目录测试旧格式 load-save-load、默认值、未知字段、错误类型、缺键/损坏文件不覆盖、原子保存、draft cancel、全量 validate-before-write、反复启动幂等。每个已有 Store 的原始用例继续保留。
3. **YACL：** 缺 YACL 运行类路径无 LinkageError；有 YACL 时屏幕绑定值与 ConfigKey 正确；取消不应用、保存校验后一次提交；不将 YACL 依赖放入旧版。
4. **模块逐项：** 将现存合约测试改为同时验证旧入口和新 adapter 指向相同 runtime；每个阶段固定查旧配置文件/命令/按键/默认值和 Mixin/Transformer 注册数。
5. **Integration：** presence/version/side/error 四类状态；Mod 缺席时入口不解析可选类；必须检查最终 production JAR 常量池和 Mixin 清单。
6. **Extension：** descriptor schema、原生 Mod discovery、入口 owner/side/version、重复 ID、失败隔离、实验性 API 非稳定标记；独立 example artifact 通过 JAR denylist 确认不进入 HToolKits。

## 主要风险、回滚与用户验收

| 风险 | 控制点 | 回滚/验收 |
| --- | --- | --- |
| Java 8 / Java 17/21 源码边界 | Module/config API 初始使用受限语法；CI 每个 Target 独立编译并审计 class major | 回滚当前阶段提交；不升级旧 ForgeGradle 或映射来规避失败 |
| 旧版 coremod 字节码 | 变换器源/描述符/顺序不迁移；继续运行原 MCP/SRG/BasicVerifier 测试 | 失败即退回旧注册列表/transformer，不做运行时宽松忽略 |
| Mixin/refmap | 两个现代 target 独立测试并检查最终 remapped JAR、refmap、Mixin JSON | 每个目标单独回滚，不从 Forge 直接复制到 NeoForge |
| 用户配置 | facade 适配原文件；未经批准无 schema migration | 若后续证明必须迁移，需同一阶段增加备份、未知字段保留、回滚/幂等测试和实盘前置保护 |
| AntiBoom protection | `FAIL_SAFE` 独立于普通模块故障隔离；权限检查和服务端权威逻辑仍由 adapter 执行 | 未满足安全测试不合并；不以用户可运行作为静默关闭保护理由 |
| TabTPS 通信 | 固定现有协议字节级 golden tests；三个 adapter 各独立测试 | 任何协议变化都需单独用户批准和兼容方案，普通架构阶段回滚 |
| optional mods | 延迟类加载、ModList/version check 和静态常量池审计 | 单个 Integration 失败只关闭对应 optional adapter；不要让 YACL/Xaero/Iris/Oculus 成为 required |
| GUI/游戏状态 | 自动测试不等同真实渲染/输入/联机 | 用户验收项维持 `WAITING_FOR_USER_ACCEPTANCE`；Agent 不启动游戏/服务器/Attach |
| 许可/Release 文档 | 保留 License 原文并核对新说明随包；`v1.0.2` 目前封存于早期提交 | 更新当前 README/NOTICES 与重打包/Release 是不同授权；无新明确授权不得 Push 或 Release |
