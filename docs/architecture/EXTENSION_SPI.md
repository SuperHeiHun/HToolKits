# Experimental Extension SPI

Phase 6 provides a deliberately small, unstable foundation for extensions that
are themselves normal Forge/NeoForge Mods.

## Discovery boundary

An extension Mod is discovered and instantiated by the Loader. Its normal Mod
constructor calls `ExtensionRuntime.register(new MyExtension())`. HToolKits
freezes pending registrations during common setup, then resolves:

- `ExtensionDescriptor` identity, version, minimum HToolKits version, side and lifecycle;
- required extension dependencies and deterministic initialization order;
- duplicate IDs, missing dependencies, cycles, incompatible host versions and side mismatch.

No arbitrary JAR is scanned or loaded by HToolKits. There is no class-loader
replacement and no security sandbox claim; extension code shares the normal
Forge/NeoForge/JVM trust boundary.

## API surface

The experimental API is in `targets/shared/src/main/java/com/heihun/toolkits/extension/`:

- `HtkExtension` — descriptor plus initialize/reload/shutdown callbacks.
- `ExtensionDescriptor`, `ExtensionDependency`, `ExtensionSide`, `ExtensionLifecycle`.
- `ExtensionRegistry` and `ExtensionDependencyResolver`.
- `ExtensionContext` — logger, host version, runtime side and closeable resource ownership.
- `ExtensionManager` / `ExtensionRuntime` — lifecycle and isolated status.

Initialization, reload and shutdown failures are isolated to the corresponding
extension. Resources registered through `ExtensionContext.own` close in reverse
order. The API does not expose the internal ModuleManager or ConfigManager.

## Example

`examples/htoolkits-example-extension/` is an independent Forge 1.20.1 Mod
project. It declares a normal `htoolkits` dependency in `mods.toml`, implements
`HtkExtension`, and is excluded from the root three-target build and production
JARs. Build it only after the HToolKits Forge 1.20.1 output artifact exists.

The SPI is experimental and must not be treated as a stable SDK or compatibility
promise.
