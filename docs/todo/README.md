# TaCZ Tweaks 功能迁移评估

本目录逐项记录 [TaCZ Tweaks](https://github.com/MUKSC/TaCZTweaks) 的功能、源码位置，以及能否接入 CGC（Custom Gun Continued）的评估结论。根目录 [TODO.md](../../TODO.md) 是按模块排列的索引。

## 基线

- TaCZ Tweaks：`D:\Github\TaCZTweaks`，`v3` 分支，`gradle.properties` 版本 `3.0.0-alpha.12`
- CGC：`D:\Github\Custom-Gun-Continued`，`core1.20.1` 分支
- CGC Mixin Tweaks：`D:\Github\CGC-Mixin-Tweaks`，本仓库，迁移状态见 [TODO.md](../../TODO.md)

下文用 `TaCZTweaks/...` 与 `Custom-Gun-Continued/...` 指代各自仓库相对路径。

## 结论口径

| 结论 | 含义 |
|:--|:--|
| 可接入 | CGC 有对应的类、API、事件，或目标的原版类与 CGC 无关；可在本仓库通过 mixin 或 CGC 扩展点重写实现。原 TaCZ mixin 不能直接套用，仍需按 CGC 类型重写挂点。 |
| 部分可接入 | CGC 有相近机制，但语义、钩子或数据结构不完整，需要重设计或依赖 CGC 后续补口。 |
| 不可直接接入 | 上游实现绑定 TaCZ 专属类/枪射物管线，或 CGC 根本没有对应机制。按要求只记录原因，暂不研究适配方式。 |
| CGC 原生已有 | CGC 已自带等效配置或行为，通常不需要迁移，仅记录默认值或细节差异。 |
| V3 已移除 / 上游半成品 | 在 TaCZ Tweaks `3.0.0-alpha.12` 中已不存在对应配置/代码，或只有未接入运行时的半成品。 |

## CGC 侧常用参照

- 射手：`core/entity/shooter/LivingShooter*.java`、`client/entity/shooter/LocalShooter*.java`
- 枪射物：`core/entity/projectile/GunProjectile.java`、`core/projectile/**`
- 枪械与配件：`core/api/item/IGun.java`、`core/api/item/attachment/modifier/**`、`core/item/attachment/modifier/**`
- 事件：`core/api/event/CustomEventType.java`、`core/api/event/EventType.java`、`core/api/event/projectile/**`、`core/api/event/shooter/**`
- 配置：`core/api/config/IModConfigSpec*.java`、`core/config/*.java`、`client/config/*.java`
- 网络：`core/api/network/message/IMessage.java`、`core/network/NetworkHandler.java`、`core/util/SendUtils.java`
- 声音：`core/sound/SoundManager.java`、`client/sound/SoundPlayManager.java`
- 输入：`client/input/InputKeyManager.java`、`client/api/minecraft/input/CustomInputKey.java`
