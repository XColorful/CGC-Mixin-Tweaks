# 兼容：Cuffed

- **分类**：General / Compatibility
- **配置项**：`general.compatibility.cuffedCompat`（默认 `true`）
- **迁移状态**：已完成（反射可选兼容并已并入 Disarm 门控）
- **CGC 接入结论**：可接入（已完成）

## 功能说明

与 Cuffed 手铐模组联动：当玩家被束缚且 Cuffed 禁止使用物品时，禁止使用枪械。校验通过 Cuffed 的 `CuffedAPI.Capabilities.getRestrainableCapability(player).restraintsDisabledItemUse()` 完成，结果并入 `DisarmManager.getStatus`。

## TaCZ Tweaks 源码位置

- `src/main/kotlin/me/muksc/tacztweaks/feature/general/compatibility/CuffedManager.kt`
- 使用方：`src/main/kotlin/me/muksc/tacztweaks/feature/disarm/DisarmManager.kt`
- 无独立 mixin（`mixinPackagePrefix = null`）

## 接入 CGC 评估

- Cuffed API 是外部模组 API，与 TaCZ/CGC 均无关；`CuffedManager` 只用 `withFallback` 包一层以防模组版本/加载异常。
- CGC 没有 Disarm 系统，需要在本仓库迁移 [effect-disarm.md](effect-disarm.md) 时把该判断纳入禁枪状态；CGC 射手操作入口（`LivingShooterShoot/Aim/Reload/Bolt/...`）均由本仓库 mixin 挂接，可放置该状态检查。
- 结论：可接入，作为 Disarm 功能的一部分实现；若只单独提供 Cuffed 检查而无 Disarm 门控则无意义。

## 迁移结论

- 实现：
  - 配置：`general.compatibility.cuffedCompat`（默认 `true`）。
  - `CuffedManager` 不引入 Cuffed 编译期或运行期依赖，使用反射可选兼容：先通过 `CustomGun.getMcRegistry().isModLoaded("cuffed")` 检测安装；查找 `com.lazrproductions.cuffed.api.CuffedAPI$Capabilities#getRestrainableCapability`（接收 `Player` 的单参数方法，兼容静态方法与 Kotlin `object` 的 `INSTANCE` 字段）；对返回的能力对象反射调用 `restraintsDisabledItemUse()`。
  - 首次出现类/方法缺失、访问失败或调用异常时记录一次 `[cgcmtweaks-debug] Cuffed compatibility disabled: ...`，设置熔断标记并永久返回 `false`，不会继续重试或崩溃。
  - 接入点：`DisarmManager.getStatus` 最前检查 `cuffedCompat` 配置与 `Player` 实例，调用 `CuffedManager.isItemUseDisabled(player)`，为真时返回 `DisarmStatus(true, false)`；既有所有 Disarm 门控 Mixin 以及 F07 `UnloadManager` 均通过 `DisarmManager.shouldDisarm` 自动包含该判定。
- 限制：
  - 依赖 Cuffed 的类/方法名与公开反射访问；Cuffed 版本不符时按上述熔断降级（相当于不启用该兼容），不会崩溃。
  - 未安装 Cuffed 时无运行时可见行为；未做运行时验证。
