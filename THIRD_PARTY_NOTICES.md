# 第三方来源与许可证 / Third-party notices

## 范围与许可证清单

核对日期：2026-12-13。以下区分**已移植的代码/文本**与**仅作可选兼容的外部项目**；不是把所有项目统一改成 MIT，也不是对外发布的授权证明。

- 根目录 `LICENSE` 是 HToolKits 自有代码的现有 MIT 许可证，保留 `Copyright (c) 2026 Gamma contributors`，不覆盖第三方权利或补足缺失的授权。
- GitHub 仓库初始提交 `259f09b` 中的 MIT `LICENSE` 原文另存为 `licenses/HToolKits-GitHub-MIT.txt`，保留 `Copyright (c) 2026 SuperHeiHun`；不以导入代码为由覆盖任一原有署名。
- 三个普通 Mod JAR 都包含 `LICENSE`、本文件及 `licenses/` 下的许可证/索引。具体原文位置见 [`licenses/README.md`](licenses/README.md)。
- 许可不明的来源只记录事实，不擅自添加 MIT、年份或版权人。AntiBoom 另有作者直接授权记录，但这不等于仓库具有标准开源许可证；“公开可见”“用户要求移植”和“注明出处”本身也不等于已获得开源许可。
- **2026-12-13 权属确认：**用户确认 HToolKits 的 FreeLook 与 No Unicode 均为其原创实现并由其持有相关权利，且并非改编自曾提供的本地 FreeLook / No Unicode 项目。此前把这两个 HToolKits 功能登记为本地项目移植的说法现予更正；本清单保留的本地项目资料仅作历史核查记录，不作为 HToolKits 功能的来源或许可依据。既有许可证文本原样保留。

### 已移植的代码与配置文本

| 来源 | 使用范围 | 许可证依据 | 分发时保留 / 待确认事项 |
| --- | --- | --- | --- |
| [TabTPS](https://github.com/jpenilla/TabTPS) | 三个普通版本的统计工具与功能适配，尤其 `RollingAverage` / `TickTimes` | 参考提交 `e0e55e98524643f85aeb0e80bad4411f1a5532a6` 的 `license.txt`：MIT；Copyright (c) 2020-2024 Jason Penilla | 原文为 `licenses/TabTPS-MIT.txt`，保留版权、许可和免责声明；保留继承的 Daniel Ennis/Aikar、William Blake Galbreath/BillyGalbreath 署名，不为其编造版权年份。 |
| HToolKits FreeLook（用户原创） | 三个普通版本的自由视角功能 | 用户于 2026-12-13 确认其原创并持有相关权利；不改编自本地 `E:\Test\mod\freelook` 项目 | 按 HToolKits 自有实现记录。`licenses/FreeLook-MIT.txt` 仅保留为曾提供项目的历史元数据说明，不适用于 HToolKits FreeLook；不据此归属 `com.example` 或声称 HToolKits 代码源自该项目。 |
| [AntiBoom](https://github.com/Minecraft-InCraftTime-Server/antiboom) | 三个普通版本的防爆规则适配；默认配置文本被保留 | 参考提交 `4e9d6a0f5e3c1051897ae21d05c6b74dc2410afb` 无 LICENSE；`plugin.yml` 作者 MinesunshineOne；2026-12-12 作者对用户明确回复“随便用” | **已取得作者直接授权使用**，但不是标准开源许可证，不能擅自标为 MIT 或其他 OSI 许可证。保留来源、作者与默认配置文本说明；授权证据为用户提供的作者私信截图，不将其伪装成上游 LICENSE。 |
| HToolKits No Unicode（用户原创） | 仅 Forge 1.12.2 的中文字体修复功能 | 用户于 2026-12-13 确认其原创并持有相关权利；不改编自本地 `E:\Test\mod\nounicode` 项目 | 按 HToolKits 自有实现记录。曾提供项目的无许可证资料仅保留为历史核查背景，不构成 HToolKits 功能的来源或权利依据。 |

### 仅作可选 API / 接口兼容，不内嵌其实现

| 外部项目 | 核对到的许可证 / 声明 | 当前使用方式 |
| --- | --- | --- |
| [YACL v3](https://github.com/isXander/YetAnotherConfigLib) | LGPL-3.0-or-later；参考分发包 3.6.6 / 3.8.2 的 Mod 元数据 | 两个现代版本仅 `compileOnly` 引用公开 API；实现、资源和 JAR 不打入 HToolKits，用户另行安装。 |
| [Iris](https://github.com/IrisShaders/Iris) / [Oculus](https://github.com/Asek3/Oculus) | LGPL-3.0-only；参考分发包 Iris 1.7.6 / 1.8.12 / 1.8.14-beta.1、Oculus 1.6.15a / 1.7.0 / 1.8.0 的 Mod 元数据 | 两个现代版本以字符串目标 Mixin 兼容夜视 uniform；未复制或内嵌其实现、光影包、资源或二进制。 |
| [Xaero's World Map](https://modrinth.com/mod/xaeros-world-map) 及其可选 Minimap 接口 | 参考现代版 World Map 1.39.12 / 1.47.0 元数据声明 All Rights Reserved；不将其标为开源 | 自有反射桥接 / 客户端钩子调用原生菜单与传送许可；未复制或内嵌地图/小地图实现、资源或 JAR。 |

以上为所核对版本的声明，不代表未来版本的许可。这里只记录当前兼容方式，不构成“只要不内嵌就没有许可义务”的法律结论；若整合包另行分发这些 Mod、修改其实现或改变链接/打包方式，应按各自完整条款另行审查。未内嵌的项目不在 `licenses/` 中伪装成“已分发的第三方实现”。

### 构建依赖

- 离线拼音表 `assets/htoolkits/search/pinyin.tsv.gz` 由 ICU4J 73.2 的 `Han-Latin; Latin-ASCII` 逐字转写生成，仅保留可转为拉丁字母的汉字读音；不内嵌 ICU 实现。原始许可随包保留于 `licenses/ICU-73.2.txt`，来源 https://github.com/unicode-org/icu/releases/tag/release-73-2 。逐字表不提供词语级多音字消歧，未收录字符仍可按原文搜索。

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

### FreeLook（HToolKits 自有实现，三个普通版本）

用户于 2026-12-13 确认 HToolKits FreeLook 为其原创并持有相关权利，且不是改编自曾提供的 `E:\Test\mod\freelook` 项目。该本地项目及其 `fabric.mod.json` 中的 MIT / `com.example` 元数据仅属于历史核查背景，不是 HToolKits FreeLook 的来源、作者或许可依据。

HToolKits 在 Forge 1.12.2、Forge 1.20.1 和 NeoForge 1.21.1 提供独立镜头、切换/恢复生命周期、距离与灵敏度设置及视角保护；沿用 HToolKits 自有入口、客户端事件、coremod/Mixin 基础设施。Fabric API/Loader、ModMenu、access widener 和 YACL 实现均未内嵌；YACL 在两个现代 Target 仍为可选依赖，三个版本均保留 F8 原生配置回退。

`licenses/FreeLook-MIT.txt` 中的 MIT 正文及元数据归属原样保留，仅作为曾提供项目的历史材料随清单索引；它不适用于 HToolKits FreeLook，也不表示 HToolKits 代码改编自该项目。

### No Unicode（HToolKits 自有实现，仅 Forge 1.12.2）

用户于 2026-12-13 确认 HToolKits No Unicode 为其原创并持有相关权利，且不是改编自曾提供的 `E:\Test\mod\nounicode` 项目。此前把 HToolKits 的字体修复实现记录为该本地项目的移植，现予更正；该本地项目资料仅是历史核查背景，不作为 HToolKits 功能的来源或权利依据。

`com.heihun.toolkits.legacy.core.UnicodePolicy` 和 `LanguageManagerTransformer` 属于 HToolKits 实现。现有 HToolKits loading plugin 仅在客户端注册 transformer；不添加 No Unicode Mod 入口、独立加载插件、mod metadata 或二进制，不复制字体或语言资源。该功能仅适用于 Forge 1.12.2，不在 Forge 1.20.1 或 NeoForge 1.21.1 实现。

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
