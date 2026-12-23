# 数据包（旧版）：Melee Interactions

- **分类**：Datapack / Legacy
- **配置项**：无独立开关（受 `general.debug.meleeInteractions` 控制调试日志）
- **迁移状态**：未开始
- **CGC 接入结论**：不可直接接入

## 功能说明

通过数据包 `melee_interactions` 目录为枪械近战（刺刀/枪托/推击）配置方块交互，目前支持 `block` 类型：

- 匹配条件：`Target`（枪械 ID、伤害范围等）、`blocks`（方块谓词/标签）、优先级
- `block_break`：`never`/`instant`/`percentage`/`fixed_damage`/`dynamic_damage` 等破坏规则（与子弹交互共用 `BlockBreak` 模型）
- 近战命中方块时由 `MeleeInteractionManager` 处理破坏与进度累积

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/datapack/legacy/MeleeInteraction.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/datapack/legacy/manager/MeleeInteractionManager.kt`
- Mixin：`mixin/feature/datapack/melee_interaction/ModernKineticGunItemMixin.java`（目标 TaCZ `ModernKineticGunItem`）
- 关联兼容：`feature/general/compatibility/LRTacticalManager.kt`、`mixin/feature/general/compatibility/lrtactical/*`、`feature/destroy_progress/*`

## 不可直接接入说明

- 实现绑定 TaCZ 的 `ModernKineticGunItem` 近战流程、`EntityKineticBullet` 相关条件与 TaCZ Tweaks 自建的 `BlockBreak`/`DestroyProgressManager` 体系；LRTactical 兼容分支也依赖该数据包管理器。
- CGC 的近战流程在 `core/entity/shooter/LivingShooterMelee.java`、`client/entity/shooter/LocalShooterMelee.java`、`GunItem`/`IGun` 的近战方法（`prepareMelee`/`melee`）与 `core/resource/data/.../_MeleeData.java`，没有同名数据包管理器。
- 结论：不可直接接入；需按 CGC 近战流程与资源体系重写。按要求暂不研究适配方式。
