# 分支记录：feature/gameplay-handling

> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本分支测试项位于 `## 当前测试`，早期分支遗留项位于 `## 堆积测试`。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Tweaks.wiki/`（CC-BY-SA-4.0）。

- **基线分支**：`core1.20.1`
- **当前分支**：`feature/gameplay-handling`
- **开发状态**：已完成 Gameplay Handling 中当前可接入项（F32、F33、F35、F36、F38）；F34、F37 暂缓；待游戏内手动测试
- **PR / 推送进度**：本地分支，未推送

## 处理记录

本分支实现 TODO「Gameplay Handling」中当前可接入的功能，每个功能一个 commit：

| Commit | 功能 | 新增内容 |
|:--|:--|:--|
| `feat: handle reload interrupting shooting` | F32 换弹打断射击 | 引入 `TweaksConfig`（复用 CGC `IModConfigSpecBuilder`，`forge-compat` 的 `ForgeTweaksConfig` 注册 SERVER 配置）与 `gameplay.handling.reloadInterruptsShooting`（默认 `true`）；混入 CGC 双端换弹入口，开启时放行射击状态锁/射击冷却与最近射击冷却 |
| `feat: handle fire select interrupting shooting` | F33 切换开火模式打断射击 | 新增 `gameplay.handling.fireSelectInterruptsShooting`（默认 `true`）；混入 CGC 客户端 `LocalShooterSwitchFireMode#switchFireMode`，开启时放行 `LocalShooterShoot#shoot` 的射击状态锁；服务端切换开火模式原本不受射击状态门控 |
| `feat: handle disable guns underwater` | F35 水下禁用枪械 | 新增 `gameplay.handling.disableUnderwater`（默认 `false`）；混入 `LivingShooterShoot#isIllegalShootState`，开启时 `isUnderWater()` 的射手在双端射击入口被禁止射击 |
| `feat: handle disable guns while rowing` | F36 划船时禁用枪械 | 新增 `gameplay.handling.disableWhileRowing`（默认 `false`）；在 `DisarmManager` 中合并 `controlledVehicle` 为 `Boat` 且任一桨处于拨动状态或玩家后退输入（`zza < 0`）的判定，复用既有双端枪械操作门控（命中 F04 遗留的 `disableWhileRowing` 接入点） |
| `feat: handle disable refit on adventure` | F38 冒险模式禁用改装 | 新增 `gameplay.handling.disableRefitOnAdventure`（默认 `false`）；客户端混入 `LocalShooterRefit#_shouldForceDisableRefit`（`MultiPlayerGameMode#getPlayerMode`），服务端混入 `LivingShooterRefit#isIllegalRefitState`（`ServerPlayer#gameMode`），双端禁止冒险模式改装 |

## 待测试项与测试状态

### 已完成的验证

- [x] 文档与测试清单结构拆分（`当前测试` / `堆积测试`）
- [x] `./gradlew :forge-compat:compileJava --offline` 编译通过（JDK 17）

### 待游戏内测试

见根目录 [TESTING.md](../../../TESTING.md) 的 `## 当前测试`（当前包含 F32 换弹打断射击、F33 切换开火模式打断射击、F35 水下禁用枪械、F36 划船时禁用枪械、F38 冒险模式禁用改装）。

## 已知限制 / 未完成项

- 配置系统目前仅通过 `TweaksConfig` 提供本分支所需的 `gameplay.handling.*` 开关，完整配置系统（YACL / JSON / 迁移）仍属 F01 待办。
- F35 只禁止射击，未禁止换弹、瞄准等其他枪械操作（与 `docs/todo/handling-disable-underwater.md` 上游行为一致）。
- F36 的 `DisarmStatus.render` 目前无消费方；划船状态按不强制隐藏渲染返回 `render=false`。
- F36 后退划桨判定读取 `LivingEntity#zza`：客户端由 `LocalPlayer#serverAiStep` 根据移动输入更新，服务端由 `ServerboundPlayerInputPacket` 写入 `ServerPlayer#zza`，需在双端实测确认后退禁枪与松键恢复。
- F34 手动拉栓：暂缓。需新增 Bolt 按键与 `DISABLED`/`ENABLED`/`ENABLED_KEY_ONLY` 枚举配置，并联动改写射击、换弹、切枪、自动拉栓客户端状态机，改动面大且需要游戏内反复验证。
- F37 趴下移动时禁用射击：暂缓。CGC 的 Prone 基于 `Pose.SWIMMING`/forced pose，服务端没有与上游 `input.getMoveVector()` 等价的移动输入数据，简单的客户端拦截会被服务端校验绕过，需新增同步机制。
- 尚未进行游戏内运行时测试。

## 后续更新要求

测试结果、新增待测试项、bug 修复与 PR/推送进度请持续更新本文件。

## 变更日志

- 2026-12-24：初始化分支；拆分根目录 `TESTING.md` 为 `当前测试` 与 `堆积测试`，同步更新 `ai-generation-convention` skill。
- 2026-12-24：实现 F32 换弹打断射击（`reloadInterruptsShooting`）与基础配置注册。
- 2026-12-24：实现 F33 切换开火模式打断射击（`fireSelectInterruptsShooting`）。
- 2026-12-24：实现 F35 水下禁用枪械（`disableUnderwater`，仅禁止射击）。
- 2026-12-24：实现 F36 划船时禁用枪械（`disableWhileRowing`，合并进 `DisarmManager`，`render=true` 的标记与 F04 保持一致，划船状态返回 `render=false`）。
- 2026-12-24：实现 F38 冒险模式禁用改装（`disableRefitOnAdventure`）；F34 手动拉栓与 F37 趴下移动禁用射击暂缓，原因见已知限制。
- 2026-12-24：核对原版 `Boat#controlBoat` 确认 `getPaddleState` 不包含后退输入；F36 补充 `entity.zza < 0` 后退划桨判定，需复测后退划船禁枪（见 TESTING.md）。
