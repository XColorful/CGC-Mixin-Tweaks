# 分支记录：feature/behaviour-extensions

> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本分支测试项位于 `## 当前测试`，早期分支遗留项位于 `## 堆积测试`。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Tweaks.wiki/`（CC-BY-SA-4.0）。

- **基线分支**：`core1.20.1`（基线提交 `d2253ca`）
- **当前分支**：`feature/behaviour-extensions`
- **开发状态**：已完成 Gameplay Behaviour 中 F43–F45 与 Crawl 中 F46（代码与文档已构建，待游戏内手动测试）
- **PR / 推送进度**：已推送 origin/feature/behaviour-extensions、PR https://github.com/XColorful/CGC-Mixin-Tweaks/pull/5

## 处理记录

本分支实现 TODO「Gameplay Behaviour / Crawl」中 F43–F46，代码与文档分 commit：

| Commit | 功能 | 新增内容 |
|:--|:--|:--|
| `90f5750 feat: add gameplay behaviour extensions (F43-F46)` | F43–F46 | 配置、core 管理器、4 个 core Mixin 与 1 个客户端 Mixin，并修正 `gameplay` 配置段嵌套，见下 |
| `docs: record behaviour extensions branch` | F43–F46 | 更新 TODO、四份 `docs/todo/` 文档、`TESTING.md`、本分支记录与 Wiki（同步本地 `.wiki` 仓库） |

### F43 枪弹保护附魔（Bullet Protection）

- 配置 `gameplay.behaviour.bulletProtection`（默认 `false`）。
- `ProtectionEnchantmentMixin` 重定向 `ProtectionEnchantment#getDamageProtection` 中第 5 次 `DamageSource#is(TagKey)`（原版 `IS_PROJECTILE` 判定，`ordinal = 4`）：开启时把 `ModDamageTypes.BULLET_DAMAGE`（`customgun:bullet` / `piercer` / `breaker` / `overrider`）同样视作弹射物伤害，使弹射物保护附魔按等级 ×2 EPF 减免枪弹伤害。
- 核对：CGC 已有 `ModDamageTypes.BULLET_DAMAGE`，无需新增数据包或依赖；`breaker` / `overrider` 同时位于原版 `bypasses_invulnerability` 标签，`getDamageProtection` 首行返回 0，因此仍不减免（符合原版无视无敌语义）。

### F44 末影人躲避子弹（Endermen Evade Bullets）

- 配置 `gameplay.behaviour.endermenEvadeBullets`（默认 `false`）。
- `EndermanEvadeBulletsMixin` 重定向 `EnderMan#hurt` 中 `DamageSource#is(TagKey)` 调用：开启且伤害源为 `BULLET_DAMAGE` 时返回 `true`，进入原版弹射物分支尝试瞬移并跳过伤害结算。
- 核对：CGC `_ProjectileHit#context_setDamageSource` 固定使用 `CustomDamageType.BULLET` / `PIERCER`，不存在 TaCZ 的 `EntityKineticBullet.USE_MAGIC_DAMAGE_ON` / 对末影人改用魔法伤害逻辑，故上游 `EntityKineticBulletMixin` 无对应目标、无需移植；仅末影人侧一处 Mixin 即可完整生效。

### F45 无限弹药底部弹匣（Infinite Ammo Disables Consumption）

- 配置 `gameplay.behaviour.infiniteAmmoDisablesConsumption`（默认 `false`）。
- `InfiniteAmmoManager#disablesConsumptionFor` 通过 CGC `CustomGun.getCapabilityProvider().getItemHandler` 遍历玩家背包，使用 `IAmmoBox#hasInfiniteFeed` 与 `IGun#isMatchedAmmo`（兼容全能弹药盒）判定是否存在匹配主手枪械的无限供弹弹药盒；CGC 中对应 TaCZ `isCreative` / `isAllTypeCreative` 的语义为 `hasInfiniteFeed` / `isAlmightyAmmo`。
- `LivingShooterAmmoCheckInfiniteAmmoMixin` 在 `LivingShooterAmmoCheck#bypassGunFireConsumption` 的 `HEAD` 注入，满足条件时返回 `true`：服务端 `_DefaultGunFire#doGunFire` 跳过 `consumeAmmoOnce`，客户端 `LocalShooterShoot#_doShoot` 将可消耗弹药视为无限，双端一致。

### F46 动态俯仰限制（Dynamic Pitch Limit）

- 配置 `gameplay.crawl.dynamicPitchLimit`（默认 `false`）。
- `DynamicPitchLimitManager` 在配置开启且 CGC `LivingShooterProne#isPronePitchLimited` 为真时，从眼位沿视线向前 1.5 格做 `ClipContext.Block.COLLIDER` / `Fluid.NONE` 方块射线；命中后计算 `Math.toDegrees(Math.acos(clamp(distance, 0, 1)))`，与 CGC 固定上限 `MAX_PRONE_PITCH` 取较严值作为向上仰角上限；未命中沿用固定上限。
- 客户端 `EntityTurnPitchLimitMixin` 在 `Entity#turn` 的 `HEAD` 以 `@ModifyVariable` 调整 `LocalPlayer` 的俯仰增量，在 CGC `MouseHandlerMixin` 的固定夹取之后按 `0.15` 度/单位换算并收紧仰角上限。
- 双端 `LivingShooterShootPitchLimitMixin` 在 `LivingShooterShoot#isIllegalShootState` 的 `HEAD` 按动态上限与 CGC 容差校验，越界返回 `true`。
- 修正上游公式问题：TaCZ Tweaks 直接对 0–1.5 格距离取 `Math.acos(distance)`（>1 格为 NaN）、按弧度当作角度并与负上限取 `max`；本适配夹取距离到 `[0,1]`、转换为角度并与固定上限取 `min`（只收紧不放松）。

### 配置段嵌套修正

- 发现基线 `TweaksConfig` 在 `handling` 段的两次 `finishBuild()` 已弹出 `gameplay`，导致 F39–F42 的 `behaviour` 配置实际落在顶层 `behaviour.*` 而非文档所述 `gameplay.behaviour.*`。本分支调整 `gameplay` 段 push/pop 顺序，使 `gameplay.handling.*`、`gameplay.behaviour.*`、`gameplay.crawl.*` 均与文档路径一致；F39–F42 默认值未改动。

## 配置新增

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `gameplay.behaviour.bulletProtection` | `false` | F43 弹射物保护附魔减免 CGC 枪弹伤害 |
| `gameplay.behaviour.endermenEvadeBullets` | `false` | F44 末影人瞬移躲避 CGC 枪弹 |
| `gameplay.behaviour.infiniteAmmoDisablesConsumption` | `false` | F45 无限供弹弹药盒使射击不消耗弹药 |
| `gameplay.crawl.dynamicPitchLimit` | `false` | F46 趴姿动态收紧向上仰角上限 |

## 待测试项与测试状态

### 已完成的验证

- [x] `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline` 编译与重混淆通过（`BUILD SUCCESSFUL`，退出码 0）
- [x] core 无平台 `net.minecraftforge.*` / `net.neoforged.*` / Bukkit import
- [x] 未新增美术/音频资源，未新增第三方依赖或 `implementation` / `runtimeOnly`
- [x] 新增 Mixin 已按 core / client 侧登记到 `cgcmtweaks.mixins.json` / `cgcmtweaksclient.mixins.json`（无依赖 Forge 的 Mixin，forge 侧配置无需改动）
- [x] `@NeedHumanReview(todo` 计数为 0

### 待游戏内测试

F43–F46 全部待测，详细条目见根目录 [TESTING.md](../../../TESTING.md) `## 当前测试`；四项均有运行时可见行为，无“无运行时可见行为”项。

## AI 标注统计

- 新增类型 7 个，均标注 `@NeedHumanReview` + `@PureAiGenerated`：`ProtectionEnchantmentMixin`、`EndermanEvadeBulletsMixin`、`InfiniteAmmoManager`、`LivingShooterAmmoCheckInfiniteAmmoMixin`、`DynamicPitchLimitManager`、`LivingShooterShootPitchLimitMixin`、`EntityTurnPitchLimitMixin`。
- 修改已有类 `TweaksConfig`（类上已有两标记）与两个 Mixin 配置文件，按规则不重复为方法添加标记。
- 本次新增 `PureAiGenerated` 7 个、`NeedHumanReview` 7 个。

## 已知限制 / 未完成项

- **F43**：仅 `ProtectionEnchantment.Type.PROJECTILE` 生效；`breaker` / `overrider` 因带 `bypasses_invulnerability` 标签仍不减免。
- **F44**：`BULLET_DAMAGE` 四类枪弹均触发躲避；依赖原版 `EnderMan#hurt` 弹射物分支（64 次瞬移尝试），贴脸/无落点情形可能仍命中，属原版逻辑。未移植上游 `EntityKineticBulletMixin`（CGC 无对末影人魔法伤害逻辑，不适用）。
- **F45**：只跳过射击消耗，不改写 `hasInfiniteAmmoFeed` 与换弹流程；CGC `shooterFire` 仍需 `getConsumableAmmoCount > 0`，空弹匣须先换弹一次；创造模式玩家既有无限供弹仍由 CGC 配置控制。
- **F46**：仅收紧向上仰角上限，不改向下限制；动态值仅在命中距离 ≥ `cos(固定上限)`（默认约 0.906 格）时小于固定上限，距离 ≥ 1 格时上限为 0°；依赖 CGC `ENABLE_PRONE_PITCH_LIMIT` / 持枪趴姿；服务端射线使用同步朝向，方块边缘可能有极少数双端判定差异（沿用 CGC 5° 上界容差）。
- 全部功能未做游戏内运行时验证，需按 `TESTING.md` 手动测试。

## 后续更新要求

测试结果、新增待测试项、bug 修复与 PR/推送进度请持续更新本文件。

## 变更日志

- 2026-12-24：初始化分支；实现 F43 枪弹保护附魔、F44 末影人躲避子弹、F45 无限弹药底部弹匣、F46 动态俯仰限制；修正 `gameplay` 配置段嵌套；更新文档、测试清单与 Wiki（`0.0.0`.15）；编译与重混淆通过，待游戏内测试。
