# 修复：第三人称持枪渲染（Third-Person Gun Rendering Fix）

- **分类**：General / Fixes
- **配置项**：`general.fixes.thirdPersonGunRenderingFix`（默认 `true`）
- **迁移状态**：未开始
- **CGC 接入结论**：不可直接接入

## 功能说明

修复 TaCZ 第三人称“空手时快捷栏枪械不渲染”的问题：在 TaCZ 的 `ItemInHandLayerMixin` 完成渲染后，额外调用 `HumanoidOffhandRender.renderGun` 渲染第三人称枪械，并重置枪口焰/抛壳渲染状态与第三人称枪口粒子当前实体。

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`General.Fixes.thirdPersonGunRenderingFix`）
- Mixin：`mixin/feature/general/fixes/third_person_gun_rendering_fix/ItemInHandLayerMixinMixin.java`
- 图示资源：`assets/tacztweaks/textures/gui/config/general/fixes/third_person_gun_rendering_fix.webp`

## 不可直接接入说明

- Mixin 使用 MixinSquared 挂到 TaCZ 专属的 `com.tacz.guns.mixin.client.ItemInHandLayerMixin`，并直接调用 TaCZ 的 `MuzzleFlashRender.isSelf`、`ShellRender.isSelf`、`ThirdPersonMuzzleParticleManager.currentEntity`、`HumanoidOffhandRender.renderGun`。
- CGC 的第三人称渲染由自己的渲染体系实现（`client/renderer/item/GunItemRenderer.java`、`client/renderer/shooter/**`、`client/mixin/renderer/ItemInHandLayerMixin.java` 等），没有上述 TaCZ 类，CGC 也可能已不再存在该缺陷。
- 结论：不可直接接入；需先在 CGC 侧确认是否存在同类缺陷，再考虑是否新写修复。按要求暂不研究适配方式。
