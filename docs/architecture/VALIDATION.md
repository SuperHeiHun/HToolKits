# 分阶段验证记录

所有命令均在本地运行；版本保持 **1.0.2**。未启动 Minecraft、服务器、游戏 smoke 或真实 Attach，未 Push、创建标签或发布 Release。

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

## 待用户验收

**WAITING_FOR_USER_ACCEPTANCE**：三版本游戏启动、所有原按键/命令/UI 保存取消、Gamma/夜视/粒子/FreeLook 真实视觉、Xaero 原生交互及权限、光影兼容、TabTPS 双端连接/过期、AntiBoom 保护与 No Unicode。静态接线和假 API 测试不替代这些项目。
