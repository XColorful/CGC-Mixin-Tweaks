# 无尽弹药状态效果（Endless Ammo）

- **分类**：状态效果 / Gameplay
- **配置项**：无（状态效果 `tacztweaks:endless_ammo`）
- **迁移状态**：已迁移
- **CGC 接入结论**：可接入

## 功能说明

注册 `tacztweaks:endless_ammo` 增益状态效果，持有者射击时不消耗弹药。实现方式是在弹药检查的 `consumesAmmoOrNot` 入口直接返回不消耗。

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/registry/ModStatusEffects.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/effect/FlagStatusEffect.kt`
- `TaCZ Tweaks/src/main/java/me/muksc/tacztweaks/mixin/feature/effect/endless_ammo/LivingEntityAmmoCheckMixin.java`

## 接入 CGC 评估

- CGC 的弹药检查在 `core/entity/shooter/LivingShooterAmmoCheck.java`，射击消耗在 `core/gun/attack/_DefaultGunFire.java` 与 `core/api/item/gun/IGunAmmoDataAccess.java`（`consumeAmmoOnce` / `getConsumableAmmoCount`）。
- CGC 已有“无限供弹/绕过开火消耗”的相近机制（`LivingShooterAmmoCheck.hasInfiniteAmmoFeed()`、`bypassGunFireConsumption()`、`GunConfig.BYPASS_GUN_FIRE_CONSUMPTION`）。
- 结论：可接入；可在本仓库 mixin CGC `LivingShooterAmmoCheck` 或 `_DefaultGunFire` 的消耗判定，让持有 `endless_ammo` 效果的实体跳过消耗。
