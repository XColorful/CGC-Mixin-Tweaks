# 操作：冒险模式禁用改装（Disable Refit on Adventure）

- **分类**：Gameplay / Handling
- **配置项**：`gameplay.handling.disableRefitOnAdventure`（默认 `false`）
- **迁移状态**：已迁移（配置 `gameplay.handling.disableRefitOnAdventure`，默认 `false`；客户端 `LocalShooterRefit#_shouldForceDisableRefit` 与服务端 `LivingShooterRefit#isIllegalRefitState` 双端门控）
- **CGC 接入结论**：可接入

## 功能说明

在冒险模式下禁止打开改装界面/进行配件改装。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Gameplay.Handling.disableRefitOnAdventure`）
- Mixin：`mixin/feature/gameplay/handling/disable_refit_on_adventure/RefitKeyMixin.java`（目标 TaCZ `RefitKey`）

## 接入 CGC 评估

- CGC 有对应按键与改装入口：`client/input/player/RefitKey.java`、`client/entity/shooter/LocalShooterRefit.java`、`core/entity/shooter/LivingShooterRefit.java`，以及服务端消息 `C2SMessageShooterRefit_install.java`、`C2SMessageShooterRefit_unload.java`、`C2SMessageShooterRefit_laserColor.java`。
- 原 mixin 目标 `com.tacz.guns.client.input.RefitKey` 在 CGC 中是 `dev.xcolorful.customgun.client.input.player.RefitKey`，需要重写；为防绕过，服务端也应校验游戏模式。
- 结论：可接入；按 CGC 按键与服务端改装消息双端门控实现。
