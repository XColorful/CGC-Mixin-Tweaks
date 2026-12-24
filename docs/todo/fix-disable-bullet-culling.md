# 修复：禁用子弹剔除（Disable Bullet Culling）

- **分类**：General / Fixes
- **配置项**：`general.fixes.disableBulletCulling`（默认 `true`）
- **迁移状态**：已迁移
- **CGC 接入结论**：可接入（CGC 已跳过渲染距离限制，但仍做视锥剔除）

## 功能说明

禁用 TaCZ 子弹实体的视锥/渲染剔除，避免某些情况下子弹（曳光弹/弹丸）不可见。开启时让 `EntityBulletRenderer.shouldRender` 始终返回 `true`，代价是大量子弹时可能有性能开销。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`General.Fixes.disableBulletCulling`）
- Mixin：`mixin/feature/general/fixes/disable_bullet_culling/EntityBulletRendererMixin.java`

## 接入 CGC 评估

- 原 mixin 目标 `com.tacz.guns.client.renderer.entity.EntityBulletRenderer` 不存在于 CGC。
- CGC 的枪射物渲染器是 `client/src/main/java/dev/xcolorful/customgun/client/renderer/entity/GunProjectileRenderer.java`，其 `shouldRender` 已专门跳过渲染距离限制（只做视锥体判断，并对异常 AABB 兜底），代码注释明确说明是为避免曳光弹因碰撞箱过小被限制在很近距离。
- 结论：部分可接入；CGC 已针对子弹可见性改写 `shouldRender`，需要核对是否仍有剔除问题；若需要“完全无视视锥剔除”，同样可在 CGC `GunProjectileRenderer.shouldRender` 上实现。原 mixin 目标不存在，不能直接复用。

## 核对结果与实现（CGC `core1.20.1`）

- **CGC 现状**：`client/renderer/entity/GunProjectileRenderer.java` 的 `shouldRender`（L73-85）已跳过 `shouldRenderAtSqrDistance` 渲染距离限制并异常 AABB 兜底，但 L84 仍执行 `frustum.isVisible(aabb)`，即视锥体剔除仍存在，曳光弹/弹丸在靠近视野边缘或快速移动时仍可能被剔除。因此 F22 在 CGC 上仍适用。
- **实现**：
  - 配置：`TweaksConfig` 新增 `general.fixes.disableBulletCulling`（默认 `true`），复用 `ForgeTweaksConfig` 现有 SERVER 配置注册。
  - 客户端 Mixin：`client/mixin/feature/fixes/disablebulletculling/GunProjectileRendererMixin`，在 `GunProjectileRenderer#shouldRender` 的 `HEAD` 注入，配置开启时直接返回 `true`；已在 `core/src/main/resources/cgcmtweaksclient.mixins.json` 登记（不依赖 Forge API，未设置 `remap` 的代码类使用 `remap = false`）。
  - 关闭配置后完全保留 CGC 原行为（跳过距离限制 + 视锥体判断）。
