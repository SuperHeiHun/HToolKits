# Built-in Module Development

内建模块是 HToolKits 内部能力，不是独立 Mod。迁移时保持原配置、命令、事件、Mixin/core transformer 和 API 版本边界，先在对应 Target 建立最小 lifecycle adapter，再把运行态 hook 接到 `BuiltinModuleRuntime.isEnabled`。

## 生命周期选择

- `RUNTIME`：停用可以安全影响 frontend/hook，并且 shutdown 能释放其拥有的资源。
- `STARTUP_ONLY`：Mixin、core transformer、不可撤销的 Loader 注册或启动期能力。状态可以显示和请求修改，但必须返回 restart-required，不能伪装撤销已加载字节码。

## 失败策略

- 普通视觉/兼容能力使用 `ISOLATABLE`，失败只影响自身。
- AntiBoom、权限校验和服务端保护使用 `PROTECTION_CRITICAL`，初始化异常或 LinkageError 必须 fail-fast，不能静默变成未保护状态。

## 迁移清单

1. 记录原入口和配置路径/键/默认值。
2. 建立 `ModuleDescriptor`，明确 side、lifecycle 和 failure policy。
3. 保留原 Loader 事件、命令、Mixin/coremod 与可选 API 边界。
4. 将运行态 frontend 接到 runtime gate；不要用 gate 改变 persisted settings。
5. 增加纯 Java 生命周期测试和 target 字节码接线审计。
6. 依次运行三 Target build、JUnit XML 汇总和 `verify_artifacts.py`。
7. 更新迁移计划、验证记录和本地 `MEMORY.md`，再独立提交。

游戏启动、真实输入/视觉、服务器行为、第三方 Mod presence 和 Attach 不由本地静态验证替代，统一保留 `WAITING_FOR_USER_ACCEPTANCE`。
