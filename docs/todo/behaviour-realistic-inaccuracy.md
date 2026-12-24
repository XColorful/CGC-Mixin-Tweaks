# 行为：真实化散布（Realistic Inaccuracy）

- **分类**：Gameplay / Behaviour
- **配置项**：`gameplay.behaviour.realisticInaccuracy`（默认 `false`）
- **迁移状态**：已迁移（配置 `gameplay.behaviour.realisticInaccuracy`，默认 `false`；在 `_DefaultGunFire#_getGunFireContext` 返回后重算不准确度并保留过热倍率）
- **CGC 接入结论**：部分可接入

## 功能说明

改进 TaCZ 的散布系统：原版一次只取一种状态（站立/移动/瞄准/潜行/趴下）对应的散布值；开启后同时考虑多个当前状态，并按相对站立散布的百分比逐项叠乘（站立为 0 时改为相加）。状态包括移动、潜行、趴姿、瞄准进度满，以及开启 `tiltRework` 时的倾斜状态。

## TaCZ Tweaks 源码位置

- `src/main/kotlin/me/muksc/tacztweaks/feature/gameplay/behaviour/RealisticInaccuracy.kt`
- Mixin：`mixin/feature/gameplay/behaviour/realistic_inaccuracy/ModernKineticGunScriptAPIMixin.java`
- 依赖接口：`mixin/accessor/InaccuracyTypeAccessor.java`、`mixininterface/feature/synced_slide/SlideDataHolder.java`

## 接入 CGC 评估

- CGC 的散布计算已重构：`core/gun/attack/_DefaultGunFire.java#_getGunFireContext` 先通过 `ShootState.fromLivingShooter(iLivingShooter, livingShooter)`（`core/api/entity/ShootState.java`）得到单一状态，再在 `AIM`/`SNEAK`/`PRONE`/其他四类不准确度修饰值中选一个，结合过热得到 `context.inaccuracy`。
- CGC 没有 TaCZ 的 `InaccuracyType` 映射与 `ModernKineticGunScriptAPI.shootOnce` 入口，也没有“多状态叠加”接口；需要在 `_DefaultGunFire._getGunFireContext` 或其数据模型处改造/扩展。
- 结论：部分可接入；CGC 已有等价数据（`_InaccuracyData` 各槽位、状态判定），但计算点是单状态选择，需重写叠加逻辑并考虑与 Lua 脚本/修饰器的兼容。

## 核对结果与实现（CGC `core1.20.1`）

- **CGC 现状**：`_DefaultGunFire#_getGunFireContext` 只取一种 `ShootState`；不准确度修饰器只有 `AIM_INACCURACY`、`SNEAK_INACCURACY`、`PRONE_INACCURACY`、`OTHER_INACCURACY`（其基值为 `_InaccuracyData.stand`）。`MOVE`/`RIDE`/`LEVITATE` 均落到 `OTHER_INACCURACY`，没有单独的移动散布修饰器。`ShootState.of` 虽能返回激活状态集合，但开火计算未使用。
- **实现**：
  - 配置：`gameplay.behaviour.realisticInaccuracy`（默认 `false`）。
  - `BehaviourInaccuracyManager` 读取 `_InaccuracyData` 的 `stand`/`move`/`sneak`/`prone`/`aim`，并复用 `ShooterGunModifierCache` 中 CGC 已解析的 `OTHER_INACCURACY`/`SNEAK_INACCURACY`/`PRONE_INACCURACY`/`AIM_INACCURACY` 值；移动值按原始 `move / stand` 比例随 `OTHER_INACCURACY` 解析后的站立值缩放（原始 `stand` 为 0 时改为相加）。
  - 状态判定：移动沿用 `IEntityHitboxHistoryGetter` 历史速度 `length() > 0.05F`，潜行取 `isCrouching()`，趴姿取 `isVisuallySwimming() && !isSwimming()`，瞄准取同步瞄准进度 `>= 1.0F`；倾斜状态由 F40 的 `TiltStateManager` 提供。
  - 计算：`base = stand`；`base > 0` 时按激活状态的 `状态值 / base` 逐项叠乘，`base == 0` 时改为逐项相加。
  - Mixin：`DefaultGunFireInaccuracyMixin` 在 `_DefaultGunFire#_getGunFireContext` 的 `RETURN` 重算 `context.inaccuracy`，并按原始公式重新应用 `_HeatData` 过热倍率。
- **限制**：
  - 仅实现文档列出的状态（移动、潜行、趴姿、瞄准、倾斜）；骑乘/悬空不单独叠加 `ride`/`levitate` 槽位，沿用站立基值。
  - CGC 没有移动散布修饰器；`move` 槽位的配件/Lua 修饰无法独立参与，只能按 `OTHER_INACCURACY` 比例缩放。
  - 关闭配置后恢复 CGC 原单状态计算；未做运行时验证。