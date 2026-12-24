# 行为：无限弹药底部弹匣（Infinite Ammo Bottomless Magazine）

- **分类**：Gameplay / Behaviour
- **配置项**：`gameplay.behaviour.infiniteAmmoDisablesConsumption`（默认 `false`）
- **迁移状态**：已迁移（配置 `gameplay.behaviour.infiniteAmmoDisablesConsumption`；`LivingShooterAmmoCheck#bypassGunFireConsumption` 在背包存在匹配主手枪械的无限供弹弹药盒时返回 `true`）
- **CGC 接入结论**：部分可接入（已按 CGC `IAmmoBox` 的 `hasInfiniteFeed` / `isAlmightyAmmo` 数据模型实现）

## 功能说明

当玩家拥有无限弹药来源（例如创造模式弹药盒）时，弹匣变为无底：射击不消耗弹匣内子弹，无需换弹。TaCZ Tweaks 在 `consumesAmmoOrNot` 入口检查玩家背包内是否存在与主手枪械匹配的创造/全类型弹药盒。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Gameplay.Behaviour.infiniteAmmoDisablesConsumption`）
- 源码：`src/main/kotlin/me/muksc/tacztweaks/core/extension/TaCZExt.kt`（`hasCreativeAmmoBox`）
- Mixin：`mixin/feature/gameplay/behaviour/infinite_ammo_disables_consumption/LivingEntityAmmoCheckMixin.java`

## 接入 CGC 评估

- CGC 已有相近的无限弹药/不消耗机制：`core/entity/shooter/LivingShooterAmmoCheck.java`（`hasInfiniteAmmoFeed`、`bypassGunFireConsumption`）、`core/config/ShooterConfig.java`（`CREATIVE_MODE_INFINITE_FEED`）、`core/config/GunConfig.java`（`BYPASS_GUN_FIRE_CONSUMPTION`），弹药消耗在 `_DefaultGunFire.doGunFire` 与 `IGunAmmoDataAccess` 中。
- 但 CGC 的 `core/api/item/IAmmoBox.java`/`AmmoBoxItem.java` 没有 TaCZ 的 `isAllTypeCreative`/`isCreative` 判定接口，且“无限供弹”与“创造模式玩家直接不消耗”的语义与上游“创造弹药盒使弹匣不消耗（不改变备弹来源）”不同；需要核对 CGC 的弹药盒数据模型。
- 结论：部分可接入；可在 CGC 弹药消耗/弹药检查入口实现，但需要先确认 CGC 弹药盒 API 是否能表达“创造/全类型弹药盒”，否则可能依赖 CGC 扩展。

## 核对结果与实现（CGC `core1.20.1`）

- **CGC 现状核对**：
  - 射击消耗入口：`_DefaultGunFire#doGunFire` 在 `iLivingShooter.cgc$bypassGunFireConsumption()` 为 `true` 时跳过 `IGun#consumeAmmoOnce`；客户端 `LocalShooterShoot#_doShoot` 同样据此把可消耗弹药视为无限（`Integer.MAX_VALUE`），是上游 `LivingEntityAmmoCheck#consumesAmmoOrNot` 在 CGC 中的等价入口（双端一致）。
  - 弹药盒数据模型：CGC `IAmmoBox`（`IAmmoBoxGetter#fromItemStack` + `IAmmoDataAccess`）没有 TaCZ 的 `isCreative` / `isAllTypeCreative`，但提供 `hasInfiniteFeed(ItemStack)` 与 `isAlmightyAmmo(ItemStack)`（已弃用的 `isCreative` / `isAllTypeCreative` 即分别映射到二者）；`IGun#isMatchedAmmo(gunItem, ammoStack)` 按枪械弹药类型匹配并放行全能（almighty）弹药。背包遍历沿用 CGC 的 `CustomGun.getCapabilityProvider().getItemHandler(player, null)`（`IInventoryCapability`）。
- **实现**：
  - 配置：`gameplay.behaviour.infiniteAmmoDisablesConsumption`（默认 `false`）。
  - `core.feature.behaviour.infiniteammo.InfiniteAmmoManager#disablesConsumptionFor`：仅 `Player`、主手为 `IGun`、背包存在 `IAmmoBox` 且 `hasInfiniteFeed(stack)` 为真、且 `iGun.isMatchedAmmo(gunItem, stack)` 为真时返回 `true`。
  - Mixin：`core.mixin.feature.behaviour.infiniteammo.LivingShooterAmmoCheckInfiniteAmmoMixin`（core mixin 配置），在 `LivingShooterAmmoCheck#bypassGunFireConsumption` 的 `HEAD` 注入，符合条件时返回 `true`。
- **说明与限制**：
  - 语义为“射击不消耗弹药”（弹匣/枪管/背包供弹均不扣减），与上游对 `consumesAmmoOrNot` 的拦截一致；不改变换弹流程，也不改写 `hasInfiniteAmmoFeed`（创造模式玩家的既有无尽供弹仍由 CGC 的 `CREATIVE_MODE_INFINITE_FEED` / `BYPASS_GUN_FIRE_CONSUMPTION` 控制）。
  - CGC `_DefaultGunAttack#shooterFire` 在开火前仍检查 `IGun#getConsumableAmmoCount > 0`；因此弹匣为 0 时仍需先换弹一次，弹匣有至少 1 发后即可无限射击不再消耗。
  - 未做运行时验证。
