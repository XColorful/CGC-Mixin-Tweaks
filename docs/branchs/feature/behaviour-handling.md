# 分支记录：feature/behaviour-handling

> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本分支测试项位于 `## 当前测试`，早期分支遗留项位于 `## 堆积测试`。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Tweaks.wiki/`（CC-BY-SA-4.0）。

- **基线分支**：`core1.20.1`
- **当前分支**：`feature/behaviour-handling`
- **开发状态**：已完成 Gameplay Behaviour 中 F39–F42（代码与文档已构建，待游戏内手动测试）
- **PR / 推送进度**：已推送 `origin/feature/behaviour-handling`、PR https://github.com/XColorful/CGC-Mixin-Tweaks/pull/4（已合并）

## 处理记录

本分支实现 TODO「Gameplay Behaviour」中 F39–F42，代码与文档分 commit：

| Commit | 功能 | 新增内容 |
|:--|:--|:--|
| `feat: add gameplay behaviour tweaks (F39-F42)` | F39–F42 | 配置、core 行为管理器、客户端倾斜按键同步、服务端消息与 Mixin 注入，见下 |
| `docs: record behaviour handling branch` | F39–F42 | 更新 TODO、四份 `docs/todo/behaviour-*.md`、`key-tilt-gun.md`、`TESTING.md`、本分支记录与 Wiki |

### F39 真实化散布

- 配置 `gameplay.behaviour.realisticInaccuracy`（默认 `false`）。
- `BehaviourInaccuracyManager` 按移动、潜行、趴姿、满瞄准与倾斜状态叠加散布：站立基值 > 0 时按各状态相对站立值叠乘，站立为 0 时改为相加；复用 CGC `ShooterGunModifierCache` 的 stand/sneak/prone/aim 结果，移动值按原始 `move/stand` 比例随 `OTHER_INACCURACY` 缩放。
- `DefaultGunFireInaccuracyMixin` 在 `_DefaultGunFire#_getGunFireContext` 返回后重算 `context.inaccuracy`，保留 `_HeatData` 过热倍率。

### F40 倾斜机制重做

- 配置 `gameplay.behaviour.tiltRework`（默认 `false`）。
- `GunAnimStateContextMixin` 在开启后关闭蹲伏自动倾斜，仅保留倾斜键触发（仍要求 `GunData.enableTilting`）。
- 新增 `C2SMessageTiltState`（复用 CGC 网络通道，消息 ID 67）与 `ServerPlayerTiltStateMixin`，`TiltGunKey` 在状态变化时同步、倾斜期间每 20 tick 重发；服务端日志 `[cgcmtweaks-debug] Tilt state for <player>: <bool>`，客户端日志 `[cgcmtweaks-debug] Synced tilt state: <bool>`。
- `BehaviourInaccuracyManager`/`DefaultGunFireInaccuracyMixin` 在倾斜且非满瞄准/趴姿时使用潜行档位，且可与 F39 叠加。

### F41 弹匣式换弹

- 配置 `gameplay.behaviour.magazineStyleReloading`（默认 `false`）与 `magazineStyleReloadingExclusions`（默认 `tacz:m870`、`tacz:db_short`、`tacz:db_long`）。
- `LivingShooterReloadMagazineMixin` 重定向 `LivingShooterReload#reload` 中的 `IGun#startReload`，成功后由 `MagazineReloadManager` 仅对 `AmmoFeedType.MAGAZINE` 且不在排除列表的枪械清空弹匣余弹；服务端日志 `[cgcmtweaks-debug] Discarded magazine for ...`。
- 默认与 Lua 换弹流程共用 `startReload` 入口，覆盖两条供弹路径。

### F42 消音器隐藏死亡消息

- 配置 `gameplay.behaviour.suppressorsHideDeathMessages`（默认 `false`）。
- `DefaultGunFireSilencedMixin` 在 `doGunFire` 期间捕获 `context.silenceSound`（`SILENCED`/`MUTED`）并通过重定向 `GunProjectile.create` 写入 `SilencedGunProjectile` 标记；`GunProjectileSilencedMixin` 保存标记。
- `ServerPlayerDeathMessageMixin`/`TamableAnimalDeathMessageMixin` 在 `die` 期间按直接伤害来源是否为消音枪射物抑制 `PlayerList` 聊天/团队死亡消息广播与可驯服动物主人消息，保留玩家自身死亡界面。

## 配置新增

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `gameplay.behaviour.realisticInaccuracy` | `false` | F39 多状态真实化散布 |
| `gameplay.behaviour.tiltRework` | `false` | F40 关闭蹲伏倾斜并让倾斜按潜行档位散布 |
| `gameplay.behaviour.magazineStyleReloading` | `false` | F41 换弹丢弃弹匣余弹 |
| `gameplay.behaviour.magazineStyleReloadingExclusions` | `tacz:m870`、`tacz:db_short`、`tacz:db_long` | F41 排除枪械 ID 列表 |
| `gameplay.behaviour.suppressorsHideDeathMessages` | `false` | F42 消音击杀隐藏死亡消息 |

## 待测试项与测试状态

### 已完成的验证

- [x] `./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline` 编译与重混淆通过（JDK 17，`BUILD SUCCESSFUL`）
- [x] core 无平台 `net.minecraftforge.*` / `net.neoforged.*` / Bukkit import
- [x] 未新增美术/音频资源（仅已有 `logo.png`）
- [x] `@NeedHumanReview(todo` 计数为 0

### 待游戏内测试

F39–F42 全部待测，详细条目见根目录 [TESTING.md](../../../TESTING.md) `## 当前测试`；四项均有运行时可见行为，无“无运行时可见行为”项。

## 已知限制 / 未完成项

- **F39**：仅实现文档列出的状态（移动/潜行/趴姿/瞄准/倾斜），骑乘/悬空不单独叠加；CGC 无独立移动散布修饰器，移动值按 `OTHER_INACCURACY` 比例缩放。
- **F40**：服务端仅同步用于散布的布尔倾斜状态，不向其他客户端广播倾斜动画；自定义 Lua 脚本不读取 `shouldTilting()`/`shouldSlide()` 时无倾斜动画但状态仍同步；未绑定倾斜键无法触发。
- **F41**：在服务端换弹成功开始时丢弃弹匣余弹，中途取消/打断不返还；客户端 HUD 可能短暂显示 0 后随物品栏同步；默认排除列表使用 `tacz:` 命名空间，其他枪包需自行配置；仅处理 `MAGAZINE` 供弹。
- **F42**：仅处理直接伤害来源为消音 `GunProjectile` 的击杀，爆炸/间接伤害不抑制；保留玩家自身死亡界面；其他模组自定义死亡消息路径不在拦截范围。
- 全部功能未做游戏内运行时验证，需按 `TESTING.md` 手动测试。

## 后续更新要求

测试结果、新增待测试项、bug 修复与 PR/推送进度请持续更新本文件。

## 变更日志

- 2026-12-24：初始化分支；实现 F39 真实化散布、F40 倾斜机制重做、F41 弹匣式换弹、F42 消音器隐藏死亡消息；更新文档、测试清单与 Wiki；编译与重混淆通过，待游戏内测试。
- 2026-12-25：修复启动崩溃：`TamableAnimalDeathMessageMixin` 的重定向目标改为 `LivingEntity#sendSystemMessage(Component)`（1.20.1 `TamableAnimal#die` 实际调用点为 `LivingEntity`，原目标 `ServerPlayer` 导致 `InjectionError`）；已在专用服务端启动验证通过。
