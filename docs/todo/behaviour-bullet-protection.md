# 行为：枪弹保护附魔（Bullet Protection）

- **分类**：Gameplay / Behaviour
- **配置项**：`gameplay.behaviour.bulletProtection`（默认 `false`；仅 1.20.1 显示）
- **迁移状态**：已迁移（配置 `gameplay.behaviour.bulletProtection`；`ProtectionEnchantmentMixin` 将 `customgun` 子弹伤害标签视作弹射物伤害）
- **CGC 接入结论**：可接入

## 功能说明

让原版“弹射物保护（Projectile Protection）”附魔同样减少枪械子弹伤害。实现上在 `ProtectionEnchantment#getDamageProtection` 中把 `DamageSource.is(IS_PROJECTILE)` 的判断扩展为：当开关注入且伤害源属于子弹伤害标签时也视为弹射物伤害。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Gameplay.Behaviour.bulletProtection`）
- Mixin：`mixin/feature/gameplay/behaviour/bullet_protection/ProtectionEnchantmentMixin.java`（1.20.1 实现；更高版本 Mixin 空实现）
- 依赖标签：`com.tacz.guns.init.ModDamageTypes.BULLETS_TAG`

## 接入 CGC 评估

- 该功能只依赖原版 `ProtectionEnchantment` 与“子弹伤害标签”，不依赖 TaCZ 枪械实现类。
- CGC 有对应的伤害类型与标签：`core/init/registry/ModDamageTypes.java`（`BULLET_DAMAGE` 标签，聚合 `customgun:bullet`/`piercer`/`breaker`/`overrider`），数据包标签文件 `data/customgun/tags/damage_type/bullet_damage.json`；`CustomDamageType.Tag.BULLET_DAMAGE` 可在代码中引用。
- 结论：可接入；把 Mixin 中的标签常量从 TaCZ `ModDamageTypes.BULLETS_TAG` 换成 CGC `ModDamageTypes.BULLET_DAMAGE` 即可实现同样行为（仍需按本仓库 1.20.1 目标重写 Mixin 并确认版本差异）。

## 核对结果与实现（CGC `core1.20.1`）

- **CGC 现状**：`core/init/registry/ModDamageTypes.java` 提供 `BULLET_DAMAGE` 标签（`customgun:bullet` / `piercer` / `breaker` / `overrider`）；`core/projectile/impact/_ProjectileHit.java#context_setDamageSource` 按 `CustomDamageType.BULLET`/`PIERCER` 生成伤害源，均不进入原版 `minecraft:is_projectile` 标签。
- **实现**：
  - 配置：`gameplay.behaviour.bulletProtection`（默认 `false`）。
  - Mixin：`core.mixin.feature.behaviour.bulletprotection.ProtectionEnchantmentMixin`（core mixin 配置），用 `@Redirect` 替换 `ProtectionEnchantment#getDamageProtection` 中第 5 次 `DamageSource#is(TagKey)` 调用（原版 `IS_PROJECTILE` 判定，`ordinal = 4`）；开启配置且伤害源带 `ModDamageTypes.BULLET_DAMAGE` 标签时同样返回 `true`，使弹射物保护附魔按 `等级 * 2` 减免枪弹伤害。
- **说明与限制**：
  - 仅对 `ProtectionEnchantment.Type.PROJECTILE`（弹射物保护）生效；与上游一致不影响火焰、爆炸、摔落保护类型。
  - `customgun:breaker` / `customgun:overrider` 在原版 `data/minecraft/tags/damage_type/bypasses_invulnerability.json` 中，`getDamageProtection` 首行即返回 0，因此不会被该附魔减免（符合原版无视无敌伤害的设定）。
  - 本仓库仅面向 1.20.1，配置不区分版本显示。
  - 未做运行时验证。
