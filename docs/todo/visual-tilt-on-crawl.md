# 视觉：爬行时倾斜枪械（Tilt on Crawl）

- **分类**：Audio and Visuals / Visuals
- **配置项**：`audioAndVisuals.visuals.tiltOnCrawl`（枚举 `DEFAULT`/`ALWAYS`/`NEVER`，默认 `DEFAULT`）
- **迁移状态**：未开始
- **CGC 接入结论**：不可直接接入

## 功能说明

控制玩家爬行时枪械是否倾斜：`DEFAULT` 沿用 TaCZ 行为，`ALWAYS` 强制倾斜，`NEVER` 禁止倾斜。实现上修改 TaCZ 动画状态上下文 `GunAnimationStateContext` 的倾斜判定逻辑。

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`AudioAndVisuals.Visuals.tiltOnCrawl`、`ETiltOnCrawl`）
- Mixin：`mixin/feature/audio_and_visuals/visuals/tilt_on_crawl/GunAnimationStateContextMixin.java`

## 不可直接接入说明

- 原 mixin 绑定 TaCZ 的 `com.tacz.guns.client.animation.statemachine.GunAnimationStateContext` 倾斜/滑铲判断，且语义建立在 TaCZ 的 Crawl 动画状态之上。
- CGC 没有 Crawl 系统；趴下使用 `Pose.SWIMMING` 的 Prone，倾斜由 Lua 动画脚本通过 `client/api/script/context/IClientGunScriptBackCompat.java#shouldTilting()`（蹲伏 + `GunData.enableTilting` + `RenderConfig.DISABLE_GUN_TILTING`）决定，没有与 TaCZ `GunAnimationStateContext` 对应的爬行倾斜上下文。
- 结论：不可直接接入；机制与动画状态机均不匹配。按要求暂不研究适配方式。
