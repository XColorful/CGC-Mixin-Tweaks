# 分支记录：feature/handling-extensions

> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本分支测试项位于 `## 当前测试`，早期分支遗留项位于 `## 堆积测试`。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Tweaks.wiki/`（CC-BY-SA-4.0，本地 Wiki 提交 `9e0f368`，仅本地提交未推送）。

- **基线分支**：`core1.20.1`（基线提交 `2067a1b`）
- **当前分支**：`feature/handling-extensions`
- **开发状态**：已完成 F34 手动拉栓、F37 趴下移动时禁用射击（代码与文档已构建，待游戏内手动测试）
- **PR / 推送进度**：已推送 origin/feature/handling-extensions、PR https://github.com/XColorful/CGC-Mixin-Tweaks/pull/7

## 处理记录

本分支实现 TODO「Gameplay Handling」中暂缓的 F34、F37，代码与文档分 commit：

| Commit | 功能 | 新增内容 |
|:--|:--|:--|
| `e1abb4d feat: add manual bolting and prone moving shoot gate (F34, F37)` | F34、F37 | 枚举配置与开关、`BoltKey` 拉栓键、`ManualBoltingData`/`ManualBoltingManager`、5 个客户端 Mixin、`MovingProneStateHolder`/`MovingProneManager`/`MovingProneClientManager`、`C2SMessageMovingProneState`（ID 68）、1 个 core 服务端校验 Mixin 与 1 个 `ServerPlayer` 状态 Mixin、1 个客户端禁射 Mixin，登记 core / client Mixin 配置与按键语言 |
| `docs: record handling extensions branch (F34, F37)` | F34、F37 | 更新 TODO、两份 `docs/todo/` 文档、`TESTING.md`、本分支记录与 Wiki（同步本地 `.wiki` 仓库 `9e0f368`） |

### F34 手动拉栓（Manual Bolting）

- 配置 `gameplay.handling.manualBolting`（`ManualBoltingType`：`DISABLED` / `ENABLED` / `ENABLED_KEY_ONLY`，默认 `DISABLED`）；复用 CGC `IModConfigSpecBuilder` 枚举重载。
- 按键：`TweaksInputKey.BOLT` / `BoltKey` 经 `TweaksKeyRegistry` 注册为“拉栓 / Bolt”，默认未绑定；仅手动拉栓启用时调用 CGC `cgc$bolt()`，复用 CGC 拉栓判定、禁枪门控、`C2SMessageShooterBolt`、动画与音效。
- 作用范围：按上游语义仅作用于 `BoltType.MANUAL_ACTION` 拉栓式枪械；`OPEN_BOLT` / `CLOSED_BOLT` 保持 CGC 行为。
- `DISABLED`：保持 CGC 自动拉栓；拉栓键不生效。
- `ENABLED`：
  - `LocalShooterBoltMixin#canAutoBolt` 关闭自动拉栓。
  - `LocalShooterShootMixin` 保留 `_onShooterFireFailed` 在 `NO_BARREL_AMMO` 时触发 `cgc$bolt()`（空膛左键手动拉栓，对应上游）。
  - `LocalShooterReloadMixin` 在 `reload` 的 `lockState` 调用点（可取消 INVOKE 注入，同上游）检测膛内无弹但仍有可供拉栓的弹药时取消本次换弹并记录 `boltBeforeReload`；`LocalShooterBoltMixin#tickAutoBolt` 尾部每 tick 尝试拉栓，拉栓与状态锁结束后清除待办并续接换弹。
- `ENABLED_KEY_ONLY`：关闭自动拉栓；`LocalShooterShootMixin` 重定向 `_onShooterFireFailed` 的 `cgc$bolt()` 为空操作；换弹门控取消换弹但不自动拉栓，需按拉栓键上膛后再换弹；仅拉栓键可拉栓。
- 状态记录与切枪：`LocalShooterPropertyMixin` 在 `LocalShooterProperty` 保存 `boltBeforeReload`（对应上游 `LocalPlayerDataHolder` 状态），`LocalShooterDrawMixin` 在 `draw` 头部清除（对应上游 `LocalPlayerDrawMixin`），避免切枪/重生残留待续换弹。
- 服务端核对：CGC 服务端 `LivingShooterBolt` 无自动拉栓入口，仅处理显式 `C2SMessageShooterBolt`；所有自动拉栓路径在客户端，已按模式门控，`LivingShooterBolt` 无需修改。
- 限制：
  - 服务端无法区分显式拉栓请求是否来自拉栓键，修改过的客户端仍可主动发送 `C2SMessageShooterBolt`。
  - 弹匣与枪膛均无弹时，空仓换弹仍由 CGC `_DefaultGunAction#_defaultReloadFeed` 在换弹结束时自动上膛（与上游服务端行为一致）。
  - 依赖自定义 Lua 覆盖 `startBolt`/`tickBolt` 的枪械需实测确认；全部流程未做运行时验证。

### F37 趴下移动时禁用射击（Disable While Moving Prone）

- 配置 `gameplay.handling.disableWhileMovingProne`（默认 `false`）。
- 趴姿判定：`MovingProneManager#isProne` 检查 `Player#getForcedPose() == LivingShooterProne.PRONE_POSE`（CGC Prone 标记；原版游泳/鞘翅飞行不匹配，`ENABLE_PRONE` 关闭时 CGC 清除 forced pose）。
- 移动判定：客户端 `ClientInputUtils.Key.moving(player)`（`input.getMoveVector().length() > 0.01f`，对应上游）。
- 客户端拦截：`LocalShooterShootMixin` 在 `LocalShooterShoot#_shouldForceDisableShoot` 返回时追加判断，趴下移动时返回 `true`，阻止射击动画/枪声与开火包。
- 状态同步：`MovingProneClientManager#tick` 复用 `TweaksKeyRegistry` 客户端 tick，状态变化时（移动趴下期间每 20 tick）发送 `C2SMessageMovingProneState`（消息 ID 68，经 CGC 现有通道）；`ServerPlayerMovingProneStateMixin` 保存状态；日志 `[cgcmtweaks-debug] Synced moving-prone state: <bool>` / `[cgcmtweaks-debug] Moving-prone state for <player>: <bool>`。
- 服务端校验：`LivingShooterShootMixin` 在 `LivingShooterShoot#isIllegalShootState` 头部校验配置、CGC 趴姿与服务端同步状态，命中时返回 `true`，拒绝 `C2SMessageShooterShoot`。
- 限制：
  - 服务端没有客户端移动输入等价量，移动状态由客户端上报，修改过的客户端可伪造/不发送；未用速度或位移做二次推断以避免击退、滑行误判。
  - 需要双端安装本模组；仅限制射击，未限制换弹、瞄准、拉栓等其他操作；未做运行时验证。

## 配置新增

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `gameplay.handling.manualBolting` | `DISABLED` | F34 手动拉栓模式（`DISABLED` / `ENABLED` / `ENABLED_KEY_ONLY`），仅作用于 `manual_action` 枪械 |
| `gameplay.handling.disableWhileMovingProne` | `false` | F37 CGC 趴姿下移动时禁止射击（客户端拦截 + 服务端状态同步校验） |

## 待测试项与测试状态

### 已完成的验证

- [x] `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline` 编译与重混淆通过（`BUILD SUCCESSFUL`，退出码 0）
- [x] core 无平台 `net.minecraftforge.*` / `net.neoforged.*` import（排除 annotation 包）
- [x] 新增 Mixin 已按 core / client 侧登记到 `cgcmtweaks.mixins.json` / `cgcmtweaksclient.mixins.json`
- [x] 未新增美术/音频资源，未新增第三方依赖或 `implementation` / `runtimeOnly`
- [x] `@NeedHumanReview(todo` 计数为 0

### 待游戏内测试

- F34、F37 详细条目见根目录 [TESTING.md](../../../TESTING.md) `## 当前测试`。
- 全部功能未做游戏内运行时验证，需按 `TESTING.md` 手动测试。

## AI 标注统计

- 新增类型 16 个，均标注 `@NeedHumanReview` + `@PureAiGenerated`：
  - F34 core：`ManualBoltingType`（1 个）
  - F34 client：`ManualBoltingData`、`ManualBoltingManager`、`BoltKey`、`LocalShooterBoltMixin`、`LocalShooterDrawMixin`、`LocalShooterPropertyMixin`、`LocalShooterReloadMixin`、`LocalShooterShootMixin`（8 个）
  - F37 core：`MovingProneStateHolder`、`MovingProneManager`、`C2SMessageMovingProneState`、`ServerPlayerMovingProneStateMixin`、`LivingShooterShootMixin`（5 个）
  - F37 client：`MovingProneClientManager`、`LocalShooterShootMixin`（2 个）
- 修改已有类 `TweaksConfig`、`TweaksInputKey`、`TweaksKeyRegistry`、`TweaksNetwork`（类上已有两标记）与两个 Mixin 配置文件，按规则不重复为方法添加标记。
- 本次新增 `PureAiGenerated` 16 个、`NeedHumanReview` 16 个。

## 已知限制 / 未完成项

- **F34**：服务端不校验拉栓请求来源；空仓换弹结束仍由 CGC 自动上膛；仅作用于 `BoltType.MANUAL_ACTION`；自定义 Lua 拉栓流程需实测确认。
- **F37**：移动状态依赖客户端上报，修改过的客户端可绕过；需双端安装本模组；仅限制射击。
- 全部已实现功能未做游戏内运行时验证，需按 `TESTING.md` 手动测试。

## 后续更新要求

测试结果、新增待测试项、bug 修复与 PR/推送进度请持续更新本文件。

## 变更日志

- 2026-12-25：初始化分支；实现 F34 手动拉栓（枚举配置、`BoltKey`、客户端自动拉栓/开火/换弹/切枪状态机门控）与 F37 趴下移动禁用射击（客户端拦截 + `C2SMessageMovingProneState` 状态同步 + 服务端 `isIllegalShootState` 校验）；更新文档、测试清单与 Wiki（`0.0.0`.17，本地 Wiki 提交 `9e0f368`）；编译与重混淆通过，待游戏内测试。
