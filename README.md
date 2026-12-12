# HToolKits — Gamma、TabTPS、自由视角与地图增强

伽马调整、纯视觉夜视、指定状态效果粒子隐藏、FreeLook 自由视角、TabTPS 性能监控及可选 Xaero 大地图增强工具集，支持 Forge 1.12.2、Forge 1.20.1 和 NeoForge 1.21.1。Gamma、粒子隐藏、FreeLook 和地图增强仅在客户端运行；TabTPS 支持可选双端安装。

Forge 1.12.2 另内置 **No Unicode 中文字体修复**：中文不再自动强制使用全局 Unicode 字体，保留中文字符回退和玩家手动“强制使用 Unicode 字体”选项；不影响其他两个版本。

## 功能支持表

以下列出三套 **Mod 1.0.2** 的已实现范围。✅ 支持；➖ 不提供；“可选”表示需另装对应依赖。编译、单测和静态检查不等于实际整合包或游戏内验收通过。

| 功能 | Forge 1.12.2 | Forge 1.20.1 | NeoForge 1.21.1 | 安装要求 / 说明 |
| --- | --- | --- | --- | --- |
| 普通 Gamma 调整 | ✅ | ✅ | ✅ | 仅客户端；数值范围 `[-500, 500]`，实际亮度受渲染流程影响 |
| Gamma 修改配置模式 / 每秒锁定 | ➖ | ✅ | ✅ | 仅客户端；运行时修改游戏 Gamma 选项，旧命令仍为 `enhanced` / `lock` |
| 纯视觉夜视 | ✅ | ✅ | ✅ | 仅客户端；不添加真实药水、图标或粒子 |
| Iris / Oculus 夜视接口兼容 | ➖ | 可选 Oculus | 可选 Iris | 需对应光影 Mod，光影包须支持 `nightVision`；不保证所有光影包有效 |
| 隐藏指定状态效果粒子 | ✅ | ✅ | ✅ | 仅自己、纯客户端；按效果注册表 ID 查找，支持 Mod 注册效果，不移除效果本身 |
| FreeLook 自由视角 | ✅ | ✅ | ✅ | 仅客户端；V 切换，保留穿墙镜头行为；不要求独立 FreeLook |
| F8 配置入口 | 原生 FreeLook 页 | YACL / 原生 FreeLook 页 | YACL / 原生 FreeLook 页 | 现代版无 YACL 时只提供原生 FreeLook 设置页，其他功能可用命令/文件配置 |
| YACL 图形配置 | ➖ | 可选 YACL v3 | 可选 YACL v3 | 现代版涵盖 Gamma、夜视、TabTPS、Xaero、FreeLook、AntiBoom 和粒子隐藏 |
| `/htk` 客户端配置命令 | ✅ | ✅ | ✅ | 不要求 OP；1.12.2 不提供 `gamma enhanced` / `gamma lock` |
| TabTPS 客户端 TPS 估算 | ✅ | ✅ | ✅ | 仅装客户端可用；真实 MSPT、服务端内存/CPU 显示 `N/A` |
| TabTPS 服务端实测 / 查询 | ✅ | ✅ | ✅ | 服务端安装后提供实测；客户端 HUD 实测需双方安装对应版本 |
| Tab / BossBar / ActionBar 性能显示 | ✅ | ✅ | ✅ | 客户端三种显示默认关闭；可显示客户端估算或服务端实测 |
| Xaero 大地图双击 / 路径点优先传送 | 可选 | 可选 | 可选 | 需对应 Xaero World Map；沿用原生许可/菜单，不绕过服务器权限；Minimap 非必需 |
| No Unicode 中文字体修复 | ✅ | ➖ | ➖ | 仅 1.12.2 客户端；保留手动强制 Unicode 和中文字符回退 |
| AntiBoom 爆炸 / 装饰实体 / XYZ 区域保护 | ✅ | ✅ | ✅ | 逻辑服务端功能；仅客户端对远程服无效，各版本实体能力差异见下文 |
| AntiBoom 风弹防护 | ➖ | ➖ | ✅ | 仅 1.21.1 存在风弹；旧版保留配置键但无该实体 |

## 工作区结构

工作区位于 `E:\Test\mod\HToolKits`，Java 基础包名与 Gradle group 均为 `com.heihun.toolkits`。所有版本源码、资源、测试及中间构建输出位于 `targets/`，正式 JAR 构建后另汇总到根目录 `output/`：

```text
HToolKits/
├─ build.ps1                  # 统一构建入口
├─ gradlew / gradlew.bat      # 新版本共用 Gradle 8.8 Wrapper
├─ gradle/wrapper/
├─ output/                    # 三个普通版本的正式 JAR 汇总（自动复制）
├─ targets/
│  ├─ shared/src/main/        # 新版共用逻辑/资源，及 Java 8 TabTPS/Xaero/FreeLook 核心
│  ├─ forge-1.12.2/           # 独立源码、构建配置及 Gradle 4.9 Wrapper
│  │  ├─ src/
│  │  └─ build/libs/          # 1.12.2 生产 JAR
│  ├─ forge-1.20.1/
│  │  ├─ src/                # main、test、smoke
│  │  └─ build/libs/          # 1.20.1 生产 JAR
│  └─ neoforge-1.21.1/
│     ├─ src/
│     └─ build/libs/          # 1.21.1 生产 JAR
├─ LICENSE
└─ README.md
```

正式 Mod ID 为小写 `htoolkits`（Minecraft 不允许使用大写 Mod ID），显示名为 `HToolKits`，JAR 命名为 `HToolKits-<加载器>-<MC版本>-<版本号>.jar`。保留原有按键绑定标识及 Gamma 配置文件名；客户端配置可用统一的 `/htk` 指令修改，TabTPS 使用独立配置文件。各版本仍是独立 Gradle 工程，避免 Gradle 4.9 / 8.8 与不同 JDK 的兼容性冲突；缓存和运行目录也位于相应 target 内。

## 安装

按游戏与加载器选择对应版本，JAR **不能跨版本混用或同时安装**：

| Minecraft | 加载器 | Java | Mod 文件 |
| --- | --- | --- | --- |
| 1.12.2 | Forge 14.23.5.2860 | 8 | `output/HToolKits-forge-1.12.2-1.0.2.jar` |
| 1.20.1 | Forge 47.2.0 或更新的 47.x | 17 | `output/HToolKits-forge-1.20.1-1.0.2.jar` |
| 1.21.1 | NeoForge 21.1.148 或更新的 21.1.x | 21 | `output/HToolKits-neoforge-1.21.1-1.0.2.jar` |

- 将所选 JAR 放入对应客户端的 `mods` 文件夹。
- 从旧 Gamma 版本升级时，先移除旧 `gamma-*.jar`，不要与 HToolKits 同时安装；`config/gamma-client.toml`、`config/gamma.cfg` 和 TabTPS 配置可原样保留。双端遥测请同步升级对应客户端与服务端，新版通道为 `htoolkits:tabtps_v1`，不兼容旧 `gamma:tabtps_v1` 通道；1.12.2 的 `htk_tabtps_v1` 通道不变。
- Gamma 仅需客户端安装，服务端无需安装。请遵守服务器关于亮度辅助功能的规则。
- TabTPS 可选安装到服务端，以提供真实 TPS、MSPT、进程堆内存和 CPU 数据；只安装客户端仍可连接未安装该 Mod 的服务器。
- Xaero 大地图增强需要客户端另外安装对应版本的 [Xaero's World Map](https://modrinth.com/mod/xaeros-world-map)，这是**可选依赖**；未安装不影响其他功能。不要求安装 Xaero Minimap；Xaero 新版自身要求的 XaeroLib 等依赖仍须按其说明安装，HToolKits 不包含这些 Mod。
- Forge 1.20.1 / NeoForge 1.21.1 可选安装 [YetAnotherConfigLib v3（YACL）](https://modrinth.com/mod/yacl) 以使用图形配置界面；未安装仍可正常使用指令和原配置文件。1.12.2 不接入 YACL。
- 夜视可选兼容 NeoForge 1.21.1 的 Iris，以及 Forge 1.20.1 的 Oculus（Iris 的 Forge 移植）；无须安装这些 Mod 才能使用 HToolKits。其他光影、OptiFine 或完全重写光照流程的渲染 Mod 不保证兼容，具体亮度仍取决于光影包。
- 1.12.2 已合入 No Unicode 功能，无需再安装独立的 `nounicode-*.jar`，建议移除它以避免重复 coremod。希望英文/数字恢复默认字体时，在“选项 → 语言”中将“强制使用 Unicode 字体”设为“关”；手动开启仍生效。不需要服务器安装字体补丁。
- 三个版本均已移植 FreeLook，无需安装独立 FreeLook、Fabric API、ModMenu 或新的必需前置。避免与其他同时接管摄像机/鼠标的自由视角 Mod 混用；服务端无需安装此功能。

## 第三方来源与开源协议

完整清单、来源版本、署名和分发注意事项见 **[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)**，许可文件索引见 **[licenses/README.md](licenses/README.md)**；三个普通 JAR 都随包保留这些记录。

| 来源 | 协议 / 当前状态 | 是否合入实现 |
| --- | --- | --- |
| [TabTPS](https://github.com/jpenilla/TabTPS) | MIT，保留 Jason Penilla 版权及继承的 Paper 工具署名 | 是，适配统计工具和功能；许可原文在 `licenses/TabTPS-MIT.txt` |
| 本地 FreeLook | 元数据声明 MIT，作者填写 `com.example`，未附独立 LICENSE / 年份 | 是；按声明整理的许可文本在 `licenses/FreeLook-MIT.txt`，实际作者信息仍待确认 |
| [AntiBoom](https://github.com/Minecraft-InCraftTime-Server/antiboom) | 参考提交未附许可证，**授权待确认** | 规则适配与默认配置文本；不能因注明来源就认为可自由分发 |
| 本地 No Unicode | 所提供工程未声明明确许可证，**授权待确认** | 仅 1.12.2；不擅自套用 MIT |
| [YACL v3](https://github.com/isXander/YetAnotherConfigLib) | LGPL-3.0-or-later（参考版本） | 否，仅可选公开 API，用户另行安装 |
| [Iris](https://github.com/IrisShaders/Iris) / [Oculus](https://github.com/Asek3/Oculus) | LGPL-3.0-only（参考版本） | 否，仅夜视接口兼容，不内嵌实现或光影资源 |
| [Xaero World Map](https://modrinth.com/mod/xaeros-world-map) / 可选 Minimap 接口 | 参考现代 World Map 元数据为 All Rights Reserved，不标作开源 | 否，仅自有反射桥接 / 钩子，不内嵌其实现；暂无已核实的官方 GitHub 源码地址，链接为官方发布页 |

FreeLook 和 No Unicode 为本地提供的项目，这里不列 GitHub 链接。

根目录 MIT `LICENSE` 不会替第三方补充授权。**对外发布前，应先确认 AntiBoom（包括默认配置文本）、No Unicode 的许可或其他权利依据，并核实 FreeLook 的元数据署名**；本次整理不改许可证、不声称所有来源都已获开源授权。

## 当前版本：三套构建统一为 1.0.2

按使用者明确要求，三个 target 均升级为 **1.0.2**。除保留原有功能外，本版新增统一的 `/htk` 配置命令，并将客户端 `/tabtps` 简化为三个显示开关。1.12.2 已另合入 No Unicode 中文字体修复；升级时替换旧 JAR，不要重复安装，原配置无需删除。

### TabTPS 进入世界崩溃修复（已包含在 1.0.2）

- 修复 `MetricsSample.estimated → ClientMetrics.view` 的 `IllegalArgumentException: Missing stats.`：首次使用 TickStats 时的循环静态初始化会让“未知统计”常量成为 `null`，随后在进入世界、等待数据或客户端估算时崩溃。三个 target 共用的核心已修复；缺失的 MSPT、服务端内存和 CPU 仍为 `N/A`，不伪造数据。
- 该修复轮曾通过 111 项单元测试，以及三个实际 JAR 在 Java 8 / 17 / 21 上各 7 种独立冷启动顺序、等待/估算、实测过期和重连回归检查；该轮仅两个 TabTPS 核心类变化。增加地图安全模式后，Forge 1.20.1 的 **124 项单元测试全部通过**，原协议、Gamma、可选兼容及许可证保留；本次 1.12.2 的 No Unicode 测试另列。
- 未启动 Minecraft 或服务器，仍需使用者重新进入原世界/整合包进行游戏内验收。

## FreeLook 自由视角（三个普通版本）

移植自使用者指定的本地 `E:\Test\mod\freelook`（原消息中的 `freeloo` 为目录拼写遗漏）。仅合入当前三套普通 Mod，不增加 Fabric 构建。

- **V：切换自由视角**。开启时切换为后置第三人称，鼠标只转动独立摄像机，不临时或永久改写玩家 yaw/pitch，不替换玩家/摄像实体，也不主动发送自由镜头角度。原版移动和网络照常；移动、交互、攻击仍按玩家本身的朝向。
- **F8：打开配置页**。现代版安装可选 YACL 时打开 HToolKits 配置中的 FreeLook 分类；未安装则打开原生 FreeLook 界面。1.12.2 使用原生界面。总开关关闭时仍可按 F8 重新打开设置，支持在原版控制设置中改键/取消绑定。
- 开启时记录原第一人称/后置第三人称/前置第三人称；关闭或保存禁用配置后恢复。断线、换世界/玩家、死亡、睡眠或切换到其他摄像实体时自动退出，不自动在新世界重新开启。摄像机接管状态不写入配置，重启默认未接管。
- 接管期间屏蔽原版 F5，退出后恢复正常切换。现代版通过原版视角 setter 拦截；1.12.2 处理原版 Minecraft 中的视角字段写入，**不保证拦截其他 Mod 直接写字段或替换整套摄像机**。旧版调试摄像机启用时不接管。
- 保留原版鼠标灵敏度、反转及平滑处理，只在最终玩家 `turn` 调用处转交镜头。V/F8 只在世界内、窗口有焦点、无聊天/背包/菜单时响应，长按不重复切换；菜单中的按键不延迟带回游戏。已开启时打开菜单不会把鼠标增量转发给玩家。
- 沿用来源 Mod 的**穿墙镜头**：按指定距离从玩家插值眼睛位置拉出，不进行墙壁碰撞缩短。请遵守服务器与整合包规则；这不是可任意飞行、传送或改变玩家位置的 Freecam。

所有版本使用独立客户端文件 **`config/htoolkits-freelook.properties`**：

```properties
enabled=true
cameraDistance=4.0
sensitivity=1.0
```

| 设置 | 范围 / 行为 |
| --- | --- |
| `enabled` | 功能总开关，默认 true；不代表启动时自动接管镜头 |
| `cameraDistance` | 0.5–16 格，默认 4 |
| `sensitivity` | 在原版灵敏度上额外乘以 0.05–5，默认 1 |

GUI 编辑使用独立草稿，**只有保存才写盘并应用**，取消/Esc 不修改实时设置；恢复默认也需保存。坏配置加载失败保留原文件并记录日志，不自动覆盖；正常保存保留未知键。手改文件后重启客户端，GUI 保存则立即生效。不会覆盖或自动迁移原项目的 `config/freelook.json`，不更改 Gamma/TabTPS 的原配置。

YACL 仍然可选，不内嵌任何 YACL 实现。来源声明的 MIT 许可及 `com.example` 作者归属见 `licenses/FreeLook-MIT.txt` 和 `THIRD_PARTY_NOTICES.md`。自动化检查仅运行纯 Java 状态/配置测试、读取原生类字节及校验注入目标，**不等于实际摄像机、GUI、OptiFine/Iris/Oculus 或整合包兼容已验收**。

本轮三套 `--offline build` 全部通过：Java 8 / Forge 1.12.2 **40 项**、Java 17 / Forge 1.20.1 **143 项**、Java 21 / NeoForge 1.21.1 **19 项**，合计 **202 项测试**，0 失败/错误/跳过。其中共用 16 项 FreeLook 状态/输入/配置合约在三个 JDK 上分别执行；现代版各有 3 项原生 Mixin 目标静态检查，旧版有 5 项新增字节码检查，原 No Unicode 19 项及现代版原 124 项均保留。旧版另外读取实际 Forge SRG 的 EntityRenderer/Minecraft 进行结构不变、重复转换与 ASM BasicVerifier 检查；Forge 1.20.1 打包 refmap 和重混淆后的相机 shadow 方法已与原生 SRG 签名核对。

如需单独重做旧版生产 SRG 字节码检查（仅静态读取，不启动游戏）：

```powershell
.\targets\forge-1.12.2\build.ps1 -Tasks @('--offline', 'auditFreeLook', '-PnativeJar=C:\Path\To\forge-1.12.2-14.23.5.2860-srg.jar')
```

## AntiBoom 防爆保护（三个普通版本，双端安装）

移植自 [Minecraft-InCraftTime-Server/antiboom](https://github.com/Minecraft-InCraftTime-Server/antiboom)（参考提交 `4e9d6a0`，插件版本 1.0.4，作者 MinesunshineOne；仓库未附 LICENSE 文件，来源记录见 `THIRD_PARTY_NOTICES.md`）。功能与配置项与原插件保持一致，实现改为 Minecraft Mod 的服务端事件 / 1.12.2 核心变换器，不打包、不依赖 Bukkit/Paper/Folia。

### 功能

- **爆炸源模式**：`creeper`（苦力怕）、`ghast-fireball`（恶魂火球）、`ender-dragon`（末影龙）、`sulfur-cube`（硫方怪，仅存在于对应新版本）分别设为 `protect`（阻止破坏方块）、`allow`（允许破坏）、`firework`（展示无伤害烟花并阻止破坏）。恶魂火球按发射者是否为恶魂判定，来源实体仍按原版处理实体伤害。
- **装饰实体保护**：`explosion-protection.entities` 中的画、盔甲架、物品展示框（含荧光）、船/箱船（`boat`/`chest_boat` 支持 `oak_boat`、`bamboo_raft` 等别名）、拴绳不受爆炸与风弹伤害；`protect-support-blocks=true` 时同时保护这些挂饰背后的支撑方块。风弹防护为独立开关，仅对存在风弹的版本生效。
- **XYZ 区域防爆**：`explosion-protection.xyz-regions` 按世界 + 包围盒强制 `protect`/`firework`；区域内点燃的 TNT、TNT 矿车、苦力怕与硫方怪会在爆炸产生效果前被清除（不产生伤害、击退与爆炸包），床爆炸在区域内被取消。区域模式优先于爆炸源模式。
- **无伤害烟花**：替换的烟花只作视觉提示，不造成烟花伤害；苦力怕为苦力怕形、恶魂火球为红色、其余为默认暖色并带灰色渐隐，位置与原插件一致。
- **命令**：`/antiboom reload`（OP 等级 2）重载配置，输出与原插件相同的耗时提示；无参数显示用法。
- **可选 YACL 图形界面（仅 1.20.1/1.21.1）**：安装 YACL v3 后，Mod 配置页新增 **AntiBoom** 类别——爆炸方块保护、支撑方块保护、风弹开关，四个爆炸源的模式枚举（allow/protect/firework），以及爆炸/风弹两组实体清单。修改先保存在草稿，保存时校验整个配置、原子重写 `config/antiboom.yml` 并立即生效；未知配置项与 `xyz-regions` 原样保留（区域列表请直接编辑文件，保存会移除该文件的注释）。1.12.2 无 YACL，仍用文件与命令。

### 配置（config/antiboom.yml）

首次启动自动生成默认文件，内容与上游 `config.yml` 一致（模式默认：苦力怕/恶魂火球 `firework`，末影龙/硫方怪 `protect`；实体清单默认全开；区域默认为空）。手改文件后执行 `/antiboom reload` 或重启生效；文件损坏时按缺失值回退到代码默认（与 Bukkit 空配置一致），且**不会覆盖坏文件**。

```yaml
explosions:
  creeper: firework
  ghast-fireball: firework
  ender-dragon: protect
  sulfur-cube: protect
explosion-protection:
  enabled: true
  protect-support-blocks: true
  entities:
    painting: true
    armor_stand: true
    item_frame: true
    glow_item_frame: true
    boat: true
    chest_boat: true
    leash_knot: true
  xyz-regions: []
wind-charge-protection:
  enabled: true
  entities:
    painting: true
    armor_stand: true
    item_frame: true
    glow_item_frame: true
    boat: true
    chest_boat: true
    leash_knot: true
```

### 与原插件的边界差异

- **保护在逻辑服务端执行**：仅客户端安装时对远程服务器无效；单人/局域网/自己开服时生效。1.12.2 通过核心变换器实现，客户端与服务端都需要该 Mod 才能覆盖各自的爆炸路径。
- 区域世界名按 MC 维度 ID 匹配（1.20.1/1.21.1 为 `overworld`、`the_nether`、`the_end` 及自定义维度路径；1.12.2 为 `overworld`、`nether`、`the_end`），不是 Bukkit 的 `world` 文件夹名。
- 区域内苦力怕/TNT 在爆炸触发瞬间取消并消耗，而不是原插件在点燃瞬间移除；净效果相同（实体消失、无破坏、显示烟花）。
- 受保护实体从爆炸目标列表移除，因此也不受爆炸击退（Bukkit 取消伤害时仍会有击退）；这是实现差异，不影响“不受伤害”的语义。
- 1.12.2 没有末影龙吐息伤害类型与风弹实体：`DRAGON_BREATH` 伤害保护与风弹清单在该版本为预留配置；硫方怪同理（1.12.2/1.20.1 不存在该实体，配置键保留）。
- 该轮验证仅包含编译、单元测试、真实 JAR 的静态字节码审计（1.12.2 变换器针对实际 SRG 运行时）与分发检查；**未启动游戏或服务器**，实际爆炸保护、烟花显示、区域规则与整合包兼容需游戏内验收。

## 隐藏指定状态效果粒子（三个普通版本，仅自己）

- **纯客户端、仅本地玩家**：隐藏自己周围所选状态效果的环绕粒子；其他玩家/生物的粒子不变，别人看到你的粒子也不受影响。不要求服务端安装，不发送配置网络包。
- **按注册项查找**：从当前游戏的状态效果注册表动态枚举、补全和验证 `命名空间:路径`，包括 Mod 新增效果；不硬编码效果名称、数字 ID、粒子类型或颜色对应表。命令输入不存在的效果 ID 会被拒绝。
- **只隐藏粒子**：不删除/覆盖真实效果，不改持续时间、等级、HUD/背包图标、实际作用或同步数据。混合效果只排除勾选效果：1.12.2 / 1.20.1 按剩余可见效果重新计算原版混合颜色，1.21.1 按剩余效果各自的粒子工厂生成列表；未匹配到选择时完全保留原版粒子元数据。
- **默认不隐藏任何效果**。功能总开关默认开启但选择列表为空；关闭总开关会恢复原版粒子并保留选择，重新开启即可继续使用。

### 命令与图形界面

```text
/htk particles list                         # 查看当前注册的效果 ID
/htk particles minecraft:speed on           # 隐藏自己的速度效果粒子（示例）
/htk particles minecraft:speed off          # 不再隐藏该效果
/htk particles enabled off                 # 暂停全部粒子隐藏，保留选择
/htk particles enabled on                  # 恢复按选择隐藏
```

`on` 表示“隐藏该效果粒子”，`off` 表示“保留该效果原版粒子”。效果 ID 和 `on/off` 支持补全。现代版安装可选 YACL 后，在 **隐藏状态效果粒子** 类别中动态显示当前全部注册效果的本地化名称及完整 ID；每项开启即隐藏，保存后才应用，取消/Esc 不改变配置。1.12.2 无 YACL；现代版未安装 YACL 时均可使用上述命令。

### 配置与边界

三个版本统一使用 **`config/htoolkits-effect-particles.properties`**，首次生成：

```properties
enabled=true
hiddenEffects=
```

`hiddenEffects` 为逗号分隔的效果注册 ID，例如 `minecraft:speed,examplemod:custom_effect`（仅语法示例，后者须换成实际注册 ID）。命令/YACL 保存立即生效，手改文件后重启客户端。正常保存保留未知配置项与暂时卸载的 Mod 效果 ID；文件损坏时保留原文件并记录日志，不自动覆盖。新配置使用独立草稿和原子写入，不改 Gamma、TabTPS、FreeLook 的文件。

此功能拦截标准状态效果粒子生成路径，**不覆盖 Mod 绕过该流程独立生成的自定义粒子**（如自定义渲染器、独立网络粒子）；NeoForge 服务端 `EffectParticleModificationEvent` 替换的粒子不保证保留其服务端定制形式。粒子已经生成的短暂残留会自然消失，不清空全局粒子系统。第三方完全替换该粒子流程或相同注入点时须另做整合包兼容验收。仅进行编译、单测与原生字节码静态验证，不代表游戏视觉已验收。

## 中文自动 Unicode 字体修复（仅 Forge 1.12.2）

根据使用者要求，合入本地 `E:\Test\mod\nounicode` 的 No Unicode 功能，作为 HToolKits 现有 coremod 的客户端补丁，不再注册独立的 `nounicode` Mod，也不添加前置依赖。

- `zh`、`zh_*`、`zh-*`（不区分大小写，包括简体/繁体中文）不再自动打开全局 Unicode 字体；英文和数字使用默认字体，中文字符仍走原版 Unicode 字形回退。
- 玩家手动开启“强制使用 Unicode 字体”时，继续使用 Unicode 字体；其他语言保留原版自动判断。
- 只修改 `LanguageManager.isCurrentLocaleUnicode()` / `func_135042_a` 的返回结果，启动、语言切换和资源重载使用同一逻辑；不逐帧/逐 tick 重写字体状态，不修改字体资源、语言文件或 `options.txt`，没有新增配置文件。
- 保留原版调用处的 `语言自动判断 || forceUnicodeFont`。依赖此判断的 GUI 缩放也会恢复为非强制 Unicode 时的原版规则，不只影响文字外观。
- 专用服务器不注册此字体变换器；原有 Gamma、夜视、地图增强及 TabTPS 可选双端功能不变。1.20.1 和 1.21.1 没有合入此功能。
- 不是中文输入法修复。OptiFine、自定义字体和其他修改相同方法的 coremod 仍需实际整合包验收。

原始 `nounicode` 工程保持不变；本地来源与许可证情况记录于 `THIRD_PARTY_NOTICES.md`。实际字体显示、GUI 缩放、语言切换及 F3+T 重载由使用者验收，不将单元测试视为游戏渲染验收。

## Gamma 指令

| 指令 | 功能 |
| --- | --- |
| `/gamma <数值>` | 设置伽马并开启，限制为 -500 到 500，例如 `/gamma -250` 或 `/gamma 10` |
| `/gamma on` | 使用已保存的数值开启 |
| `/gamma off` | 关闭伽马并恢复修改配置模式下保存的游戏伽马值 |
| `/gamma toggle` | 切换伽马开关 |
| `/gamma enhanced [on\|off\|toggle]` | 切换修改配置模式；直接写入游戏 Gamma 选项，兼容读取该选项的自定义光照贴图 |
| `/gamma lock [on\|off\|toggle]` | 切换锁定；修改配置模式开启时每秒检查一次并恢复目标值 |
| `/gamma`、`/gamma status` | 查看状态；无参数时也显示用法 |
| `/nightvision`、`/nightvision toggle` | 切换客户端夜视 |
| `/nightvision on`、`/nightvision off` | 开启、关闭夜视 |
| `/nightvision status` | 查看夜视状态 |

这些指令在客户端执行，不要求 OP 权限，也不发送服务端药水指令。普通模式仍通过 Gamma 自身的光照贴图注入调整亮度；**修改配置模式**直接改写游戏的 Gamma 选项，关闭伽马或该模式时恢复原值。锁定只在该模式实际生效时运行，每秒检查一次，不会每 tick 轮询。

“修改配置模式”是原 Gamma 增强模式的**名称变更**，功能和存储格式不变：仍使用 `/gamma enhanced`、`/htk gamma enhanced on|off`、`visuals.enhancedGammaEnabled` 与原翻译键，无需迁移旧配置。它修改的是运行中的游戏选项，**不主动把该 Gamma 值保存进 `options.txt`**。
伽马值限制为 **-500 到 500**（含边界），并拒绝超出范围的值、NaN 与无穷值；该限制适用于 1.12.2、1.20.1 和 1.21.1，画面亮度仍受最终颜色范围限制。

## 快捷键

- **G**：切换伽马。
- **N**：切换客户端夜视。
- **V**：切换 FreeLook 自由视角。
- **F8**：打开配置页（现代版装有可选 YACL 时打开 HToolKits 配置，否则打开 FreeLook 原生设置）。
- 在「选项 → 控制 → 按键绑定 → HToolKits · 亮度与夜视」中修改或取消绑定（1.12.2 使用连字符分隔）。
- 仅在游戏内、窗口有焦点、未打开聊天/背包/菜单时生效。长按不会连续切换。
- 快捷栏上方显示切换提示。G/N 与指令共享状态并自动保存；FreeLook 的接管状态只保留在当前会话，设置在配置界面保存。

## 夜视与配置

夜视只调整本地光照贴图、雾颜色及可选 Iris/Oculus 的夜视参数，不添加真实药水效果，因此没有粒子、HUD 图标或背包效果栏条目。只要开关保持开启，就不会过期或因剩余时长而闪烁。关闭后，真实夜视药水仍按原版行为生效。

不会移除真实的失明/黑暗效果，也不会去除距离雾。与伽马同时启用时，高伽马可能让两者的视觉差异不明显。

首次安装伽马、修改配置模式、锁定和夜视默认关闭，伽马设定值为 **10.0**。1.20.1/1.21.1 设置保存在游戏目录的 `config/gamma-client.toml`，1.12.2 设置保存在 `config/gamma.cfg`；重启、换世界、重生后保留状态。修改配置模式仅在运行时改写游戏 Gamma 选项，不通过原版 setter 限制到 0–1；不会主动将配置值保存到原版 `options.txt`，Mod 会单独记住并恢复启用前的原值。

### Iris / Oculus 光影夜视

1.21.1 使用对应的 **Iris（NeoForge）**；1.20.1 Forge 使用 **Oculus**。安装后无需额外开关，仍用 **N**、`/nightvision on|off|toggle` 或 YACL 的「纯视觉夜视」控制。

- Iris/Oculus 不只读取原版光照贴图，还会独立计算光影的 `nightVision` uniform。HToolKits 在世界已加载且摄像机为本地玩家时，将该参数提供为稳定的 **1.0**；不伪造真实药水实例，不写入其他实体效果。
- 关闭夜视或切换到其他实体/自由摄像机时，不覆盖该参数，保留 Iris/Oculus 原有的真实夜视药水、潮涌能量及摄像机处理。失明、黑暗和雾距离的处理不变。
- **光影包必须使用并支持 `nightVision` 参数**。若光影包关闭、忽略或自行重写夜视效果，可能仍看不出亮度变化；此兼容不保证所有光影包，也不会修改光影包文件。
- Iris/Oculus 均为客户端可选兼容，不添加编译依赖，不内置其代码；未安装时跳过注入，不影响原版夜视。兼容新 `net.irisshaders.iris` 和旧 `net.coderbot.iris` 包名。
- 静态参考分发包：Oculus **1.6.15a / 1.7.0 / 1.8.0**（Forge 1.20.1）、Iris **1.8.12 / 1.8.14-beta.1**（NeoForge 1.21.1）。1.12.2 保持原夜视实现，不新增 Iris/OptiFine 兼容；本工程不因此新增 Fabric 构建。

## TabTPS：可选双端监控

本功能是 [jpenilla/TabTPS](https://github.com/jpenilla/TabTPS) 的适配移植，参考提交为 `e0e55e98524643f85aeb0e80bad4411f1a5532a6`。移植了时间加权 TPS 滚动平均、MSPT 平均/最小/最大统计、颜色阈值、三种显示和核心查询指令，并为当前三个 target 实现可选通信。MIT 许可及来源说明见 `licenses/TabTPS-MIT.txt` 和 `THIRD_PARTY_NOTICES.md`，也包含在每个 JAR 中。

### 数据来源

| 安装方式 | 行为 |
| --- | --- |
| 客户端与服务端均安装对应版本 | 服务端每秒向协议匹配的客户端推送一次实测 TPS、MSPT、堆内存、CPU 和玩家数；客户端本地显示，来源标记为 `[S]` |
| 仅安装客户端 | 使用原版时间同步包估算 TPS，来源标记为 `[C]`；MSPT、服务端堆内存和 CPU 显示 `N/A`，不会用 FPS、`1000 / TPS` 或客户端 JVM 数据冒充 |
| 仅安装服务端 | 允许未安装客户端 Mod 的玩家连接；可使用服务端查询指令，但客户端三种可切换显示需要客户端安装 HToolKits |

- 不要求安装原版 TabTPS；不兼容上游 TabTPS 的配置或通信协议。
- TPS 滚动窗口为 5 秒、1 分钟、5 分钟、15 分钟；沿用上游的时间加权算法，服务端窗口初始值为 20 TPS。
- MSPT 为服务端 tick 执行时间，不含 tick 间的休眠；窗口为最近 100、200、1200 个 tick（正常 20 TPS 下约 5、10、60 秒）。
- 客户端 TPS 估算需要先收到两次有效时间同步包，最高按原版 20 TPS 显示，可能受网络抖动影响；服务器修改 tick 速率时，估算不代表真实速率。
- 来源标记默认显示：`[S]` 表示服务端实测，`[C]` 表示客户端估算；无可用数据时显示“等待数据”。可使用下方的 `source.enabled` 配置隐藏来源标记，不影响指标本身及 `N/A` 提示。
- 服务端实测数据超过 5 秒未更新时会退回新鲜的估算数据，否则进入等待数据状态；断线、换服务器后清除旧数据。不会把失效的旧实测值永久显示为实时数据。
- Ping 使用游戏玩家列表中的延迟信息，不主动发起额外 ping；`/pingall` 是客户端可见玩家的延迟汇总。
- 内存为服务端 JVM 的堆 used/committed/max；CPU 为该进程的使用率，不是整机 CPU。在单人/内置服务器中，客户端与服务端共用 JVM，因此内存和 CPU 也包含客户端部分。

### 显示与指令

三种显示**默认均关闭**，按需启用。客户端命令现在只保留 `tab`、`bossbar`、`actionbar` 三个显示项：

```text
/tabtps tab on
/tabtps bossbar on
/tabtps actionbar on
```

| 指令 | 功能 |
| --- | --- |
| `/tabtps <tab\|bossbar\|actionbar> <on\|off>` | 开启或关闭对应客户端显示，设置保存在本地 |
| `/htktps`、`/htktps status` | 服务端实测查询，不受同名客户端指令拦截影响 |
| `/htktps reload` | 重载服务端采集/推送策略，需要 OP 等级 2 |

客户端 `/tabtps` 不再注册旧的 `toggle`、`status`、`reload`、`about`、`tickinfo`、`memory`、`ping` 等客户端触发器；服务端的 `/htktps` 管理与查询命令仍保留。未安装客户端时，服务端的遥测查询不受本次客户端命令精简影响。

### 统一配置命令 `/htk`

`/htk` 在客户端直接修改对应配置并立即保存，格式为：

```text
/htk <大类> <配置项> <数值|on/off>
```

例如：

```text
/htk tabtps bossbar on
/htk gamma value 10
/htk gamma enabled on
/htk nightvision enabled off
/htk map safemode on
/htk freelook distance 6
/htk freelook sensitivity 1.25
/htk particles minecraft:speed on
```

可用配置项：

| 大类 | 配置项 |
| --- | --- |
| `tabtps` | `tab`、`bossbar`、`actionbar`、`source`（`on/off`） |
| `gamma` | `enabled`、`value`、现代版另有 `enhanced`（修改配置模式）、`lock` |
| `nightvision` | `enabled`（`on/off`） |
| `map` | `safemode`（`on/off`） |
| `freelook` | `enabled`（`on/off`）、`distance`、`sensitivity` |
| `particles` | `enabled`（`on/off`）；`<效果注册ID> on/off` 选择隐藏；`list` 查看注册表 |

数值仍使用原配置的校验范围：Gamma 为 -500 到 500，FreeLook 距离为 0.5 到 16，灵敏度为 0.05 到 5；非法值不会写入配置。`tabtps source on|off` 控制 HUD 和客户端查询中的来源标记；不修改服务端遥测或服务端隐私配置。该命令是客户端命令，不要求 OP，也不会向服务端发送配置修改请求。

Tab 显示在原服务器页脚后追加，关闭后不改动原页脚；客户端渲染 Mod 若完全替换原版 Tab 界面，可能绕过该显示。单人时原版可能不绘制玩家列表，可改用 BossBar/ActionBar。BossBar 使用独立 ID，不删除服务器 BossBar。**ActionBar 开启时会定期覆盖同位置的提示**，包括某些 Mod 的提示；如有冲突请关闭该显示，关闭后上一次文字可能短暂自然淡出。

### 配置

客户端：`config/htoolkits-tabtps-client.properties`。例如：

```properties
tab.enabled=true
tab.modules=tps,mspt,ping,memory,players
bossbar.enabled=false
bossbar.modules=tps,mspt,ping
actionbar.enabled=false
actionbar.modules=tps,mspt,ping
source.enabled=true
bossbar.fill=MSPT
color.good=a
color.medium=6
color.low=c
```

模块可选 `tps,mspt,ping,memory,cpu,players`，顺序按配置排列；未知模块和重复项会忽略。`bossbar.fill` 支持 `MSPT`、`TPS`、`REVERSE_MSPT`、`REVERSE_TPS`，无 MSPT 时以 TPS 回退；填充值始终限制在 0–1。`separator` 控制分隔文本，颜色为原版 `0`–`f` 颜色码。性能阈值沿用 TabTPS：TPS ≥18.5 为良好、>15 为中等；MSPT ≤25 为良好、≤40 为中等。

`source.enabled` 默认 `true`，控制客户端 Tab、BossBar、ActionBar 及客户端查询回复中的来源标记（包括等待数据标记）。可直接编辑文件，或使用 `/htk tabtps source on|off` 即时修改；其他指标和客户端估算的限制说明仍保留。已有可读取的配置会自动补入此项并保留其他设置；只有明确设为 `false` 才隐藏，缺失或无效值均保持显示。该客户端选项不控制服务端 `/htktps` 等查询的输出。

服务端：`config/htoolkits-tabtps-server.properties`，仅在逻辑服务端使用：

```properties
enabled=true
operatorOnly=false
shareMemory=true
shareCpu=true
```

`enabled` 控制遥测推送；`operatorOnly=true` 限制实测数据推送和服务端查询为 OP 等级 2；`shareMemory/shareCpu` 可以在发送前删除对应字段。默认会向支持协议的玩家公开这些性能指标，如不希望公开，先修改服务器配置并执行 `/htktps reload`。配置无法读取或布尔值无效时采取关闭推送、限制 OP 和隐藏内存/CPU 的保守策略。没有客户端到服务端的遥测设置修改包，普通客户端不能通过网络修改该策略。

## Xaero 大地图：左键双击传送

安装可选的 Xaero's World Map 后，在其大地图的地图区域对目标位置**快速双击鼠标左键**即可请求传送。两次完成的点击间隔不超过 300 毫秒、位置相距不超过 5 个地图输入像素；单击和拖动地图仍保持原行为，右键菜单不变。

- **优先传送附近路径点**：双击位置落在 Xaero 原生判定的路径点命中区域时，使用该路径点自己的“右键菜单 → 传送”选项；没有命中有效路径点时，才按原地图地形目标传送。不另设固定方块半径、不搜索或选择自定义“最近路径点”：命中范围、图标/背景尺寸、地图缩放、可见性和重叠目标选择全部跟随 Xaero 当前的原生悬停结果。
- 复用 Xaero 自己的传送选项及 `onSelected` 选择流程，不自行拼接 `/tp`、替换路径点坐标或在客户端伪造移动。路径点沿用其保存的高度/相对高度、维度、旋转与命令处理；地形目标沿用原地图传送流程。路径点功能仍取决于 Xaero 自身能显示/提供的路径点，HToolKits 不因此新增必需的 Minimap 依赖。
- **不绕过权限**：单人仍需允许相应命令，服务器仍需 OP 或其传送插件授予的权限。只需客户端安装该增强，不需要为此在服务端安装 HToolKits。
- 地形目标遵守 Xaero 的地图传送开关；路径点目标遵守其原生路径点传送权限和世界关联判定。命中有效路径点但其传送项禁用、缺失或被原生拒绝时，**不会偷偷改传旁边地形**，本地可确认的失败仍只提示一次。已删除/失效的路径点按 Xaero 原生右键行为回退为地形目标，并继续执行原有地形保护；不猜测未知高度或安全落点。
- 读取当前悬停路径点，不复用上次右键保存的目标。两次点击间切换到另一条路径点或在路径点/地形间切换时重新配对，避免误传；原生重新创建同一路径点的悬停包装不影响配对。不把路点/玩家**侧栏列表**、文本输入、已打开的菜单或框选当成双击目标；切换地图界面、平移/缩放、维度或地图世界后，不沿用前一次点击。
- 三个 target 共用 Java 8 兼容桥接。新版通过只在客户端生效的可选 Mixin 接入，1.12.2 通过可选核心变换器接入；不引入必需的 Xaero 编译/运行依赖，也不打包其代码或资源。
- 已对三个 target 的 Xaero World Map **1.39.12** 和 **1.47.0**，以及用户整合包使用的 NeoForge 1.21.1 **1.41.2** 分发包进行接口/字节码静态核对；这不等于完成游戏内兼容验收。若其他版本更改相关接口，会停用该增强而保留原地图操作。

本次路径点优先修改后，三套离线构建及 **247 项测试**通过（1.12.2：55，1.20.1：158，1.21.1：34；0 失败/错误/跳过）。新增的 15 项路径点假 API 合约在 Java 8/17/21 分别执行；七个原生 Xaero 分发包的悬停结果、交互框、菜单及权限接口静态检查通过，测试替身不会打包进正式 JAR。分发审计确认仅路径点兼容桥接及其上下文 class 改变，其他功能、版本和语言资源保留。

可显式执行原生路径点接口审计（仅静态读取 JAR，不启动游戏）：

```powershell
.\targets\forge-1.20.1\build.ps1 -Tasks @('--offline', 'auditXaeroWaypoints', '-PxaeroJars=C:\Path\To\XaeroWorldMap.jar,C:\Path\To\AnotherXaeroWorldMap.jar')
```

### 传送 safemode 与失败音效

- **`safemode` 默认开启**，地形目标按 Xaero 原生的有效高度、目标维度与地图世界关联规则检查；创造模式下也执行这些保护。地形数据未确认、地图世界未关联或高度未知时，不发起地形双击传送。路径点走原生路径点选项的 `isRightClickValid` / `isActive` / `canTeleport` 与路径点世界处理，不拿旁边的地形高度覆盖已保存的路径点数据，也不因鼠标下面地形未知就改传其他位置。不要求区块已加载，不增加自定义方块扫描、寻路或安全落点搜索，不能保证避开岩浆、悬空或过时数据。
- 关闭 `safemode` 后恢复 Xaero 原生判定，包括原生创造模式对未知高度的处理；**仍不会强制启用原生禁用项、绕过服务器权限或改写传送命令**。
- 客户端能确认无法传送时，每次有效双击播放一次失败提示：1.20.1 / 1.21.1 为 **`minecraft:block.note_block.didgeridoo`**，1.12.2 按使用者选择兼容为 **`minecraft:block.note.bass`**。只在本地播放，遵守游戏音量设置；不打包或下载音频资源。单击、拖动、菜单/文本输入和正常提交的传送请求不播放失败提示。
- 音效覆盖没有原生可用选项、未知高度/地图关联检查失败、原生禁用项及兼容异常等**本地拒绝**。服务器或插件稍后拒绝请求时仍使用其原有反馈；客户端没有通用成功/失败回执，不通过猜测聊天文本判断服务器结果。

现代版在原有 `config/gamma-client.toml` 中增加：

```toml
[map]
safemode = true
```

1.12.2 在原有 `config/gamma.cfg` 中增加：

```text
map {
    B:safemode=true
}
```

没有第二套配置文件。手改配置后重启即可应用；现代版也可在 YACL 的「Xaero 地图传送 → 传送安全模式」修改，保存立即生效，取消不改动实时设置。

## YACL 可选图形配置（1.20.1 / 1.21.1）

在客户端安装与 Minecraft / 加载器相符的 **YACL v3**（Mod ID 为 `yet_another_config_lib_v3`）后，打开「Mods / 模组 → HToolKits → 配置」。未安装时不注册该配置入口，Gamma、TabTPS、Xaero 增强及配置文件/指令照常工作。服务端不需要安装 YACL。

- Forge 1.20.1 编译参考：`3.6.6+1.20.1-forge`；NeoForge 1.21.1 编译参考：`3.8.2+1.21.1-neoforge`。兼容依赖声明为可选的 YACL `>=3.6.6,<4`，不是必需前置；不支持 YACL v2。
- **亮度与夜视**：伽马开关、`[-500, 500]` 数值、修改配置模式、每秒锁定、纯视觉夜视。单独修改数值不会像 `/gamma <数值>` 指令那样自动打开伽马。
- **TabTPS**：三种显示开关及模块顺序、`[S]`/`[C]` 来源标记开关、分隔符、BossBar 填充方式、性能颜色。模块名称仍使用 `tps,mspt,ping,memory,cpu,players`。
- **Xaero 地图传送**：默认开启的 `safemode`；仅影响双击快捷传送，不更改 Xaero 自己的右键菜单设置或服务器权限。
- **FreeLook**：总开关、镜头距离 0.5–16 格、灵敏度倍率 0.05–5，保存到独立的 `config/htoolkits-freelook.properties`。F8 无 YACL 时也有原生设置界面，不因此将 YACL 变为必需依赖。
- **隐藏状态效果粒子**：总开关与注册表动态生成的效果列表，仅自己；默认不隐藏任何效果，保存到 `config/htoolkits-effect-particles.properties`。
- 中英文界面及选项说明。修改先保存在界面草稿中，只有保存才应用和写盘；取消或返回丢弃未保存的修改。内部伽马原值记录不向界面开放，服务端采集/隐私策略也不在此处修改。
- 沿用 `config/gamma-client.toml` 和 `config/htoolkits-tabtps-client.properties`，不生成第二套 YACL JSON 配置。保存后在客户端生效，无需执行其他指令或重启。
- YACL 仅用于编译接口，**不打入 HToolKits JAR**，不会自动安装。构建首次需要通过代理下载该编译依赖；缓存后仍可离线构建。YACL 接口异常时显示错误/返回页并记录日志，不替换现有配置文件。

## 构建

### GitHub Actions

[`Build`](.github/workflows/build.yml) 在 `main` 推送、Pull Request 和手动触发时运行，分别在独立 Ubuntu runner 中使用 Java **8 / 17 / 21** 构建三套 target。1.12.2 使用自己的 Gradle 4.9 Wrapper，其余使用根 Gradle 8.8 Wrapper。

- 执行 `build`（编译、JUnit、打包和 Forge 重映射），**不启动游戏、服务器或 Attach**。Actions 绕过本地 `127.0.0.1:9090` 代理，原本地构建脚本和代理设置不变。
- 校验版本、Java 字节码级别、随包许可证、JUnit 报告和 `output/` 与 `build/libs/` 一致性，拒绝测试类、内嵌依赖或本地私有文件混入生产包；生成每个 JAR 的 `.sha256`。
- 在 Actions 运行页面的 **Artifacts** 下载 `HToolKits-<target>`（正式 JAR + SHA-256，保留 30 天）；测试报告单独保留 14 天。默认权限只读，**不会自动创建标签或 Release**，也不自动修改版本号。

本机另有**不随 Git 提交**的 `publish.ps1`，根 `.gitignore` 已忽略它。需要已登录的 GitHub CLI（`gh auth login`）、Git；Release 模式还需要 Python 3 和三套本地 JDK。脚本只允许从干净的公开 `main` 分支推送到 `SuperHeiHun/HToolKits`，不自动提交、不强推、不推其他分支或历史标签：

```powershell
# 预览／执行代码推送，不创建 Release：
.\publish.ps1 -WhatIf
.\publish.ps1
# 预览／创建草稿 Release（自动读取当前版本，标签为 v<版本>）：
.\publish.ps1 -Mode Release -Draft -WhatIf
.\publish.ps1 -Mode Release -Draft
# 正式发布，可使用自写说明；省略 -Draft 即发布，预发布可加 -Prerelease：
.\publish.ps1 -Mode Release -NotesFile 'C:\Path\To\release-notes.md'
```

Release 模式先对三版本执行 `clean build` 和产物校验，再推送 `main` 与**本次单个标签**，上传三个正式 JAR 和各自 SHA-256；已有同名 Release 或指向其他提交的标签会拒绝覆盖。发布前须确认第三方再分发权利，尤其 AntiBoom、No Unicode 和 FreeLook 的待确认事项，见 [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md)。从 GitHub 新克隆的仓库不会包含这个本地脚本。

### 本地构建

三个普通 target 的 `assemble` / `build` 均自动执行 `copyReleaseJar`，将对应的**正式可安装 JAR** 复制到 **`E:\Test\mod\HToolKits\output\`**，原 `targets/<版本>/build/libs/` 文件保留。Forge 两版等待 `reobfJar` 完成后才复制，不收集开发/测试/源码包。只更新对应同名 JAR，不清空 `output/` 中其他文件；仅执行 `test` / `compileJava` 不触发复制。

固定依赖：Forge **47.4.0**、ForgeGradle **6.0.54**、MixinGradle **0.7.38**、Gradle **8.8**、Java **17**。

Forge 1.12.2 工程在 `targets/forge-1.12.2/`，固定使用 Forge **14.23.5.2860**、ForgeGradle **3.0.197**、Gradle **4.9**、Java **8** 和 `snapshot_20171003-1.12` 映射。该版本使用独立的 Forge 核心变换器适配旧版 `EntityRenderer`，不与 1.20.1/1.21.1 JAR 互换。

Forge 1.20.1 工程在 `targets/forge-1.20.1/`。NeoForge 工程在 `targets/neoforge-1.21.1/`，固定使用 NeoForge **21.1.265**、ModDevGradle **2.0.148**、Java **21**；两者复用根目录的 Gradle Wrapper，直接编译 `targets/shared/src/main/java/` 并读取其 `resources/` 资源。1.12.2 仅从 shared 编译不依赖新版游戏 API 的 `com.heihun.toolkits.tabtps` 核心、`com.heihun.toolkits.compat.xaero` 桥接及 `com.heihun.toolkits.freelook` 状态/配置核心，均兼容 Java 8。加载器事件、通信和客户端注入独立适配。

Windows PowerShell：

```powershell
# 默认构建 Forge 1.20.1，并执行单元测试：
.\build.ps1
# 依次构建全部版本（不启动游戏）：
.\build.ps1 -Target all
# 选择单个版本：
.\build.ps1 -Target forge-1.12.2
.\build.ps1 -Target forge-1.20.1
.\build.ps1 -Target neoforge-1.21.1
# 自定义目标版本的 JDK 和 Gradle 任务：
.\build.ps1 -Target forge-1.20.1 -JavaHome 'C:\Path\To\jdk-17' -Tasks @('build', 'compileSmokeJava')
.\build.ps1 -Target neoforge-1.21.1 -JavaHome 'C:\Path\To\jdk-21' -Tasks @('assemble')
.\build.ps1 -Target forge-1.12.2 -JavaHome 'C:\Path\To\jdk-8' -Tasks @('assemble')
# 也可直接使用各 target 的脚本：
.\targets\forge-1.20.1\build.ps1
.\targets\neoforge-1.21.1\build.ps1
.\targets\forge-1.12.2\build.ps1
# 1.12.2 编译、No Unicode 单元测试并打包（缓存齐全时离线）：
.\targets\forge-1.12.2\build.ps1 -Tasks @('--offline', 'build')
# 三个版本均构建并执行相应单元测试（不启动游戏）：
.\build.ps1 -Target all -Tasks @('--offline', 'build')
```

`build.ps1` 强制 HTTP 和 HTTPS 下载通过 **HTTP 代理 `127.0.0.1:9090`**，覆盖全局 Gradle 属性中的其他代理端口，不修改全局配置。确保该代理正在运行。

NeoForge 脚本还会临时向子 JVM 传递代理参数，覆盖 NeoForm 工具的下载；脚本结束后恢复环境变量。Forge 1.20.1 默认执行 `build`（包括 JUnit 单元测试），另两个 target 默认执行 `assemble`。所有默认构建均不会启动 Minecraft 或服务器，游戏内测试由使用者完成。

其他系统使用 JDK 17 并执行：

```sh
./gradlew -p targets/forge-1.20.1 -Dhttp.proxyHost=127.0.0.1 -Dhttp.proxyPort=9090 \
  -Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=9090 build
```

Forge 1.20.1 可安装的生产 JAR 位于 `targets/forge-1.20.1/build/libs/`，由 `reobfJar` 重映射为 Forge 运行时名称。单元测试报告位于 `targets/forge-1.20.1/build/reports/tests/test/index.html`。

NeoForge 的生产 JAR 位于 `targets/neoforge-1.21.1/build/libs/`。1.21.1 NeoForge 在运行时使用 Mojang 名称，因此该版本不使用 Forge 的 SRG 重映射和 refmap，Mixin 通过 `neoforge.mods.toml` 注册。

Forge 1.12.2 的生产 JAR 位于 `targets/forge-1.12.2/build/libs/`，由 `reobfJar` 重映射为旧版 Forge 运行时名称。1.12.2 的配置文件为 `config/gamma.cfg`；原有伽马/夜视指令与 G/N 默认按键保持一致，修改配置模式和锁定仅适用于 1.20.1/1.21.1。

1.12.2 的 No Unicode 新增 **19 项 JUnit 4 测试均通过**（Java 8），报告位于 `targets/forge-1.12.2/build/reports/tests/test/index.html`。覆盖中文/非中文规则、手动 Unicode 开关、MCP/SRG 字节码、分支/多返回点、重复变换、客户端/服务端注册边界和真实 Minecraft 依赖的静态变换/ASM 栈验证；只读取原生类字节，不启动游戏或服务器。

1.12.2 在 **1.0.1** 修复了药水方法描述符匹配错误导致的启动崩溃（`lightmap hooks: gamma=1, potion=0, nightVisionScale=2`）。当前普通 Mod 已升级至 1.0.2；安装时仅保留对应游戏版本的一份 HToolKits JAR，原有 `config/gamma.cfg` 可保留。该修复不代表已验证与所有 OptiFine/光影组合兼容。

`targets/forge-1.20.1/src/smoke/` 是仅用于开发的测试 Mod，不包含在发布 JAR 中。它用于在标题界面检查按键注册、指令执行、配置切换、语言资源与 Mixin 实际注入，完成后恢复设置并退出。本次仅编译该测试，未启动游戏；其中“拒绝负 Gamma”断言已落后于当前 -500 到 500 的规则，需要更新后才能作为有效的运行验收依据。它不代替游戏世界内的视觉与联机验收。

## 手动验收清单

- 指定效果粒子：三个版本分别选择原版与 Mod 注册效果，检查补全/列表、未知 ID 拒绝、单效果与混合效果、服务器隐藏粒子标志、启停总开关、保存/取消/恢复默认与重启持久化。确认只影响自己的标准效果粒子，图标/等级/时长/实际作用和其他实体均不变；死亡、重生、换服后仍正常，不需要服务端安装。

- FreeLook（三版本）：在三种原视角下分别按 V 开/关，确认鼠标只转镜头、玩家/移动/攻击方向不跟随；测试反转鼠标、平滑摄像机、距离/倍率边界，F5 只在接管期间被屏蔽。
- FreeLook：检查聊天/背包/失焦、长按及短按 V/F8、改键、死亡/睡眠/换维度/换服/重生与旁观其他摄像实体后的恢复；不应自动在新世界继续接管。原实现允许穿墙镜头，应遵守服务器规则。
- FreeLook：现代版有/无 YACL 与旧版原生 F8 界面分别测试保存、取消/Esc、恢复默认、窗口缩放、禁用后重新打开 F8，以及不合法/损坏/不可写配置。OptiFine、Iris/Oculus 和其他摄像机 Mod 的组合须自行验收。
- 仅 1.12.2：简体/繁体中文且“强制使用 Unicode 字体”关闭时，英文/数字应为默认字体，中文正常显示；手动开启后仍使用 Unicode 字体。检查切换中文/英文、F3+T 重载、重启及 GUI 缩放，确认未安装独立 No Unicode 也生效。
- 在黑暗洞穴测试 `/gamma -500`、`/gamma 0.5`、`/gamma 500`、关闭恢复，以及超出范围的无效参数。
- 测试 `/gamma enhanced on` 与 `/gamma lock on`：确认界面和状态提示显示“修改配置模式”、自定义光照贴图能读取配置值；伽马被其他 Mod 改回后，锁定在约 1 秒内恢复，关闭该模式或 Gamma 后恢复原游戏值。
- 分别按 G/N，检查长按、聊天输入、菜单和改键行为。
- 测试夜视亮度，确认没有图标、效果条目和粒子。
- 给玩家真实夜视药水后切换 Mod 夜视，确认真实效果不被删除或改写。
- Iris/Oculus：使用支持夜视的光影包，在洞穴/水下切换 N、指令和 YACL 开关；确认无真实药水时也有稳定夜视，关闭后恢复光影原效果，重载光影或重生后无残留。
- Iris/Oculus：测试真实夜视药水、潮涌能量、失明/黑暗，以及旁观其他实体/自由摄像机；确认不会给其他视角强加本地玩家的虚拟夜视。未安装光影 Mod 时原功能仍需验收。
- 测试水下、下界/末地、黑暗/失明效果、重生、换维度和重启。
- 连接未安装 Mod 的服务器，检查客户端指令与快捷键。
- 如果服务器自身有同名指令，客户端指令会优先；这是 Forge 客户端指令的行为。
- TabTPS 崩溃回归：包括三种显示全部关闭的情况，首次进入原整合包/世界，退出后重进及切换服务器；确认等待数据、客户端估算与实测切换时不再出现 `Missing stats.`。
- TabTPS：仅装客户端进入未安装 Mod 的服务器，检查“客户端估算”、MSPT/内存/CPU 为 N/A；断开再进其他服务器不能残留实测值。
- TabTPS：双端安装同版本 JAR，检查约每秒更新、实测来源、5s/1m/5m/15m TPS 和各 MSPT 窗口；真实视觉效果与网络连接兼容性由使用者进行游戏内验收。
- TabTPS：服务端关闭推送或限制 OP，确认普通客户端不再收到实测；仅服务端安装时测试未安装客户端 Mod 的连接与查询。
- TabTPS：依次开关三种显示，检查服务器原页脚/原 BossBar 保留、ActionBar 冲突、换维度、重生和重新连接。
- `/htk`：分别修改 Tab、BossBar、ActionBar、来源标记、Gamma、夜视、地图 safemode 和 FreeLook 开关/数值；检查输入补全、数值边界、非法值拒绝、即时生效及重启后持久化。
- Xaero：未安装 Xaero 时确认其他功能正常；安装后，在具有传送权限的世界中双击地图地形，检查目标坐标、维度与原生右键传送一致。
- Xaero 路径点：在原生悬停框范围内及刚出范围的位置分别双击，改变地图缩放、图标/背景尺寸，测试重叠路径点，确认与原生右键目标相同；路径点保存的高度/相对高度、维度与旋转应沿用原生行为。路径点禁用传送时不应回退传送旁边地形。
- Xaero 路径点：测试先右键其他路径点再左键双击当前路径点/地形、删除/切换路径点、路径点与地形间移动两次点击、侧栏/菜单/文本输入，确认不误用旧目标或重复播放失败音。
- Xaero：检查单击、拖动、快速三击、路点/玩家菜单、输入框、切换地图/维度与缩放不会误传送；关闭原生地图传送或在无权限服务器中测试不会绕过限制。
- Xaero safemode：默认开启时测试已知高度、未知高度、未确认/未关联地图世界及跨维度原生目标；创造模式也应执行保护。关闭后仍需遵守 Xaero 和服务器原有权限，不检查区块是否加载。
- Xaero 失败音效：本地拒绝双击时应只响一次（现代版 didgeridoo、旧版 bass）；单击、拖动、菜单操作和正常提交请求不误响。服务器异步拒绝继续由原服务端反馈。
- AntiBoom：首次启动生成 `config/antiboom.yml`；分别放置苦力怕/TNT/恶魂火球爆炸，验证 protect 只保方块、allow 正常破坏、firework 显示无伤害烟花；检查画/展示框/盔甲架/船/拴绳不受爆炸与风弹伤害、支撑方块保留；配置 `xyz-regions` 验证区域内 TNT/苦力怕被清除、床爆炸被取消、区域外不受影响；`/antiboom reload` 重载并检查坏配置回退默认且不覆盖文件；双端与仅客户端安装的行为差异。
- YACL：分别在未安装、安装对应 YACL v3 的客户端中检查 Mod 配置入口；主菜单和世界内测试保存、取消、重置默认，确认未保存的修改不影响实时状态。
- YACL：测试负伽马、修改配置模式/锁定、三种 TabTPS 显示、来源标记与模块顺序、地图 safemode 的保存/取消/重置默认，重启后检查原配置文件持久化；服务端配置不得被客户端配置页修改。
