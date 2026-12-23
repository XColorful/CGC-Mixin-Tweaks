# 兼容：Pillagers Gun

- **分类**：General / Compatibility（隐式兼容，无配置开关）
- **配置项**：无
- **迁移状态**：未开始
- **CGC 接入结论**：不可直接接入

## 功能说明

在 TaCZ Tweaks 自定义子弹射线追踪命中实体时，调用 Pillagers Gun 的 `Ammo.checkFriendlyFire(target, owner)`，让枪械子弹跳过该模组认为的友军实体。仅在 1.20.1 Forge 且安装 `pillagers_gun` 时生效。

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/general/compatibility/PillagersGunManager.kt`
- 调用方：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/raytracer/BulletHandler.kt`（`BulletHandler.handle` 遍历实体命中时调用 `shouldIgnoreEntity`）
- 无独立 mixin（依赖 TaCZ Tweaks 自己的射线追踪流程）

## 不可直接接入说明

- 该兼容依附 TaCZ Tweaks 自建的 `BulletHandler`/`BulletRayTracer` 实体筛选流程，而后者直接操作 `com.tacz.guns.entity.EntityKineticBullet` 与 `EntityUtil.findEntitiesOnPath`。
- CGC 实体命中筛选在 `core/projectile/physics/ProjectilePhysicsManager.java` 的 `PROJECTILE_TARGET_ENTITY_FILTER` 与 `core/util/RayTraceUtils.java`，没有 TaCZ Tweaks 射线追踪流程可插入。
- 结论：不可直接接入；只有先重写数据包/射线追踪体系，或直接在 CGC 实体过滤链路独立实现，才可能支持。按要求暂不研究适配方式。
