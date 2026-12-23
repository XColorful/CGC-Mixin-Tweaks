# 兼容：Apothic Attributes

- **分类**：General / Compatibility
- **配置项**：`general.compatibility.apothicAttributesCompat`（默认 `false`）
- **迁移状态**：未开始
- **CGC 接入结论**：不可直接接入

## 功能说明

让 Apothic Attributes（1.20.1 的 `attributeslib`）的新伤害公式正确作用于 TaCZ 子弹：把 TaCZ 枪械的护甲穿透率转换为 Apothic 的护甲穿透属性，并在 `ALCombatRules.getDamageAfterArmor` 中对 TaCZ 子弹数值进行修正；同时拦截 `EntityKineticBullet.tacAttackEntity` 中的 `armorIgnore` 字段读取。

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/general/compatibility/ApothicAttributesManager.kt`
- Mixin：
  - `mixin/feature/general/compatibility/apothic_attributes/ALCombatRulesMixin.java`
  - `mixin/feature/general/compatibility/apothic_attributes/EntityKineticBulletMixin.java`

## 不可直接接入说明

- 目标类型包括 TaCZ 专属的 `EntityKineticBullet` 与字段 `armorIgnore`；CGC 的子弹伤害在 `core/projectile/impact/_ProjectileHit.java` 中按 `BULLET`/`PIERCER` 两种伤害类型与 `getArmorIgnorePercent` 拆分计算，没有同名类/字段。
- CGC 目前没有 Apothic Attributes 兼容模块（`core/compat/ModCompat.java` 仅含 playerrevive 等内置兼容），伤害管线结构也不同于 TaCZ。
- 结论：不可直接接入；需在 CGC 伤害管线另做兼容设计。按要求暂不研究适配方式。
