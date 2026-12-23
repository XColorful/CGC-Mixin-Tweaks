# 兼容：Valkyrien Skies

- **分类**：General / Compatibility
- **配置项**：`general.compatibility.vsCompat`（默认 `true`，仅在 1.20.1 配置界面显示）
- **迁移状态**：未开始
- **CGC 接入结论**：不可直接接入

## 功能说明

让子弹与 Valkyrien Skies 的船体（ship）正确交互：

- 使用 VS 的碰撞/射线逻辑替换方块射线检测，修正 `rayTraceBlocks` 与兼容射线遍历（忽略已处理方块、循环求解）
- 爆炸/弹孔粒子在 VS 船体坐标下处理（`ProjectileExplosion`、`Explosion`、`BulletHoleParticle`）
- 配置开关影响 `BulletRayTracer` 的 `performCompatibilityRayTrace` 分支

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/general/compatibility/ValkyrienSkiesManager.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/raytracer/BulletRayTracer.kt`
- Mixin：
  - `mixin/feature/general/compatibility/vs/ProjectileExplosionMixin.java`
  - `mixin/feature/general/compatibility/vs/MixinExplosionMixin.java`
  - `mixin/feature/general/compatibility/vs/BulletHoleParticleMixin.java`
- Mixin 接口：`mixininterface/feature/general/compatibility/vs/ExplosionInvoker.java`

## 不可直接接入说明

- 现有 mixin 直接绑定 TaCZ 的 `com.tacz.guns.util.block.ProjectileExplosion`、`com.tacz.guns.client.particle.BulletHoleParticle` 以及 TaCZ Tweaks 自定义 `ClipContext`/射线追踪器。
- CGC 的枪射物物理与方块命中在 `core/projectile/physics/ProjectilePhysicsManager.java`、`core/util/RayTraceUtils.java`，爆炸在 `core/projectile/impact/_TempExplode.java`，粒子为 `client/particle/BulletHoleParticle.java`，没有 TaCZ 对应类/流程，也没有 VS 兼容扩展点。
- 结论：不可直接接入；需在 CGC 枪射物与爆炸/粒子链路另做支持。按要求暂不研究适配方式。
