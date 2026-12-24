# 操作：换弹打断射击（Reload Interrupts Shooting）

- **分类**：Gameplay / Handling
- **配置项**：`gameplay.handling.reloadInterruptsShooting`（默认 `true`）
- **迁移状态**：已迁移（配置 `gameplay.handling.reloadInterruptsShooting`，默认 `true`；客户端放行射击状态锁与最近射击冷却，服务端放行射击冷却与最近射击冷却）
- **CGC 接入结论**：可接入

## 功能说明

允许玩家在射击动画/射击冷却期间直接开始换弹，而非被射击状态锁阻止。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Gameplay.Handling.reloadInterruptsShooting`）
- Mixin：
  - `mixin/feature/gameplay/handling/reload_interrupts_shooting/LivingEntityReloadMixin.java`
  - `mixin/feature/gameplay/handling/reload_interrupts_shooting/LocalPlayerReloadMixin.java`

## 接入 CGC 评估

- CGC 有对应的客户端/服务端换弹入口：`core/entity/shooter/LivingShooterReload.java#reload`（检查 `shoot.getShootCooldown() > 0` 与最近射击冷却）和 `client/entity/shooter/LocalShooterReload.java#reload`（`clientStateLock(RELOAD_STATE)` 与 `clientShootTimestamp`）。
- 原 mixin 目标 `LivingEntityReload`/`LocalPlayerReload` 在 CGC 中已有同构类；但状态锁机制与字段不同，不能直接套用，需要按 CGC `ShooterProperty`/`LocalShooterProperty` 的状态锁重写放行条件。
- 结论：可接入；属于服务端+客户端两个换弹入口的条件改造。
