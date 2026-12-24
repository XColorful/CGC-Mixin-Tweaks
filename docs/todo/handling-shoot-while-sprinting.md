# 操作：冲刺时射击（Shoot While Sprinting）

- **分类**：Gameplay / Handling
- **配置项**：`gameplay.handling.shootWhileSprinting`（默认 `true`）
- **迁移状态**：不适用（CGC 原生已有）
- **CGC 接入结论**：CGC 原生已有

## 功能说明

允许玩家在冲刺状态下射击。TaCZ Tweaks 通过自定义布尔属性 `handling.shoot_while_sprinting` 控制个体开关，默认值取自配置；属性为 false 时拦截服务端/客户端射击与射击键动作，并同步动画状态。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Gameplay.Handling.shootWhileSprinting`）
- 属性：`registry/ModAttributes.kt`（`SHOOT_WHILE_SPRINTING`）
- Mixin：`mixin/feature/attribute/handling/shoot_while_sprinting/LivingEntityShootMixin.java`、`LocalPlayerShootMixin.java`、`ShootKeyMixin.java`、`TickAnimationEventMixin.java`

## 接入 CGC 评估

- CGC 已原生支持该行为并有配置开关：`core/src/main/java/dev/xcolorful/customgun/core/config/SyncConfig.java` 的 `ENABLE_SPRINT_WHILE_SHOOTING`（默认 `true`，`enableSprintWhileShooting_path`）。
- 对应逻辑：`core/entity/shooter/LivingShooterShoot.java#_shouldForceDisableShoot` 判断 `sprintTimeS > 0 && !SyncConfig.ENABLE_SPRINT_WHILE_SHOOTING`；客户端 `client/entity/shooter/LocalShooterShoot.java` 与 `LocalShooterSprint.java` 同步处理；另有 `ENABLE_SPRINT_WHILE_AIMING`。
- 结论：CGC 原生已有，不需要迁移本功能；若需要按玩家个体限制，可另行结合属性系统扩展。
- F03 接入：`gameplay.handling.shootWhileSprinting` 已作为 `cgcmtweaks:handling.shoot_while_sprinting` 属性的默认值来源，属性在射击冲刺判定中替换 CGC `SyncConfig.ENABLE_SPRINT_WHILE_SHOOTING`。
