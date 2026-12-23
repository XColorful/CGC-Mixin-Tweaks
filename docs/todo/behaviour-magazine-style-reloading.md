# 行为：弹匣式换弹（Magazine-Style Reloading）

- **分类**：Gameplay / Behaviour
- **配置项**：`gameplay.behaviour.magazineStyleReloading`（默认 `false`）；`magazineStyleReloadingExclusions`（默认列表 `tacz:m870`、`tacz:db_short`、`tacz:db_long`）
- **迁移状态**：未开始
- **CGC 接入结论**：可接入

## 功能说明

换弹时丢弃弹匣内剩余子弹：例如 16/32 时换弹消耗 32 发而不是 16 发。可在排除列表中按枪械 ID 跳过此规则（默认排除霰弹枪等）。

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Gameplay.Behaviour.magazineStyleReloading` 及排除列表）
- Mixin：`mixin/feature/gameplay/behaviour/reload_discards_magazine/ModernKineticGunItemMixin.java`

## 接入 CGC 评估

- CGC 的换弹入口：`core/item/gun/GunItem.java#startReload`、`core/api/item/gun/IGunAmmoDataAccess.java`（`setMagAmmoCount`、`getMagAmmoCountWithBarrel`）、`core/entity/shooter/LivingShooterReload.java`、`client/entity/shooter/LocalShooterReload.java`。
- CGC 区分弹匣子弹与枪管子弹（`BoltType.useBarrelAmmo()`）；本功能需在换弹开始前将弹匣余弹清零（可按 `IGun` 的枪械位置判断排除列表，注意 CGC 的枪械 ID 可能使用资源位置而非 `tacz:` 命名空间，默认列表需要调整）。
- 结论：可接入；需按 CGC `GunItem.startReload`/`IGun` 重写，并核对客户端预测与服务端一致性。
