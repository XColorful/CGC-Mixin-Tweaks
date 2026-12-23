# 按键动作：降低灵敏度（Reduce Sensitivity）

- **分类**：Key Actions
- **配置项**：`keyActions.reduceSensitivity.type`（`HOLD`/`TOGGLE`，默认 `HOLD`）、`sensitivityMultiplier`（0.0–1.0，默认 0.5）、`disableWhileAiming`（默认 `false`）
- **迁移状态**：未开始
- **CGC 接入结论**：可接入

## 功能说明

新增“降低灵敏度”按键，激活时按倍率缩放鼠标灵敏度；支持按住/切换模式，开启瞄准时禁用，并按瞄准进度线性恢复倍率。`TiltGunKey.reduceSensitivity` 打开时，倾斜枪键也会触发该逻辑。

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/client/input/ReduceSensitivityKey.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/client/input/TiltGunKey.kt`
- `TaCZ Tweaks/src/main/java/me/muksc/tacztweaks/mixin/feature/keyactions/reducesensitivity/MouseHandlerMixinMixin.java`
- 配置：`Config.kt`（`KeyActions.ReduceSensitivity`）

## 接入 CGC 评估

- 该功能核心是原版 `MouseHandler` 灵敏度缩放，以及读取当前瞄准进度；TaCZ Tweaks 使用 MixinSquared 挂在 TaCZ 自己的 `MouseHandlerMixin#reduceSensitivity` 表达式上。
- CGC 已有自己的鼠标灵敏度 mixin：`client/mixin/MouseHandlerMixin.java`（`cgc$adjustSensitivity`），瞄准状态可从 `core/api/entity/shooter/ISynGunState.java` / `ILivingShooter` 读取。
- 按键可由本仓库注册（Forge KeyMapping 或 CGC `InputKeyManager`/`CustomInputKey`）。
- 结论：可接入，需把 MixinSquared 目标改为 CGC 的 `MouseHandlerMixin` 或直接改写原版 `MouseHandler` 灵敏度计算。
