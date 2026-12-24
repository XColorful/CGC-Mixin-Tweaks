# 行为：弹匣式换弹（Magazine-Style Reloading）

- **分类**：Gameplay / Behaviour
- **配置项**：`gameplay.behaviour.magazineStyleReloading`（默认 `false`）；`magazineStyleReloadingExclusions`（默认列表 `tacz:m870`、`tacz:db_short`、`tacz:db_long`）
- **迁移状态**：已迁移（配置 `gameplay.behaviour.magazineStyleReloading` 与 `magazineStyleReloadingExclusions`；服务端 `LivingShooterReload` 在 `IGun#startReload` 成功后清空弹匣余弹）
- **CGC 接入结论**：可接入

## 功能说明

换弹时丢弃弹匣内剩余子弹：例如 16/32 时换弹消耗 32 发而不是 16 发。可在排除列表中按枪械 ID 跳过此规则（默认排除霰弹枪等）。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Gameplay.Behaviour.magazineStyleReloading` 及排除列表）
- Mixin：`mixin/feature/gameplay/behaviour/reload_discards_magazine/ModernKineticGunItemMixin.java`

## 接入 CGC 评估

- CGC 的换弹入口：`core/item/gun/GunItem.java#startReload`、`core/api/item/gun/IGunAmmoDataAccess.java`（`setMagAmmoCount`、`getMagAmmoCountWithBarrel`）、`core/entity/shooter/LivingShooterReload.java`、`client/entity/shooter/LocalShooterReload.java`。
- CGC 区分弹匣子弹与枪管子弹（`BoltType.useBarrelAmmo()`）；本功能需在换弹开始前将弹匣余弹清零（可按 `IGun` 的枪械位置判断排除列表，注意 CGC 的枪械 ID 可能使用资源位置而非 `tacz:` 命名空间，默认列表需要调整）。
- 结论：可接入；需按 CGC `GunItem.startReload`/`IGun` 重写，并核对客户端预测与服务端一致性。

## 核对结果与实现（CGC `core1.20.1`）

- **CGC 现状**：服务端 `LivingShooterReload#reload` 调用 `IGun#startReload`，随后按 `BoltType` 与枪管余弹进入战术/空仓换弹；默认实现与 Lua 脚本换弹（`tick_reload`）都在供弹时按 `getMagAmmoCount` 计算所需弹药并装填。
- **实现**：
  - 配置：`gameplay.behaviour.magazineStyleReloading`（默认 `false`）；`gameplay.behaviour.magazineStyleReloadingExclusions`（默认 `["tacz:m870", "tacz:db_short", "tacz:db_long"]`）。
  - 排除判定：用 `IGun#getGunLocation(gunItem).toString()` 与排除列表精确匹配；若枪包使用其他命名空间需自行加入配置。
  - Mixin：`LivingShooterReloadMagazineMixin` 重定向 `LivingShooterReload#reload` 中的 `IGun#startReload` 调用，在成功开始换弹后调用 `MagazineReloadManager#discardMagazineIfNeeded`。仅处理 `AmmoFeedType.MAGAZINE`，其余供弹类型（`MANUAL`/`FUEL`/`INVENTORY`）跳过；弹匣余弹大于 0 时通过 `IGun#setMagAmmoCount(gunItem, 0)` 清空，后续默认/Lua 换弹按满弹匣容量扣除备弹并装入新弹匣。
  - 日志：服务端丢弃时输出 `[cgcmtweaks-debug] Discarded magazine for <player> (<gun id>): <before>->0`。
- **限制**：
  - 清空发生在服务端换弹成功开始时：若换弹动画中途被取消/打断，已丢弃的旧弹匣余弹不会返还；换弹动画期间客户端 HUD 可能短暂显示 0，待物品栏同步与供弹完成后恢复。
  - 仅服务端生效，客户端按 CGC 原有物品栏同步显示；未做运行时验证。
  - 默认排除列表沿用上游 `tacz:` 命名空间，CGC 自定义枪包 ID 不同时需手动补充。