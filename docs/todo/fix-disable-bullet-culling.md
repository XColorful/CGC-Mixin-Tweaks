# 修复：禁用子弹剔除（Disable Bullet Culling）

- **分类**：General / Fixes
- **配置项**：`general.fixes.disableBulletCulling`（默认 `true`）
- **迁移状态**：未开始
- **CGC 接入结论**：部分可接入（CGC 侧已另有处理，需核对）

## 功能说明

禁用 TaCZ 子弹实体的视锥/渲染剔除，避免某些情况下子弹（曳光弹/弹丸）不可见。开启时让 `EntityBulletRenderer.shouldRender` 始终返回 `true`，代价是大量子弹时可能有性能开销。

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`General.Fixes.disableBulletCulling`）
- Mixin：`mixin/feature/general/fixes/disable_bullet_culling/EntityBulletRendererMixin.java`

## 接入 CGC 评估

- 原 mixin 目标 `com.tacz.guns.client.renderer.entity.EntityBulletRenderer` 不存在于 CGC。
- CGC 的枪射物渲染器是 `Custom-Gun-Continued/client/src/main/java/dev/xcolorful/customgun/client/renderer/entity/GunProjectileRenderer.java`，其 `shouldRender` 已专门跳过渲染距离限制（只做视锥体判断，并对异常 AABB 兜底），代码注释明确说明是为避免曳光弹因碰撞箱过小被限制在很近距离。
- 结论：部分可接入；CGC 已针对子弹可见性改写 `shouldRender`，需要核对是否仍有剔除问题；若需要“完全无视视锥剔除”，同样可在 CGC `GunProjectileRenderer.shouldRender` 上实现。原 mixin 目标不存在，不能直接复用。
