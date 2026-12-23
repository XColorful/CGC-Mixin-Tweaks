# 音频：广播第一人称枪声（Broadcast First-Person Gun Sounds）

- **分类**：Audio and Visuals / Audio
- **配置项**：`audioAndVisuals.audio.broadcastFirstPersonGunSounds`（默认 `false`）
- **迁移状态**：未开始
- **CGC 接入结论**：可接入（需按 CGC 声音与动画类重写）

## 功能说明

把原本只在本机播放的第一人称枪械音效（换弹、检视、拉栓、切枪、切火模式、近战、空击、配件改装等）通过客户端消息广播给附近其他玩家，使多人模式下可听见。依赖 [network-messages.md](network-messages.md) 的广播声音消息。

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`AudioAndVisuals.Audio.broadcastFirstPersonGunSounds`）
- Mixin：
  - `mixin/feature/audio_and_visuals/audio/broadcast_first_person_gun_sounds/SoundPlayManagerMixin.java`
  - `ObjectAnimationSoundChannelMixin.java`
- 网络：`network/message/ClientMessageBroadcastSound.kt`、`ServerMessageBroadcastSound.kt`

## 接入 CGC 评估

- CGC 有同名/同职责类：`client/sound/SoundPlayManager.java`（`playGunSound`、`playAnimationSound` 等）与 `client/animation/ObjectAnimationSoundChannel.java`，且 CGC 已有服务端资源声音广播消息 `core/network/message/resource/S2CMessageResourceSound.java` 与 `core/sound/SoundManager.java#sendSoundToNearby` 可参考。
- 原 mixin 绑定 TaCZ 的方法签名（`playClientSound`、`SoundData` 等），不能直接套用，但可在 CGC 的播放入口做同样的“本机播放 + 广播附近玩家”逻辑；可复用本仓库或 CGC 的网络消息层。
- 结论：可接入；需要按 CGC 的 `SoundPlayManager`/`ObjectAnimationSoundChannel`/`ResourceSoundInstance` 重写挂点。
