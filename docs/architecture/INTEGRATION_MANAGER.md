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

Forge 1.12.2 仅探测既有 Xaero bridge；它不增加 YACL、Iris 或 Oculus 占位能力。

探测提供存在状态和 Loader 报告的版本。`IntegrationRuntime` 还提供只读
`state/version/message`，供状态 UI 使用。缺少依赖、版本不兼容、探测异常和初始化
异常只把对应记录置为 `ABSENT`/`INCOMPATIBLE`/`FAILED`，不会阻断无关功能。

## 可选 API 边界

Integration Manager 不导入第三方 API 类，不创建第三方对象，也不替换已有 hook：

- YACL 仍由 `OptionalConfigScreens` 在 ModList 检测后懒加载。
- Xaero 仍使用字符串 `@Pseudo` Mixin、旧版 transformer 与反射桥。
- Iris/Oculus 仍使用现有 optional unmapped Mixin。

因此状态“AVAILABLE”表示 Loader probe 成功，不等于游戏内 hook、权限交互或光影
行为已经验收。相关实际验证必须由用户在目标环境完成。
