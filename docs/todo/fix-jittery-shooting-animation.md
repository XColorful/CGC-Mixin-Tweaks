# 修复：射击动画抖动（Jittery Shooting Animation Fix）

- **分类**：General / Fixes（无配置项，始终生效）
- **配置项**：无
- **迁移状态**：未开始
- **CGC 接入结论**：不可直接接入

## 功能说明

修复与 PlayerAnimator 联动时第三人称射击动画抖动的问题：在播放射击动画前先以 0 淡出时间停止同一数据 ID 的旧动画，再播放一次新动画。

## TaCZ Tweaks 源码位置

- Mixin：`TaCZ Tweaks/src/main/java/me/muksc/tacztweaks/mixin/feature/general/fixes/jittery_shooting_animation_fix/AnimationManagerMixin.java`
- 目标类：`com.tacz.guns.compat.playeranimator.animation.AnimationManager`（`lambda$onFire$4` 中的 `playOnceAnimation`）

## 不可直接接入说明

- Mixin 直接绑定 TaCZ 的 PlayerAnimator 兼容类 `AnimationManager` 与 `playOnceAnimation`/`stopAnimation` 方法。
- CGC 的 PlayerAnimator 兼容目前只是空实现骨架：`Custom-Gun-Continued/core/src/main/java/dev/xcolorful/customgun/client/compat/playeranimator/PlayerAnimatorCompat.java` 中 `playAnimation`/`stopAllAnimation` 均为“mixin 注入点”占位，没有 TaCZ 的 `AnimationManager` 类及对应播放逻辑。
- 结论：不可直接接入；CGC 尚无完整的 PlayerAnimator 第三人称动画实现，原修复无对应目标。按要求暂不研究适配方式。
