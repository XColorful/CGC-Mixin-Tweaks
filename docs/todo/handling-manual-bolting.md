# 操作：手动拉栓（Manual Bolting）

- **分类**：Gameplay / Handling
- **配置项**：`gameplay.handling.manualBolting`（枚举：`DISABLED`/`ENABLED`/`ENABLED_KEY_ONLY`，默认 `DISABLED`）
- **相关按键**：`tacztweaks.key.bolt`（Bolt 键，默认未绑定）
- **迁移状态**：暂缓（本分支未实现：需要新增 Bolt 按键与枚举配置，并联动改写射击/换弹/切枪/自动拉栓客户端状态机，改动面与运行时验证成本高，非简单开关项）
- **CGC 接入结论**：可接入

## 功能说明

禁用自动拉栓，要求玩家每次手动上膛/拉栓：

- `DISABLED`：保持 TaCZ 默认行为
- `ENABLED`：禁用自动拉栓，射击/换弹/切枪流程按手动拉栓规则处理
- `ENABLED_KEY_ONLY`：仅在按下 Bolt 键时允许拉栓

TaCZ Tweaks 新增 Bolt 键，并在 `LocalPlayerDataHolder` 记录手动拉栓状态，调整射击、换弹、切枪与客户端拉栓状态机。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Gameplay.Handling.manualBolting`、`EManualBoltingType`）
- 按键：`src/main/kotlin/me/muksc/tacztweaks/client/input/BoltKey.kt`
- 状态接口：`mixininterface/feature/gameplay/handling/manual_bolting/ManualBoltingData.java`
- Mixin：
  - `mixin/feature/gameplay/handling/manual_bolting/LocalPlayerBoltMixin.java`
  - `LocalPlayerDataHolderMixin.java`
  - `LocalPlayerDrawMixin.java`
  - `LocalPlayerReloadMixin.java`
  - `LocalPlayerShootMixin.java`

## 接入 CGC 评估

- CGC 有完整拉栓框架：`core/entity/shooter/LivingShooterBolt.java`、`client/entity/shooter/LocalShooterBolt.java`（含 `tickAutoBolt`、`canAutoBolt`）、`core/api/item/IGun.java`（`startBolt`/`tickBolt`）、`BoltType` 与 `GunData.boltActionTime/boltFeedTime`，以及网络消息 `C2SMessageShooterBolt`/`S2CMessageShooterBolt`。
- CGC 已有按键注册框架：`client/input/InputKeyManager.java`、`client/api/minecraft/input/CustomInputKey.java`，可注册 Bolt 键。
- 结论：可接入；需按 CGC `LocalShooterBolt/LocalShooterShoot/LocalShooterReload/LocalShooterDraw` 重写门控与状态记录，并新增 Bolt 键。
