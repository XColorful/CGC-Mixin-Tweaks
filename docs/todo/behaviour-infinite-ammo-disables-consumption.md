# 行为：无限弹药底部弹匣（Infinite Ammo Bottomless Magazine）

- **分类**：Gameplay / Behaviour
- **配置项**：`gameplay.behaviour.infiniteAmmoDisablesConsumption`（默认 `false`）
- **迁移状态**：未开始
- **CGC 接入结论**：部分可接入

## 功能说明

当玩家拥有无限弹药来源（例如创造模式弹药盒）时，弹匣变为无底：射击不消耗弹匣内子弹，无需换弹。TaCZ Tweaks 在 `consumesAmmoOrNot` 入口检查玩家背包内是否存在与主手枪械匹配的创造/全类型弹药盒。

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Gameplay.Behaviour.infiniteAmmoDisablesConsumption`）
- 源码：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/core/extension/TaCZExt.kt`（`hasCreativeAmmoBox`）
- Mixin：`mixin/feature/gameplay/behaviour/infinite_ammo_disables_consumption/LivingEntityAmmoCheckMixin.java`

## 接入 CGC 评估

- CGC 已有相近的无限弹药/不消耗机制：`core/entity/shooter/LivingShooterAmmoCheck.java`（`hasInfiniteAmmoFeed`、`bypassGunFireConsumption`）、`core/config/ShooterConfig.java`（`CREATIVE_MODE_INFINITE_FEED`）、`core/config/GunConfig.java`（`BYPASS_GUN_FIRE_CONSUMPTION`），弹药消耗在 `_DefaultGunFire.doGunFire` 与 `IGunAmmoDataAccess` 中。
- 但 CGC 的 `core/api/item/IAmmoBox.java`/`AmmoBoxItem.java` 没有 TaCZ 的 `isAllTypeCreative`/`isCreative` 判定接口，且“无限供弹”与“创造模式玩家直接不消耗”的语义与上游“创造弹药盒使弹匣不消耗（不改变备弹来源）”不同；需要核对 CGC 的弹药盒数据模型。
- 结论：部分可接入；可在 CGC 弹药消耗/弹药检查入口实现，但需要先确认 CGC 弹药盒 API 是否能表达“创造/全类型弹药盒”，否则可能依赖 CGC 扩展。
