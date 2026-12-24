# 视觉：取消检视（Cancel Inspection）

- **分类**：Audio and Visuals / Visuals
- **配置项**：`audioAndVisuals.visuals.cancelInspection`（默认 `true`）
- **迁移状态**：已迁移（配置 `audioAndVisuals.visuals.cancelInspection`，默认 `true`；混入客户端 `LocalShooterInspect#_doInspect`，3 秒内再次按检视键时停止主音轨声音、触发动画状态机 `inspect_retreat`、主动停止仍在播放的检视动画并恢复准星，同时拦截新检视；自定义 Lua 脚本若不处理 `inspect_retreat` 则状态机可能不退出检视态）
- **CGC 接入结论**：可接入

## 功能说明

允许玩家在 3 秒内再次按下检视键取消当前检视动画：停止检视音效并触发 `inspect_retreat` 动画。说明中提示：对使用高级 Lua 脚本的枪械可能不兼容。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`AudioAndVisuals.Visuals.cancelInspection`）
- Mixin：`mixin/feature/audio_and_visuals/visuals/cancel_inspection/LocalPlayerInspectMixin.java`

## 接入 CGC 评估

- CGC 有对应客户端检视类：`client/entity/shooter/LocalShooterInspect.java`（触发 `GunAnimationState.INPUT_INSPECT`，停止主音轨并播放检视音效），动画状态机为 `client/animation/statemachine/LuaAnimStateMachine.java`（`GunAnimStateContext`）。
- 原 mixin 目标 `com.tacz.guns.client.gameplay.LocalPlayerInspect` 与 `LuaAnimationStateMachine.trigger("inspect_retreat")` 在 CGC 中分别对应 `LocalShooterInspect` 与 `LuaAnimStateMachine`；可按同样思路实现再次按键取消，但需确认 CGC gunpack 的 Lua 脚本是否提供 `inspect_retreat` 状态。
- 结论：可接入；属于客户端检视流程改造，需兼容 CGC Lua 状态机。
