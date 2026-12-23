# 兼容：Immersive Vehicles (MTS)

- **分类**：General / Compatibility
- **配置项**：`general.compatibility.mtsCompat`（默认 `true`）
- **迁移状态**：未开始
- **CGC 接入结论**：不可直接接入

## 功能说明

修复 Immersive Vehicles 载具实体（`mts:builder_existing`）的命中箱问题：禁用对这类实体的延迟补偿命中判定，并将其实体 AABB 扩大 0.3 格。通过 mixin 包裹 TaCZ `EntityUtil.getHitResult` 中的 `HitboxHelper.getFixedBoundingBox` 调用实现。

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/general/compatibility/MTSManager.kt`
- Mixin：`mixin/feature/general/compatibility/mts/EntityUtilMixin.java`

## 不可直接接入说明

- mixin 目标为 TaCZ 专属的 `com.tacz.guns.util.EntityUtil#getHitResult` 与 `HitboxHelper.getFixedBoundingBox`，并按实体类型 ID `mts:builder_existing` 扩大 AABB。
- CGC 的实体命中与延迟补偿在 `core/projectile/physics/ProjectilePhysicsManager.java`、`core/util/RayTraceUtils.java` 与 `core/entity/hitbox/**` 中，已经没有 TaCZ 的 `EntityUtil`/`HitboxHelper` 类。
- 结论：不可直接接入；需要在 CGC 的命中箱/延迟补偿体系里重新处理。按要求暂不研究适配方式。
