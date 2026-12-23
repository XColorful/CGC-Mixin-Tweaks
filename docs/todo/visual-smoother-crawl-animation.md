# 视觉：更平滑的爬行动画（Smoother Crawl Animation）

- **分类**：Audio and Visuals / Visuals
- **配置项**：`audioAndVisuals.visuals.smootherCrawlAnimation`（默认 `true`）
- **迁移状态**：未开始
- **CGC 接入结论**：部分可接入

## 功能说明

优化玩家爬行（游泳/趴伏姿态）的第三人称动画过渡：让 `isVisuallySwimming` 始终为真，并按 `swimAmount` 插值平移 Y/Z，使进入和退出爬行的姿态变化更自然。作用于原版 `PlayerRenderer#setupRotations`。

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`AudioAndVisuals.Visuals.smootherCrawlAnimation`）
- Mixin：`mixin/feature/audio_and_visuals/visuals/smoother_crawl_animation/PlayerRendererMixin.java`

## 接入 CGC 评估

- 原 mixin 目标为原版 `net.minecraft.client.renderer.entity.player.PlayerRenderer#setupRotations`，不依赖 TaCZ 类型，这部分可直接复用。
- 但 TaCZ Tweaks 的意图是让 TaCZ Crawl 姿态平滑；CGC 没有 Crawl，其 Prone 也使用 `Pose.SWIMMING`（`core/entity/shooter/LivingShooterProne.java` 的 `PRONE_POSE`），`PlayerRenderer` 的游泳姿态逻辑同样会被触发。
- 结论：部分可接入；mixin 可复用，但需确认在 CGC Prone/原版游泳下开启该选项的效果是否符合预期（可能影响非枪械游泳动画），必要时按 CGC Prone 状态限定。
