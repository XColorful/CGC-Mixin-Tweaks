# 分支记录：feature/interface-and-misc

> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本分支测试项位于 `## 当前测试`，早期分支遗留项位于 `## 堆积测试`。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Tweaks.wiki/`（CC-BY-SA-4.0，本地 Wiki 提交 `5e23540`，仅本地提交未推送）。

- **基线分支**：`core1.20.1`（基线提交 `68eb99f`）
- **当前分支**：`feature/interface-and-misc`
- **开发状态**：已完成 F58 隐藏命中标记、F59 全局属性修正器（代码与文档已构建，待游戏内手动测试）；F68 声音物理评估已完成评估并暂缓（未新增代码/配置）
- **PR / 推送进度**：已推送 origin/feature/interface-and-misc、PR https://github.com/XColorful/CGC-Mixin-Tweaks/pull/6

## 处理记录

本分支处理 TODO 中 F58、F59、F68，代码与文档分 commit：

| Commit | 功能 | 新增内容 |
|:--|:--|:--|
| `672dabc feat: add hide hit markers and balanced modifiers (F58, F59)` | F58、F59 | 配置、`BalancingModifierConfig`、`BalancingModifiers`、`BalancingCacheEventHandler`、5 个 core Mixin、`RecoilModifierContext` 与 6 个客户端 Mixin，登记 core / client Mixin 配置，接入 F39 移动散布与通用初始化 |
| `docs: record interface and misc branch (F58, F59, F68)` | F58、F59、F68 | 更新 TODO、三份 `docs/todo/` 文档、`TESTING.md`、本分支记录与 Wiki（同步本地 `.wiki` 仓库 `5e23540`） |

### F58 隐藏命中标记（Hide Hit Markers）

- 配置 `audioAndVisuals.visuals.hideHitMarkers`（默认 `false`）。
- 客户端 `LocalHitHandlerHideMarkersMixin` 重定向 `_LocalHitHandler#onProjectileHitEntityFinish` 的 `OverlayStateAccessor#setHitTimestamp` / `setHeadshotTimestamp` 与 `#onProjectileKillEntity` 的 `setKillTimestamp`：配置开启时不写入命中/爆头/击杀时间戳。
- 核对：CGC core1.20.1 的 `OverlayState` 仅保存上述时间戳，仓库内未找到消费它们的渲染器；`RenderCrosshairEvent#renderHitMarker` 在迁移映射中标为已废弃，`DefaultCrosshair` 仅渲染准心。因此本分支仅能实现前向兼容的时间戳写入拦截，**当前游戏中开启配置无可见效果**。

### F59 全局属性修正器（Balancing Modifiers）

- 配置 `balancing.<key>.addend`（默认 `0.0`）、`multiplier`（默认 `1.0`）、`function`（默认空），覆盖文档列出的 26 个 key。
- 求值 `BalancingModifierConfig#eval`：`(value + addend) * max(multiplier, 0)` 后用 CGC `ScriptUtils.eval(raw, result, function)` 执行 Lua（`x` 为处理后值、`r` 为原值、`y` 为输出）；默认三项直接返回原值。
- 属性缓存（`BalancingCacheEventHandler` 监听 `ShooterGunModifierCacheEvent`）：`aimTime`→`ADS`、`rpm`→`RPM`、`weight`→`WEIGHT`、`speed`→`BULLET_SPEED`；`inaccuracy` 与 `standInaccuracy`/`aimInaccuracy`/`sneakInaccuracy`/`crawlInaccuracy` 分别对应 `OTHER`/`AIM`/`SNEAK`/`PRONE`。
- 枪射物（`GunProjectileBalancingMixin`，`constructInitData` 返回时）：`damage` 重写每段 `_DistanceDamageData`，`headshot` / `armorIgnore` / `gravity` / `friction` 改写对应 projectile 字段。
- 命中与爆炸：`ProjectileHitBalancingMixin` 修正玩家 `playerHeadshot` 与两次 `EntityUtils.hurt` 的 `playerDamage`；`TempExplodeBalancingMixin` 修正 `explosionDamage`；`ProjectileExplosionBalancingMixin` 修正爆炸中的 `playerExplosionDamage`。
- 容量：`DefaultGunActionCapacityMixin` 重定向换弹判定/供弹容量查询，`GunHudBuilderCapacityMixin` 与 `GunStateInfoPartCapacityMixin` 重定向 HUD 与物品提示容量查询，结果下限 0。
- 后坐力：`GunCameraHelperRecoilContextMixin` 在 `_initCameraRecoil` 记录趴姿/瞄准进度，`GunRecoilCalculatorMixin` 在 `getSplineFunction` 前变换关键帧；先垂直/水平基础项，再按趴姿与瞄准进度应用 `crawl*`/`aim*`（保持符号）。
- 零化预览：`GunZeroingAddonBalancingMixin` 同步修正 `GunZeroingAddon` 使用的 `gravity` / `friction`。

### F68 声音物理评估（Sound Physics Evaluate）

- **结论：已评估，暂缓（阻塞）**，未新增代码、配置项、网络消息或音频资源。
- 上游功能依赖旧版 `bullet_sounds` 数据包的 `airspace` 规则、`ServerMessageAirspaceSounds` / `ServerMessageSoundPhysicsRequired` 网络消息及对 Sound Physics Remastered 内部版本化 mixin；CGC 没有数据包音效系统（F63 已阻塞），声音链路只有枪包资源声音播放，没有 airspace 规则来源或 SoundPhysics 评估入口。
- 上游评估音效资源 `sound_physics_evaluation.ogg` 为 CC-BY-NC-ND，本仓库不复制/新增音频资源。单独移植评估 SoundInstance 无触发上下文且无可见行为，属死代码，故不伪造实现；待 F63 或 CGC 声音评估入口落地后再评估。

## 配置新增

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `audioAndVisuals.visuals.hideHitMarkers` | `false` | F58 开启时拦截命中/爆头/击杀时间戳写入（当前 CGC 无命中标记渲染器，暂无可见效果） |
| `balancing.<key>.addend` | `0.0` | F59 全局属性修正加值（`<key>` 为 26 项属性，完整列表见 [docs/todo/balancing-modifiers.md](../../todo/balancing-modifiers.md) 与 Wiki） |
| `balancing.<key>.multiplier` | `1.0` | F59 全局属性修正倍率（加值后相乘，倍率下限 0） |
| `balancing.<key>.function` | `""` | F59 全局属性修正 Lua 函数（`x` 处理后值、`r` 原值，给 `y` 赋值） |

## 待测试项与测试状态

### 已完成的验证

- [x] `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline` 编译与重混淆通过（`BUILD SUCCESSFUL`，退出码 0）
- [x] core 无平台 `net.minecraftforge.*` / `net.neoforged.*` import（排除 annotation 包）
- [x] 未新增美术/音频资源，未新增第三方依赖或 `implementation` / `runtimeOnly`
- [x] 新增 Mixin 已按 core / client 侧登记到 `cgcmtweaks.mixins.json` / `cgcmtweaksclient.mixins.json`
- [x] `@NeedHumanReview(todo` 计数为 0

### 待游戏内测试

- F58：详细条目见根目录 [TESTING.md](../../../TESTING.md) `## 当前测试`；当前 CGC core1.20.1 无命中标记渲染器，无运行时可见行为，仅确认注入不报错。
- F59：详细条目见 [TESTING.md](../../../TESTING.md) `## 当前测试`，覆盖默认值、各属性类别、Lua `x`/`r`/`y` 语义与多人同步。
- F68：本分支未实现，无运行时测试项。
- 全部功能未做游戏内运行时验证，需按 `TESTING.md` 手动测试。

## AI 标注统计

- 新增类型 15 个，均标注 `@NeedHumanReview` + `@PureAiGenerated`：
  - core：`BalancingModifierConfig`、`BalancingModifiers`、`BalancingCacheEventHandler`、`DefaultGunActionCapacityMixin`、`GunProjectileBalancingMixin`、`ProjectileExplosionBalancingMixin`、`ProjectileHitBalancingMixin`、`TempExplodeBalancingMixin`（8 个）
  - client：`RecoilModifierContext`、`GunCameraHelperRecoilContextMixin`、`GunHudBuilderCapacityMixin`、`GunRecoilCalculatorMixin`、`GunStateInfoPartCapacityMixin`、`GunZeroingAddonBalancingMixin`、`LocalHitHandlerHideMarkersMixin`（7 个）
- 修改已有类 `TweaksConfig`、`BehaviourInaccuracyManager`、`CommonSetup`（类上已有两标记）与两个 Mixin 配置文件，按规则不重复为方法添加标记。
- 本次新增 `PureAiGenerated` 15 个、`NeedHumanReview` 15 个。

## 已知限制 / 未完成项

- **F58**：当前 CGC core1.20.1 无命中标记渲染器，启用配置仅抑制时间戳写入，游戏内暂无可见变化；若后续 CGC 增加渲染器需再接入渲染入口。
- **F59**：
  - CGC 仅有 `OTHER`/`AIM`/`SNEAK`/`PRONE` 四类散布状态；`moveInaccuracy` 仅在开启 F39 真实化散布时作用于移动分量，未开 F39 无独立效果。
  - 容量修正未覆盖兼容脚本接口（`IGunScriptBackCompat`）的容量读取，仅覆盖 CGC 原生换弹、HUD 与物品提示查询点。
  - 缓存类修正作用于 CGC 配件修饰后的最终值；`GunProjectile` 的 `stateCache.bulletSpeed` 保留未修正值，仅弹射物实际弹速生效。
  - 后坐力在关键帧端点变换后由 CGC 采样，非线性 Lua 函数为近似；趴姿与瞄准修正顺序与上游可能有细微差异。
- **F68**：已评估暂缓（阻塞于缺失的数据包音效 / airspace 链路、CGC 无 SoundPhysics 接入入口、上游评估音频资源许可限制），本分支无实现。
- 全部已实现功能未做游戏内运行时验证，需按 `TESTING.md` 手动测试。

## 后续更新要求

测试结果、新增待测试项、bug 修复与 PR/推送进度请持续更新本文件。

## 变更日志

- 2026-12-24：初始化分支；实现 F58 隐藏命中标记、F59 全局属性修正器（26 组）；完成 F68 声音物理评估并标记阻塞暂缓；更新文档、测试清单与 Wiki（`0.0.0`.16，本地 Wiki 提交 `5e23540`）；编译与重混淆通过，待游戏内测试。
