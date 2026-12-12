## HToolKits 1.0.2

按 Minecraft / 加载器版本选择对应的一份 JAR，放入 `mods`；不要混装三种版本。

| Minecraft | 加载器 | 附件 |
| --- | --- | --- |
| 1.12.2 | Forge | `HToolKits-forge-1.12.2-1.0.2.jar` |
| 1.20.1 | Forge | `HToolKits-forge-1.20.1-1.0.2.jar` |
| 1.21.1 | NeoForge | `HToolKits-neoforge-1.21.1-1.0.2.jar` |

包括 Gamma 调整、纯视觉夜视、仅自己指定状态效果粒子隐藏、FreeLook、TabTPS、可选 Xaero 地图增强和 AntiBoom。现代版支持可选 YACL；1.12.2 另有 No Unicode 中文字体修复。功能支持范围、依赖与指令以本次标签内的 README 为准。

三个正式 JAR 由本次 GitHub Actions 使用 Java 8 / 17 / 21 分别构建，单元测试与静态产物检查通过后才发布；每个 JAR 都附有 SHA-256 校验文件。**没有启动 Minecraft 或服务器，构建通过不等于游戏内或整合包兼容性验收通过。**

### 来源与许可

JAR 内保留 `LICENSE`、`THIRD_PARTY_NOTICES.md` 和 `licenses/` 原文。AntiBoom 作者已于 2026-12-12 对用户明确授权“随便用”；该直接授权不等于标准 MIT/Apache/GPL 许可证。No Unicode 的许可依据仍待确认，FreeLook 的元数据作者信息仍需核实。详情见本次标签中的 `THIRD_PARTY_NOTICES.md`，不应把整个分发包一概视为 MIT 授权。
