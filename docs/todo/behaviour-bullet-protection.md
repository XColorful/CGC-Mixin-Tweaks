# 行为：枪弹保护附魔（Bullet Protection）

- **分类**：Gameplay / Behaviour
- **配置项**：`gameplay.behaviour.bulletProtection`（默认 `false`；仅 1.20.1 显示）
- **迁移状态**：未开始
- **CGC 接入结论**：可接入

## 功能说明

让原版“弹射物保护（Projectile Protection）”附魔同样减少枪械子弹伤害。实现上在 `ProtectionEnchantment#getDamageProtection` 中把 `DamageSource.is(IS_PROJECTILE)` 的判断扩展为：当开关注入且伤害源属于子弹伤害标签时也视为弹射物伤害。

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Gameplay.Behaviour.bulletProtection`）
- Mixin：`mixin/feature/gameplay/behaviour/bullet_protection/ProtectionEnchantmentMixin.java`（1.20.1 实现；更高版本 Mixin 空实现）
- 依赖标签：`com.tacz.guns.init.ModDamageTypes.BULLETS_TAG`

## 接入 CGC 评估

- 该功能只依赖原版 `ProtectionEnchantment` 与“子弹伤害标签”，不依赖 TaCZ 枪械实现类。
- CGC 有对应的伤害类型与标签：`core/init/registry/ModDamageTypes.java`（`BULLET_DAMAGE` 标签，聚合 `customgun:bullet`/`piercer`/`breaker`/`overrider`），数据包标签文件 `data/customgun/tags/damage_type/bullet_damage.json`；`CustomDamageType.Tag.BULLET_DAMAGE` 可在代码中引用。
- 结论：可接入；把 Mixin 中的标签常量从 TaCZ `ModDamageTypes.BULLETS_TAG` 换成 CGC `ModDamageTypes.BULLET_DAMAGE` 即可实现同样行为（仍需按本仓库 1.20.1 目标重写 Mixin 并确认版本差异）。
