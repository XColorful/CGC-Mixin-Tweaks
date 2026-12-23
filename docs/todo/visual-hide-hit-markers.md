# 视觉：隐藏命中标记（Hide Hit Markers）

- **分类**：Audio and Visuals / Visuals
- **配置项**：`audioAndVisuals.visuals.hideHitMarkers`（默认 `false`）
- **迁移状态**：未开始
- **CGC 接入结论**：部分可接入

## 功能说明

隐藏命中目标时准心附近出现的命中标记（hit marker）。

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`AudioAndVisuals.Visuals.hideHitMarkers`）
- Mixin：`mixin/feature/audio_and_visuals/visuals/hide_hit_markers/RenderCrosshairEventMixin.java`（取消 TaCZ `RenderCrosshairEvent.renderHitMarker`）

## 接入 CGC 评估

- 原 mixin 绑定 TaCZ `com.tacz.guns.client.event.RenderCrosshairEvent#renderHitMarker`。
- CGC 的准心/HUD 渲染在 `client/gui/overlay/crosshair/DefaultCrosshair.java`、`client/gui/overlay/sub/CrosshairRender.java` 与 `client/init/ClientOverlayRegistry.java` 中，命中标记可能由 HUD overlay 或 `S2CMessageProjectileHit` 消息驱动；没有同名 `RenderCrosshairEvent`。
- 结论：部分可接入；需定位 CGC 命中标记的渲染/触发位置后按配置屏蔽。按要求暂不研究适配方式。
