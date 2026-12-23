# 兼容：强制禁用 Crawl

- **分类**：General / Compatibility
- **配置项**：`general.compatibility.forceDisableCrawl`（默认 `false`）
- **迁移状态**：不适用（CGC 无 Crawl）
- **CGC 接入结论**：不适用（可由 CGC 原生配置替代）

## 功能说明

强制禁用 TaCZ 中问题较多的 Crawl（爬行/游泳姿态）功能，避免与其他使用爬行/救援姿态的模组冲突。开关打开时直接取消 TaCZ 服务端与客户端的爬行入口与 tick。

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`General.Compatibility.forceDisableCrawl`）
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/general/compatibility/ModCompat*.kt`（通用兼容管理器）
- Mixin：
  - `mixin/feature/general/compatibility/crawl/LivingEntityCrawlMixin.java`
  - `mixin/feature/general/compatibility/crawl/LocalPlayerCrawlMixin.java`

## 接入 CGC 评估

- CGC 没有 TaCZ 的 Crawl 系统，取而代之的是 Prone（趴下）系统：`core/entity/shooter/LivingShooterProne.java`、`client/entity/shooter/LocalShooterProne.java`。
- CGC 已提供 `SyncConfig.ENABLE_PRONE`（默认 `true`）用于整体禁用趴下，以及 `ENABLE_PRONE_PITCH_LIMIT` 控制趴姿俯仰限制。
- 结论：不适用；CGC 不需要迁移本项。如果目标是关闭类似姿态功能，直接使用 CGC 的 `ENABLE_PRONE` 配置即可。
