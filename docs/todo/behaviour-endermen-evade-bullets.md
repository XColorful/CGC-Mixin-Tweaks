# 行为：末影人躲避子弹（Endermen Evade Bullets）

- **分类**：Gameplay / Behaviour
- **配置项**：`gameplay.behaviour.endermenEvadeBullets`（默认 `false`）
- **迁移状态**：未开始
- **CGC 接入结论**：部分可接入

## 功能说明

让末影人在被子弹命中前瞬移躲避。原版末影人只对 `IS_PROJECTILE` 伤害源触发传送躲避；TaCZ 默认用魔法伤害打末影人使其不躲避，TaCZ Tweaks 做两处调整：

1. 在 TaCZ 子弹创建伤害源时，对末影人部分不使用“对末影人用魔法伤害”的标记
2. 在 `EnderMan#hurt` 中把 TaCZ 子弹伤害标签也视为弹射物伤害，从而触发传送

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Gameplay.Behaviour.endermenEvadeBullets`）
- Mixin：
  - `mixin/feature/gameplay/behaviour/endermen_evade_bullets/EnderManMixin.java`
  - `mixin/feature/gameplay/behaviour/endermen_evade_bullets/EntityKineticBulletMixin.java`

## 接入 CGC 评估

- 第 2 处 mixin 只涉及原版 `EnderMan#hurt` 与子弹伤害标签，CGC 有 `ModDamageTypes.BULLET_DAMAGE` 标签，可重写为读取该标签。
- 第 1 处依赖 TaCZ 的 `EntityKineticBullet.USE_MAGIC_DAMAGE_ON` 与 `createDamageSources`；CGC 的伤害源在 `core/projectile/impact/_ProjectileHit.java#context_setDamageSource` 中按 `BULLET`/`PIERCER` 生成，没有同名逻辑，需要确认 CGC 子弹伤害类型对末影人的实际行为（伤害类型标签与 `EnderMan` 的魔法/弹射物判断）后再决定是否需要在 CGC 伤害源构造处加条件。
- 结论：部分可接入；EnderMan 侧可移植，枪射物伤害源侧需按 CGC 伤害类型体系重新实现。按要求暂不展开适配设计。
