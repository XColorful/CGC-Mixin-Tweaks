# 操作：趴下移动时禁用射击（Disable While Moving Prone）

- **分类**：Gameplay / Handling
- **配置项**：`gameplay.handling.disableWhileMovingProne`（默认 `false`）
- **迁移状态**：已迁移（配置 `gameplay.handling.disableWhileMovingProne`，默认 `false`；客户端按 CGC Prone 状态与移动输入拦截射击，新增 `C2SMessageMovingProneState` 同步趴下移动状态，服务端 `LivingShooterShoot#isIllegalShootState` 校验）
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

## 迁移结论

- 配置：`gameplay.handling.disableWhileMovingProne`（默认 `false`）。
- 趴姿判定：双端统一使用 CGC Prone 的 forced pose 标记 `Player#getForcedPose() == LivingShooterProne.PRONE_POSE`（`MovingProneManager#isProne`）；CGC `LivingShooterProne/LocalShooterProne` 趴下时设置 forced pose，起身或 `ENABLE_PRONE` 关闭时清除；原版游泳/鞘翅飞行 forced pose 为空，不视为 CGC 趴姿。
- 移动判定：客户端使用 CGC 兼容封装 `ClientInputUtils.Key.moving(player)`（等价上游 `player.input.getMoveVector().length() > 0.01f`）。
- 客户端拦截：`LocalShooterShootMixin` 在 `LocalShooterShoot#_shouldForceDisableShoot` 返回时追加判断，开启配置且趴下并按住移动输入时返回 `true`，与既有禁射门控一致，阻止射击动画/枪声与 C2S 开火包。
- 状态同步：`MovingProneClientManager#tick` 复用 `TweaksKeyRegistry` 的客户端 tick 逐 tick 计算“配置开启 + CGC 趴姿 + 正在移动”，在状态变化时（趴下移动期间每 20 tick 重发）通过 `TweaksNetwork` 既有 CGC 通道发送 `C2SMessageMovingProneState`（消息 ID 68，C2S）；`ServerPlayerMovingProneStateMixin` 在 `ServerPlayer` 上保存标记；客户端日志 `[cgcmtweaks-debug] Synced moving-prone state: <bool>`，服务端日志 `[cgcmtweaks-debug] Moving-prone state for <player>: <bool>`。
- 服务端校验：`LivingShooterShootMixin` 在 `LivingShooterShoot#isIllegalShootState` 头部检查配置开启、CGC 趴姿为真且服务端收到的同步状态为真时返回 `true`，`C2SMessageShooterShoot` 进入 `LivingShooterShoot#shoot` 时被 `_shouldForceDisableShoot` 拒绝；客户端 `isIllegalShootState` 调用时本地玩家不是 `ServerPlayer` 状态持有者，仍由客户端实时输入 gate 拦截，避免依赖网络延迟。
- 限制：
  - 服务端没有客户端移动输入等价量，移动状态由客户端上报，修改过的客户端仍可伪造/不发送状态；这是输入同步方案的固有限制，未在服务端用速度/位移做二次推断以避免击退、冰面滑行等误判。
  - 需客户端与服务端同时安装本模组；未安装本模组的客户端不会上报移动状态，服务端不会拦截其趴下移动射击。
  - 仅限制射击；未限制换弹、瞄准、拉栓等其他枪械操作（与上游 behavior 一致）。
  - 未做游戏内运行时验证，需按 `TESTING.md` 手动测试。
