# 爬行：动态俯仰限制（Dynamic Pitch Limit）

- **分类**：Gameplay / Crawl
- **配置项**：`gameplay.crawl.dynamicPitchLimit`（默认 `false`）
- **迁移状态**：已迁移（配置 `gameplay.crawl.dynamicPitchLimit`；挂接到 CGC Prone 俯仰限制的客户端夹取与 `LivingShooterShoot#isIllegalShootState` 校验）
- **CGC 接入结论**：部分可接入（已按 CGC Prone 俯仰角语义实现）

## 功能说明

玩家爬行时根据前方方块碰撞箱动态调整可用的俯仰角上限：从眼位沿视线向前 1.5 格做方块射线检测，命中后用 `acos(距离)` 计算限制值，替代固定俯仰限制。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Gameplay.Crawl.dynamicPitchLimit`）
- `src/main/kotlin/me/muksc/tacztweaks/feature/gameplay/crawl/DynamicPitchLimit.kt`
- Mixin：`mixin/feature/gameplay/crawl/MouseHandlerMixinMixin.java`（MixinSquared 目标 TaCZ 的 `MouseHandlerMixin#getCrawlPitch`）

## 接入 CGC 评估

- CGC 没有 Crawl 系统，只有 Prone（趴下）：`core/entity/shooter/LivingShooterProne.java`（`PRONE_POSE`、`isPronePitchLimited`）、`client/entity/shooter/LocalShooterProne.java`。
- CGC 已有趴姿俯仰限制配置：`core/config/SyncConfig.java` 的 `ENABLE_PRONE_PITCH_LIMIT`、`MAX_PRONE_PITCH`（默认 25）、`MIN_PRONE_PITCH`（默认 -20），服务端在 `LivingShooterShoot.isIllegalShootState` 中校验；但没有按射线距离动态变化。
- 结论：部分可接入；原目标 TaCZ `getCrawlPitch` 不存在，需把动态限制度量改挂到 CGC Prone 的俯仰限制（`LivingShooterShoot` 校验与客户端鼠标限制位置）。按要求暂不展开适配设计。

## 核对结果与实现（CGC `core1.20.1`）

- **CGC 现状核对**：
  - CGC 无 Crawl 系统，趴下为 Prone（`LivingShooterProne#isPronePitchLimited`）：受 `SyncConfig.ENABLE_PRONE_PITCH_LIMIT` 控制，仅持枪、趴姿且非游泳/鞘翅时生效；俯仰高低以 `upPitch = -xRot` 表示（角度制，配置 `MAX_PRONE_PITCH` 默认 25、`MIN_PRONE_PITCH` 默认 -20，仰角正负号相反）。
  - 客户端限制在 CGC `MouseHandlerMixin#cgc$calculatePronePitch`（对 `LocalPlayer#turn` 入参做绝对角度夹取）；双端校验在 `LivingShooterShoot#isIllegalShootState`（上界带 5 度容差、下界带 0.5 度容差）。
- **实现**：
  - 配置：`gameplay.crawl.dynamicPitchLimit`（默认 `false`）。
  - `core.feature.crawl.pitchlimit.DynamicPitchLimitManager`：当配置开启且 `LivingShooterProne#isPronePitchLimited(shooter)` 为真时，从眼位沿视线向前 1.5 格做 `ClipContext.Block.COLLIDER` / `Fluid.NONE` 方块射线；未命中沿用 CGC 固定上限；命中后取射线距离 `d`，计算 `Math.toDegrees(Math.acos(clamp(d, 0, 1)))` 作为动态仰角上限，并与 CGC 固定上限取较严值（`min`），只收紧仰角上限。
  - 客户端 Mixin：`client.mixin.feature.crawl.dynamicpitchlimit.EntityTurnPitchLimitMixin`（client mixin 配置），在 `Entity#turn` 的 `HEAD` 以 `@ModifyVariable` 调整 `LocalPlayer` 的俯仰增量，使 CGC `MouseHandlerMixin` 夹取后的绝对仰角不超过动态上限（与 CGC 一致按 `0.15` 度/单位换算，带动 `xRotO` 同步）。
  - 双端校验 Mixin：`core.mixin.feature.crawl.dynamicpitchlimit.LivingShooterShootPitchLimitMixin`（core mixin 配置），在 `LivingShooterShoot#isIllegalShootState` 的 `HEAD` 判断动态上限越界（沿用 CGC 上下容差），越界时返回 `true`；否则交回原逻辑校验 CGC 固定上下限。
- **与上游差异及限制**：
  - 上游 `MouseHandlerMixinMixin` 针对 TaCZ `getCrawlPitch`，直接以 `Math.acos(distance)` 与负角度上限取 `max`，存在距离超过 1 时 `acos` 定义域为 NaN、弧度未换算为角度、以及取 `max` 反而放松/翻转限制的问题。CGC 适配改为距离夹取到 `[0,1]`、弧度转角度并与固定上限取较严值；命中距离在约 `0.906` 格（默认上限 25° 的 `cos`）以内时动态值不小于固定上限，因此不改变原有限制；距离达到或超过 1 格时仰角上限收紧为 0°。
  - 仅调整向上仰角上限，不改动 `MIN_PRONE_PITCH` 向下的限制；仅延续 CGC 已有的 `ENABLE_PRONE_PITCH_LIMIT` / 持枪趴姿前提。
  - 服务端校验使用同步后的实体朝向做射线检测，极靠近方块边缘时双端朝向同步延迟可能导致单次射击判定差异（仍沿用 CGC 上界 5° 容差）。
  - 未做运行时验证。
