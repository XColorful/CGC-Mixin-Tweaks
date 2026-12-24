# 操作：手动拉栓（Manual Bolting）

- **分类**：Gameplay / Handling
- **配置项**：`gameplay.handling.manualBolting`（枚举：`DISABLED`/`ENABLED`/`ENABLED_KEY_ONLY`，默认 `DISABLED`）
- **相关按键**：`tacztweaks.key.bolt`（Bolt 键，默认未绑定）
- **迁移状态**：已迁移（配置 `gameplay.handling.manualBolting` 枚举，默认 `DISABLED`；新增默认未绑定的“拉栓”按键，按模式门控 CGC 客户端自动拉栓、开火/换弹触发拉栓与换弹状态机；仅作用于 `BoltType.MANUAL_ACTION` 枪械）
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

## 迁移结论

- 配置：`gameplay.handling.manualBolting`（枚举 `ManualBoltingType`：`DISABLED`/`ENABLED`/`ENABLED_KEY_ONLY`，默认 `DISABLED`），复用 CGC `IModConfigSpecBuilder` 枚举重载。
- 按键：新增 `TweaksInputKey.BOLT`、`BoltKey` 并在 `TweaksKeyRegistry` 注册，默认未绑定（布局映射 `key.cgcmtweaks.bolt`，语言文件“拉栓 / Bolt”）；仅在手动拉栓启用时调用 CGC `ILocalShooterGetter.fromLocalPlayer(player).cgc$bolt()`，复用 CGC 现有拉栓判定、禁枪（缴械/划船等）、`C2SMessageShooterBolt`、动画与音效。
- 作用范围：按上游语义仅作用于 CGC `BoltType.MANUAL_ACTION`（拉栓式枪械，对应 TaCZ `Bolt.MANUAL_ACTION`）；`OPEN_BOLT` 与 `CLOSED_BOLT` 保持 CGC 原行为（闭膛待击的 `autoBoltBarrelAmmo` 属弹药计数而非手动拉栓）。
- 模式与门控：
  - `DISABLED`：不拦截任何流程，保持 CGC 默认自动拉栓；拉栓键不生效。
  - `ENABLED`：`LocalShooterBoltMixin#canAutoBolt` 阻止后台自动拉栓；`LocalShooterShootMixin` 保留空膛开火失败时触发拉栓（左键手动拉栓，对应上游行为）；`LocalShooterReloadMixin` 在换弹加锁前（`lockState` 调用点）检测到膛内无弹但仍有可供拉栓的弹药（背包直读/虚拟备弹/弹匣）时取消本次换弹并在 `LocalShooterProperty` 记录 `boltBeforeReload` 状态，随后每 tick 由 `LocalShooterBoltMixin#tickAutoBolt` 尾部尝试拉栓，拉栓与状态锁都结束后清除待办并续接换弹。
  - `ENABLED_KEY_ONLY`：阻止后台自动拉栓；`LocalShooterShootMixin` 重定向 `_onShooterFireFailed` 的 `NO_BARREL_AMMO -> cgc$bolt()` 调用为空操作（空膛开火不自动拉栓）；换弹门控取消本次换弹但不自动拉栓，需先按拉栓键上膛后再按换弹键；仅拉栓键可发起拉栓。
- 状态记录与切枪：`LocalShooterPropertyMixin` 在 `LocalShooterProperty` 上保存 `boltBeforeReload`（`ManualBoltingData`），`LocalShooterDrawMixin` 在 `draw` 头部清除，避免切枪/重生后残留待续换弹（对应上游 `LocalPlayerDataHolderMixin` + `LocalPlayerDrawMixin`）。
- 服务端核对：CGC 服务端 `LivingShooterBolt` 无自动拉栓入口，只响应显式 `C2SMessageShooterBolt`；自动拉栓门控均在客户端完成，服务端 `LivingShooterBolt` 无需改动。
- 限制：
  - 服务端无法区分显式拉栓请求是否来自拉栓键，修改过的客户端仍可主动发送 `C2SMessageShooterBolt`（上游同为客户端行为控制）；未做服务端按键来源校验。
  - 弹匣与枪膛均无弹时，空仓换弹仍由 CGC `_DefaultGunAction#_defaultReloadFeed` 在换弹结束时自动上膛（与上游服务端换弹行为一致），不需要额外拉栓；该自动上膛不受本功能拦截。
  - 仅处理 CGC 原生 `MANUAL_ACTION` 流程；依赖自定义 Lua 脚本覆盖 `startBolt`/`tickBolt` 且未走默认实现的枪械仍需实测确认。
  - 未做游戏内运行时验证，需按 `TESTING.md` 手动测试。
