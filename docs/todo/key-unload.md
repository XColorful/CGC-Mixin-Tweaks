# 按键动作：卸弹（Unload）

- **分类**：Key Actions
- **配置项**：`keyActions.unload.enabled`（默认 `true`）、`keyActions.unload.unloadRoundInChamber`（默认 `true`）
- **迁移状态**：未开始
- **CGC 接入结论**：部分可接入

## 功能说明

控制“卸弹”按键行为：

- `enabled`：是否允许卸弹
- `unloadRoundInChamber`：卸弹时是否一并卸出枪管/膛内子弹

实现对 TaCZ 的卸弹流程注入条件，并在 `unloadAmmo` 中把膛内弹数量常量改为 0 以保留膛内弹。

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`KeyActions.Unload`）
- Mixin：
  - `mixin/feature/keyactions/unload/AbstractGunItemMixin.java`
  - `mixin/feature/keyactions/unload/LivingEntityUnloadMixin.java`
  - `mixin/feature/keyactions/unload/LocalPlayerUnloadMixin.java`

## 接入 CGC 评估

- CGC 有卸弹 API：`core/api/item/gun/IGunAmmoDataAccess.java#unloadAmmo`、`core/api/gun/inventory/IGunInventoryRuntime.java#retrieveAmmoFromGun`，以及改装界面的卸弹消息 `C2SMessageShooterRefit_unload.java`。
- 但 CGC 没有 TaCZ 的 `LivingEntityUnload` / `LocalPlayerUnload` 按键动作类，也没有“按卸弹键执行卸弹动画”的完整流程；需要本仓库自定义按键并在客户端/服务端补齐动作与同步。
- CGC 自定义按键框架可用：`client/input/InputKeyManager.java`、`client/api/minecraft/input/CustomInputKey.java`。
- 结论：部分可接入；核心卸弹能力可复用，但键位动作与状态流程要新建。
