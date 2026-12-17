# 许可证文件索引

完整的来源、版本、使用范围、作者授权记录与仍待确认事项见根目录 [`THIRD_PARTY_NOTICES.md`](../THIRD_PARTY_NOTICES.md)。本目录连同该文件一起打包进三个普通 Mod JAR；不要只保留本索引而删除许可原文。

| 文件 | 适用范围与依据 |
| --- | --- |
| [`../LICENSE`](../LICENSE) | HToolKits 自有代码现有 MIT 许可；保留原有 `Copyright (c) 2026 Gamma contributors`，不自动适用于其他来源。 |
| [`HToolKits-GitHub-MIT.txt`](HToolKits-GitHub-MIT.txt) | GitHub 仓库初始 `LICENSE` 原文（初始提交 `259f09b`），保留 `Copyright (c) 2026 SuperHeiHun`；与根许可证一同保留，不覆盖任何第三方权利。 |
| [`TabTPS-MIT.txt`](TabTPS-MIT.txt) | TabTPS 参考提交的 MIT 许可原文，含 `Copyright (c) 2020-2024 Jason Penilla`；相关源码及来源记录另保留 Paper 工具作者署名。 |
| [`FreeLook-MIT.txt`](FreeLook-MIT.txt) | 曾提供的独立 FreeLook 项目元数据历史记录，MIT 正文与原有 `com.example` 归属保持原样；根据用户 2026-12-13 确认，它不适用于 HToolKits 自有 FreeLook，也不代表 HToolKits 功能由该项目改编。 |

## 分发注意事项

- `ICU-73.2.txt`：ICU4J 73.2 JAR 中的原始 LICENSE，适用于离线拼音表的上游数据/转写来源；不是将 ICU 许可改写为 HToolKits 许可。

- MIT 来源：分发副本或实质性部分时，保留对应版权/署名、完整许可和免责声明，不将其改署为 HToolKits 独占所有。
- AntiBoom：参考仓库没有标准 LICENSE，但 2026-12-12 已取得作者对用户“随便用”的直接授权；因此**没有为其生成 MIT 或其他许可证文件**，保留来源、作者和默认配置文本说明。授权证据由用户保存，不将私信回复改写为标准开源许可证。
- FreeLook / No Unicode：用户于 2026-12-13 确认 HToolKits 对应实现为原创并持有相关权利；它们不是曾提供的本地项目的改编。本目录保留的 FreeLook-MIT 文本只记录历史元数据，不适用于 HToolKits FreeLook；不为 No Unicode 另造第三方许可证文件。
- YACL（LGPL-3.0-or-later）、Iris/Oculus（参考版本 LGPL-3.0-only）和 Xaero（参考现代版本 All Rights Reserved）仅作为可选外部兼容对象，当前不内嵌其实现；各自另行分发时须遵守各自条款，不由 HToolKits 的 MIT 覆盖。

本次整理用于准确记录来源与已知义务，不改变任何已有许可，不新增授权，也不代表已完成所有第三方权利的法律审查。
