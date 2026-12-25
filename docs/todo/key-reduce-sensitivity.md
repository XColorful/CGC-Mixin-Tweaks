# 按键动作：降低灵敏度（Reduce Sensitivity）

- **分类**：Key Actions
- **配置项**：`keyActions.reduceSensitivity.type`（`HOLD`/`TOGGLE`，默认 `HOLD`）、`sensitivityMultiplier`（0.0–1.0，默认 0.5）、`disableWhileAiming`（默认 `false`）
- **迁移状态**：已完成（`Entity#turn` 叠加倍率；支持 HOLD / TOGGLE 与瞄准进度恢复）
- **CGC 接入结论**：可接入（已迁移）

## 功能说明

新增“降低灵敏度”按键，激活时按倍率缩放鼠标灵敏度；支持按住/切换模式，开启瞄准时禁用，并按瞄准进度线性恢复倍率。`TiltGunKey.reduceSensitivity` 打开时，倾斜枪键也会触发该逻辑。

## TaCZ Tweaks 源码位置

- `src/main/kotlin/me/muksc/tacztweaks/client/input/ReduceSensitivityKey.kt`
- `src/main/kotlin/me/muksc/tacztweaks/client/input/TiltGunKey.kt`
- `src/main/java/me/muksc/tacztweaks/mixin/feature/keyactions/reducesensitivity/MouseHandlerMixinMixin.java`
- 配置：`Config.kt`（`KeyActions.ReduceSensitivity`）

## 接入 CGC 评估

- 该功能核心是原版 `MouseHandler` 灵敏度缩放，以及读取当前瞄准进度；TaCZ Tweaks 使用 MixinSquared 挂在 TaCZ 自己的 `MouseHandlerMixin#reduceSensitivity` 表达式上。
- CGC 已有自己的鼠标灵敏度 mixin：`client/mixin/MouseHandlerMixin.java`（`cgc$adjustSensitivity`），瞄准状态可从 `core/api/entity/shooter/ISynGunState.java` / `ILivingShooter` 读取。
- 按键可由本仓库注册（Forge KeyMapping 或 CGC `InputKeyManager`/`CustomInputKey`）。
- 结论：可接入，需把 MixinSquared 目标改为 CGC 的 `MouseHandlerMixin` 或直接改写原版 `MouseHandler` 灵敏度计算。

## 迁移结论

- CGC 现有路径：`client/mixin/MouseHandlerMixin.java` 的 `cgc$adjustSensitivity` 使用 MixinExtras `@WrapOperation` 包装 `LocalPlayer.turn(DD)V` 并先应用缩放与趴姿俯仰限制；瞄准进度可从 `ISynGunState#cgc$getSynAimingProgress()` 读取。本仓库不新增 MixinExtras 编译依赖。
- 实现：
  - 配置：`keyActions.reduceSensitivity.type`（`HOLD`/`TOGGLE`，默认 `HOLD`）、`sensitivityMultiplier`（0.0–1.0，默认 `0.5`）、`disableWhileAiming`（默认 `false`）；枚举使用专用 `addConfig` 重载避免 Forge 配置回写循环。
  - 按键：`TweaksInputKey.REDUCE_SENSITIVITY` 与 `ReduceSensitivityKey`；HOLD 读取 `KeyMapping#isDown()`，TOGGLE 由 `TweaksKey` 维护切换状态（打开界面失焦时保留，离开世界或切回 HOLD 时复位）；默认不绑定。
  - 倍率计算：`ReduceSensitivityManager.getSensitivityMultiplier` 在降低灵敏度键激活，或 `keyActions.tiltGun.reduceSensitivity=true` 且 `TiltGunKey.isActive` 时生效；主手非枪械返回 `1.0`；`disableWhileAiming=true` 时按 `1 + (multiplier - 1) * (1 - aimingProgress)` 随同步瞄准进度线性恢复到 `1.0`。
  - Mixin：`EntityTurnSensitivityMixin` 在 `Entity#turn(double, double)` 的 `HEAD` 使用 `@ModifyVariable`（`ordinal=0/1`）对 `LocalPlayer` 的 yaw / pitch 入参乘以倍率，叠加在 CGC `MouseHandlerMixin` 已处理的缩放结果之上，不替换 CGC 原有缩放、FOV 与趴姿夹取逻辑。
- 限制：
  - 仅在主手持枪时生效（与 CGC 灵敏度缩放路径范围一致）；需要客户端与服务端同时安装本模组；未绑定按键时无运行时可见效果。
  - 配置位于服务端配置 `config/cgcmtweaks.json`（早期版本为 `config/cgcmtweaks-server.toml`），修改后需重启/重进世界生效；未做运行时验证。
