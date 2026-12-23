# 按键动作：倾斜枪械（Tilt Gun）

- **分类**：Key Actions
- **配置项**：`keyActions.tiltGun.type`（`HOLD`/`TOGGLE`，默认 `HOLD`）、`cancelSprint`（默认 `true`）、`reduceSensitivity`（默认 `true`）
- **迁移状态**：未开始
- **CGC 接入结论**：部分可接入

## 功能说明

新增“倾斜枪械”按键，按下时让枪械进入倾斜姿态（TaCZ 动画状态机中的 `shouldSlide` 条件），可同时取消冲刺并触发降低灵敏度。按键在玩家当前动画上下文 `shouldSlide` 为真时生效。

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/client/input/TiltGunKey.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/synced_slide/SyncedSlide.kt`
- Mixin：
  - `mixin/feature/keyactions/tiltgun/GunAnimationStateContextMixin.java`
  - `mixin/feature/keyactions/tiltgun/LocalPlayerMixin.java`
- 配置：`Config.kt`（`KeyActions.TiltGun`）

## 接入 CGC 评估

- CGC 有枪械倾斜概念：`client/api/script/context/IClientGunScriptBackCompat.java#shouldTilting()`（蹲伏 + `GunData.enableTilting` + `RenderConfig.DISABLE_GUN_TILTING`），CGC 的 Lua 动画脚本通过该 API 判断倾斜。
- 但 CGC 没有 TaCZ 的 `GunAnimationStateContext.shouldSlide` 状态、没有独立“倾斜键”输入，也没有对应的取消冲刺逻辑；需要本仓库接入按键框架（`client/input/InputKeyManager.java`、`client/api/minecraft/input/CustomInputKey.java`）并扩展 CGC 倾斜判定/动画脚本上下文。
- 结论：部分可接入；倾斜概念存在，但键位与动画状态语义需要重写并与 CGC Lua 状态机对齐。
