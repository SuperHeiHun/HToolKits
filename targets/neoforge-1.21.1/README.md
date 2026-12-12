# Gamma — NeoForge 1.21.1

需要 Minecraft **1.21.1**、NeoForge **21.1.148 或更新的 21.1.x**、Java **21**。

将 `build/libs/gamma-neoforge-1.21.1-1.0.0.jar` 放入客户端的 `mods` 文件夹。
这是独立的 NeoForge 版本，不要安装 Forge 1.20.1 的 JAR。

功能与 Forge 版一致：

- `/gamma <非负数值>`、`/gamma on|off|toggle|status`。
- `/nightvision`、`/nightvision on|off|toggle|status`。
- 默认 **G** 切换伽马，**N** 切换夜视，可在按键设置中改绑。
- 纯客户端视觉夜视，无粒子、效果图标或背包效果条目，不影响真实药水效果。
- 首次安装默认关闭，伽马值默认 **10.0**，设置自动保存至 `config/gamma-client.toml`。
- 服务端无需安装。不保证与重写光照贴图的渲染 Mod 或光影兼容。

在项目根目录用 PowerShell 构建：

```powershell
.\neoforge-1.21.1\build.ps1
# 或指定本机 JDK 21：
.\neoforge-1.21.1\build.ps1 -JavaHome 'C:\Path\To\jdk-21'
```

脚本复用上级目录的 Gradle Wrapper，默认只执行 `assemble`。
Gradle 与子 JVM 的下载均配置为 HTTP 代理 **127.0.0.1:9090**。

其他系统在项目根目录使用 JDK 21：

```sh
JAVA_TOOL_OPTIONS='-Dhttp.proxyHost=127.0.0.1 -Dhttp.proxyPort=9090 -Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=9090' \
  ./gradlew -p neoforge-1.21.1 assemble
```

更多指令说明和手动验收清单见上级目录的 `README.md`。此工程需要与上级源码一并保留，因为构建时会共享加载器无关的代码和语言资源。
