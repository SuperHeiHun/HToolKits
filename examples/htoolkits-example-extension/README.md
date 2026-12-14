# HToolKits 示例扩展

这是一个独立的实验性 Forge 1.20.1 Mod 工程，不属于根目录 `build.ps1` 构建流程，代码也不会复制进 HToolKits
正式 JAR。

示例通过 Forge 的 `@Mod` 入口由 Loader 正常发现和实例化，并在构造时通过 `ExtensionRuntime` 注册 `HtkExtension`。
HToolKits 在 common setup 阶段解析注册。HToolKits 不扫描或动态加载任意 JAR，也不替代 Loader 类加载，不提供安全
沙箱；扩展代码仍处于正常 Forge/JVM 信任边界。

在 HToolKits Forge 1.20.1 生产产物已生成后构建：

```powershell
.\gradlew.bat -p examples/htoolkits-example-extension build --max-workers=1
```

示例通过 `compileOnly` 依赖 `output/HToolKits-forge-1.20.1-2.0.0.jar`。首次构建需要联网解析 ForgeGradle 依赖；
所需依赖已缓存后才适合使用 `--offline`。SPI 仍为实验性接口，不是稳定 SDK。
