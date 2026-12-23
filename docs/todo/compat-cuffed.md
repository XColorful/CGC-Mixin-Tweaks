# 兼容：Cuffed

- **分类**：General / Compatibility
- **配置项**：`general.compatibility.cuffedCompat`（默认 `true`）
- **迁移状态**：未开始
- **CGC 接入结论**：可接入（需配合 Disarm 实现）

## 功能说明

与 Cuffed 手铐模组联动：当玩家被束缚且 Cuffed 禁止使用物品时，禁止使用枪械。校验通过 Cuffed 的 `CuffedAPI.Capabilities.getRestrainableCapability(player).restraintsDisabledItemUse()` 完成，结果并入 `DisarmManager.getStatus`。

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/general/compatibility/CuffedManager.kt`
- 使用方：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/disarm/DisarmManager.kt`
- 无独立 mixin（`mixinPackagePrefix = null`）

## 接入 CGC 评估

- Cuffed API 是外部模组 API，与 TaCZ/CGC 均无关；`CuffedManager` 只用 `withFallback` 包一层以防模组版本/加载异常。
- CGC 没有 Disarm 系统，需要在本仓库迁移 [effect-disarm.md](effect-disarm.md) 时把该判断纳入禁枪状态；CGC 射手操作入口（`LivingShooterShoot/Aim/Reload/Bolt/...`）均由本仓库 mixin 挂接，可放置该状态检查。
- 结论：可接入，作为 Disarm 功能的一部分实现；若只单独提供 Cuffed 检查而无 Disarm 门控则无意义。
