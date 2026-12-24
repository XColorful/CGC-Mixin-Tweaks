# 视觉：隐藏命中标记（Hide Hit Markers）

- **分类**：Audio and Visuals / Visuals
- **配置项**：`audioAndVisuals.visuals.hideHitMarkers`（默认 `false`）
- **迁移状态**：部分迁移（配置 `audioAndVisuals.visuals.hideHitMarkers`，默认 `false`；客户端 Mixin `LocalHitHandlerHideMarkersMixin` 在开启时拦截命中/爆头/击杀时间戳写入；当前 CGC core1.20.1 无命中标记渲染器消费这些时间戳，启用后暂无可见效果）
- **CGC 接入结论**：部分可接入（仅时间戳写入拦截可落地，无渲染层可隐藏）

## 功能说明

隐藏命中目标时准心附近出现的命中标记（hit marker）。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`AudioAndVisuals.Visuals.hideHitMarkers`）
- Mixin：`mixin/feature/audio_and_visuals/visuals/hide_hit_markers/RenderCrosshairEventMixin.java`（取消 TaCZ `RenderCrosshairEvent.renderHitMarker`）

## 接入 CGC 评估

- 原 mixin 绑定 TaCZ `com.tacz.guns.client.event.RenderCrosshairEvent#renderHitMarker`。
- CGC 的准心/HUD 渲染在 `client/gui/overlay/crosshair/DefaultCrosshair.java`、`client/gui/overlay/sub/CrosshairRender.java` 与 `client/init/ClientOverlayRegistry.java` 中，命中标记可能由 HUD overlay 或 `S2CMessageProjectileHit` 消息驱动；没有同名 `RenderCrosshairEvent`。
- 结论：部分可接入；需定位 CGC 命中标记的渲染/触发位置后按配置屏蔽。按要求暂不研究适配方式。


## 实现情况（当前分支 `feature/interface-and-misc`）

- 配置：`audioAndVisuals.visuals.hideHitMarkers`（默认 `false`）。
- 客户端 `LocalHitHandlerHideMarkersMixin` 重定向 `_LocalHitHandler#onProjectileHitEntityFinish` 中的 `OverlayStateAccessor#setHitTimestamp` / `setHeadshotTimestamp` 与 `#onProjectileKillEntity` 中的 `setKillTimestamp`；配置开启时不写入时间戳。
- 限制 / 缺口：CGC core1.20.1 的 `OverlayState` 仅保存命中/爆头/击杀时间戳，全仓库未找到消费这些时间戳的渲染器（`RenderCrosshairEvent#renderHitMarker` 在迁移映射中标记为已废弃，`DefaultCrosshair` 只渲染准心），因此本分支实现为前向兼容的写入抑制，**当前游戏中开启该配置不会有可见变化**（CGC 本身不显示命中标记）。若后续 CGC 增加命中标记渲染，需在渲染入口按同一配置屏蔽。
