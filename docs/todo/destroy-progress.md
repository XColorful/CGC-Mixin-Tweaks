# 方块破坏进度（Destroy Progress）

- **分类**：Gameplay / 枪射物作用（支撑数据包方块破坏）
- **配置项**：无独立开关（由旧版 `bullet_interactions` 的 `block_break` 规则驱动）
- **迁移状态**：未开始
- **CGC 接入结论**：不可直接接入

## 功能说明

让子弹按“破坏进度”逐步破坏方块，而不是只能瞬间破坏：

- `calculateDestroyProgressDelta`：构造 FakePlayer，把子弹伤害折算为挖掘速度加成，并把护甲穿透率按 `exp(-2 * armorIgnore)` 映射为破坏速度倍率，调用方块 `getDestroyProgress` 求单次进度增量
- `DestroyProgressManager`：按维度与方块坐标累计进度，按阶段调用 `level.destroyBlockProgress` 广播裂纹；400 tick 未继续则重置进度；方块被破坏时清除
- 在 `BulletInteractionManager` 处理 `fixed_damage`/`dynamic_damage`（`accumulate`）时累加进度

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/destroy_progress/Damage.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/destroy_progress/DestroyProgressManager.kt`
- 接口：`mixininterface/feature/datapack/bullet_interactions/DestroySpeedModifiableBlock.java`
- Mixin：`mixin/feature/datapack/bullet_interactions/BlockBehaviourMixin.java`
- 事件启用：`event/EventsManager.kt`（`onLevelTick`、`onBlockBreak`）

## 不可直接接入说明

- 进度累加入口在旧版 `BulletInteractionManager.handleBlockInteraction`，其依赖 TaCZ `EntityKineticBullet` 与 TaCZ Tweaks 自建射线追踪；`Damage.kt` 也针对 TaCZ 的 `armorIgnore` 语义设计。
- CGC 没有对应的方块破坏进度管理器；CGC 的方块受击在 `core/projectile/impact/ProjectileImpactManager.java`、`_TempExplode` 与 `_WorldImpactHandler`（如 `AmmoConfig.DESTROY_GLASS` 直接破坏玻璃），并有方块受击接口 `core/api/block/IBulletVictimBlock.java`，结构完全不同。
- 结论：不可直接接入；需在 CGC 方块受击流程重新实现。按要求暂不研究适配方式。
