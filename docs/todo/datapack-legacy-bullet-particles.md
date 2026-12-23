# 数据包（旧版）：Bullet Particles

- **分类**：Datapack / Legacy
- **配置项**：无独立开关（受 `general.debug.bulletParticles` 控制调试日志）
- **迁移状态**：未开始
- **CGC 接入结论**：不可直接接入

## 功能说明

通过数据包 `bullet_particles` 目录为子弹命中方块/实体配置自定义粒子效果：

- 匹配条件：`Target`、方块/实体谓词或标签、优先级
- 粒子字段：`particle` ID、`position`/`delta`（`absolute`/`relative`/`local` 坐标系）、`speed`、`count`、`force`、`duration`
- 按命中事件类型（方块命中/穿透、实体命中/穿透/击杀）触发，并支持按 tick 持续生成（`BulletParticlesManager.onLevelTick`）

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/datapack/legacy/BulletParticles.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/datapack/legacy/manager/BulletParticlesManager.kt`
- 调用方：`feature/raytracer/BulletHandler.kt`、`event/EventsManager.kt`
- 调试开关：`Config.Gameplay.Debug` 对应的 `general.debug.bulletParticles`

## 不可直接接入说明

- 管理器/射线监听直接依赖 TaCZ 的 `EntityKineticBullet`、`EntityKineticBullet.EntityResult`、`TacHitResult` 以及 TaCZ Tweaks 自建 `BulletHandler` 返回的 `InteractionResult`。
- CGC 没有对应数据包粒子管理器，枪射物命中流程为 `ProjectileImpactManager` + `_ProjectileHit`，粒子由 `core/particle/BulletHoleOption.java`、`client/particle/AmmoParticleSpawner.java` 等处理，类与扩展点均不同。
- 结论：不可直接接入；需按 CGC 枪射物事件与资源体系重写。按要求暂不研究适配方式。
