# 分阶段验证记录

所有命令均在本地运行；版本保持 **1.0.2**。未启动 Minecraft、服务器、游戏 smoke 或真实 Attach，未 Push、创建标签或发布 Release。

每阶段构建：`./build.ps1 -Target all -Tasks @('--offline','build','--max-workers=1','-Dorg.gradle.jvmargs=-Xmx768m')`。产物门槛：`python .github/scripts/verify_artifacts.py`（JUnit XML、字节码、版本、元数据、许可证、禁止条目、output/build 一致性及 SHA-256）。

| 阶段 | 实际结果（Forge 1.12.2 / Forge 1.20.1 / NeoForge 1.21.1） | 边界 |
| --- | --- | --- |
| 0 | 基线审计，历史 XML 83 / 188 / 59；Python 29 项实际通过 | 此阶段未重跑 Java 测试、未改产物 |
| 1 | 三套 build 成功，test 实际执行；96 / 201 / 72，0 失败/错误/跳过；JAR 审计通过 | 纯 Java Core，无生产功能注册 |
| 2 | 三套 build 成功，test 实际执行；103 / 209 / 79，0 失败/错误/跳过；JAR 审计通过 | 配置路径/键/格式不变；未知字段由原 backend 保留；损坏文件、取消、校验、写盘失败回归通过。多文件不保证原子性，视觉回滚失败保留 suppressed exception |
| 3 | 三套 build 成功，test 实际执行；109 / 216 / 87，0 失败/错误/跳过；JAR 审计通过 | Forge/NeoForge optional YACL boundary 和状态资源静态检查通过；状态页只读，当前 Loader bootstrap 尚未接入，实际游戏 UI 仍待验收 |

## 待用户验收

**WAITING_FOR_USER_ACCEPTANCE**：三版本游戏启动、所有原按键/命令/UI 保存取消、Gamma/夜视/粒子/FreeLook 真实视觉、Xaero 原生交互及权限、光影兼容、TabTPS 双端连接/过期、AntiBoom 保护与 No Unicode。静态接线和假 API 测试不替代这些项目。
