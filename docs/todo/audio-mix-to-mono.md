# 音频系统：混为单声道（Mix to Mono）

- **分类**：Audio and Visuals / System
- **配置项**：`audioAndVisuals.system.mixToMono`（默认 `true`）
- **迁移状态**：已迁移（配置 `audioAndVisuals.system.mixToMono`，默认 `true`；混入客户端 `SoundBufferLibrary#getCompleteBuffer`，对 `cgc_sounds/` 与 `tacz_sounds/` 下的枪包资源声音解码后将立体声 8/16-bit PCM 左右声道求平均混为单声道，未另建上游 `.cache/tacztweaks` 磁盘缓存与内存 LRU，复用原版 `SoundBufferLibrary` 的按路径缓存；转换范围覆盖所有 CGC 枪包资源声音，而非仅其他玩家广播声音）
- **CGC 接入结论**：部分可接入

## 功能说明

改进 TaCZ 的立体声转单声道实现：TaCZ 原实现直接丢弃一个声道，此项改为把左右声道求平均混合为单声道。支持 16-bit/8-bit PCM，并按资源内容哈希缓存到 `.cache/tacztweaks`，内存缓存 100 条/10 分钟。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`AudioAndVisuals.System.mixToMono`）
- `src/main/kotlin/me/muksc/tacztweaks/feature/audio_and_visuals/system/StereoToMonoMixer.kt`
- Mixin：
  - `mixin/feature/audio_and_visuals/system/mix_to_mono/GunSoundInstanceMixin.java`
  - `GunSoundInstance_TaczSoundMixin.java`
  - `ResourceLocationMixin.java`
  - `SoundEngineMixin.java`

## 接入 CGC 评估

- 混音算法 `StereoToMonoMixer` 与缓存逻辑是纯 Java 音频处理，可直接复用；原版 `SoundEngineMixin` 部分也与枪械模组无关。
- 但入口 mixin 绑定 TaCZ 的 `GunSoundInstance` 与 `GunSoundInstance$TaczSound`；CGC 使用的是自己的 `client/sound/ResourceSoundInstance.java` 与 `ResourceSound.java`（资源声音类，按 gunpack 资源路径解析），没有 TaCZ 的 `GunSoundInstance`。
- 结论：部分可接入；需要把混音处理接到 CGC 的 `ResourceSoundInstance`/`ResourceSound` 解析流程，或改在 CGC 资源声音加载层做一次性转换。

## 核对结果与实现（CGC `core1.20.1`）

- **CGC 现状**：`_S2CMessageResourceSound` 中仅有注释提到 mono 尚未实装；`SoundPlayManager`/`ResourceSoundInstance`/`ResourceSound` 没有单声道标记或转换逻辑，资源声音最终经 `ResourceSound#getPath` 交给原版 `SoundBufferLibrary#getCompleteBuffer(ResourceLocation)` 解码并缓存（`Sound` 模板未 stream，全部走 `getCompleteBuffer`）。
- **实现**：
  - 配置：`TweaksConfig` 新增 `audioAndVisuals.system.mixToMono`（默认 `true`）。
  - 转换工具：`client/audio/GunSoundMonoMixer`，识别 `AssetsFolderName.MOD_SOUNDS`（`cgc_sounds`）与 `MOD_SOUNDS_OLD1`（`tacz_sounds`）路径，按 `AudioFormat` 对 8-bit/16-bit 双声道 PCM 求平均并生成单声道格式。
  - 客户端 Mixin：`client/mixin/feature/audio/mono/SoundBufferLibraryMixin`，在 `getCompleteBuffer` 的 `HEAD` 对匹配路径接管解码，转换后仍写入原版 `cache`；已在 `cgcmtweaksclient.mixins.json` 登记（原版类映射由 refmap 处理）。
  - 与上游差异：未实现按资源内容哈希缓存到 `.cache/tacztweaks` 与 100 条/10 分钟内存缓存（原版 `SoundBufferLibrary` 已按路径缓存并在资源重载时清空）；混为单声道作用于全部 CGC 枪包资源声音（本地第一人称与其他玩家广播声音），而非仅广播声音。关闭配置后恢复 CGC 原版立体声播放。
