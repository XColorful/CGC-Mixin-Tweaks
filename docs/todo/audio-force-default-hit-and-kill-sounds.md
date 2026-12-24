# 音频：强制默认命中与击杀音效（Force Default Hit and Kill Sounds）

- **分类**：Audio and Visuals / Audio
- **配置项**：`audioAndVisuals.audio.forceDefaultHitAndKillSounds`（默认 `false`）
- **迁移状态**：已迁移（配置 `audioAndVisuals.audio.forceDefaultHitAndKillSounds`，默认 `false`；混入客户端 `_LocalHitHandler`，命中/爆头/击杀重定向 `GunDisplayInstance#getGunSound` 返回默认 `tacz:flesh_hit`/`tacz:head_hit`/`tacz:kill`）
- **CGC 接入结论**：部分可接入

## 功能说明

忽略枪械资源包里自定义的命中/击杀音效，强制使用默认的命中、爆头、击杀音效。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`AudioAndVisuals.Audio.forceDefaultHitAndKillSounds`）
- Mixin：`mixin/feature/audio_and_visuals/audio/force_default_hit_and_kill_sounds/SoundPlayManagerMixin.java`

## 接入 CGC 评估

- 原 mixin 目标为 TaCZ `client.sound.SoundPlayManager` 的命中/击杀音效播放方法（读取枪械资源中的 `SoundData`）。
- CGC 有类似但不同实现的声音体系：`client/sound/SoundPlayManager.java#playGunSound`、`core/network/message/projectile/_S2CMessageProjectileHit.java`、`_S2CMessageProjectileKill.java` 与客户端消息处理器；音效类型常量在 `core/sound/SoundManager.java`（`HEADSHOT_SOUND`、`HIT_SOUND`、`KILL_SOUND`）。
- 结论：部分可接入；需在 CGC 客户端命中/击杀消息处理或 `SoundPlayManager` 播放入口按配置替换成默认音效，原 mixin 方法签名不可直接复用。

## 核对结果与实现（CGC `core1.20.1`）

- **CGC 现状**：`_LocalHitHandler#onProjectileHitEntityFinish` 通过 `GunDisplayInstance#getGunSound(HEADSHOT_SOUND/HIT_SOUND)` 播放命中/爆头音，`onProjectileKillEntity` 通过 `getGunSound(KILL_SOUND)` 播放击杀音；CGC 的 `GunDisplayInstance` 不再像旧 TaCZ 那样 `putIfAbsent` 默认命中/击杀音，缺少配置时直接返回 `null`。
- **实现**：
  - 配置：`TweaksConfig` 新增 `audioAndVisuals.audio.forceDefaultHitAndKillSounds`（默认 `false`）。
  - 客户端 Mixin：`client/mixin/feature/audio/hitandkill/LocalHitHandlerMixin`，在 `onProjectileHitEntityFinish`/`onProjectileKillEntity` 重定向 `GunDisplayInstance#getGunSound`，配置开启时返回默认资源位置 `tacz:head_hit` / `tacz:flesh_hit` / `tacz:kill`（经 `CustomGun.getMcRegistry().createResourceLocation` 构造，对应旧 TaCZ 默认枪包中的默认音效资源）；已在 `cgcmtweaksclient.mixins.json` 登记。
  - 与上游差异：上游仅在原自定义音效非空时替换；本实现只要配置开启即强制返回默认位置（即使该枪显示未配置命中/击杀音效）。若默认音效资源不存在（未安装提供 `tacz:tacz_sounds/head_hit.ogg` 等资源的枪包），`SoundPlayManager` 找不到资源路径而不播放。抑制开关（F52）优先于强制默认。
