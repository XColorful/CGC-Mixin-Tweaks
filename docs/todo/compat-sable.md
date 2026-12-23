# 兼容：Sable / Create Aeronautics

- **分类**：General / Compatibility
- **配置项**：`general.compatibility.sableCompat`（默认 `true`，仅 1.21.1 显示；TaCZ 1.2.0 自带 Sable 兼容开启时自动失效）
- **迁移状态**：未开始
- **CGC 接入结论**：不可直接接入

## 功能说明

让子弹与 Sable 子层级（sub-level，Create Aeronautics 使用）正确交互：

- 射线检测走 Sable 专用分支（`rayTraceBlocksSable`，循环跳过已处理方块并处理子层级坐标）
- 实体查找、伤害、爆炸（`ExplodeUtil`、`ProjectileExplosion`、LRTactical 投掷物爆炸）与弹孔粒子在子层级下适配
- `SableManager.taczSableCompatEnabled()` 反射探测 TaCZ 自带的 `com.tacz.guns.compat.sable.SableCompat#isEnabled`，避免与 1.2.0-hotfix 重复启用

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/general/compatibility/SableManager.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/raytracer/BulletRayTracer.kt`
- Mixin：
  - `mixin/feature/general/compatibility/sable/BlockGetterMixinMixin.java`
  - `sable/EntityKineticBulletMixin.java`、`sable/EntityUtilMixin.java`
  - `sable/ExplodeUtilMixin.java`、`sable/ProjectileExplosionMixin.java`
  - `sable/BulletHoleParticleMixin.java`
  - `sable/lrtactical/CustomExplosionMixin.java`、`ThrowableItemEntityMixin.java`

## 不可直接接入说明

- 多数 mixin 直接混入 TaCZ/关联模组类：`EntityKineticBullet`、`com.tacz.guns.util.EntityUtil`、`ExplodeUtil`、`ProjectileExplosion`、`com.tacz.guns.client.particle.BulletHoleParticle`，并使用 TaCZ Tweaks 自建射线追踪的 `IgnoringClipContext`。
- CGC 的枪射物射线/实体查找/爆炸/粒子均为自己的实现（`ProjectilePhysicsManager`、`RayTraceUtils`、`_TempExplode`、`client/particle/BulletHoleParticle`），且无 Sable 兼容入口。
- 结论：不可直接接入；需在 CGC 对应链路重新设计。按要求暂不研究适配方式。
