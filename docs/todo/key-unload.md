# 按键动作：卸弹（Unload）

- **分类**：Key Actions
- **配置项**：`keyActions.unload.enabled`（默认 `true`）、`keyActions.unload.unloadRoundInChamber`（默认 `true`）
- **迁移状态**：已完成（自定义按键 + 服务端动作 + C2S 同步；无卸弹动画与音效）
- **CGC 接入结论**：部分可接入（已按可行范围迁移）

## 功能说明

控制“卸弹”按键行为：

- `enabled`：是否允许卸弹
- `unloadRoundInChamber`：卸弹时是否一并卸出枪管/膛内子弹

实现对 TaCZ 的卸弹流程注入条件，并在 `unloadAmmo` 中把膛内弹数量常量改为 0 以保留膛内弹。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`KeyActions.Unload`）
- Mixin：
  - `mixin/feature/keyactions/unload/AbstractGunItemMixin.java`
  - `mixin/feature/keyactions/unload/LivingEntityUnloadMixin.java`
  - `mixin/feature/keyactions/unload/LocalPlayerUnloadMixin.java`

## 接入 CGC 评估

- CGC 有卸弹 API：`core/api/item/gun/IGunAmmoDataAccess.java#unloadAmmo`、`core/api/gun/inventory/IGunInventoryRuntime.java#retrieveAmmoFromGun`，以及改装界面的卸弹消息 `C2SMessageShooterRefit_unload.java`。
- 但 CGC 没有 TaCZ 的 `LivingEntityUnload` / `LocalPlayerUnload` 按键动作类，也没有“按卸弹键执行卸弹动画”的完整流程；需要本仓库自定义按键并在客户端/服务端补齐动作与同步。
- CGC 自定义按键框架可用：`client/input/InputKeyManager.java`、`client/api/minecraft/input/CustomInputKey.java`。
- 结论：部分可接入；核心卸弹能力可复用，但键位动作与状态流程要新建。

## 迁移结论

- CGC 现有能力：`IGun#unloadAmmo(LivingEntity, ItemStack)` 委托 `retrieveAmmoFromGun`；`_DefaultGunInventory.retrieveAmmoFromGun` 只退还弹匣弹药（优先回背包，放不下则掉落世界），不处理枪管/膛内子弹；`C2SMessageShooterRefit_unload` 仅在改装界面卸载弹匣配件时调用 `unloadAmmo`。CGC 没有 TaCZ 的 `LivingEntityUnload` / `LocalPlayerUnload` 按键动作类及配套动画/音效流程。
- 实现：
  - 配置：`keyActions.unload.enabled`（默认 `true`）、`keyActions.unload.unloadRoundInChamber`（默认 `true`）。
  - 按键：`TweaksInputKey.UNLOAD`、`UnloadKey`、`TweaksKeyRegistry` 复用 CGC `InputKey` / `InputKeyManager` 与 Forge `RegisterKeyMappingsEvent`，默认键位为 `InputConstants.UNKNOWN`（不绑定，玩家在控制设置的 CGC 射手分类中自行配置）。
  - 同步：新增 `C2SMessageShooterUnload` 并通过 `TweaksNetwork` 的 CGC 现有通道注册（消息 ID 66，C2S）。
  - 服务端：`UnloadManager.canUnload` 校验配置、存活/非旁观、主手持枪、`DisarmManager.shouldDisarm`、非冲刺、`ShooterProperty` 与 `ISynGunState` 的换弹/拉栓/瞄准/射击/切枪/近战/冲刺冷却状态，以及弹匣或枪管有弹；`UnloadManager.unload` 调用 `iGun.unloadAmmo` 退弹匣。
  - 膛内弹：`unloadRoundInChamber=false` 时保持枪管弹药数量不变（兜底恢复）；为 `true` 时清零枪管，若弹匣供弹类型可返还（`AmmoFeedType.canRetrieveAmmo()`）且未使用虚拟备弹，则临时把膛内弹数量并入弹匣后再次调用 `unloadAmmo` 走 CGC 背包/掉落流程，否则仅清除不返还。
  - 调试日志：服务端卸载后输出 `[cgcmtweaks-debug] Unloaded gun for ...`。
- 限制：
  - CGC 无卸弹动画/音效资源与状态机入口，本实现为按下后立即请求并完成退弹，不播放动画与音效。
  - 虚拟备弹（`useDummyAmmo`）按 CGC `retrieveAmmoFromGun` 既有语义不退还；其弹匣数量不会被自动清零（仅沿用 CGC 行为）；燃料/背包直读供弹类型按 CGC 语义不返还子弹。
  - 需要客户端与服务端同时安装本模组；未绑定按键时无可见效果。
