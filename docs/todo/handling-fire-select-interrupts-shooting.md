# 操作：切换开火模式打断射击（Fire Select Interrupts Shooting）

- **分类**：Gameplay / Handling
- **配置项**：`gameplay.handling.fireSelectInterruptsShooting`（默认 `true`）
- **迁移状态**：已迁移（配置 `gameplay.handling.fireSelectInterruptsShooting`，默认 `true`；客户端放行射击状态锁，服务端切换开火模式本身无射击门控）
- **CGC 接入结论**：可接入

## 功能说明

允许玩家在射击动画/射击状态期间切换开火模式，而不被射击状态锁拦住。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Gameplay.Handling.fireSelectInterruptsShooting`）
- Mixin：`mixin/feature/gameplay/handling/fire_select_interrupts_shooting/LocalPlayerFireSelectMixin.java`

## 接入 CGC 评估

- CGC 的切换开火模式在客户端 `client/entity/shooter/LocalShooterSwitchFireMode.java#switchFireMode`（状态锁 + 发包 `C2SMessageShooterSwitchFireMode`），服务端在 `core/entity/shooter/LivingShooterSwitchFireMode.java#switchFireMode`。
- 原 mixin 目标 `LocalPlayerFireSelect` 不存在于 CGC，但 CGC 对应类结构清晰，可在客户端状态锁/射击状态判断处按配置放行；服务端也需同步检查 `ShooterSwitchFireMode` 的状态门控。
- 结论：可接入；需要按 CGC 客户端状态锁语义重写，并同步确认服务端是否拦截。
