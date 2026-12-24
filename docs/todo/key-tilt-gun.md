# 按键动作：倾斜枪械（Tilt Gun）

- **分类**：Key Actions
- **配置项**：`keyActions.tiltGun.type`（`HOLD`/`TOGGLE`，默认 `HOLD`）、`cancelSprint`（默认 `true`）、`reduceSensitivity`（默认 `true`）
- **迁移状态**：已完成（映射到 CGC `shouldTilting()` / `shouldSlide()`；默认无服务端倾斜状态，开启 F40 `tiltRework` 时额外同步倾斜状态供散布计算）
- **CGC 接入结论**：部分可接入（已按可行范围迁移）

## 功能说明

新增“倾斜枪械”按键，按下时让枪械进入倾斜姿态（TaCZ 动画状态机中的 `shouldSlide` 条件），可同时取消冲刺并触发降低灵敏度。按键在玩家当前动画上下文 `shouldSlide` 为真时生效。

## TaCZ Tweaks 源码位置

- `src/main/kotlin/me/muksc/tacztweaks/client/input/TiltGunKey.kt`
- `src/main/kotlin/me/muksc/tacztweaks/feature/synced_slide/SyncedSlide.kt`
- Mixin：
  - `mixin/feature/keyactions/tiltgun/GunAnimationStateContextMixin.java`
  - `mixin/feature/keyactions/tiltgun/LocalPlayerMixin.java`
- 配置：`Config.kt`（`KeyActions.TiltGun`）

## 接入 CGC 评估

- CGC 有枪械倾斜概念：`client/api/script/context/IClientGunScriptBackCompat.java#shouldTilting()`（蹲伏 + `GunData.enableTilting` + `RenderConfig.DISABLE_GUN_TILTING`），CGC 的 Lua 动画脚本通过该 API 判断倾斜。
- 但 CGC 没有 TaCZ 的 `GunAnimationStateContext.shouldSlide` 状态、没有独立“倾斜键”输入，也没有对应的取消冲刺逻辑；需要本仓库接入按键框架（`client/input/InputKeyManager.java`、`client/api/minecraft/input/CustomInputKey.java`）并扩展 CGC 倾斜判定/动画脚本上下文。
- 结论：部分可接入；倾斜概念存在，但键位与动画状态语义需要重写并与 CGC Lua 状态机对齐。

## 迁移结论

- CGC 现有能力：`IClientGunScriptBackCompat#shouldTilting()` 是唯一的倾斜谓词，默认条件为蹲伏 + 未设置 `RenderConfig.DISABLE_GUN_TILTING` + `GunData.enableTilting`；`shouldSlide()` 是弃用别名并默认委托 `shouldTilting()`。CGC Lua 动画上下文 `GunAnimStateContext` 实现 `IClientGunScriptApi`（继承 `IClientGunScriptBackCompat`），Lua 通过反射调用上下文方法。CGC 没有 TaCZ 的 `GunAnimationStateContext.shouldSlide` 独立实现、没有 `SyncedSlide` / `ClientMessagePlayerShouldSlide` 服务端状态同步，也没有倾斜键与取消冲刺逻辑。
- 实现：
  - 配置：`keyActions.tiltGun.type`（`HOLD`/`TOGGLE`，默认 `HOLD`）、`cancelSprint`（默认 `true`）、`reduceSensitivity`（默认 `true`）。
  - 按键：`TweaksInputKey.TILT_GUN`、`TiltGunKey`；默认不绑定，HOLD / TOGGLE 通过 `TweaksKey` 实现。
  - 倾斜判定：`GunAnimStateContextMixin` 向 `GunAnimStateContext` 添加 public `shouldTilting()` 覆盖接口默认方法。蹲伏倾斜继续遵循 CGC `RenderConfig.DISABLE_GUN_TILTING`；倾斜键激活作为独立触发来源（不依赖蹲伏，也不被 `DisableGunTilting` 的蹲伏开关阻止），仍要求 `GunData.enableTilting` 为真。`cancelSprint=false` 时若玩家正在冲刺，倾斜键不触倾斜（对齐上游语义）。
  - Lua 上下文：脚本调用 `shouldTilting()` 会命中新增覆盖方法；调用弃用别名 `shouldSlide()` 时默认委托到 `shouldTilting()`，两者均受按键影响。
  - 取消冲刺：`LocalPlayerTiltGunMixin` 在 `LocalPlayer#canStartSprinting` 返回处阻止开始冲刺，`TiltGunKey` 客户端 tick 在激活时调用 `setSprinting(false)`。
  - 降低灵敏度：`ReduceSensitivityManager` 读取 `TiltGunKey.isActive(player)`，与 F08 共用倍率逻辑。
- 限制：
  - CGC 没有服务端倾斜/滑铲状态语义与对应同步消息，本实现默认仅在客户端渲染与动画上下文中生效，不同步到服务端（与 F47 Synced Slide 阻塞一致）；开启 F40 `tiltRework` 后会通过 `C2SMessageTiltState` 同步布尔倾斜状态用于服务端散布计算，但不做滑铲/渲染广播。
  - 自定义 Lua 脚本若不读取 `shouldTilting()` / `shouldSlide()` 则不会出现倾斜动画；倾斜视觉效果仍取决于枪械脚本与 `enable_tilting` / 动画配置。
  - 未绑定按键时无运行时可见效果；未做运行时验证。
