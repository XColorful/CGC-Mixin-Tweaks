# 行为：末影人躲避子弹（Endermen Evade Bullets）

- **分类**：Gameplay / Behaviour
- **配置项**：`gameplay.behaviour.endermenEvadeBullets`（默认 `false`）
- **迁移状态**：已迁移（配置 `gameplay.behaviour.endermenEvadeBullets`；`EnderManMixin` 将 `customgun` 子弹伤害标签视作弹射物伤害）
- **CGC 接入结论**：部分可接入（EnderMan 侧已迁移；CGC 无“对末影人改用魔法伤害”逻辑，枪射物伤害源侧无需修改）

## 功能说明

让末影人在被子弹命中前瞬移躲避。原版末影人只对 `IS_PROJECTILE` 伤害源触发传送躲避；TaCZ 默认用魔法伤害打末影人使其不躲避，TaCZ Tweaks 做两处调整：

1. 在 TaCZ 子弹创建伤害源时，对末影人部分不使用“对末影人用魔法伤害”的标记
2. 在 `EnderMan#hurt` 中把 TaCZ 子弹伤害标签也视为弹射物伤害，从而触发传送

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Gameplay.Behaviour.endermenEvadeBullets`）
- Mixin：
  - `mixin/feature/gameplay/behaviour/endermen_evade_bullets/EnderManMixin.java`
  - `mixin/feature/gameplay/behaviour/endermen_evade_bullets/EntityKineticBulletMixin.java`

## 接入 CGC 评估

- 第 2 处 mixin 只涉及原版 `EnderMan#hurt` 与子弹伤害标签，CGC 有 `ModDamageTypes.BULLET_DAMAGE` 标签，可重写为读取该标签。
- 第 1 处依赖 TaCZ 的 `EntityKineticBullet.USE_MAGIC_DAMAGE_ON` 与 `createDamageSources`；CGC 的伤害源在 `core/projectile/impact/_ProjectileHit.java#context_setDamageSource` 中按 `BULLET`/`PIERCER` 生成，没有同名逻辑，需要确认 CGC 子弹伤害类型对末影人的实际行为（伤害类型标签与 `EnderMan` 的魔法/弹射物判断）后再决定是否需要在 CGC 伤害源构造处加条件。
- 结论：部分可接入；EnderMan 侧可移植，枪射物伤害源侧需按 CGC 伤害类型体系重新实现。按要求暂不展开适配设计。

## 核对结果与实现（CGC `core1.20.1`）

- **CGC 现状核对**：
  - 第 2 处（EnderMan 侧）：原版 1.20.1 `EnderMan#hurt` 以 `DamageSource#is(DamageTypeTags.IS_PROJECTILE)`（方法内唯一一次 `is` 调用）判定瞬移躲避；CGC `ModDamageTypes.BULLET_DAMAGE` 未加入 `minecraft:is_projectile` 标签，因此默认末影人不会躲避 CGC 子弹。
  - 第 1 处（枪射物伤害源侧）：CGC `_ProjectileHit#context_setDamageSource` 始终使用 `CustomDamageType.BULLET` / `PIERCER` 生成伤害源，不存在 TaCZ 的 `EntityKineticBullet.USE_MAGIC_DAMAGE_ON` 与“对末影人改用魔法伤害”分支；全仓库无 `USE_MAGIC_DAMAGE_ON`/魔法伤害特判。故上游的 `EntityKineticBulletMixin` 在 CGC 中没有对应目标，也不需要“取消对末影人使用魔法伤害”。
- **实现**：
  - 配置：`gameplay.behaviour.endermenEvadeBullets`（默认 `false`）。
  - Mixin：`core.mixin.feature.behaviour.endermen.EndermanEvadeBulletsMixin`（core mixin 配置），用 `@Redirect` 包装 `EnderMan#hurt` 中的 `DamageSource#is(TagKey)` 调用；开启配置且 `source.is(ModDamageTypes.BULLET_DAMAGE)` 时返回 `true`，使 `customgun` 枪弹伤害进入原版弹射物分支（末影人尝试瞬移躲避且不结算该次伤害）。
- **说明与限制**：
  - `BULLET_DAMAGE` 标签包含 `customgun:bullet` / `piercer` / `breaker` / `overrider`，开启后末影人对四类枪弹均尝试躲避（与上游 `BULLETS_TAG` 行为一致）。
  - 仅修改末影人受击判定，不改变其他实体或方块对枪弹的伤害计算。
  - 未做运行时验证。
