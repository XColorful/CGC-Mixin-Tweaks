# 兼容：Legendary Survival Overhaul (LSO)

- **分类**：General / Compatibility
- **配置项**：`general.compatibility.lsoCompat`（默认 `true`）
- **迁移状态**：未开始
- **CGC 接入结论**：不可直接接入

## 功能说明

让枪械伤害参与 LSO 的部位/环境伤害计算。通过 mixin 包裹 LSO 的 `CommonForgeEvents.onEntityHurtDamage`，在 LSO 读取精确命中点时临时把子弹位置设为 TaCZ Tweaks 记录的实际命中位置，并把 TaCZ 子弹伤害标签纳入 LSO 的判断。

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/general/compatibility/LegendarySurvivalOverhaulManager.kt`
- Mixin：`mixin/feature/general/compatibility/lso/CommonForgeEventsMixin.java`
- 依赖命中位置数据：`mixin/feature/raytracer/*`、`mixininterface/feature/raytracer/RayTracingBullet.java`

## 不可直接接入说明

- LSO mixin 直接引用 `com.tacz.guns.entity.EntityKineticBullet`、`com.tacz.guns.init.ModDamageTypes` 与 TaCZ Tweaks 自建射线追踪器记录的 `currentHitPosition`。
- CGC 使用 `GunProjectile` 与自己的 `ProjectilePhysicsManager`/`ProjectileImpactManager` 命中体系，没有上述 TaCZ 类和 TaCZ Tweaks 射线追踪扩展。
- 结论：不可直接接入；原 mixin 无法应用。按要求暂不研究适配方式。
