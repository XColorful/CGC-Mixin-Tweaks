# 兼容：FirstAid

- **分类**：General / Compatibility
- **配置项**：`general.compatibility.firstAidCompat`（默认 `true`，1.20.1 Forge 可用）
- **迁移状态**：未开始
- **CGC 接入结论**：不可直接接入

## 功能说明

让枪械子弹伤害走 FirstAid 的弹射物命中逻辑，使伤害按身体部位正确分配。在 TaCZ 子弹命中实体时构造 `ProjectileImpactEvent` 并调用 FirstAid 的 `EventHandler.onProjectileImpact`；同时调整 FirstAid 的受伤事件判断，使其识别 TaCZ 的子弹伤害标签。

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/general/compatibility/FirstAidManager.kt`
- Mixin：
  - `mixin/feature/general/compatibility/firstaid/EntityKineticBulletMixin.java`（包裹 `onHitEntity` 中事件总线/子弹命中处理）
  - `mixin/feature/general/compatibility/firstaid/EventHandlerMixin.java`（调整 FirstAid `onLivingHurt` 的 `DamageSource#is(TagKey)` 判断）

## 不可直接接入说明

- 实现依赖 TaCZ 专属命中流程与类型：`com.tacz.guns.entity.EntityKineticBullet`、`com.tacz.guns.util.TacHitResult`、`com.tacz.guns.init.ModDamageTypes`，以及 Forge `ProjectileImpactEvent` 构造。
- CGC 枪射物是 `core/entity/projectile/GunProjectile.java`，命中流程在 `core/projectile/impact/ProjectileHitEntityEvent.java` / `_ProjectileHit.java`，没有 TaCZ 的 `EntityKineticBullet`/`TacHitResult` 类；FirstAid 的 `EventHandler.onProjectileImpact` 也绑定到旧类型。
- 现有 mixin 目标均不存在于 CGC，不能直接套用；按要求只记录结论，暂不研究适配方式。
