# HToolKits 渐进式目标架构建议

> 本文件是渐进式目标架构建议。Phase 1 已新增下述最小 Module Core；Phase 2 已新增 Config Core 并用于现代视觉/TabTPS 草稿事务和 FreeLook Store。内建 Module 注册、Integration Manager 和 Extension SPI 仍是后续建议。

## 1. 设计目标与不变量

- 保持一个 HToolKits Mod 与三个独立 Target；功能 Module 是内部组织单位，不自动成为独立 Mod。
- 复用 `targets/shared` 和已验证的领域逻辑；不创建第二个 shared core，不为整齐目录而搬动所有文件。
- Core 不引用 Minecraft、Forge、NeoForge、YACL 或其他 optional Mod 类；Target Adapter 承接 API 差异。
- 保留所有现有 UI、命令、键、配置文件、协议、Mixin/coremod、资源域、权限边界和默认值。
- 把 lifecycle 管理和 runtime behavior 分开：状态机能描述模块，不代表可撤销任意 Loader 注册或字节码注入。
- YACL、Xaero、Iris/Oculus 仍为 optional integrations；Extension API 保持实验性、非安全沙箱。

## 2. 建议分层

```text
Minecraft / Forge / NeoForge
             │
    Target Bootstrap & Adapters
  ├─ Loader lifecycle / native events
  ├─ command, key, config, networking adapters
  ├─ Mixin / refmap / 1.12.2 coremod registration
  └─ optional dependency presence/version checks
             │ ports / handles
    HToolKits Shared Runtime
  ├─ Module registry / lifecycle / dependency resolution
  ├─ Config registry / schema / validation / draft transaction
  ├─ selective event registration handles (no replacement event bus)
  ├─ Integration registry / status / capabilities
  └─ experimental extension host contracts
             │
    Existing Feature Domains
  ├─ gamma / night vision / particle control / FreeLook
  ├─ TabTPS client estimation + server measurement contracts
  ├─ Xaero bridge / AntiBoom model and rules
  └─ No Unicode legacy-only adapter
```

目录只建议新增小范围 package，不是迁移清单：

```text
targets/shared/src/main/java/com/heihun/toolkits/
├─ core/module/       # loader-free descriptor, registry, lifecycle, resolver
├─ config/api/        # keys, schemas, validators, registry and draft contracts
├─ integration/api/   # integration descriptor/state and capability contracts
├─ event/api/         # only the small shared event contracts with proven reuse
└─ extension/api/     # experimental interfaces only after Phase 6 approval

targets/<target>/src/main/java/com/heihun/toolkits/
└─ adapter/           # version-specific bootstrap and bridges; retain existing packages where simpler
```

初期可以暂不新建 `adapter/` 目录：现有 `legacy/`、现代 `client/`、`tabtps/`、`antiboom/` 文件已经清楚体现 Loader 边界；仅在新增接口无法自然放入时再增量创建。

## 3. Module Core（建议）

### Phase 1 已实现的 Core 子集

`targets/shared/src/main/java/com/heihun/toolkits/module/` 现包含纯 Java descriptor/registry/manager/runtime-side/lifecycle/failure-policy/version/dependency/context/resource contracts。管理器支持稳定顺序解析、必需依赖版本/缺失/循环检测及失败传播、side 筛选、独立故障隔离、保护关键初始化失败时 fail-fast、runtime start/stop/reload、反向清理句柄和 startup-only restart 提示。跨三个 Target 的纯 Java 契约测试覆盖这些接口。

Phase 4 的 Gamma/Night Vision/Particle Control/FreeLook/TabTPS/Xaero 子集已接入 target bootstrap：现代 Forge/NeoForge client setup 与 Forge 1.12.2 client preInit 各自创建对应模块的 `ModuleManager`；可运行模块由 `BuiltinModuleRuntime` 为已注入 hook 提供运行态 gate，Xaero 则由 startup-only adapter 拥有初始化回调。Phase 3 的 YACL status view 仍只读状态；AntiBoom 和 No Unicode 尚未迁移，既有功能继续按各 Target 原生命周期运行。

### Phase 2 已实现的 Configuration Core 子集

`targets/shared/src/main/java/com/heihun/toolkits/config/core/` 提供 `ConfigKey`、`ConfigSchema`、纯值 validator、不可变 `ConfigSnapshot`、detached `ConfigDraft`、现存存储 adapter 接口 `ConfigBackend` 和 validate-before-write 的 `ConfigManager`。现代 `ClientConfigDraft` 使用该事务层验证 Gamma/夜视/map/TabTPS 显示状态后，再经原 ClientState/TpsSettings 保存；`FreeLookSettings.apply` 使用同一配置 key/manager，最终继续调用原 Properties 原子写盘代码。TabTPS 模块文本/颜色等仍由现有 Properties draft 保持，不转换格式。

Config Core 不引用任何功能实现或游戏 API。`TpsSettings.applyChecked` 持久化候选值成功后才交换 live snapshot；双后端编辑失败时尽力恢复视觉快照，回滚异常附于原异常。这不是跨文件原子事务，也不表示原 TabTPS 命令 setter 全部改为事务式写入。

### Phase 3 已实现的 Optional YACL Adapter 子集

现代 target 继续只在 `OptionalConfigScreens` 通过 ModList 检测后触碰 `YaclConfigScreen`；YACL 是 `compileOnly`/optional，旧版没有该依赖。现有 Visual、TabTPS、FreeLook、AntiBoom、Particle 草稿和保存回调保持不变，新增页面是只读状态行：内建模块、可选集成（YACL/Xaero/Iris/Oculus）和实验性 Extension SPI。状态行不改变开关、不执行 unload；启动期能力仍需重启。

`integration/` 中的 descriptor/probe/manager 仍是 Loader-neutral 基础；Phase 5 已由各 Target adapter 提供 ModList/Loader presence 和 version probe，并通过 `IntegrationRuntime` 暴露只读 state/version/message。Xaero/Iris/Oculus 的实际 hook 仍保持原有 `@Pseudo`、字符串目标和反射边界，probe 不加载第三方 API 类。缺失或 probe/init 失败只影响对应状态，不阻断其他集成或主 Mod。

### Phase 4 Gamma/Night Vision 子集

Gamma 的配置值仍由原 `ClientState`/`LegacyState` 和原配置文件保存；模块状态不覆盖 persisted setting。现代 `LightTextureMixin` 与旧版 `LegacyTransformer` 的 Gamma 分支读取 runtime gate：模块停用时读取原版 Gamma，模块重新启用后恢复配置值。现代增强 Gamma controller 在 gate 变为 inactive 的下一次 client tick 恢复已捕获的原始选项值并清除锁定计时。该 gate 不撤销 Mixin/core transformer，也不改变命令、按键或配置键。

Night Vision 使用相同的边界：vanilla lightmap/fog、旧版 transformer 和可选 Iris/Oculus uniform hook 读取 `isNightVisionRuntimeEnabled()`，而命令和配置页面继续读取原 persisted setting。停用只绕过 HToolKits 注入的视觉分支，不移除真实药水或改变原生效果。

Particle Control 的三个 target descriptor 管理同一 runtime ID；现代和 1.12.2 已有的本地玩家 metadata frontend 在读取配置/过滤 effect list 前检查该 gate。停用时返回 `null`，让 vanilla/原生 metadata 原样通过；设置对象、Properties 文件、未知 effect ID、YACL draft、命令和已安装 mixin/core transformer 均不变。

FreeLook 的三个 target descriptor 只拥有运行态 gate，不重新注册按键或替换相机实现。现代 `FreeLookClient.active()` 和旧版 `LegacyFreeLook.active()` 在进入相机、鼠标、视角、距离及射线 hook 前检查模块状态；停用时主动结束当前相机并恢复保存的 perspective，已注入 Mixin/core transformer 仍由 Loader 正常保留。

TabTPS 的 target descriptor 同样使用 `RUNTIME`/`COMMON`，但本轮的 gate 只控制客户端显示和 telemetry consumer：footer、bossbar、actionbar、time sample、网络 sample 接收和客户端命令在停用时不再更新 HToolKits 状态，原设置文件、TabTPS 协议/通道、服务端 telemetry 采样和权限逻辑保持不变。

Xaero 使用 `CLIENT`/`STARTUP_ONLY`/`ISOLATABLE` descriptor。现代 Forge/NeoForge 在 client setup 的主线程工作队列中初始化模块，并将已有 `XaeroMapClient::init` 作为模块回调；Forge 1.12.2 将原 `LegacyClientEvents.configureXaero()` 作为同一个模块回调，移除重复配置入口。反射桥、`@Pseudo`/字符串 Mixin、旧版 transformer、原生权限/安全判断和本地失败音效均保持原范围。Xaero 缺席或反射失败只隔离该模块；配置 reload 不重复执行 callback，停用报告 restart-required，不伪装撤销已注册的 Mixin/core transformer。

AntiBoom 使用 `COMMON`/`STARTUP_ONLY`/`PROTECTION_CRITICAL` descriptor。现代 Forge/NeoForge 的 common bootstrap 和 Forge 1.12.2 的 common bootstrap 分别承接既有 `AntiBoomServer.init()` 与 `AntiBoomHook.init(configDirectory)`；原有事件订阅、命令、配置路径、双端 core transformer 与保护逻辑保持不变。模块初始化异常或可选保护类发生 LinkageError 时由 manager fail-fast，不把保护静默标记为 disabled；配置文件损坏仍沿既有 `AntiBoomStore` 默认保护/日志路径处理。AntiBoom 不提供热卸载，停用请求只返回 restart-required。

No Unicode 不适用于现代 Target，因此不在 Forge 1.20.1/NeoForge 1.21.1 创建占位 descriptor。Forge 1.12.2 的 `htk:no_unicode` adapter 只记录已有 `LanguageManagerTransformer` 的 `CLIENT`/`STARTUP_ONLY` 生命周期所有权；原 `UnicodePolicy`、MCP/SRG 方法识别、幂等变换、core plugin 注册顺序和 Java 8 边界均保持不变。停止请求只返回 restart-required，不尝试撤销已加载的 core transformer。

### 3.1 Descriptor 与状态

候选接口保持小而不可变：

```java
interface HtkModule {
    ModuleDescriptor descriptor();
    void initialize(ModuleContext context) throws Exception;
    default void reload(ModuleContext context) throws Exception {}
    default void shutdown(ModuleContext context) throws Exception {}
}
```

Descriptor 记录：稳定 ID（如 `htk:gamma`）、展示名/描述键、目标版本范围、所属 side（CLIENT/SERVER/COMMON）、依赖（required/optional 与最小版本）、启动策略（RUNTIME/STARTUP_ONLY）、失败级别（ISOLATABLE/PROTECTION_CRITICAL）及是否需要重启。Descriptor 不持有 Minecraft 或 Loader 对象。

状态序列建议：

```text
DISCOVERED → RESOLVED → INITIALIZING → ENABLED
                       ├→ DISABLED
                       └→ FAILED
ENABLED → STOPPED
```

运行期关闭只适用于已设计清理句柄的模块；`STARTUP_ONLY` 在 GUI/命令修改启用状态后显示“需重启”，不伪装撤销 Mixin/coremod、网络 payload 注册、注册表注入或无法撤销的 Loader listener。

### 3.2 Registry / dependency / lifecycle

`ModuleRegistry` 在 Loader bootstrap 完成静态发现后单次冻结；拒绝空/格式错误/重复 ID。`ModuleDependencyResolver` 使用确定性 topological sort，验证 required dependency、版本、side 和 cycle；optional dependency 缺席时向模块上下文提供 unavailable capability，不构造外部 API 对象。

`ModuleManager` 负责状态转移、初始化顺序、reload、可清理资源释放、错误记录和需要重启标志。每次状态变更带失败原因类别，但不泄露任意 throwable 到 GUI 文本；完整 stack trace 写目标 logger。相互独立模块可继续初始化，依赖失败者保持 FAILED/DEPENDENCY_UNAVAILABLE。

`ModuleContext` 仅暴露窄接口：logger、目标 side、Config API、可选 Integration capability、目标原生注册服务和资源清理注册表。不要暴露完整 ModuleManager 或让 shared core 访问全局 Loader singleton。

### 3.3 失败隔离与资源清理

- 普通视觉模块：初始化失败应显示 FAILED，可安全关闭其控制器/局部 UI，不影响无关模块。
- 启动期 hook：目标不存在/映射变化按当前失败策略处理；记录为启动故障或明确 partial status，不能显示正常 ENABLED。
- AntiBoom：独立 `PROTECTION_CRITICAL` 路径。若 descriptor、配置、服务端 adapter 初始化失败，应根据已验证安全 fallback 停止进入世界或继续使用保守保护；绝不能因 catch 后“模块失败隔离”而默认接受所有爆炸。准确策略需单测与用户确认。
- Event registration 若能取消，应通过 `RegistrationHandle.close()` 纳入 module context；Mixin/coremod 不是 RegistrationHandle，绝不可假称 close 就可卸载。

## 4. Configuration Core 与既有后端适配

配置核心只定义概念，不规定统一文件格式：

- `ConfigKey<T>`：模块 ID、key ID、类型、默认值、客户端/服务端 scope。
- `ConfigSchema`：字段集合及兼容标识；不重新命名现存配置 key。
- `ConfigValidator<T>`：纯逻辑校验，数值须检查 finite/boundary、枚举和注册表 ID 须明确拒绝非法值。
- `ConfigBackend`：保留现有文件格式的 read/snapshot/validate/commit adapter。
- `ConfigRegistry`：聚合配置描述和 UI 元数据，不直接写文件。
- `ConfigDraft`：独立编辑模型；编辑、取消不触碰 live state；保存先验证完整快照再提交。
- `ConfigMigration`：仅当文件路径/键格式确实不可兼容时引入；必须带备份、幂等、未知键保留和回滚。

Target-specific backend 映射：

| 现有模块 | 建议后端 Adapter | 必须保持 |
| --- | --- | --- |
| Gamma modern | `ForgeConfigSpec` / `ModConfigSpec` adapter | `gamma-client.toml`、`visuals.*`、`map.safemode` 与现有默认值 |
| Gamma 1.12.2 | Forge `Configuration` adapter | `gamma.cfg`、`visuals.gammaEnabled/gammaValue/nightVisionEnabled`、`map.safemode` |
| TabTPS | `Properties` adapter | client/server 文件分离、全部原 key、未知属性保留、server privacy policy |
| FreeLook / particles | 现有 Properties store adapter | 文件名、键、draft、坏文件不覆盖和未知/离线 ID 保留 |
| AntiBoom | YAML adapter | `config/antiboom.yml`，默认内容/来源说明、未知键/区域语义、失败安全策略 |

不要把 YACL 当 backend：YACL 只是一个 `ConfigView`/editor adapter。CLI 与原生 GUI 也消费同一份 key metadata，但各自保留 Loader 原生行为。现有 `ClientConfigDraft`、`FreeLookSettings.Draft`、`EffectParticleSettings.Draft`、`AntiBoomDraft` 可被包进新接口，不必先重写其存储代码。

## 5. Native Event / Command Adapter

- 不创建完整事件总线副本。Module 可声明需要哪些少量跨 Target callback；只有确有重用且可以正确 unregister 的事件才提供 shared port。
- Tick/render 热路径保留原生订阅和直接调用，避免每 tick 分配 wrapper/listener snapshot。
- 每 Target Adapter 将 shared callback 绑定到对应原生 event bus；无重复注册；关闭时释放可释放句柄。
- 原版 Mixin 和 1.12.2 transformer 注册由启动 adapter 单独管理，描述为 startup-only；不能伪装成 runtime event。
- `CommandRegistry` 如果后续确有收益，只保存 command descriptor/permission contract，再委派给 Brigadier、Forge client command 和 1.12.2 原生 ICommand。所有当前命令名、参数、权限、反馈、补全和服务端语义设为兼容合约。

## 6. Integration Manager

每个 Integration descriptor 记录 ID、可选 Mod ID、版本约束、运行侧、延迟加载入口及失败状态；建议状态 `ABSENT`、`PRESENT`、`INCOMPATIBLE`、`INITIALIZING`、`ACTIVE`、`FAILED`。只暴露 `IntegrationCapability`，主模块不依赖具体第三方 API 类。

- YACL：仅现代客户端 UI capability；缺席时原生 FreeLook screen、命令、文件配置保留。
- Xaero：通过现有反射/Mixin bridge 与原生菜单和许可；缺席/改版只能关闭地图增强。
- Iris/Oculus：保留两种 package name 字符串目标和 `nightVision` uniform 逻辑；光影包具体支持能力未知时不得报“已兼容所有 shader”。
- 不尝试在 common bootstrap 阶段解析可选 Mod 的 class；先检查 ModList/id/version，再调用独立 adapter。
- 单项 Integration FAILED 不影响 Gamma、TabTPS、AntiBoom 等无关功能。

## 7. Experimental Extension SPI

扩展只能由 Forge/NeoForge 正常发现并加载；HToolKits 不创建自定义 JAR ClassLoader、不反射扫描任意 mods 目录、不自行实现 Loader，也不宣称安全沙箱。扩展和 HToolKits 处于同一个 JVM 信任边界。

建议先定义窄的实验接口：`HtkExtension`、`ExtensionDescriptor`、`ExtensionContext`、`ExtensionRegistry`、`ExtensionLifecycle` 和依赖解析；不要公开 ModuleManager、ConfigManager 内部对象。发现机制应采用已加载 Mod 的受控资源声明（例如 descriptor resource + Loader ModList owner），入口类必须由该 Mod 的正常加载机制加载。需要在 Forge 与 NeoForge 上各验证 classloader ownership，不能仅假设两个 Loader API 相同。

Example Extension 放于独立示例工程/工作流，可测试配置、命令、事件和 lifecycle；必须由 JAR denylist 检查从三个正式生产包中排除。实验 SPI 不代表稳定 ABI；依赖语法、生命周期和安全边界需写入明确版本化文档。

## 8. Integration 顺序与兼容观察

建议实施顺序：

1. Module Core 空架构/测试模块，不迁移功能。
2. Config facade 适配 Gamma、TabTPS、FreeLook 三个现有 store。
3. YACL 接入 Config facade，维持 optional/late-link。
4. 逐项注册现有内建功能；不一次迁移多个高风险功能。
5. 加入 Integration status registry，先包装现有 gate。
6. Extension SPI 与独立 example。
7. 文档与发版检查。

每一步需观察：类引用是否跨 side、旧版白名单是否意外拉入现代类、mixin/refmap 行为是否变化、旧配置是否在 load/save round-trip 中保留、TabTPS 148-byte protocol 是否逐字节不变、AntiBoom 是否 fail-safe、YACL/Xaero/Iris 缺席时普通 Mod 是否可启动。Phase 0 之后的任何“构建成功”都不能替代用户游戏内验收。
