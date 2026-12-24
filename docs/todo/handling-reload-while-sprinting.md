# 操作：冲刺时换弹（Reload While Sprinting）

- **分类**：Gameplay / Handling
- **配置项**：`gameplay.handling.reloadWhileSprinting`（默认 `true`）
- **迁移状态**：不适用（CGC 原生已有）
- **CGC 接入结论**：CGC 原生已有

## 功能说明

允许玩家在冲刺状态下换弹。TaCZ Tweaks 用布尔属性 `handling.sprint_while_reloading` 控制个体开关，默认值取自配置；相关 mixin 调整瞄准/冲刺互斥与冲刺状态计算，避免换弹时强制退出冲刺。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Gameplay.Handling.reloadWhileSprinting`）
- 属性：`registry/ModAttributes.kt`（`SPRINT_WHILE_RELOADING`）
- Mixin：`mixin/feature/attribute/handling/sprint_while_reloading/LivingEntityAimMixin.java`、`LivingEntitySprintMixin.java`、`LocalPlayerSprintMixin.java`、`LocalPlayerMixinMixin.java`

## 接入 CGC 评估

- CGC 已有对应配置：`core/src/main/java/dev/xcolorful/customgun/core/config/SyncConfig.java` 的 `ENABLE_SPRINT_WHILE_RELOADING`（`enableSprintWhileReloading_path`）。
- 相关逻辑在 `core/entity/shooter/LivingShooterSprint.java`（`isIllegalSprintState`、`_doTickSprint`）与 `client/entity/shooter/LocalShooterSprint.java`；CGC 还提供 `ENABLE_SPRINT_WHILE_AIMING`。
- 差异：CGC 该项默认值为 `false`，TaCZ Tweaks 默认值为 `true`。若想保持上游默认行为，可在整合包/配置中调整 CGC 的值，无需迁移实现。
- 结论：CGC 原生已有，不需要迁移本功能。
- F03 接入：`gameplay.handling.reloadWhileSprinting` 已作为 `cgcmtweaks:handling.sprint_while_reloading` 属性的默认值来源，属性在冲刺判定与客户端换弹取消行为中替换 CGC `SyncConfig.ENABLE_SPRINT_WHILE_RELOADING`。
