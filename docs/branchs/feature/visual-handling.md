# 分支记录：feature/visual-handling

> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本分支测试项位于 `## 当前测试`，早期分支遗留项位于 `## 堆积测试`。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Tweaks.wiki/`（CC-BY-SA-4.0）。

- **基线分支**：`core1.20.1`
- **当前分支**：`feature/visual-handling`
- **开发状态**：已实现 F53（换弹时停止瞄准）、F54（拉栓时停止瞄准）、F57（取消检视）；已完成编译与重混淆，待游戏内手动测试；F58（隐藏命中标记）按文档说明未调研、未实现
- **PR / 推送进度**：未推送、未创建 PR

## 处理记录

本分支实现 TODO「Audio and Visuals」中 F53、F54、F57，每个功能一个 commit：

| Commit | 功能 | 新增内容 |
|:--|:--|:--|
| `eb32d00 feat: stop aiming while reloading (F53)` | F53 换弹时停止瞄准 | 在 `TweaksConfig` 的 `audioAndVisuals.visuals.*` 命名空间新增 `stopAimingWhileReloading`（默认 `false`）；新增客户端 `LocalShooterAimMixin`，通过 `@ModifyVariable` 阻止 `aim` / `_aimProgressCalculate` 的瞄准请求，并在 `tickAimingProgress` 中调用 `aim(false)` 退出瞄准；`LocalShooterAspectAccessor` 增加 `localShooterProperty` 访问器 |
| `1e476d8 feat: stop aiming while bolting (F54)` | F54 拉栓时停止瞄准 | 新增 `audioAndVisuals.visuals.stopAimingWhileBolting`（默认 `false`）；同一 `LocalShooterAimMixin` 合并本地 `isBolting` 与同步 `cgc$getSynIsBolting()` 判定 |
| `e8a67a5 feat: cancel inspection on second inspect key press (F57)` | F57 取消检视 | 新增 `audioAndVisuals.visuals.cancelInspection`（默认 `true`）；新增客户端 `LocalShooterInspectMixin`，注入 `LocalShooterInspect#_doInspect`，记录上次检视的 `level().getGameTime()`，3 秒（60 tick）内再次检视时停止主音轨声音、触发状态机 `inspect_retreat` 并取消本次检视 |

## 配置接入

复用 CGC `IModConfigSpecBuilder`（`core/config/TweaksConfig`）与 `ForgeTweaksConfig` 的 SERVER 配置注册。验证 `ForgeModConfigSpecBuilder` 的 `startBuild` / `finishBuild` 对应 `ForgeConfigSpec.Builder#push` / `pop`，可正常注册嵌套路径：

- `audioAndVisuals.visuals.stopAimingWhileReloading`（默认 `false`）
- `audioAndVisuals.visuals.stopAimingWhileBolting`（默认 `false`）
- `audioAndVisuals.visuals.cancelInspection`（默认 `true`）

## 待测试项与测试状态

### 已完成的验证

- [x] `./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline` 编译与重混淆通过（JDK 17）
- [x] 未进行运行时/游戏内测试（按任务要求不启动游戏）

### 待游戏内测试

待测试项已写入根目录 [TESTING.md](../../../TESTING.md) 的 `## 当前测试`，涵盖 F53、F54、F57 的开启/关闭配置、按键模式与边界时间表现；测试通过后移出根清单并归档到本文件。

## 已知限制 / 未完成项

- **配置系统**：目前仍仅通过 `TweaksConfig` 提供本分支所需开关；完整配置系统（YACL / JSON / 迁移）仍属 F01 待办。
- **F53 与 CGC 差异**：CGC `GunData` 没有 TaCZ 的 `isForceAimExitOnReload` / `isForceAimExitOnBolt` 字段，因此不存在“覆盖枪械数据默认行为”的步骤；功能完全由本模组配置控制。
- **F53 提前恢复**：使用同步 `ReloadState#getCountDown()` 在剩余时间 `<= 500ms` 时允许重新瞄准；客户端换弹状态锁在服务端同步到达前也可阻止瞄准。若枪械脚本返回的倒计时为负值则整个换弹期间保持阻止。
- **F53/F54 仅客户端判定**：阻塞与退出瞄准逻辑在客户端 `LocalShooterAim`，退出时走 CGC 原有 `aim(false)` 路径（触发 `ShooterSwitchAimEvent` 并发送 `C2SMessageShooterAim(false)`），保持服务端瞄准状态一致；服务端未额外增加强制退瞄校验。
- **F57 兼容性**：取消检视依赖枪械 Lua 状态机识别 `inspect_retreat` 输入。默认 TaCZ Lua 脚本在 `inspect` 状态已处理 `INPUT_INSPECT_RETREAT = "inspect_retreat"`，可正常退回；CGC 的 `LuaGunAnimationLib` 未导出该常量（由脚本自行定义）。自定义 Lua 脚本若不处理该输入，仍会停止主音轨声音并拦截本次检视输入，但动画可能不会退回，属于已知限制。
- **F57 时间窗口**：与上游一致使用 3 秒（60 tick）窗口；若检视动画在 3 秒内自然结束，窗口内再次按键仍会被视为取消（不会重新开始检视），3 秒后或取消后重新计时。
- **F58 隐藏命中标记**：`docs/todo/visual-hide-hit-markers.md` 明确尚未调研，本分支未实现。

## 后续更新要求

测试结果、新增待测试项、bug 修复与 PR/推送进度请持续更新本文件。

## 变更日志

- 2026-12-24：初始化分支；实现 F53、F54、F57（客户端 `LocalShooterAimMixin` 与 `LocalShooterInspectMixin`，配置位于 `audioAndVisuals.visuals.*`）；更新 TODO、测试清单、功能文档与 Wiki。
