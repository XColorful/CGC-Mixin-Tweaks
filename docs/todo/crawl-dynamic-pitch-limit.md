# 爬行：动态俯仰限制（Dynamic Pitch Limit）

- **分类**：Gameplay / Crawl
- **配置项**：`gameplay.crawl.dynamicPitchLimit`（默认 `false`）
- **迁移状态**：未开始
- **CGC 接入结论**：部分可接入

## 功能说明

玩家爬行时根据前方方块碰撞箱动态调整可用的俯仰角上限：从眼位沿视线向前 1.5 格做方块射线检测，命中后用 `acos(距离)` 计算限制值，替代固定俯仰限制。

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Gameplay.Crawl.dynamicPitchLimit`）
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/gameplay/crawl/DynamicPitchLimit.kt`
- Mixin：`mixin/feature/gameplay/crawl/MouseHandlerMixinMixin.java`（MixinSquared 目标 TaCZ 的 `MouseHandlerMixin#getCrawlPitch`）

## 接入 CGC 评估

- CGC 没有 Crawl 系统，只有 Prone（趴下）：`core/entity/shooter/LivingShooterProne.java`（`PRONE_POSE`、`isPronePitchLimited`）、`client/entity/shooter/LocalShooterProne.java`。
- CGC 已有趴姿俯仰限制配置：`core/config/SyncConfig.java` 的 `ENABLE_PRONE_PITCH_LIMIT`、`MAX_PRONE_PITCH`（默认 25）、`MIN_PRONE_PITCH`（默认 -20），服务端在 `LivingShooterShoot.isIllegalShootState` 中校验；但没有按射线距离动态变化。
- 结论：部分可接入；原目标 TaCZ `getCrawlPitch` 不存在，需把动态限制度量改挂到 CGC Prone 的俯仰限制（`LivingShooterShoot` 校验与客户端鼠标限制位置）。按要求暂不展开适配设计。
