# 同步滑铲状态（Synced Slide）

- **分类**：Gameplay / 网络同步
- **配置项**：无独立开关
- **迁移状态**：未开始
- **CGC 接入结论**：不可直接接入

## 功能说明

让其他玩家/服务端知道本地玩家当前是否处于滑铲（slide）状态：

- 客户端每 tick 读取当前枪械显示实例的动画状态机上下文 `shouldSlide()`，状态变化时发送 `ClientMessagePlayerShouldSlide`
- 服务端/客户端通过 `SlideDataHolder` 接口把 `shouldSlide` 标记保存在 `LivingEntity` 上，供倾斜、真实散布、动画等依赖方读取

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/synced_slide/SyncedSlide.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/network/message/ClientMessagePlayerShouldSlide.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/mixininterface/feature/synced_slide/SlideDataHolder.java`（及 `mixininterop/SlideDataHolder.kt`）
- Mixin：`mixin/feature/synced_slide/LivingEntityMixin.java`、`LocalPlayerMixin.java`
- 使用方：`feature/gameplay/behaviour/RealisticInaccuracy.kt`、`tilt_rework/*`、`client/input/TiltGunKey.kt`

## 不可直接接入说明

- 数据来源直接调用 TaCZ 的 `TimelessAPI.getGunDisplay(...).animationStateMachine?.context?.shouldSlide()`，并依赖 TaCZ 枪械显示/动画状态机结构。
- CGC 没有 Crawl/Slide 系统（只有 Prone：`core/entity/shooter/LivingShooterProne.java`、`client/entity/shooter/LocalShooterProne.java`），其枪械动画状态机是 `client/animation/statemachine/LuaAnimStateMachine.java`/`GunAnimStateContext.java`，没有 `shouldSlide` 概念与对应的同步状态。
- 结论：不可直接接入；需先有 CGC 侧的滑铲/倾斜状态语义，再设计同步。按要求暂不研究适配方式。
