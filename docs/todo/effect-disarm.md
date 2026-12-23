# 缴械状态效果（Disarm）

- **分类**：状态效果 / Gameplay
- **配置项**：`gameplay.handling.disableWhileRowing`、`general.compatibility.cuffedCompat`
- **迁移状态**：已迁移（核心效果与枪械操作门控；`capability.enabled` 属性依赖 F03，`cuffedCompat` 依赖 F14，`disableWhileRowing` 依赖 F36，待对应功能迁移后接入）
- **CGC 接入结论**：可接入

## 功能说明

注册 `tacztweaks:disarm` 负面状态效果（不可被常规方式清除）。带有该效果、或 `capability.enabled` 属性为 false 时：

- 阻止瞄准、拉栓、趴下/爬行、切换开火模式、近战、换弹、射击、检视、改装及配件装卸
- 客户端按键与渲染也屏蔽枪械操作；配置 `disableWhileRowing` 在划船时、`cuffedCompat` 在被 Cuffed 束缚时同样禁止用枪
- `DisarmStatus(disarmed, render)` 区分“禁止操作”与“是否禁止渲染/交互”

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/registry/ModStatusEffects.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/effect/FlagStatusEffect.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/disarm/DisarmManager.kt`
- Mixin：
  - `mixin/feature/disarm/LivingEntity*.java`、`LocalPlayer*.java`、`RefitKeyMixin.java`、`InteractKeyMixin.java`
  - `mixin/feature/disarm/ClientMessageRefitGunMixin.java`、`ClientMessageUnloadAttachmentMixin.java`
  - `mixin/feature/disarm/GunItemRendererWrapperMixin.java`

## 接入 CGC 评估

- 状态效果可由本仓库注册（Forge `DeferredRegister`），不依赖 CGC。
- CGC 有完整的对应射手类：`core/entity/shooter/LivingShooterAim/Bolt/Prone/Melee/Reload/Shoot/SwitchFireMode.java`、`client/entity/shooter/LocalShooter*.java`、`client/entity/shooter/LocalShooterInspect.java`、`client/input/player/RefitKey.java`，以及改装消息 `C2SMessageShooterRefit_install/unload.java`。
- 因此可接入，按 CGC 类重写门控 mixin 即可；`GunItemRendererWrapper` 对应 CGC 的枪械渲染器与第一人称/第三人称渲染链路，需要按 CGC `client/renderer/**` 重新定位。
