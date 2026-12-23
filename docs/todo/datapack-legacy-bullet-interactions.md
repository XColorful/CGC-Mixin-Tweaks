# 数据包（旧版）：Bullet Interactions

- **分类**：Datapack / Legacy
- **配置项**：无独立开关（受 `general.debug.bulletInteractions` 控制调试日志）
- **迁移状态**：未开始
- **CGC 接入结论**：不可直接接入

## 功能说明

通过数据包 `bullet_interactions` 目录自定义子弹与方块、实体、盾牌的交互：

- `Target` 条件（枪械 ID、伤害范围、方块/实体谓词或标签）与 `priority` 匹配
- `Block` 交互：`block_break`（`never`/`instant`/`percentage`/`fixed_damage`/`dynamic_damage`，含 `drop`、`accumulate`、护甲穿透等）、`pierce`（`never`/`default`/`count`/`damage`，含条件、伤害衰减/倍率、弹孔渲染）、`gunPierce`
- `Entity` 交互：伤害修正、穿透规则、吸血/效果等
- `Shield` 交互：盾牌格挡伤害、击退、耐久损失、禁用时间
- 方块破坏进度累积与广播（`DestroyProgressManager`）
- 通过 `BulletInteractionManager` 在自建射线追踪（`BulletHandler`）中逐次命中处理，盾牌由 `CustomShieldEvents` + 原版盾牌事件注入

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/datapack/legacy/BulletInteraction.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/datapack/legacy/core/*.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/datapack/legacy/manager/BulletInteractionManager.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/datapack/legacy/manager/BaseDataManager.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/raytracer/*.kt`、`feature/destroy_progress/*.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/datapack/shield/*.kt`
- Mixin：
  - `mixin/feature/datapack/EntityKineticBulletMixin.java`、`ModernKineticGunScriptAPIMixin.java`
  - `mixin/feature/datapack/bullet_interactions/BlockBehaviourMixin.java`
  - `mixin/feature/datapack/shield/LivingEntityMixin.java`、`PlayerMixin.java`
  - `mixin/feature/raytracer/*`

## 不可直接接入说明

- 整套实现强绑定 TaCZ 类型：`EntityKineticBullet`、`TacHitResult`、`ModernKineticGunItem`、`EntityUtil.findEntitiesOnPath`，并依赖 TaCZ Tweaks 自建的 `BulletRayTracer`/`BulletHandler` 与 `DestroyProgressManager`。
- CGC 枪射物是 `GunProjectile`，物理与命中在 `core/projectile/physics/ProjectilePhysicsManager.java`、`core/projectile/impact/ProjectileImpactManager.java`，有独立的事件（`ProjectileHitBlockEvent`、`ProjectileHitEntityEvent`、`ProjectileHitEntityFinishEvent`、`ProjectileKillEntityEvent`）与数据包资源体系（`core/resource/data/**`），不存在 TaCZ 的实体类与射线追踪器。
- 结论：不可直接接入；需基于 CGC 枪射物与资源体系重新设计数据包交互系统。按要求暂不研究适配方式。
