# Contributing to HToolKits

## Scope

保持 Forge 1.12.2 / Java 8、Forge 1.20.1 / Java 17、NeoForge 1.21.1 / Java 21
三个独立 Gradle 工程。不要合并 target、引入 Fabric、更新 Minecraft/Loader/Java
基线或自行修改版本号。`MEMORY.md` 是本地工作记录，不要跟踪或强制添加。

## Changes

- 优先在已有 `targets/shared` 上增量复用；纯 Java core 不依赖 Minecraft、Loader 或可选 API。
- 保留原配置路径、键、默认值、命令、权限、按键、网络协议和 Mixin/refmap 边界。
- YACL、Xaero、Iris、Oculus 缺席时主功能仍应可用；不把第三方实现打入 JAR。
- `STARTUP_ONLY` 能力不能伪装热卸载；AntiBoom 等保护功能不能在异常时静默关闭。
- 扩展必须作为正常 Forge/NeoForge Mod 被 Loader 发现；不得创建任意 JAR ClassLoader 或安全沙箱。

## Validation

不启动 Minecraft、服务器、游戏 smoke 或真实 Attach。按变更范围运行定向测试，随后逐个执行：

```powershell
.\build.ps1 -Target all -Tasks @('--offline','build','--max-workers=1','-Dorg.gradle.jvmargs=-Xmx768m')
python .github/scripts/verify_artifacts.py
```

构建、JUnit XML、静态 JAR 审计和文档记录完成后再本地提交。不要 Push、创建标签
或发布 Release，除非用户在当前请求中明确要求。
