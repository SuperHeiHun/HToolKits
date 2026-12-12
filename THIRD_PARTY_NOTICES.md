# 第三方来源与许可证 / Third-party notices

## 范围与许可证清单

核对日期：2026-12-12。以下区分**已移植的代码/文本**与**仅作可选兼容的外部项目**；不是把所有项目统一改成 MIT，也不是对外发布的授权证明。

- 根目录 `LICENSE` 是 HToolKits 自有代码的现有 MIT 许可证，保留 `Copyright (c) 2026 Gamma contributors`，不覆盖第三方权利或补足缺失的授权。
- GitHub 仓库初始提交 `259f09b` 中的 MIT `LICENSE` 原文另存为 `licenses/HToolKits-GitHub-MIT.txt`，保留 `Copyright (c) 2026 SuperHeiHun`；不以导入代码为由覆盖任一原有署名。
- 三个普通 Mod JAR 都包含 `LICENSE`、本文件及 `licenses/` 下的许可证/索引。具体原文位置见 [`licenses/README.md`](licenses/README.md)。
- 许可不明的来源只记录事实，不擅自添加 MIT、年份或版权人。AntiBoom 另有作者直接授权记录，但这不等于仓库具有标准开源许可证；“公开可见”“用户要求移植”和“注明出处”本身也不等于已获得开源许可。

### 已移植的代码与配置文本

| 来源 | 使用范围 | 许可证依据 | 分发时保留 / 待确认事项 |
| --- | --- | --- | --- |
| [TabTPS](https://github.com/jpenilla/TabTPS) | 三个普通版本的统计工具与功能适配，尤其 `RollingAverage` / `TickTimes` | 参考提交 `e0e55e98524643f85aeb0e80bad4411f1a5532a6` 的 `license.txt`：MIT；Copyright (c) 2020-2024 Jason Penilla | 原文为 `licenses/TabTPS-MIT.txt`，保留版权、许可和免责声明；保留继承的 Daniel Ennis/Aikar、William Blake Galbreath/BillyGalbreath 署名，不为其编造版权年份。 |
| 本地 FreeLook（`E:\Test\mod\freelook`） | 三个普通版本的自由视角行为与实现适配 | `src/main/resources/fabric.mod.json` 声明 MIT、作者 `com.example`；未附独立 LICENSE / 版权年份 | `licenses/FreeLook-MIT.txt` 为按元数据声明整理的 MIT 文本与署名，不是上游 LICENSE 文件的逐字副本。保留现有归属；对外发布前宜确认实际权利人和占位作者信息。 |
| [AntiBoom](https://github.com/Minecraft-InCraftTime-Server/antiboom) | 三个普通版本的防爆规则适配；默认配置文本被保留 | 参考提交 `4e9d6a0f5e3c1051897ae21d05c6b74dc2410afb` 无 LICENSE；`plugin.yml` 作者 MinesunshineOne；2026-12-12 作者对用户明确回复“随便用” | **已取得作者直接授权使用**，但不是标准开源许可证，不能擅自标为 MIT 或其他 OSI 许可证。保留来源、作者与默认配置文本说明；授权证据为用户提供的作者私信截图，不将其伪装成上游 LICENSE。 |
| 本地 No Unicode（`E:\Test\mod\nounicode`，1.0.0） | 仅 Forge 1.12.2 的 `UnicodePolicy` / `LanguageManagerTransformer` 适配 | 所提供源码/元数据中未找到明确许可证、版权人或额外授权声明 | **未确认开源授权**。保留来源记录；对外发布前需由实际权利人明确许可或确认拥有相关权利，不能从 HToolKits 的 MIT 推导其许可。 |

### 仅作可选 API / 接口兼容，不内嵌其实现

| 外部项目 | 核对到的许可证 / 声明 | 当前使用方式 |
| --- | --- | --- |
| [YACL v3](https://github.com/isXander/YetAnotherConfigLib) | LGPL-3.0-or-later；参考分发包 3.6.6 / 3.8.2 的 Mod 元数据 | 两个现代版本仅 `compileOnly` 引用公开 API；实现、资源和 JAR 不打入 HToolKits，用户另行安装。 |
| [Iris](https://github.com/IrisShaders/Iris) / [Oculus](https://github.com/Asek3/Oculus) | LGPL-3.0-only；参考分发包 Iris 1.7.6 / 1.8.12 / 1.8.14-beta.1、Oculus 1.6.15a / 1.7.0 / 1.8.0 的 Mod 元数据 | 两个现代版本以字符串目标 Mixin 兼容夜视 uniform；未复制或内嵌其实现、光影包、资源或二进制。 |
| [Xaero's World Map](https://modrinth.com/mod/xaeros-world-map) 及其可选 Minimap 接口 | 参考现代版 World Map 1.39.12 / 1.47.0 元数据声明 All Rights Reserved；不将其标为开源 | 自有反射桥接 / 客户端钩子调用原生菜单与传送许可；未复制或内嵌地图/小地图实现、资源或 JAR。 |

以上为所核对版本的声明，不代表未来版本的许可。这里只记录当前兼容方式，不构成“只要不内嵌就没有许可义务”的法律结论；若整合包另行分发这些 Mod、修改其实现或改变链接/打包方式，应按各自完整条款另行审查。未内嵌的项目不在 `licenses/` 中伪装成“已分发的第三方实现”。

### 构建依赖

- Minecraft、Forge/NeoForge、Sponge Mixin 和普通 Mod 使用的 ASM 由对应运行环境提供；JUnit、测试用 ASM、Gradle 及其插件用于构建/测试。三个普通 Mod 未 shade 或 Jar-in-Jar 打包这些依赖；本清单不是它们各自分发包的完整依赖许可证清单。

## 详细来源记录 / Detailed provenance

### AntiBoom integration (three ordinary HToolKits targets)

- Source: https://github.com/Minecraft-InCraftTime-Server/antiboom
- Reference commit: `4e9d6a0f5e3c1051897ae21d05c6b74dc2410afb` (main, plugin version 1.0.4, author
  `MinesunshineOne` per `plugin.yml`).
- The reference commit contains **no LICENSE file**. On 2026-12-12, the repository
  author replied "随便用" (use it freely) to the user's direct question about using
  the AntiBoom repository. HToolKits records this as direct author permission for
  the requested use, not as an MIT/Apache/GPL or other standard open-source license.

HToolKits re-implements the AntiBoom behaviours (explosion modes
`protect`/`allow`/`firework` for creeper, ghast fireball, ender dragon and sulfur cube;
hanging-entity/boat/leash-knot explosion and wind-charge protection with
`protect-support-blocks`; inclusive XYZ region rules; the `/antiboom reload` command;
`plugins/AntiBoom/config.yml` items preserved as `config/antiboom.yml` with the upstream
default file). The loader runtimes are new Forge/NeoForge event implementations and a
1.12.2 coremod transformer. Upstream Java files are not packaged as files; the default
`config/antiboom.yml` text does retain the upstream configuration contents. This file-level
packaging distinction is not a claim that all adaptations are independent. The direct
permission record covers the user's requested use; the source URL, author attribution
and configuration provenance remain preserved, and the supplied screenshot is retained
by the user as the authorization evidence.

### FreeLook integration (three ordinary HToolKits targets)

- Source: the user-supplied local FreeLook project at `E:\Test\mod\freelook`
  (the requested `freeloo` directory was a typo), including its Fabric 1.21.11
  implementation and 26.2 port for reference.
- Author listed in the supplied mod metadata: `com.example`.
- Declared license: MIT (`fabric.mod.json`). The supplied directory has no
  standalone LICENSE file or copyright-year notice. The declared MIT terms and
  supplied attribution are retained in `licenses/FreeLook-MIT.txt`; no additional
  upstream author, URL, copyright year or license grant is invented.

HToolKits adapts the independent yaw/pitch camera, toggle/restore lifecycle,
distance and sensitivity settings, and perspective guard for Forge 1.12.2,
Forge 1.20.1 and NeoForge 1.21.1. These versions use existing HToolKits entries,
client events and coremod/mixin infrastructure, with vanilla-adjusted input
captured at the player-turn call. Fabric API/Loader, ModMenu, access wideners,
the standalone `freelook` mod entry and YACL implementations are not embedded.
YACL remains optional on the two modern targets; all three have an F8 native
configuration fallback. Source files at the supplied path are unchanged.

### No Unicode integration (Forge 1.12.2 only)

- Source: the user-supplied local No Unicode project at `E:\Test\mod\nounicode`, version `1.0.0`.
- Integration was explicitly requested by the user. The supplied project contains
  no standalone source license or additional copyright notice; this records
  provenance and does not assert an external upstream license grant.

The `com.heihun.toolkits.legacy.core.UnicodePolicy` and
`LanguageManagerTransformer` implementations and their associated tests adapt
that project's Chinese automatic-Unicode filter. Package names and the hook
owner are relocated into HToolKits. The existing HToolKits loading plugin adds
the transformer only on the client; the original No Unicode mod entry point,
loading plugin, mod metadata and binary are not bundled. No font or language
assets are copied. The supplied source project is left unchanged. This feature
is not included in the Forge 1.20.1 or NeoForge 1.21.1 implementations.

### TabTPS

- Upstream: https://github.com/jpenilla/TabTPS
- Reference commit: `e0e55e98524643f85aeb0e80bad4411f1a5532a6`
- Copyright (c) 2020-2024 Jason Penilla
- License: MIT, included in `licenses/TabTPS-MIT.txt` and in every distribution JAR.

The `com.heihun.toolkits.tabtps.RollingAverage` and `TickTimes` implementations
are adaptations of upstream's utilities. TPS/MSPT window sizes, performance
thresholds, display types and core command behavior follow TabTPS. These
utilities retain upstream's attribution to Daniel Ennis/Aikar and William
Blake Galbreath/BillyGalbreath for their MIT-licensed Paper implementations.

HToolKits adds optional Forge/NeoForge telemetry transports, a client-only TPS
estimate, native Minecraft displays and configuration without the upstream
Paper/Sponge, Adventure, Cloud or Configurate dependencies. This is an adapted
port, not the upstream TabTPS distribution or its network protocol.

### Optional YetAnotherConfigLib integration

- Upstream: https://github.com/isXander/YetAnotherConfigLib
- Distribution: https://modrinth.com/mod/yacl
- Upstream license: LGPL-3.0-or-later.

The Forge 1.20.1 and NeoForge 1.21.1 targets compile an optional configuration
screen against the YACL v3 public API. YACL is not embedded, shaded or otherwise
redistributed in HToolKits. Users may install the matching YACL distribution
separately; it is not required for HToolKits's commands or configuration files.

### Optional Iris / Oculus night-vision compatibility

- Iris: https://github.com/IrisShaders/Iris
- Oculus (Forge port): https://github.com/Asek3/Oculus
- Reference distributions declare LGPL-3.0-only in their mod metadata (versions listed above).
- Shader uniform reference: https://shaders.properties/current/reference/uniforms/status/

HToolKits optionally intercepts the shader renderer's `nightVision` uniform
supplier, using string-target client mixins for the modern and legacy Iris
package names. No Iris/Oculus implementation, shader-pack files or binaries are
copied, bundled or redistributed. This integration is not an Iris or Oculus
distribution and does not require either mod for normal HToolKits operation.

### Optional Xaero map compatibility

- Distribution: https://modrinth.com/mod/xaeros-world-map
- The inspected modern World Map 1.39.12 and 1.47.0 metadata declares All Rights Reserved.
- HToolKits provides its own reflection bridge and client hooks, calling the native map and
  optional minimap waypoint interfaces. It does not bundle Xaero source, implementation
  classes, binaries, resources or XaeroLib. This is compatibility code, not an open-source
  port or a grant to redistribute those projects.
