# HToolKits 贡献指南

## 项目范围

维护 Forge 1.12.2 / Java 8、Forge 1.20.1 / Java 17、NeoForge 1.21.1 / Java 21 三个独立 Gradle 工程。
不要合并 Target、引入 Fabric、升级 Minecraft/Loader/Java 基线或自行修改版本号。`MEMORY.md` 是本地工作记录，
不得跟踪或强制添加。

## 修改要求

- 优先在现有 `targets/shared` 上增量复用；纯 Java 核心不得依赖 Minecraft、Loader 或可选 API。
- 保留原配置路径、键、默认值、命令、权限、按键、网络协议和 Mixin/refmap 边界。
- YACL、Xaero、Iris、Oculus 缺席时主功能仍应可用；不得把第三方实现打入 JAR。
- `STARTUP_ONLY` 能力不得伪装成热卸载；AntiBoom 等保护功能不得在异常时静默关闭。
- 扩展必须作为正常 Forge/NeoForge Mod 被 Loader 发现；不得创建任意 JAR ClassLoader 或声称提供安全沙箱。
- 与用户沟通、提交说明和新增/修改的说明文档全程使用简体中文；代码/API 标识符及外部元数据保持原样。

## 验证

不要启动 Minecraft、服务器、游戏 smoke 或真实 Attach。按变更范围运行定向测试，然后运行：

```powershell
.\build.ps1 -Target all -Tasks @('--offline','build','--max-workers=1','-Dorg.gradle.jvmargs=-Xmx768m')
python .github/scripts/verify_artifacts.py
```

完成构建、JUnit XML 汇总、静态 JAR 审计和中文文档记录后再本地提交。未经用户在当前请求中明确要求，
不得 Push、创建标签或发布 Release。
