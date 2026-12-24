# 平衡：全局属性修正器（Balancing Modifiers）

- **分类**：Balancing
- **配置项**：`balancing.<key>.addend`（默认 0.0）、`multiplier`（默认 1.0）、`function`（Lua 函数字符串，默认空）
- **迁移状态**：已迁移（配置 `balancing.<key>.{addend,multiplier,function}` 共 26 组，默认值不修改原值；已接入伤害、爆头、护甲穿透、射速、容量、重量、弹速、重力/摩擦、瞄准时间、散布与 6 项后坐力修正；存在已知限制，见“实现情况”）
- **CGC 接入结论**：部分可接入（已实现可映射部分，剩余差异见下）

## 功能说明

在 TaCZ 原有配件属性计算之上追加全局修正：每个属性可配置加值、倍率与 Lua 函数（`x` 为加值/倍率处理后值，`r` 为原始基础值，`y` 为输出值），默认不修改原值。覆盖 26 个属性：

`damage`、`playerDamage`、`explosionDamage`、`playerExplosionDamage`、`headshot`、`playerHeadshot`、`armorIgnore`、`rpm`、`capacity`、`weight`、`speed`、`gravity`、`friction`、`aimTime`、`inaccuracy`、`standInaccuracy`、`aimInaccuracy`、`moveInaccuracy`、`sneakInaccuracy`、`crawlInaccuracy`、`verticalRecoil`、`horizontalRecoil`、`aimVerticalRecoil`、`aimHorizontalRecoil`、`crawlVerticalRecoil`、`crawlHorizontalRecoil`。

TaCZ Tweaks 使用 TaCZ 的 `AttachmentPropertyManager.eval(modifier, value)` 执行 Lua，并在各属性对应的 TaCZ 修饰器/子弹计算点 mixin 注入修正值。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Balancing`、`Balancing.Modifier`）
- Mixin 根目录：`src/main/java/me/muksc/tacztweaks/mixin/feature/balancing/**`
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


## 实现情况（当前分支 `feature/interface-and-misc`）

- 配置：`balancing.<key>.addend`（默认 `0.0`）、`multiplier`（默认 `1.0`）、`function`（Lua 字符串，默认空），`key` 为上述 26 项。
- 求值：`BalancingModifierConfig#eval` 按 `(value + addend) * max(multiplier, 0)` 处理后，再用 `ScriptUtils.eval` 执行 `function`（`x` 为加值/倍率处理后值、`r` 为 CGC 原值、`y` 为输出值）；三项均为默认值时直接返回原值。
- 属性缓存项（`BalancingCacheEventHandler`，监听 `ShooterGunModifierCacheEvent`）：`aimTime` → `ADS`、`rpm` → `RPM`（截断取整）、`weight` → `WEIGHT`、`speed` → `BULLET_SPEED`；`inaccuracy` 先作用于各状态值，`standInaccuracy` 对应 `OTHER`、`aimInaccuracy` 对应 `AIM`、`sneakInaccuracy` 对应 `SNEAK`、`crawlInaccuracy` 对应 `PRONE`。
- 枪射物状态（`GunProjectileBalancingMixin`，`GunProjectile#constructInitData` 返回时）：`damage` 重写每段 `_DistanceDamageData`、`headshot` 改写 `headshotMultiplier`、`armorIgnore` 改写 `armorIgnorePercent`、`gravity` / `friction` 改写对应值。
- 命中与爆炸：`ProjectileHitBalancingMixin` 在命中玩家时修正 `playerHeadshot` 与两次 `EntityUtils.hurt` 的 `playerDamage`；`TempExplodeBalancingMixin` 修正 `explosionDamage`；`ProjectileExplosionBalancingMixin` 对爆炸中的玩家修正 `playerExplosionDamage`。
- 容量：`DefaultGunActionCapacityMixin` 重定向换弹判定/供弹查询，`GunHudBuilderCapacityMixin` 与 `GunStateInfoPartCapacityMixin` 重定向 HUD 与物品提示的容量查询；结果下限为 0。
- 后坐力：客户端 `GunCameraHelperRecoilContextMixin` 在 `_initCameraRecoil` 记录趴姿/瞄准进度，`GunRecoilCalculatorMixin` 在 `getSplineFunction` 前变换关键帧；先应用 `verticalRecoil` / `horizontalRecoil`，再按状态应用 `crawl*`、按瞄准进度插值 `aim*`（保持原符号）。
- 零化预览：`GunZeroingAddonBalancingMixin` 同步修正 `GunZeroingAddon` 读取的 `gravity` / `friction`。

### 已知限制 / 缺口

- `inaccuracy` 的 5 状态细分在 CGC 不存在（仅 `OTHER`/`AIM`/`SNEAK`/`PRONE`）；`moveInaccuracy` 仅在另开 F39 真实化散布时作用于其移动分量，未开启 F39 时无独立移动状态可套用。
- 容量修正未覆盖兼容脚本接口（`IGunScriptBackCompat`）的容量读取，仅覆盖 CGC 原生换弹、HUD 与物品提示查询点。
- 缓存类修正作用在 CGC 已计算完配件修饰后的最终值（`r` 与上游“基础值”语义可能不同）；`GunProjectile` 的 `stateCache.bulletSpeed` 仍保留未修正值，仅弹射物实际 `bulletSpeed` 生效。
- 后坐力通过关键帧端点变换后再由 CGC 采样，非线性 Lua 函数结果为近似；趴姿与瞄准修正顺序（先趴姿后按瞄准进度插值）与上游可能存在细微差异。
