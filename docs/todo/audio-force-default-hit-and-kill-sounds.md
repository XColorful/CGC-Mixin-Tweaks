# 音频：强制默认命中与击杀音效（Force Default Hit and Kill Sounds）

- **分类**：Audio and Visuals / Audio
- **配置项**：`audioAndVisuals.audio.forceDefaultHitAndKillSounds`（默认 `false`）
- **迁移状态**：未开始
- **CGC 接入结论**：部分可接入

## 功能说明

忽略枪械资源包里自定义的命中/击杀音效，强制使用默认的命中、爆头、击杀音效。

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`AudioAndVisuals.Audio.forceDefaultHitAndKillSounds`）
- Mixin：`mixin/feature/audio_and_visuals/audio/force_default_hit_and_kill_sounds/SoundPlayManagerMixin.java`

## 接入 CGC 评估

- 原 mixin 目标为 TaCZ `client.sound.SoundPlayManager` 的命中/击杀音效播放方法（读取枪械资源中的 `SoundData`）。
- CGC 有类似但不同实现的声音体系：`client/sound/SoundPlayManager.java#playGunSound`、`core/network/message/projectile/_S2CMessageProjectileHit.java`、`_S2CMessageProjectileKill.java` 与客户端消息处理器；音效类型常量在 `core/sound/SoundManager.java`（`HEADSHOT_SOUND`、`HIT_SOUND`、`KILL_SOUND`）。
- 结论：部分可接入；需在 CGC 客户端命中/击杀消息处理或 `SoundPlayManager` 播放入口按配置替换成默认音效，原 mixin 方法签名不可直接复用。
