# 视觉：拉栓时停止瞄准（Stop ADS While Bolting）

- **分类**：Audio and Visuals / Visuals
- **配置项**：`audioAndVisuals.visuals.stopAimingWhileBolting`（默认 `false`）
- **迁移状态**：已迁移（配置 `audioAndVisuals.visuals.stopAimingWhileBolting`，默认 `false`；混入客户端 `LocalShooterAim` 在本地/同步拉栓状态期间阻止瞄准并退出瞄准）
- **CGC 接入结论**：可接入

## 功能说明

拉栓期间临时退出瞄准状态，拉栓结束后恢复。实现上修改客户端 `LocalPlayerAim` 的瞄准进度计算与瞄准阻挡判断，检查本地状态 `isBolting`。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`AudioAndVisuals.Visuals.stopAimingWhileBolting`）
- Mixin：`mixin/feature/audio_and_visuals/visuals/stop_aiming_while_bolting/LocalPlayerAimMixin.java`

## 接入 CGC 评估

- CGC 的客户端拉栓状态在 `client/entity/shooter/LocalShooterBolt.java` 与 `LocalShooterProperty`/`ILivingShooter` 同步状态（`cgc$getSynIsBolting()`）中；瞄准逻辑在 `client/entity/shooter/LocalShooterAim.java`。
- 原 mixin 目标 `LocalPlayerAim` 对应 CGC `LocalShooterAim`，字段 `LocalPlayerDataHolder.isBolting` 对应 CGC 的同步拉栓状态。
- 结论：可接入；按 CGC `LocalShooterAim` 与拉栓状态重写。
