# 分阶段验证记录

所有命令均在本地运行。未启动 Minecraft、服务器、游戏 smoke 或真实 Attach，未 Push、创建标签或发布 Release。

**2.0.0**：三目标离线构建及产物检查通过，JUnit 142 / 250 / 118 项全部通过。已核对旧版 Mod 注解和现代版扩展运行时的版本。下方分阶段记录及对应哈希来自此前的 1.0.2 构建。

每阶段构建：`./build.ps1 -Target all -Tasks @('--offline','build','--max-workers=1','-Dorg.gradle.jvmargs=-Xmx768m')`。产物门槛：`python .github/scripts/verify_artifacts.py`（JUnit XML、字节码、版本、元数据、许可证、禁止条目、output/build 一致性及 SHA-256）。

| 阶段 | 实际结果（Forge 1.12.2 / Forge 1.20.1 / NeoForge 1.21.1） | 边界 |
| --- | --- | --- |
| 0 | 基线审计，历史 XML 83 / 188 / 59；Python 29 项实际通过 | 此阶段未重跑 Java 测试、未改产物 |
| 1 | 三套 build 成功，test 实际执行；96 / 201 / 72，0 失败/错误/跳过；JAR 审计通过 | 纯 Java Core，无生产功能注册 |
| 2 | 三套 build 成功，test 实际执行；103 / 209 / 79，0 失败/错误/跳过；JAR 审计通过 | 配置路径/键/格式不变；未知字段由原 backend 保留；损坏文件、取消、校验、写盘失败回归通过。多文件不保证原子性，视觉回滚失败保留 suppressed exception |
| 3 | 三套 build 成功，test 实际执行；109 / 216 / 87，0 失败/错误/跳过；JAR 审计通过 | Forge/NeoForge optional YACL boundary 和状态资源静态检查通过；状态页只读，当前 Loader bootstrap 尚未接入，实际游戏 UI 仍待验收 |
| 4-Gamma | 三套 build 成功，test 实际执行；110 / 217 / 88，0 失败/错误/跳过；JAR 审计通过；SHA-256 `88f37cf4735760410e63c6fb5863b531beb4af5fcc71dae13c5ce5472daf17f9` / `0310f23d8e3ec5de82ec5ae5f3c9139e3e097a46e05477a0b370c9c4cb965e99` / `18056e521d038ec755885c4385e57b6223e170bb323bbc373029a2a49fe8fba2` | 仅 Gamma：三个 Target 的 lifecycle bootstrap、runtime gate、配置 reload 和 manager enable/disable contract；其他 Phase 4 模块、Integration、Extension 未迁移 |
| 4-Night Vision | 三套 build 成功，test 实际执行；110 / 217 / 88，0 失败/错误/跳过；JAR 审计通过；SHA-256 `b45e09fed141c012a69b7e53aeb994833fa59d1dcec5b3c532e708d6da66d745` / `0e79f007f7bcb76f099e7ac72b36b5a669e285fbb22df68ae363454ab241ed64` / `53d7292b8c7ad66ef2a330c2c9b68600424a90c74fe3e71d2b47fd5d3f732b4c` | Gamma 与 Night Vision 的三个 Target lifecycle adapter、vanilla/shader runtime gate 和既有配置 reload 已接入；其余 Phase 4 模块、Integration、Extension 未迁移 |
| 4-Particle Control | 三套 build 成功，test 实际执行；110 / 217 / 88，0 失败/错误/跳过；JAR 审计通过；SHA-256 `8dcc2c489d93bfa395e0cc9985e1bcd545ad7d0bd90f72941f8412f2a0530cb2` / `a6b93caf02fe76e67b9ba0e3ef83e38e266b3a1588cad688f339502ea22ced96` / `689d60b5a9ef9cdf0ed613aaf64722a5cabaf30d8ae06334bdb27b12dba2a131` | Particle Control runtime gate 接入三个已有 frontend；停用时保持原生 metadata。设置存储和命令语义未改；其余 Phase 4 模块、Integration、Extension 未迁移 |
| 4-FreeLook | 三套 build 成功，test 实际执行；110 / 217 / 88，0 失败/错误/跳过；JAR 审计通过；SHA-256 `fb237ed1b70b15a588d9f3ea8333e9cd25e7a5ae92a805e6841e155240f30913` / `7ef9250ff9fb418c9887757a66ea5d71aa8fb07447efe63f2044df679d041f7c` / `129cea0cf4c43c584402dff31bcaa9b55a7071e8968a258152a8d4a2c86fe042` | FreeLook runtime gate 接入现代/旧版 frontend；停用会结束独立相机并恢复 perspective，Mixin/core transformer 不伪装卸载。其余 Phase 4 模块、Integration、Extension 未迁移 |
| 4-TabTPS | 三套 build 成功，test 实际执行；110 / 217 / 88，0 失败/错误/跳过；JAR 审计通过；SHA-256 `f0e79ece3d243d1d8f8acf0dd044b31844065cc93fbcd5dccf4db0fe0a228cbb` / `c09c40fb3646a55078728dc639a80c2c2199239176f1f30ba6a24852430ce488` / `257ab67c4571c885a9d961e40d9957925491058ef548db828a09554b19851645` | TabTPS runtime gate 接入三个客户端 consumer；停用清除本 Mod 显示/消费路径，不改设置、协议、服务端 telemetry 或权限。Xaero、AntiBoom、No Unicode、Integration、Extension 未迁移 |
| 4-Xaero | 三套 build 成功，test 实际执行；117 / 223 / 95，0 失败/错误/跳过；JAR 审计通过；SHA-256 `34a3ddb42b1da7a6d53c4e24b8e52af280afab221f279cb4ad31906090f210ed` / `1376ab38d4b08492f196ba7cbdd4e578914aceaddba7f13044af9af550e59446` / `bc042ce0f1f1d3e96bb4cef08b5dacfb046d50ef7f07ccca0cfe0245f57eedcd` | 三 Target startup-only Xaero adapter、回调所有权、初始化一次性、reload 不重复、异常隔离、CLIENT side 和 restart-required 合约通过；未启动游戏、Xaero、服务器或真实 Attach；AntiBoom、No Unicode、Integration、Extension 未迁移 |
| 4-AntiBoom | 三套 build 成功，test 实际执行；121 / 227 / 99，0 失败/错误/跳过；JAR 审计通过；SHA-256 `28086efc572b36777bd0cccfdc169922f4558ec2abe1797e6bfadecf8c2834d1` / `462f1cba929182728f8dbe847e957ab6eadc224279af0699b6295c0459154084` / `a59d80ca16ff273ded140fdb1165146bd495545ef56929233e74b9542f642a6c` | 三 Target common protection adapter、startup-only restart-required、critical exception/LinkageError fail-fast 与既有 wiring 通过；原配置/命令/事件/core transformer 范围保留；未启动游戏/服务器或真实 Attach；No Unicode、Integration、Extension 未迁移 |
| 4-No Unicode | 三套 build 成功，test 实际执行；124 / 227 / 99，0 失败/错误/跳过；JAR 审计通过；SHA-256 `dde662b74413d185340f2721f31e9e78665248f04bafb51588dcf7ddf8207a9d` / `462f1cba929182728f8dbe847e957ab6eadc224279af0699b6295c0459154084` / `a59d80ca16ff273ded140fdb1165146bd495545ef56929233e74b9542f642a6c` | 仅 Forge 1.12.2 增加 legacy startup-only ownership adapter；保留 LanguageManager core transformer、UnicodePolicy、MCP/SRG/幂等行为及 transformer 顺序；现代 Target 无占位模块；未启动游戏/服务器或真实 Attach |
| 5-Integration Manager | 三套 build 成功，test 实际执行；125 / 228 / 100，0 失败/错误/跳过；JAR 审计通过；SHA-256 `94c573ebab6a6ae3ae45b91bf54399e7f801fd5642c2168b179ea05ea57a1ae1` / `706245979ce8e55225a85c94476981f6e257b7efc9ba72cf2b7a2adf2b5de1ff` / `81b684d0272bf007f83c37052c6f2d62e1088ac85b10adfae38c9a4e517436c0` | 现代 Forge/NeoForge ModList presence/version probes覆盖 YACL/Xaero/Iris/Oculus，1.12.2 Loader probe仅覆盖Xaero；`IntegrationRuntime`提供state/version/message；无第三方 API 硬链接，缺失/错误隔离。未启动游戏或真实第三方 Mod |
| 6-Extension SPI | 三套 production build 成功，test 实际执行；132 / 235 / 114，0 失败/错误/跳过；JAR 审计通过；SHA-256 `292890323f3eed10644ef2cae233f46582f0cfef231a22cf9825b301b0cf4be7` / `ad4a56e07ec4f2e4d32f623608ff5e21a0af6b0c4a66cd92aed4222afdbe3e68` / `8293177f6ec49ba0715d0b7fc4d107334b0f5c2a4ac739f341d1f08fa800704b` | loader-neutral experimental SPI 与 Forge/NeoForge common-setup bridge 完成；独立 Forge 1.20.1 示例在线 `build` 成功，产物含示例入口/metadata且未捆绑 HToolKits 实现；生产 JAR 不含示例；无任意 JAR ClassLoader/安全沙箱；未启动游戏或真实扩展 Mod |
| 5-6、7 最终复验 | YACL 状态标签和 AntiBoom 监听器可见性修正后的三目标完整离线 build 成功；JUnit 141 / 244 / 116，失败/错误/跳过均为 0；`verify_artifacts.py` 与其 11 项单元测试通过；YACL 双语状态标签与 Forge 事件监听器可见性回归测试通过；SHA-256 `4df9f7f6d85c419fb9353d33cba0398af308a9c92b12c3eb251098e6502b1e96` / `52fdca84be88a9f530118e7c8bccd90bf71f270e81dfba17cfdb68c02791f381` / `c3db52e5dce40ee4d7e4b080db3fb41610391341a691ad3d579c2f3328b8c84f` | 根据用户提供的 1.12.2 日志，修复了 AntiBoom 内部 `GriefListener` 对 Forge 生成事件包装器不可见的问题，并增加可见性回归测试；实际游戏重测仍待用户完成。JAR 内来源清单与仓库文件逐字节一致；状态项标题无多余占位符、状态值双语且不可编辑。集成兼容 gate、Extension 生命周期静态审计通过。独立示例归档检查通过，12 个条目，不含 HToolKits 实现。扩展贡献仍未接入原生事件/命令/配置系统；未由 Agent 启动游戏 |
| 7-文档与发布准备 | 架构、模块、集成、扩展、贡献指南、来源/权属与验证说明已更新为中文；用户于 2026-12-13 确认 FreeLook / No Unicode 为原创且持有相关权利；保留既有许可原文、生产版本及发布流程 | 独立示例离线 build 成功并通过归档检查；正式 JAR 与 JUnit 数据见上行。未启动游戏、服务器、Attach 或真实扩展，不视为游戏验收；未 Push、打标签或发布 Release |

独立示例产物：`examples/htoolkits-example-extension/build/libs/HToolKits-example-extension-forge-1.20.1-0.1.0.jar`，12 个条目，包含 `META-INF/mods.toml` 与 `ExampleExtensionMod.class`，不含 `com/heihun/toolkits/` 实现；SHA-256 为 `47dea926cf6308ae7d8eff27eac1c0a312fc91d0f44187a40570f9cc4c2660c0`。示例没有测试源码；build 的 `test NO-SOURCE` 不计为测试通过或真实 Loader 验收。

## 方块选中轮廓颜色

三个版本均已离线构建，JUnit 报告为 142 / 247 / 117，失败、错误、跳过均为 0。`verify_artifacts.py` 通过。旧版测试检查 `RenderGlobal` 选中框调用替换和重复变换；现代版检查 `renderHitOutline` 中的 `renderShape` 调用、Forge 重映射及双语资源。另覆盖颜色解析、非法输入、关闭后保留颜色及草稿回滚。

| 目标 | 本地产物 SHA-256 |
| --- | --- |
| Forge 1.12.2 | `5ee7140def8d64a1acc74573294b2549245bb85bfcc174e9fe9998d50cbfdf98` |
| Forge 1.20.1 | `1ab741d3c618dba131519fcf7773747214782a28a79e8694ac16c12f266838cf` |
| NeoForge 1.21.1 | `a947b47cabfac6535a6295258f5dccfb30603565b261e40bbc63e2d7f0a61aeb` |

游戏内待验收：对准楼梯，分别用 `/htk outline color FF0000`、`/htk outline color 00FFFF80` 检查红色与半透明青色，确认轮廓贴合原形状。用 `/htk outline enabled off` 恢复原版，重启后用 `on` 检查颜色保留。现代版另检查 YACL 选色后取消和保存的效果。

## 动态 RGB 与 YACL 卡片首页

三目标离线构建通过，JUnit 142 / 250 / 118，失败、错误、跳过均为 0。已检查生产包中的动态颜色逻辑、现代版首页和双语资源。测试覆盖颜色周期、不透明度、命令解析、开关保留及草稿回滚。

游戏内待验收：设置 `00FFFF80` 后执行 `/htk outline rgb on`，检查六秒循环与半透明效果；执行 `/htk outline rgb off` 检查恢复固定青色。现代版安装 YACL 后检查 F8 各卡片和底部按钮、视觉两组独立折叠、保存与取消、返回首页及不同 GUI 缩放下的布局。

## 待用户验收

**WAITING_FOR_USER_ACCEPTANCE**：三版本游戏启动、所有原按键/命令/UI 保存取消、Gamma/夜视/粒子/FreeLook 真实视觉、Xaero 原生交互及权限、光影兼容、TabTPS 双端连接/过期、AntiBoom 保护与 No Unicode。静态接线和假 API 测试不替代这些项目。
