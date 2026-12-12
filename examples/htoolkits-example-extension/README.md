# HToolKits Example Extension

This is an independent, experimental Forge 1.20.1 Mod project. It is not part of
the root `build.ps1` flow and its classes are never copied into a production
HToolKits JAR.

The example is discovered and constructed by Forge through `@Mod`. Its
constructor registers an `HtkExtension` with `ExtensionRuntime`; HToolKits
resolves it during common setup after normal Mod Loader discovery. No arbitrary
JAR class loader, API scanning, or security sandbox is used. Extensions remain
inside the normal Forge/JVM trust boundary.

Build after the HToolKits Forge 1.20.1 artifact exists:

```powershell
..\..\gradlew.bat -p examples/htoolkits-example-extension build --offline
```

The example depends on `output/HToolKits-forge-1.20.1-1.0.2.jar` as `compileOnly`.
The SPI is experimental and is not a stable public SDK.
