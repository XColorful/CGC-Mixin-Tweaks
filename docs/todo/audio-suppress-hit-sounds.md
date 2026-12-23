# 音频：抑制命中/爆头/击杀音效

- **分类**：Audio and Visuals / Audio
- **配置项**：
  - `audioAndVisuals.audio.suppressHeadshotSounds`（默认 `false`）
  - `audioAndVisuals.audio.suppressHitSounds`（默认 `false`）
  - `audioAndVisuals.audio.suppressKillSounds`（默认 `false`）
- **迁移状态**：未开始
- **CGC 接入结论**：部分可接入

## 功能说明

三个独立的客户端偏好开关，分别关闭玩家自己开枪命中时播放的爆头音效、普通命中音效、击杀音效。实现上在 TaCZ 客户端 `SoundPlayManager` 对应的 `playHeadHitSound`/`playFleshHitSound`/`playKillSound` 调用处返回 `null` 跳过播放。

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`AudioAndVisuals.Audio`）
- Mixin：`mixin/feature/audio_and_visuals/audio/suppress/SoundPlayManagerMixin.java`

## 接入 CGC 评估

- 原 mixin 绑定 TaCZ `client.sound.SoundPlayManager` 的 `playHeadHitSound`/`playFleshHitSound`/`playKillSound` 与 `playClientSound` 签名。
- CGC 的命中/击杀反馈音效由服务端发送 `S2CMessageProjectileHit`/`S2CMessageProjectileKill`，客户端处理（`client/network/message/projectile/`）后通过 `client/sound/SoundPlayManager.java` 播放；CGC 音效类型为 `GunSoundType`/`SoundManager.HEADSHOT_SOUND`、`HIT_SOUND`、`KILL_SOUND`。
- 结论：部分可接入；需按 CGC 命中/击杀音效播放链路重写，在播放前按三个开关跳过对应音效。
