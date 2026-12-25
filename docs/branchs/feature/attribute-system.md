# 分支记录：feature/attribute-system

> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本分支测试项位于 `## 当前测试`，早期分支遗留项位于 `## 堆积测试`。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Tweaks.wiki/`（CC-BY-SA-4.0，本地 Wiki 提交 `2195716`，仅本地提交未推送）。

- **基线分支**：`core1.20.1`（基线提交 `9874ce0`）
- **当前分支**：`feature/attribute-system`
- **开发状态**：已完成 F03 自定义属性系统（7 个属性、能力/操作属性门控、伤害属性与枪械工具提示、2 个配置项与 V2 迁移）；2026-12-25 首轮游戏内测试通过 6 项（属性注册、工具提示与 4 项能力门控）并归档，剩余 4 项待测试
- **PR / 推送进度**：已推送 origin/feature/attribute-system、PR https://github.com/XColorful/CGC-Mixin-Tweaks/pull/9

## 处理记录

本分支处理 TODO「基础设施」F03，代码与文档分 commit：

| Commit | 功能 | 新增内容 |
|:--|:--|:--|
| `7beb835 feat: add gun attribute system (F03)` | F03 | `ModAttributes`（7 个属性）、`BooleanAttribute`、`AttributeManager`、`AttributeCacheEventHandler`、`GunAttributeTooltip`；core/client Mixin 共 12 个；修改 `TweaksConfig` / `TweaksConfigMigration`（新增冲刺操作配置与旧键迁移）、`DisarmManager`（`capability.enabled`）、`CommonSetup`、`CgcmTweaksForge`、语言文件与 mixin 配置 |
| `docs: record attribute system branch (F03)` | F03 | 更新 TODO、`docs/todo/attributes.md`、冲刺/缴械相关 TODO 文档、`TESTING.md`、本分支记录与 Wiki（`0.0.0`.19，同步本地 `.wiki` 仓库 `2195716`） |

### F03 自定义属性系统

- **注册**：`ModAttributes` 复用 CGC `IRegistrarFactory` 向 `BuiltInRegistries.ATTRIBUTE` 注册，命名为 `cgcmtweaks:stats.damage`、`cgcmtweaks:capability.enabled/shooting/reloading/refitting`、`cgcmtweaks:handling.shoot_while_sprinting/sprint_while_reloading`（上游使用 `tacztweaks:` 命名空间，本模组改用自身 `cgcmtweaks:`）；平台层在 `CgcmTweaksForge` 构造阶段 `registerAll`，core 侧混入 `LivingEntity#createLivingAttributes` 将属性加入全部生物（含玩家）默认属性表；属性 `setSyncable(true)`。
- **布尔属性语义**：0/1 数值（范围 0–1）；`BooleanAttribute#get` 在属性缺失或未被修改（base 等于默认值且无 modifier）时回退到配置/默认值，使配置可作为实时默认来源；存在 base 修改或 modifier 时取属性当前值（>0 为 true）。
- **能力属性门控**：
  - `capability.enabled`：并入 `DisarmManager#getStatus`，为 false 时同缴械效果禁止持枪与全部枪械操作（含键位、卸弹、改装界面与安装/卸载/激光颜色消息）。
  - `capability.shooting`：混入 `LivingShooterShoot#isIllegalShootState`（静态、双端共用），为 false 时射击返回 `PRE_STATE_CHECK`。
  - `capability.reloading`：混入 `LivingShooterReload#reload` 与 `LocalShooterReload#reload`，为 false 时禁止开始换弹。
  - `capability.refitting`：混入 `LivingShooterRefit#isIllegalRefitState`（客户端 `LocalShooterRefit` 与改装消息的 `canRefit` 均经过此方法）。
- **操作属性**：
  - `handling.shoot_while_sprinting`：在 `LivingShooterShoot#_shouldForceDisableShoot`、`LocalShooterShoot#_shouldForceDisableShoot`、`LocalShooterSprint#_shouldForceDisableSprint` 中替换 `SyncConfig.ENABLE_SPRINT_WHILE_SHOOTING.get()` 的返回值。
  - `handling.sprint_while_reloading`：替换 `LivingShooterSprint#isIllegalSprintState` 的重载换弹判定并重定向 `_doTickSprint` 中第二次 `IModConfigSpec#get`；客户端混入 `SyncConfig#getEnableSprintWhileReloading` 返回 `true`，避免 CGC 在尝试冲刺时取消换弹，改由属性在冲刺判定中阻止冲刺。
  - 配置默认来源：新增 `gameplay.handling.shootWhileSprinting` 与 `gameplay.handling.reloadWhileSprinting`（默认均 `true`，与 CGC `ENABLE_SPRINT_WHILE_RELOADING` 默认 `false` 不同），补充 V2 迁移 `gun.shootWhileSprinting` → `gameplay.handling.shootWhileSprinting`、`gun.sprintWhileReloading` → `gameplay.handling.reloadWhileSprinting`。
- **伤害属性**：
  - `AttributeCacheEventHandler` 监听 `ShooterGunModifierCacheEvent`，取缓存 `IDamageCalculationModifier` 距离伤害表中的最大伤害写入宿主 `stats.damage` 属性基础值（切枪、改装、切换开火模式触发缓存刷新）。
  - `GunProjectileDamageAttributeMixin` 在 `GunProjectile#constructInitData` 结束后按 `属性当前值 / 属性基础值` 缩放距离伤害表；无外部属性修改时倍率为 1，外部 addend / multiplier / 函数 modifier 生效且不与 CGC 配件伤害重复叠加。
- **工具提示**：客户端混入 CGC 预留的 `GunBaseInfoPart` 注入点（`build` / `measureHeight` / `renderText`）；`BASE_INFO` 掩码启用时始终显示伤害行（主手持该枪时读取属性当前值，否则由枪械数据距离伤害表最大值 × `SyncConfig.DAMAGE_BASE_MULTIPLIER` 推算），玩家布尔属性被修改时追加属性行并使用 `tooltip.cgcmtweaks.attribute.enabled` / `disabled` 专用绿/红格式。
- **语言文件**：`en_us.json` / `zh_cn.json` 新增 7 个 `attribute.name.*` 与 4 个工具提示键。

## 配置新增

- `gameplay.handling.shootWhileSprinting`：默认 `true`，`cgcmtweaks:handling.shoot_while_sprinting` 属性默认值来源。
- `gameplay.handling.reloadWhileSprinting`：默认 `true`，`cgcmtweaks:handling.sprint_while_reloading` 属性默认值来源。
- 旧键迁移：`gun.shootWhileSprinting` → `gameplay.handling.shootWhileSprinting`；`gun.sprintWhileReloading` → `gameplay.handling.reloadWhileSprinting`。

## 待测试项与测试状态

### 已完成的验证

- [x] `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline` 编译与重混淆通过（`BUILD SUCCESSFUL`，退出码 0）
- [x] core 无平台 `net.minecraftforge.*` / `net.neoforged.*` import
- [x] 新增 Mixin 均已登记到 `cgcmtweaks.mixins.json` / `cgcmtweaksclient.mixins.json`，未新增美术/音频资源、未新增第三方依赖或 `implementation` / `runtimeOnly`
- [x] `@NeedHumanReview(todo` 计数为 0

### 已通过的游戏内手动测试（2026-12-25，已归档）

- [x] 属性注册：进入世界后执行 `/attribute @s cgcmtweaks:capability.enabled get` 等 7 个属性均能查询到（默认值：伤害为 `1`，6 个布尔属性为 `0` 或 `1`，其中配置默认均为 `true` 时按 `1`）；`/attribute` 补全列表或标签页切换正常，无 Mixin 应用失败日志
- [x] 工具提示：主手持枪并打开物品栏悬停枪械物品，提示框基础信息区域显示 “伤害：<数值>”（英文 `Damage: <数值>`），数值与当前枪械伤害（含配件/开火模式修正，开启 `balancing.damage` 时按修正后数值）一致；通过 `/attribute @s cgcmtweaks:capability.shooting base set 0` 修改后，提示框追加 “可射击：禁用”（绿色/红色专用格式），恢复后该行消失
- [x] `capability.enabled`：`/attribute @s cgcmtweaks:capability.enabled base set 0` 后无法射击、瞄准、拉栓、换弹、近战、趴下、切开火模式、缩放、检视、打开改装界面与卸弹（行为与缴械效果一致）；恢复 `1` 后全部恢复
- [x] `capability.shooting`：`base set 0` 后无法射击与开火，仍可瞄准/换弹/改装；恢复 `1` 后可正常射击；专用服务器上绕过客户端发送射击请求仍被服务端拒绝
- [x] `capability.reloading`：`base set 0` 后按换弹键不开始换弹（客户端无换弹动画、服务端拒绝），射击仍正常；恢复 `1` 后换弹正常
- [x] `capability.refitting`：`base set 0` 后按改装键无法打开改装界面，改装界面内的配件安装/卸载消息也被拒绝（重开后仍无法打开）；恢复 `1` 后改装恢复正常

### 待游戏内测试

- 已通过项见上方「已通过的游戏内手动测试」；剩余待测项（`handling.shoot_while_sprinting`、`handling.sprint_while_reloading`、`stats.damage` 与多人同步）见根目录 [TESTING.md](../../../TESTING.md) `## 当前测试`。
- 剩余功能未做游戏内运行时验证，需按 `TESTING.md` 手动测试。
- 新增平台 API 用法：`Forge` 属性注册复用 `IRegistrarFactory` / `BuiltInRegistries.ATTRIBUTE`（core 侧沿用既有 `ModStatusEffects` 模式），未引入新的平台侧封装需求。

## AI 标注统计

- 新增类型 17 个，均标注 `@NeedHumanReview` + `@PureAiGenerated`：
  - core 属性逻辑与注册：`ModAttributes`、`BooleanAttribute`、`AttributeManager`、`AttributeCacheEventHandler`（4 个）
  - core Mixin：`LivingEntityAttributesMixin`、`LivingShooterShootCapabilityMixin`、`LivingShooterReloadCapabilityMixin`、`LivingShooterRefitCapabilityMixin`、`LivingShooterShootHandlingMixin`、`LivingShooterSprintHandlingMixin`、`GunProjectileDamageAttributeMixin`（7 个）
  - client 工具提示与 Mixin：`GunAttributeTooltip`、`GunBaseInfoPartAttributeMixin`、`LocalShooterReloadCapabilityMixin`、`LocalShooterShootHandlingMixin`、`LocalShooterSprintHandlingMixin`、`SyncConfigSprintHandlingMixin`（6 个）
- 修改已有类 `TweaksConfig`、`TweaksConfigMigration`、`DisarmManager`、`CommonSetup`（类上已有两标记）与 `CgcmTweaksForge`（仅修补既有构造函数），按规则不重复为方法添加标记。
- 本次新增 `PureAiGenerated` 17 个、`NeedHumanReview` 17 个。

## 已知限制 / 未完成项

- **上游源码缺失**：本地 `D:\Github\TaCZTweaks` 仅检出 v2 `main` 分支，无 v3 属性系统源码；实现依据 `docs/todo/attributes.md` 的规格与评估结论。
- **命名空间**：属性注册命名空间为 `cgcmtweaks:` 而非上游 `tacztweaks:`。
- **伤害属性语义**：`stats.damage` 取缓存伤害表最大单发伤害作为基础值，外部属性 modifier 按 `当前值 / 基础值` 缩放全部距离伤害；基础值仅在枪械修饰缓存事件（切枪 / 改装 / 切换开火模式）触发时同步，直接生成或未触发缓存的枪射物按属性相对默认值缩放；不缩放爆炸伤害。
- **冲刺配置优先级**：`SyncConfig.ENABLE_SPRINT_WHILE_SHOOTING` 与 `ENABLE_SPRINT_WHILE_RELOADING` 在对应判定中被本模组属性替换，冲刺换弹默认行为由 CGC 的 `false` 变为本模组 `gameplay.handling.reloadWhileSprinting` 默认 `true`。
- **能力属性**：`capability.enabled` 沿用缴械门控而非真正移除手中物品；`capability.reloading` 仅阻止开始换弹，不中断进行中的换弹。
- 全部功能未做游戏内运行时验证，需按 `TESTING.md` 手动测试。

## 后续更新要求

测试结果、新增待测试项、bug 修复与 PR/推送进度请持续更新本文件。

## 变更日志

- 2026-12-25：初始化分支；实现 F03 自定义属性系统（7 个属性注册到全部生物、能力属性门控、冲刺操作属性与配置/迁移、`stats.damage` 缓存同步与子弹伤害缩放、`GunBaseInfoPart` 伤害/布尔属性工具提示）；更新 TODO、属性与冲刺/缴械文档、测试清单、分支记录与 Wiki（`0.0.0`.19）；编译与重混淆通过，待游戏内测试。
