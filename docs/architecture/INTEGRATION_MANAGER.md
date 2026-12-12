# Optional Integration Manager

`targets/shared/src/main/java/com/heihun/toolkits/integration/` 是 Loader-neutral
状态模型。每个 target 的 `IntegrationBootstrap` 才可以调用自己的 ModList/Loader
API，并将结果转换成 `ProbeResult`。

## 已接线集成

现代 Forge/NeoForge 探测：

- YACL：`yet_another_config_lib_v3`
- Xaero World Map：`xaeroworldmap`
- Iris：`iris`
- Oculus：`oculus`

Forge 1.12.2 仅探测既有 Xaero bridge；它不增加 YACL、Iris 或 Oculus 占位能力。现代
Forge 1.20.1 仅使用 YACL、Xaero、Oculus 条目，NeoForge 1.21.1 仅使用 YACL、Xaero、Iris
条目，和各自的 optional metadata 保持一致。

探测提供存在状态和 Loader 报告的版本，并按 descriptor 的显式数值版本区间判定
`AVAILABLE` 或 `INCOMPATIBLE`。此区间处理是 HToolKits 的保守预检，不替代 Loader 在
Mods 元数据中执行的 Maven 版本依赖解析。无法读取或解析版本时不把集成标为可用。
`IntegrationRuntime` 还提供只读
`state/version/message`，供状态 UI 使用。缺少依赖、版本不兼容、探测异常和初始化
异常只把对应记录置为 `ABSENT`/`INCOMPATIBLE`/`FAILED`，不会阻断无关功能。

## 可选 API 边界

Integration Manager 不导入第三方 API 类，不创建第三方对象，也不替换已有 hook：

- YACL 仍由 `OptionalConfigScreens` 在 ModList 检测后懒加载。
- YACL 屏幕需同时通过兼容状态和 ModList presence 检查才登记。
- Xaero 仍使用字符串 `@Pseudo` Mixin、旧版 transformer 与反射桥；实际点击回调再检查
  兼容状态，不兼容时不会反射访问可选 API。
- Iris/Oculus 仍使用现有 optional unmapped Mixin；shader 夜视回调仅在对应 Renderer
  通过兼容状态检查后才覆盖返回值。

因此状态“AVAILABLE”表示 Loader probe 成功，不等于游戏内 hook、权限交互或光影
行为已经验收。相关实际验证必须由用户在目标环境完成。
