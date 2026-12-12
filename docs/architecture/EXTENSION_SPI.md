# 实验性 Extension SPI

Phase 6 提供一套刻意保持精简且不稳定的扩展基础。扩展本身必须是由 Forge/NeoForge
Mod Loader 正常发现和实例化的 Mod。

## 发现与注册边界

扩展 Mod 在自己的正常入口构造时调用
`ExtensionRuntime.register(new MyExtension())`。注册桥会检查描述、拒绝重复 ID，
并返回是否接受；重复或晚到注册记录为隔离失败，不把异常抛回其他 Mod 的构造过程。
Forge/NeoForge common setup 冻结 pending 注册并解析扩展描述、依赖、Host 最低版本、
运行侧和初始化顺序。

HToolKits 不扫描或动态加载任意 JAR，不替代 Loader 的类加载，也不声称提供 Java
安全沙箱。扩展与主 Mod 位于相同的 Forge/NeoForge/JVM 信任边界。

## 接口与生命周期

实验性 API 位于 `targets/shared/src/main/java/com/heihun/toolkits/extension/`：

- `HtkExtension`、`ExtensionDescriptor`、`ExtensionDependency`、`ExtensionSide`、
  `ExtensionLifecycle`：描述扩展身份、版本、Host 最低版本、side 和生命周期。
- `ExtensionRegistry`、`ExtensionDependencyResolver`、`ExtensionManager`：注册冻结、
  缺少依赖/版本不匹配/循环/side 检查、独立失败隔离和确定性初始化顺序。
- `ExtensionContext`：提供日志、Host 版本、运行侧、贡献注册入口及资源所有权；
  不暴露内部 `ModuleManager` 或 `ConfigManager`。
- `ExtensionRuntime`：normal Mod constructor 的 pending 注册桥、状态快照、reload 和
  shutdown 入口。
- `ExtensionRegistrar`：允许声明扩展模块、配置、事件和命令。当前这些贡献会被分组、
  校验、暂存并可只读枚举；Loader 原生事件总线、命令分派、权限策略和配置持久化仍由
  target adapter 接管，不能把“声明已暂存”描述成已在游戏中注册。

扩展初始化成功后会封闭贡献注册窗口；已声明模块由父扩展生命周期管理。扩展和模块的
reload/shutdown 回调按顺序执行，资源句柄以反序关闭。初始化或 reload 失败只影响该扩展，
并清理其已启动模块、登记和资源。主 Mod 的 Forge/NeoForge 游戏关闭事件会调用统一
shutdown。

## 示例工程

`examples/htoolkits-example-extension/` 是独立 Forge 1.20.1 Mod 工程，不属于根三目标
构建，生产 JAR 也不包含示例代码。它通过普通 `@Mod` 入口注册扩展，并展示模块、配置、
事件和命令声明。该工程 build 成功只证明编译和归档，不证明 Loader 发现、target adapter
消费贡献或真实游戏生命周期已经验收。

SPI 仍为实验性接口，不是稳定 SDK，也不提供兼容性承诺。
