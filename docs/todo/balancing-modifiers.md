# 平衡：全局属性修正器（Balancing Modifiers）

- **分类**：Balancing
- **配置项**：`balancing.<key>.addend`（默认 0.0）、`multiplier`（默认 1.0）、`function`（Lua 函数字符串，默认空）
- **迁移状态**：未开始
- **CGC 接入结论**：部分可接入

## 功能说明

在 TaCZ 原有配件属性计算之上追加全局修正：每个属性可配置加值、倍率与 Lua 函数（`x` 为加值/倍率处理后值，`r` 为原始基础值，`y` 为输出值），默认不修改原值。覆盖 26 个属性：

`damage`、`playerDamage`、`explosionDamage`、`playerExplosionDamage`、`headshot`、`playerHeadshot`、`armorIgnore`、`rpm`、`capacity`、`weight`、`speed`、`gravity`、`friction`、`aimTime`、`inaccuracy`、`standInaccuracy`、`aimInaccuracy`、`moveInaccuracy`、`sneakInaccuracy`、`crawlInaccuracy`、`verticalRecoil`、`horizontalRecoil`、`aimVerticalRecoil`、`aimHorizontalRecoil`、`crawlVerticalRecoil`、`crawlHorizontalRecoil`。

TaCZ Tweaks 使用 TaCZ 的 `AttachmentPropertyManager.eval(modifier, value)` 执行 Lua，并在各属性对应的 TaCZ 修饰器/子弹计算点 mixin 注入修正值。

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Balancing`、`Balancing.Modifier`）
- Mixin 根目录：`TaCZ Tweaks/src/main/java/me/muksc/tacztweaks/mixin/feature/balancing/**`
  - `aim_time/AdsModifierMixin`、`armor_ignore/*`、`capacity/AttachmentDataUtilsMixin`、`damage/*`、`explosion_damage/*`、`friction/EntityKineticBulletMixin`、`gravity/EntityKineticBulletMixin`、`headshot/*`、`inaccuracy/InaccuracyModifierMixin`、`player_damage/*`、`player_explosion_damage/*`、`player_headshot/*`、`recoil/*`、`horizontal_recoil/*`、`vertical_recoil/*`、`rpm/RpmModifierMixin`、`speed/AmmoSpeedModifierMixin`、`weight/WeightModifierMixin`

## CGC 对应位置与映射

CGC 的数值体系已重构为属性缓存与修饰器：`core/api/item/attachment/modifier/AttachmentModifierType.java`、`core/api/item/gun/modifier/GunModifierType.java`、`core/api/entity/shooter/modifier/ShooterGunModifierCache.java`、`core/item/attachment/modifier/*.java`；此外有 `ShooterGunModifierCacheEvent` 可在外层修改缓存值，`core/api/item/gun/modifier/IGunModifier.java` 也已提供脚本式求值接口。

| TaCZ Tweaks 修正项 | CGC 对应处 | 评估 |
|:--|:--|:--|
| `damage` / `playerDamage` / `explosionDamage` / `playerExplosionDamage` | `_DefaultGunFire#_getGunFireContext`（`DAMAGE_CALCULATION`）、`_ProjectileHit#_calculateDamage`/`_executeProjectileHitEntity`、`_TempExplode` | CGC 伤害为 `_DistanceDamageData` 列表且爆炸独立，玩家区分需在受击侧处理；部分映射 |
| `headshot` / `playerHeadshot` | `HEADSHOT_MULTIPLIER` / `HeadshotMultiplierModifier`、`_ProjectileHit` 中 `headshotMultiplier` | 基础爆头可映射，玩家特化需伤害侧判断 |
| `armorIgnore` | `ARMOR_IGNORE_PERCENT` / `ArmorIgnoreModifier`、`IGunProjectile#getArmorIgnorePercent` | 可映射 |
| `rpm` | `RPM` / `RpmModifier`、`GunData#getRpm`、`LivingShooterShoot#_getShootInterval` | 可映射 |
| `capacity` | `GunData#getDefaultMagSize`/`getExtendedMagAmmoSize`、`IGunAmmoDataAccess` 弹匣容量查询 | 无独立容量 modifier 类型，需 mixin 或补扩展 |
| `weight` | `WEIGHT` / `WeightModifier`、`ShooterConfig.ENABLE_WEIGHT_MODIFIER`、`LivingShooterAttribute` | 可映射 |
| `speed` | `BULLET_SPEED` / `BulletSpeedModifier`、`_DefaultGunFire` 的 `context.bulletSpeed` | 可映射 |
| `gravity` / `friction` | `IGunProjectile#getGravity`/`getFriction`、`GunProjectile` 初始化 | CGC 无 gravity/friction 修饰器，需要挂到枪射物属性/生成处 |
| `aimTime` | `ADS` / `AdsModifier`、`GunData#getAimTime`、`LivingShooterAim#_getAlphaProgress` | 可映射 |
| `inaccuracy` 及 5 个分状态 | `_DefaultGunFire` 使用 `ShootState`（AIM/SNEAK/PRONE/OTHER）与 `_InaccuracyData`、`AIM_INACCURACY`/`SNEAK_INACCURACY`/`PRONE_INACCURACY`/`OTHER_INACCURACY` | CGC 分类更少（无 stand/aim/move/sneak/crawl 五细分），部分映射 |
| `verticalRecoil`/`horizontalRecoil` 及 aim/crawl 变体 | `RECOIL_DATA` / `RecoilDataModifier`、`_RecoilData`、客户端 `client/renderer/item/gun/GunRecoilCalculator.java`、`GunCameraHelper.java` | CGC 将后坐力作为数据对象，缺少逐轴/逐状态修正钩子，需 mixin 或补扩展 |

## 接入评估

- 约半数修正项能直接对应 CGC 的 `AttachmentModifierType` 修饰器或 `ShooterGunModifierCacheEvent`；伤害细分、容量、重力/摩擦、散布细分、逐轴后坐力需要额外 mixin 到 CGC 内部（`_DefaultGunFire`、`_ProjectileHit`、`GunProjectile`、`GunRecoilCalculator` 等）。
- Lua 函数求值可由本仓库复用 CGC 的 LuaJ 工具（`core/util/ScriptUtils.java`）或 TaCZ Tweaks 原有表达式结构实现，不依赖 TaCZ `AttachmentPropertyManager`。
- 结论：部分可接入；建议按上表拆成可映射项与需额外钩子项分批迁移，不能在原 mixin 上直接套用。
