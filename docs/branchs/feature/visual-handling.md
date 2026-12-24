# 分支记录：feature/visual-handling

> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本分支测试项位于 `## 当前测试`，早期分支遗留项位于 `## 堆积测试`。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Tweaks.wiki/`（CC-BY-SA-4.0）。

- **基线分支**：`core1.20.1`
- **当前分支**：`feature/visual-handling`
- **开发状态**：已实现 F53（换弹时停止瞄准）、F54（拉栓时停止瞄准）、F57（取消检视）；F57 已根据首轮测试失败修复待重测；F58（隐藏命中标记）按文档说明未调研、未实现
- **PR / 推送进度**：未推送、未创建 PR

## 处理记录

本分支实现 TODO「Audio and Visuals」中 F53、F54、F57，每个功能一个 commit：

| Commit | 功能 | 新增内容 |
|:--|:--|:--|
| `eb32d00 feat: stop aiming while reloading (F53)` | F53 换弹时停止瞄准 | 在 `TweaksConfig` 的 `audioAndVisuals.visuals.*` 命名空间新增 `stopAimingWhileReloading`（默认 `false`）；新增客户端 `LocalShooterAimMixin`，通过 `@ModifyVariable` 阻止 `aim` / `_aimProgressCalculate` 的瞄准请求，并在 `tickAimingProgress` 中调用 `aim(false)` 退出瞄准；`LocalShooterAspectAccessor` 增加 `localShooterProperty` 访问器 |
| `1e476d8 feat: stop aiming while bolting (F54)` | F54 拉栓时停止瞄准 | 新增 `audioAndVisuals.visuals.stopAimingWhileBolting`（默认 `false`）；同一 `LocalShooterAimMixin` 合并本地 `isBolting` 与同步 `cgc$getSynIsBolting()` 判定 |
| `e8a67a5 feat: cancel inspection on second inspect key press (F57)` | F57 取消检视 | 新增 `audioAndVisuals.visuals.cancelInspection`（默认 `true`）；新增客户端 `LocalShooterInspectMixin`，注入 `LocalShooterInspect#_doInspect`，记录上次检视的 `level().getGameTime()`，3 秒（60 tick）内再次检视时停止主音轨声音、触发状态机 `inspect_retreat` 并取消本次检视 |
| `7f79cc2 fix: stop inspect animation directly when cancelling inspection (F57)` | F57 修复 | 根因：部分脚本（如 `cbrg` 默认脚本）的 `inspect.exit` 不停止主动画，只在动画自然播完时由 `inspect.update` 触发 `inspect_retreat`，外部触发退出后主动画继续播放，导致首次再按看似无反应、下一次按键重播。修复：取消时除触发 `inspect_retreat` 外，新增 `AnimControllerAccessor`（读取 `AnimController#currentRunners`）主动移除仍在播放/过渡到 `inspect*` 动画的轨道并清除准星隐藏标记；仅在窗口内且检视动画仍在播放时按取消处理，动画自然结束或超出窗口时按开始新检视处理 |

## 配置接入

复用 CGC `IModConfigSpecBuilder`（`core/config/TweaksConfig`）与 `ForgeTweaksConfig` 的 SERVER 配置注册。验证 `ForgeModConfigSpecBuilder` 的 `startBuild` / `finishBuild` 对应 `ForgeConfigSpec.Builder#push` / `pop`，可正常注册嵌套路径：

- `audioAndVisuals.visuals.stopAimingWhileReloading`（默认 `false`）
- `audioAndVisuals.visuals.stopAimingWhileBolting`（默认 `false`）
- `audioAndVisuals.visuals.cancelInspection`（默认 `true`）

## 待测试项与测试状态

### 已完成的验证

- [x] `./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline` 编译与重混淆通过（JDK 17，`7f79cc2`）
- [x] 用户游戏内首轮测试：F53、F54 已通过（见根目录 `TESTING.md` 勾选）
- [x] F57 首轮测试失败（3 秒内再按一次无反应，按第二次会重新检视）；已按上述根因修复，未做运行时验证
- [ ] F57 修复后待游戏内重测（未做运行时验证）

### 待游戏内测试

待测试项已写入根目录 [TESTING.md](../../../TESTING.md) 的 `## 当前测试`，当前仅剩 F57 三项待重测/待测（F53、F54 已在首轮测试通过，条目仍保留在根清单中等待用户确认归档）。

## 已知限制 / 未完成项

- **配置系统**：目前仍仅通过 `TweaksConfig` 提供本分支所需开关；完整配置系统（YACL / JSON / 迁移）仍属 F01 待办。
- **F53 与 CGC 差异**：CGC `GunData` 没有 TaCZ 的 `isForceAimExitOnReload` / `isForceAimExitOnBolt` 字段，因此不存在“覆盖枪械数据默认行为”的步骤；功能完全由本模组配置控制。
- **F53 提前恢复**：使用同步 `ReloadState#getCountDown()` 在剩余时间 `<= 500ms` 时允许重新瞄准；客户端换弹状态锁在服务端同步到达前也可阻止瞄准。若枪械脚本返回的倒计时为负值则整个换弹期间保持阻止。
- **F53/F54 仅客户端判定**：阻塞与退出瞄准逻辑在客户端 `LocalShooterAim`，退出时走 CGC 原有 `aim(false)` 路径（触发 `ShooterSwitchAimEvent` 并发送 `C2SMessageShooterAim(false)`），保持服务端瞄准状态一致；服务端未额外增加强制退瞄校验。
- **F57 兼容性**：取消检视先触发枪械 Lua 状态机识别 `inspect_retreat`（默认 TaCZ 与 CBR 默认脚本均处理该输入），随后由 `LocalShooterInspectMixin` 直接移除仍在运行/过渡到 `inspect*` 动画的轨道并清除准星隐藏标记，因此即使脚本的 `inspect.exit` 不调用 `stopAnimation`（如 `cbrg` 默认脚本）也会立即回到闲置姿态；CGC 的 `LuaGunAnimationLib` 未导出该常量（由脚本自行定义）。自定义 Lua 脚本若不处理 `inspect_retreat`，动画与准星仍会取消，但脚本状态机可能未退出检视态，属于已知限制。
- **F57 时间窗口**：与上游一致使用 3 秒（60 tick）窗口；若检视动画已自然结束或超过 3 秒按下，则按开始新检视处理，重新计时；取消成功后重新计时。
- **F58 隐藏命中标记**：`docs/todo/visual-hide-hit-markers.md` 明确尚未调研，本分支未实现。

## 后续更新要求

测试结果、新增待测试项、bug 修复与 PR/推送进度请持续更新本文件。

## 变更日志

- 2026-12-24：初始化分支；实现 F53、F54、F57（客户端 `LocalShooterAimMixin` 与 `LocalShooterInspectMixin`，配置位于 `audioAndVisuals.visuals.*`）；更新 TODO、测试清单、功能文档与 Wiki。
- 2026-12-24：F57 首轮测试失败修复（`7f79cc2`）：取消时主动停止检视动画并恢复准星，兼容 `inspect.exit` 不停止主动画的脚本；更新 TESTING、分支记录、TODO 与 Wiki。
