# 视觉：更平滑的爬行动画（Smoother Crawl Animation）

- **分类**：Audio and Visuals / Visuals
- **配置项**：`audioAndVisuals.visuals.smootherCrawlAnimation`（默认 `true`）
- **迁移状态**：已迁移（配置 `audioAndVisuals.visuals.smootherCrawlAnimation`，默认 `true`；客户端 Mixin `PlayerRendererMixin` 复用原版 `PlayerRenderer#setupRotations` 平滑逻辑，过渡分支内 `isVisuallySwimming` 恒为真，Y/Z 位移植按 `swimAmount` 插值）
- **CGC 接入结论**：部分可接入（已按上游语义作用于所有玩家的游泳 / 趴下姿态过渡，详见核对结果与限制）

## 功能说明

优化玩家爬行（游泳/趴伏姿态）的第三人称动画过渡：让 `isVisuallySwimming` 始终为真，并按 `swimAmount` 插值平移 Y/Z，使进入和退出爬行的姿态变化更自然。作用于原版 `PlayerRenderer#setupRotations`。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`AudioAndVisuals.Visuals.smootherCrawlAnimation`）
- Mixin：`mixin/feature/audio_and_visuals/visuals/smoother_crawl_animation/PlayerRendererMixin.java`

## 接入 CGC 评估

- 原 mixin 目标为原版 `net.minecraft.client.renderer.entity.player.PlayerRenderer#setupRotations`，不依赖 TaCZ 类型，这部分可直接复用。
- 但 TaCZ Tweaks 的意图是让 TaCZ Crawl 姿态平滑；CGC 没有 Crawl，其 Prone 也使用 `Pose.SWIMMING`（`core/entity/shooter/LivingShooterProne.java` 的 `PRONE_POSE`），`PlayerRenderer` 的游泳姿态逻辑同样会被触发。
- 结论：部分可接入；mixin 可复用，但需确认在 CGC Prone/原版游泳下开启该选项的效果是否符合预期（可能影响非枪械游泳动画），必要时按 CGC Prone 状态限定。

## 核对结果与实现（CGC `core1.20.1`）

- **CGC 现状**：CGC 没有 TaCZ Crawl，趴下由 `LivingShooterProne` / `LocalShooterProne` 通过 `setForcedPose(Pose.SWIMMING)` 实现（`PRONE_POSE = Pose.SWIMMING`），与原版游泳共用同一姿态；原版 `LivingEntity#isVisuallySwimming()` 为 `getPose() == Pose.SWIMMING`，`swimAmount` 每 tick 按该判定以 0.09 步进/衰减。
- **原版 `PlayerRenderer#setupRotations`**：`f = getSwimAmount(partialTick)`；`f > 0` 分支按 `f` 插值旋转后，仅当 `isVisuallySwimming()` 为真时执行 `translate(0, -1, 0.3)`。进入/退出游泳或趴下时姿态立即切换而 `f` 需要约 11 tick 渐变，导致位移植在过渡中瞬间跳变。
- **实现**：
  - 配置：`TweaksConfig` 新增 `audioAndVisuals.visuals.smootherCrawlAnimation`（默认 `true`）。
  - 客户端 Mixin：`client/mixin/feature/visual/smoothercrawlanimation/PlayerRendererMixin`（原版类，refmap 正常重映射）：
    - `@Redirect` `AbstractClientPlayer#isVisuallySwimming`：配置开启时在 `setupRotations` 的过渡分支内恒返回 `true`，使位移植在退出过渡期间也继续生效；
    - `@Redirect` `Mth#lerp`：记录该分支使用的 `swimAmount`（`f`）；
    - `@Redirect` `PoseStack#translate`：配置开启时原样保留 X，将 Y 改为 `Mth.lerp(f, 0.0F, y - 0.4F)`、Z 改为 `Mth.lerp(f, 0.0F, z)`，与上游 TaCZ Tweaks 一致。上游用 MixinExtras `@ModifyArg`，此处改用 Mixin 原生 `@Redirect`（`@ModifyArgs` 生成的合成类 `org.spongepowered.asm.synthetic.args.Args$N` 在 Forge 1.20.1 的 ModLauncher 模块类加载器下无法加载，会导致 `NoClassDefFoundError: Args$1` 并破坏实体渲染器注册）。
  - 已在 `cgcmtweaksclient.mixins.json` 登记；关闭配置后三个注入均原样返回，恢复原版行为。
- **作用范围与限制**：mixin 未限定枪械或 CGC Prone 状态，作用于所有 `PlayerRenderer#setupRotations` 的游泳 / 趴下姿态过渡，因此同时平滑 CGC Prone 与原版游泳（含非枪械游泳）；这与上游 TaCZ Tweaks 直接无差别作用于原版 `PlayerRenderer` 的行为一致。未按 CGC Prone 限定是因为退出趴下时强制姿态已被清除（`isVisuallySwimming` 转假），且远程玩家的 `forcedPose` 不可用于区分 CGC Prone 与原版游泳；如不希望影响原版游泳可通过配置关闭。该功能只改位移植，不改变旋转、瞄准姿态、第一人称渲染或判定逻辑。
