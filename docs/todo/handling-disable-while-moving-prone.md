# 操作：趴下移动时禁用射击（Disable While Moving Prone）

- **分类**：Gameplay / Handling
- **配置项**：`gameplay.handling.disableWhileMovingProne`（默认 `false`）
- **迁移状态**：暂缓（本分支未实现：CGC 使用 `Pose.SWIMMING`/forced pose 的 Prone 体系，服务端拿不到原版移动输入等价量，可靠的双端拦截需新增状态同步，当前不具备简单接入条件）
- **CGC 接入结论**：部分可接入

## 功能说明

玩家处于爬行/趴下姿态且在移动时禁止射击。客户端射击入口检测 `player.isVisuallyCrawling() && player.input.getMoveVector().length() > 0.01` 时以 `FORGE_EVENT_CANCEL` 取消射击。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Gameplay.Handling.disableWhileMovingProne`）
- Mixin：`mixin/feature/gameplay/handling/disable_while_moving_prone/LocalPlayerShootMixin.java`

## 接入 CGC 评估

- CGC 没有 Crawl，而是 Prone（趴下）：`core/entity/shooter/LivingShooterProne.java`（`PRONE_POSE = Pose.SWIMMING`）、`client/entity/shooter/LocalShooterProne.java`；另有 `core/config/SyncConfig.ENABLE_PRONE`、`ENABLE_PRONE_PITCH_LIMIT` 等配置。
- 原 mixin 的 `isVisuallyCrawling()` 判定需对应改为 CGC Prone 状态，并读取 CGC 客户端移动输入（`client/api/input` / `ClientInputUtils`）；CGC 射击入口为 `client/entity/shooter/LocalShooterShoot.java` 与 `core/entity/shooter/LivingShooterShoot.java`，服务端还需要同步状态以防绕过。
- 结论：部分可接入；机制名与姿态判定不同，需要按 CGC Prone 语义重写，且要补服务端校验。
