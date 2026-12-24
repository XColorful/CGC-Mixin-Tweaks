# 音频：强制第一人称射击音（Force First-Person Shooting Sound）

- **分类**：Audio and Visuals / Audio
- **配置项**：`audioAndVisuals.audio.forceFirstPersonShootingSound`（默认 `false`）
- **迁移状态**：已迁移（配置 `audioAndVisuals.audio.forceFirstPersonShootingSound`，默认 `false`；混入客户端 `_S2CMessageResourceSound#playSound` 重定向 `GunSoundType.fromString`，把远程枪声的 `SHOOT_3P_SOUND`/`SILENCE_3P_SOUND` 映射为 `SHOOT_SOUND`/`SILENCE_SOUND`）
- **CGC 接入结论**：部分可接入

## 功能说明

多人模式下其他玩家开枪时也使用第一人称枪声（`SHOOT_SOUND`），而不是第三人称枪声（`SHOOT_3P_SOUND`），便于配合“混为单声道”获得一致的听感。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`AudioAndVisuals.Audio.forceFirstPersonShootingSound`）
- Mixin：
  - `mixin/feature/audio_and_visuals/audio/force_first_person_shooting_sound/ModernKineticGunScriptAPIMixin.java`
  - `mixin/feature/audio_and_visuals/audio/force_first_person_shooting_sound/SoundPlayManagerMixin.java`

## 接入 CGC 评估

- CGC 的射击音效常量在 `core/sound/SoundManager.java`：`SHOOT_SOUND`（自己听见的第一人称）、`SHOOT_3P_SOUND`（其他玩家听见的第三人称）、`SILENCE_SOUND`、`SILENCE_3P_SOUND`；客户端播放由 `client/entity/shooter/LocalShooterShoot.java`（`_doShoot`、`_useSuppressedSound`）与 `client/sound/SoundPlayManager.java` 驱动，服务端通过 `S2CMessageShooterShoot`/`S2CMessageResourceSound` 通知客户端。
- TaCZ Tweaks 依赖 TaCZ `ModernKineticGunScriptAPI` 选择音效路径，CGC 没有该类；但 CGC 有自己的射击音效选择点，可在此处按配置改选 `SHOOT_SOUND`/`SILENCE_SOUND`。
- 结论：部分可接入；需在 CGC 的 `LocalShooterShoot`/声音消息处理/`SoundPlayManager` 链路重写，并确认客户端本地射击与其他玩家射击的区分逻辑。

## 核对结果与实现（CGC `core1.20.1`）

- **CGC 现状**：`_DefaultGunFire` 服务端固定向附近玩家发送 `SHOOT_3P_SOUND`/`SILENCE_3P_SOUND`（`SoundManager#sendSoundToNearby`），客户端 `_S2CMessageResourceSound#playSound` 按消息里的声音名从 `GunDisplayInstance` 取对应音效；本地玩家射击仍由 `LocalShooterShoot` 播放 `SHOOT_SOUND`/`SILENCE_SOUND`。
- **实现**：
  - 配置：`TweaksConfig` 新增 `audioAndVisuals.audio.forceFirstPersonShootingSound`（默认 `false`）。
  - 客户端 Mixin：`client/mixin/feature/audio/forcefirstperson/S2CMessageResourceSoundMixin`，在 `playSound` 重定向 `GunSoundType.fromString` 调用，配置开启时将 3P 射击音类型改为 1P 射击音类型；已在 `cgcmtweaksclient.mixins.json` 登记。服务端消息格式与 CGC 原版保持一致，无需新增网络消息。
  - 若枪械显示未配置 1P 射击音（`SHOOT_SOUND`/`SILENCE_SOUND`），改选后 `getGunSound` 返回 `null`，该远程射击音不会播放（与上游依赖 1P 音效存在的语义一致）。
