# 行为：倾斜机制重做（Tilt Rework）

- **分类**：Gameplay / Behaviour
- **配置项**：`gameplay.behaviour.tiltRework`（默认 `false`）
- **迁移状态**：未开始
- **CGC 接入结论**：部分可接入

## 功能说明

把枪械倾斜从“蹲下自动触发”改为可由倾斜键控制的玩法机制：

- 蹲下不再触发倾斜；任意时刻可用 Tilt Gun 键倾斜枪械（见 [key-tilt-gun.md](key-tilt-gun.md)）
- 倾斜时按“潜行”散布档位计算，降低散布
- 与 `RealisticInaccuracy` 联动：倾斜算作潜行状态

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Gameplay.Behaviour.tiltRework`）
- Mixin：
  - `mixin/feature/gameplay/behaviour/tilt_rework/GunAnimationStateContextMixin.java`
  - `mixin/feature/gameplay/behaviour/tilt_rework/InaccuracyTypeMixin.java`
- 协同：`feature/gameplay/behaviour/RealisticInaccuracy.kt`、`client/input/TiltGunKey.kt`

## 接入 CGC 评估

- CGC 有枪械倾斜相关逻辑：`client/api/script/context/IClientGunScriptBackCompat.java#shouldTilting`（基于 `isCrouching()`、`RenderConfig.DISABLE_GUN_TILTING`、`GunData.enableTilting`），倾斜由 Lua 动画脚本读取；但没有“蹲下不倾斜、由按键触发”的开关，也没有倾斜对散布/不准确度的影响。
- CGC 的散布计算在 `core/gun/attack/_DefaultGunFire.java`（`ShootState`）；动画状态上下文是 `client/animation/statemachine/GunAnimStateContext.java`，与 TaCZ `GunAnimationStateContext` 不同。
- 结论：部分可接入；需要同时改造 CGC 脚本 API 的倾斜判定、倾斜按键（见 key-tilt-gun）以及散布状态计算，依赖 CGC 脚本动画体系。
