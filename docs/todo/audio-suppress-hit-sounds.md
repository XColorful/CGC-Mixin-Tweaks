# 音频：抑制命中/爆头/击杀音效

- **分类**：Audio and Visuals / Audio
- **配置项**：
  - `audioAndVisuals.audio.suppressHeadshotSounds`（默认 `false`）
  - `audioAndVisuals.audio.suppressHitSounds`（默认 `false`）
  - `audioAndVisuals.audio.suppressKillSounds`（默认 `false`）
- **迁移状态**：已迁移（配置 `audioAndVisuals.audio.suppressHeadshotSounds` / `suppressHitSounds` / `suppressKillSounds`，默认均为 `false`；同一 `_LocalHitHandler` Mixin 在对应开关开启时让 `getGunSound` 返回 `null` 并跳过 `playGunSound` 调用）
- **CGC 接入结论**：部分可接入

## 功能说明

三个独立的客户端偏好开关，分别关闭玩家自己开枪命中时播放的爆头音效、普通命中音效、击杀音效。实现上在 TaCZ 客户端 `SoundPlayManager` 对应的 `playHeadHitSound`/`playFleshHitSound`/`playKillSound` 调用处返回 `null` 跳过播放。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`AudioAndVisuals.Audio`）
- Mixin：`mixin/feature/audio_and_visuals/audio/suppress/SoundPlayManagerMixin.java`

## 接入 CGC 评估

- 原 mixin 绑定 TaCZ `client.sound.SoundPlayManager` 的 `playHeadHitSound`/`playFleshHitSound`/`playKillSound` 与 `playClientSound` 签名。
- CGC 的命中/击杀反馈音效由服务端发送 `S2CMessageProjectileHit`/`S2CMessageProjectileKill`，客户端处理（`client/network/message/projectile/`）后通过 `client/sound/SoundPlayManager.java` 播放；CGC 音效类型为 `GunSoundType`/`SoundManager.HEADSHOT_SOUND`、`HIT_SOUND`、`KILL_SOUND`。
- 结论：部分可接入；需按 CGC 命中/击杀音效播放链路重写，在播放前按三个开关跳过对应音效。

## 核对结果与实现（CGC `core1.20.1`）

- **CGC 现状**：三类反馈音效均集中在客户端 `_LocalHitHandler` 播放（不是上游 `SoundPlayManager#playHeadHitSound`/`playFleshHitSound`/`playKillSound`）；命中/击杀标记 overlay 在同一方法的 `getGunSound` 调用之前更新。
- **实现**：
  - 配置：`TweaksConfig` 新增 `audioAndVisuals.audio.suppressHeadshotSounds`、`suppressHitSounds`、`suppressKillSounds`（默认均为 `false`）。
  - 客户端 Mixin：`client/mixin/feature/audio/hitandkill/LocalHitHandlerMixin` 重定向命中的 `GunDisplayInstance#getGunSound`（按 `HEADSHOT_SOUND`/`HIT_SOUND` 区分爆头与普通命中）及击杀的 `getGunSound`，对应开关开启时返回 `null`；再重定向 `SoundPlayManager#playGunSound` 在参数为 `null` 时跳过调用，避免向 `SoundPlayManager` 传入空声音位置并抑制 F49 广播。命中/击杀标记 overlay 不受影响；抑制优先于 F51 的强制默认。
  - 已在 `cgcmtweaksclient.mixins.json` 登记。
