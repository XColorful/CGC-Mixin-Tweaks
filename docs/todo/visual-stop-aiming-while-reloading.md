# 视觉：换弹时停止瞄准（Stop ADS While Reloading）

- **分类**：Audio and Visuals / Visuals
- **配置项**：`audioAndVisuals.visuals.stopAimingWhileReloading`（默认 `false`）
- **迁移状态**：已迁移（配置 `audioAndVisuals.visuals.stopAimingWhileReloading`，默认 `false`；混入客户端 `LocalShooterAim` 在换弹期间阻止瞄准并退出瞄准，换弹结束前 500ms 提前恢复；CGC 无 `isForceAimExitOnReload` 字段，无需覆盖枪械数据）
- **CGC 接入结论**：可接入

## 功能说明

换弹期间临时退出瞄准状态，换弹完成后恢复（换弹结束前 500ms 可提前恢复）。实现上在客户端 `LocalPlayerAim` 的 `aimProgressCalculate` 与 `shouldBlockAim` 中按换弹状态修改瞄准判定，并覆盖枪械数据 `isForceAimExitOnReload` 的默认行为。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`AudioAndVisuals.Visuals.stopAimingWhileReloading`）
- Mixin：`mixin/feature/audio_and_visuals/visuals/stop_aiming_while_reloading/LocalPlayerAimMixin.java`

## 接入 CGC 评估

- CGC 有对应的客户端瞄准类：`client/entity/shooter/LocalShooterAim.java`（`aim`、`_aimProgressCalculate`、`tickAimingProgress`），换弹状态可从 `ILivingShooter`/`ISynGunState` 获取（`cgc$getSynReloadState().getStateType().isReloading()`）。
- 原 mixin 目标 `com.tacz.guns.client.gameplay.LocalPlayerAim` 在 CGC 中对应 `LocalShooterAim`；需要按 CGC 的字段/方法重写注入点，并确认 CGC 是否已有类似的“换弹强制退瞄”数据（`GunData` 中是否有对应字段）。
- 结论：可接入；属于客户端瞄准状态判断的功能扩展。
