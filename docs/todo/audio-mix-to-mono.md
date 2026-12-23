# 音频系统：混为单声道（Mix to Mono）

- **分类**：Audio and Visuals / System
- **配置项**：`audioAndVisuals.system.mixToMono`（默认 `true`）
- **迁移状态**：未开始
- **CGC 接入结论**：部分可接入

## 功能说明

改进 TaCZ 的立体声转单声道实现：TaCZ 原实现直接丢弃一个声道，此项改为把左右声道求平均混合为单声道。支持 16-bit/8-bit PCM，并按资源内容哈希缓存到 `.cache/tacztweaks`，内存缓存 100 条/10 分钟。

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`AudioAndVisuals.System.mixToMono`）
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/audio_and_visuals/system/StereoToMonoMixer.kt`
- Mixin：
  - `mixin/feature/audio_and_visuals/system/mix_to_mono/GunSoundInstanceMixin.java`
  - `GunSoundInstance_TaczSoundMixin.java`
  - `ResourceLocationMixin.java`
  - `SoundEngineMixin.java`

## 接入 CGC 评估

- 混音算法 `StereoToMonoMixer` 与缓存逻辑是纯 Java 音频处理，可直接复用；原版 `SoundEngineMixin` 部分也与枪械模组无关。
- 但入口 mixin 绑定 TaCZ 的 `GunSoundInstance` 与 `GunSoundInstance$TaczSound`；CGC 使用的是自己的 `client/sound/ResourceSoundInstance.java` 与 `ResourceSound.java`（资源声音类，按 gunpack 资源路径解析），没有 TaCZ 的 `GunSoundInstance`。
- 结论：部分可接入；需要把混音处理接到 CGC 的 `ResourceSoundInstance`/`ResourceSound` 解析流程，或改在 CGC 资源声音加载层做一次性转换。
