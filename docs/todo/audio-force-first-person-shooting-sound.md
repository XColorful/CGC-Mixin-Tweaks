# 音频：强制第一人称射击音（Force First-Person Shooting Sound）

- **分类**：Audio and Visuals / Audio
- **配置项**：`audioAndVisuals.audio.forceFirstPersonShootingSound`（默认 `false`）
- **迁移状态**：未开始
- **CGC 接入结论**：部分可接入

## 功能说明

多人模式下其他玩家开枪时也使用第一人称枪声（`SHOOT_SOUND`），而不是第三人称枪声（`SHOOT_3P_SOUND`），便于配合“混为单声道”获得一致的听感。

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`AudioAndVisuals.Audio.forceFirstPersonShootingSound`）
- Mixin：
  - `mixin/feature/audio_and_visuals/audio/force_first_person_shooting_sound/ModernKineticGunScriptAPIMixin.java`
  - `mixin/feature/audio_and_visuals/audio/force_first_person_shooting_sound/SoundPlayManagerMixin.java`

## 接入 CGC 评估

- CGC 的射击音效常量在 `core/sound/SoundManager.java`：`SHOOT_SOUND`（自己听见的第一人称）、`SHOOT_3P_SOUND`（其他玩家听见的第三人称）、`SILENCE_SOUND`、`SILENCE_3P_SOUND`；客户端播放由 `client/entity/shooter/LocalShooterShoot.java`（`_doShoot`、`_useSuppressedSound`）与 `client/sound/SoundPlayManager.java` 驱动，服务端通过 `S2CMessageShooterShoot`/`S2CMessageResourceSound` 通知客户端。
- TaCZ Tweaks 依赖 TaCZ `ModernKineticGunScriptAPI` 选择音效路径，CGC 没有该类；但 CGC 有自己的射击音效选择点，可在此处按配置改选 `SHOOT_SOUND`/`SILENCE_SOUND`。
- 结论：部分可接入；需在 CGC 的 `LocalShooterShoot`/声音消息处理/`SoundPlayManager` 链路重写，并确认客户端本地射击与其他玩家射击的区分逻辑。
