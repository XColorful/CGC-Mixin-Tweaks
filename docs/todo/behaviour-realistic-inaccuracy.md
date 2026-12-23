# 行为：真实化散布（Realistic Inaccuracy）

- **分类**：Gameplay / Behaviour
- **配置项**：`gameplay.behaviour.realisticInaccuracy`（默认 `false`）
- **迁移状态**：未开始
- **CGC 接入结论**：部分可接入

## 功能说明

改进 TaCZ 的散布系统：原版一次只取一种状态（站立/移动/瞄准/潜行/趴下）对应的散布值；开启后同时考虑多个当前状态，并按相对站立散布的百分比逐项叠乘（站立为 0 时改为相加）。状态包括移动、潜行、趴姿、瞄准进度满，以及开启 `tiltRework` 时的倾斜状态。

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/gameplay/behaviour/RealisticInaccuracy.kt`
- Mixin：`mixin/feature/gameplay/behaviour/realistic_inaccuracy/ModernKineticGunScriptAPIMixin.java`
- 依赖接口：`mixin/accessor/InaccuracyTypeAccessor.java`、`mixininterface/feature/synced_slide/SlideDataHolder.java`

## 接入 CGC 评估

- CGC 的散布计算已重构：`core/gun/attack/_DefaultGunFire.java#_getGunFireContext` 先通过 `ShootState.fromLivingShooter(iLivingShooter, livingShooter)`（`core/api/entity/ShootState.java`）得到单一状态，再在 `AIM`/`SNEAK`/`PRONE`/其他四类不准确度修饰值中选一个，结合过热得到 `context.inaccuracy`。
- CGC 没有 TaCZ 的 `InaccuracyType` 映射与 `ModernKineticGunScriptAPI.shootOnce` 入口，也没有“多状态叠加”接口；需要在 `_DefaultGunFire._getGunFireContext` 或其数据模型处改造/扩展。
- 结论：部分可接入；CGC 已有等价数据（`_InaccuracyData` 各槽位、状态判定），但计算点是单状态选择，需重写叠加逻辑并考虑与 Lua 脚本/修饰器的兼容。
