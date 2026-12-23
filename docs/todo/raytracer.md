# 射线追踪改造（Raytracer）

- **分类**：枪射物核心改造（支撑旧版数据包交互）
- **配置项**：无独立开关（受 `vsCompat`/`sableCompat` 等影响分支）
- **迁移状态**：未开始
- **CGC 接入结论**：不可直接接入

## 功能说明

TaCZ Tweaks 在 TaCZ 子弹每 tick 射线检测的基础上接管射线结果，用于逐次处理穿透与数据包交互：

- `BulletRayTracer.rayTraceBlocks`：拦截方块射线，记录子弹当前命中位置，按 Sable 兼容模式选择专用射线流程
- `BulletRayTracer.performRayTrace`：包装方块命中/未命中回调，命中方块或实体时交给 `BulletHandler`
- `BulletHandler.handle`：先按距离排序处理路径上实体（可跳过友军、穿透或终止），再处理方块命中；调用旧版 `BulletInteractionManager`、`BulletParticlesManager`、`BulletSoundsManager`，决定是否穿透、是否触发 TaCZ 子弹原生命中
- 通过 `ClipContext` mixin/接口忽略已处理方块，支持 VS/Sable 兼容射线循环

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/raytracer/BulletRayTracer.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/raytracer/BulletHandler.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/destroy_progress/*.kt`
- 接口：`mixininterface/feature/raytracer/IgnoringClipContext.java`、`RayTracingBullet.java`
- Mixin：`mixin/feature/raytracer/BlockRayTraceMixin.java`、`ClipContextMixin.java`、`EntityKineticBulletMixin.java`

## 不可直接接入说明

- 核心环绕 TaCZ 的 `EntityKineticBullet`、`EntityUtil.findEntitiesOnPath`、`TacHitResult`、`BlockRayTrace`、`ClipContext` 扩展，以及 TaCZ Tweaks 自建的 `BulletInteractionManager` 旧版数据包系统；同时兼容分支直接操作 TaCZ 的 `EntityKineticBullet` 与 `ProjectileExplosion`。
- CGC 的射线/实体命中/穿透完全重构到 `core/projectile/physics/ProjectilePhysicsManager.java`（`physicTick` 用 `RayTraceUtils` 做方块与实体射线，实体命中由 `PROJECTILE_TARGET_ENTITY_FILTER` 过滤）与 `core/projectile/impact/ProjectileImpactManager.java`（按穿透数 `getPierce` 递减处理命中），没有 TaCZ 的 `EntityKineticBullet` 射线回调可接管。
- 结论：不可直接接入；若要做同类数据包射线交互，需要基于 CGC 枪射物理/作用管道重新设计。按要求暂不研究适配方式。
