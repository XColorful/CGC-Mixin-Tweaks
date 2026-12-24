# 行为：倾斜机制重做（Tilt Rework）

- **分类**：Gameplay / Behaviour
- **配置项**：`gameplay.behaviour.tiltRework`（默认 `false`）
- **迁移状态**：已迁移（配置 `gameplay.behaviour.tiltRework`，默认 `false`；客户端关闭蹲伏自动倾斜，倾斜键状态经 C2S 消息同步服务端，服务端按潜行档位重算不准确度并可与 F39 叠加）
- **CGC 接入结论**：部分可接入

## 功能说明

把枪械倾斜从“蹲下自动触发”改为可由倾斜键控制的玩法机制：

- 蹲下不再触发倾斜；任意时刻可用 Tilt Gun 键倾斜枪械（见 [key-tilt-gun.md](key-tilt-gun.md)）
- 倾斜时按“潜行”散布档位计算，降低散布
- 与 `RealisticInaccuracy` 联动：倾斜算作潜行状态

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Gameplay.Behaviour.tiltRework`）
- Mixin：
  - `mixin/feature/gameplay/behaviour/tilt_rework/GunAnimationStateContextMixin.java`
  - `mixin/feature/gameplay/behaviour/tilt_rework/InaccuracyTypeMixin.java`
- 协同：`feature/gameplay/behaviour/RealisticInaccuracy.kt`、`client/input/TiltGunKey.kt`

## 接入 CGC 评估

- CGC 有枪械倾斜相关逻辑：`client/api/script/context/IClientGunScriptBackCompat.java#shouldTilting`（基于 `isCrouching()`、`RenderConfig.DISABLE_GUN_TILTING`、`GunData.enableTilting`），倾斜由 Lua 动画脚本读取；但没有“蹲下不倾斜、由按键触发”的开关，也没有倾斜对散布/不准确度的影响。
- CGC 的散布计算在 `core/gun/attack/_DefaultGunFire.java`（`ShootState`）；动画状态上下文是 `client/animation/statemachine/GunAnimStateContext.java`，与 TaCZ `GunAnimationStateContext` 不同。
- 结论：部分可接入；需要同时改造 CGC 脚本 API 的倾斜判定、倾斜按键（见 key-tilt-gun）以及散布状态计算，依赖 CGC 脚本动画体系。

## 核对结果与实现（CGC `core1.20.1`）

- **CGC 现状**：倾斜判定只在客户端脚本上下文 `GunAnimStateContext` 的 `shouldTilting()` 中，仅由蹲伏触发；服务端没有倾斜状态，不准确度计算也不知道玩家是否倾斜。
- **实现**：
  - 配置：`gameplay.behaviour.tiltRework`（默认 `false`）。
  - 客户端判定：`GunAnimStateContextMixin` 在 `tiltRework` 开启后移除蹲伏触发（仍要求 `GunData.enableTilting`），由 `TiltGunKey` 按键独立触发；`shouldSlide()` 继续委托 `shouldTilting()`。
  - 状态同步：`TiltGunKey` 每 tick 在状态变化时（倾斜期间每 20 tick 重发）通过既有 CGC 网络通道的 `C2SMessageTiltState`（消息 ID 67）把倾斜按键实际生效状态发给服务端；`ServerPlayerTiltStateMixin` 在 `ServerPlayer` 上保存标记；客户端日志 `[cgcmtweaks-debug] Synced tilt state: <bool>`，服务端日志 `[cgcmtweaks-debug] Tilt state for <player>: <bool>`。
  - 散布：`TiltStateManager.isTilting` 仅在配置开启、枪械 `enable_tilting` 为真且服务端收到倾斜标记时为真；`DefaultGunFireInaccuracyMixin` 在倾斜且未满瞄准/趴姿时把不准确度改为解析后的潜行值（保留过热倍率）。同时开启 F39 时，倾斜作为潜行状态参与叠乘/相加。
  - 与 F39 的优先级：满瞄准与趴姿保持原状态优先级（不叠加倾斜），与上游 `InaccuracyType` 顺序一致。
- **限制**：
  - 服务端只同步用于散布计算的布尔状态；倾斜动画仍是 CGC 客户端本地渲染逻辑，不会广播给其他客户端。
  - 自定义 Lua 脚本不读取 `shouldTilting()` / `shouldSlide()` 时不会有倾斜动画，但按键状态仍会同步用于散布。
  - 未绑定倾斜键时无法触发；未做运行时验证。