# 音频：广播第一人称枪声（Broadcast First-Person Gun Sounds）

- **分类**：Audio and Visuals / Audio
- **配置项**：`audioAndVisuals.audio.broadcastFirstPersonGunSounds`（默认 `false`）
- **迁移状态**：已迁移（配置 `audioAndVisuals.audio.broadcastFirstPersonGunSounds`，默认 `false`；复用 CGC 既有 `NetworkHandler`/`INetworkAdapter` SimpleChannel 注册 C2S/S2C 广播声音消息（ID 64/65，避开 CGC 当前 0..32），客户端在 `SoundPlayManager#playClientSound` 对本地玩家播放的第一人称音效广播，排除实际射击音与命中/击杀反馈音，空击音单独从 `playShootSound` 广播）
- **CGC 接入结论**：可接入（需按 CGC 声音与动画类重写）

## 功能说明

把原本只在本机播放的第一人称枪械音效（换弹、检视、拉栓、切枪、切火模式、近战、空击、配件改装等）通过客户端消息广播给附近其他玩家，使多人模式下可听见。依赖 [network-messages.md](network-messages.md) 的广播声音消息。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`AudioAndVisuals.Audio.broadcastFirstPersonGunSounds`）
- Mixin：
  - `mixin/feature/audio_and_visuals/audio/broadcast_first_person_gun_sounds/SoundPlayManagerMixin.java`
  - `ObjectAnimationSoundChannelMixin.java`
- 网络：`network/message/ClientMessageBroadcastSound.kt`、`ServerMessageBroadcastSound.kt`

## 接入 CGC 评估

- CGC 有同名/同职责类：`client/sound/SoundPlayManager.java`（`playGunSound`、`playAnimationSound` 等）与 `client/animation/ObjectAnimationSoundChannel.java`，且 CGC 已有服务端资源声音广播消息 `core/network/message/resource/S2CMessageResourceSound.java` 与 `core/sound/SoundManager.java#sendSoundToNearby` 可参考。
- 原 mixin 绑定 TaCZ 的方法签名（`playClientSound`、`SoundData` 等），不能直接套用，但可在 CGC 的播放入口做同样的“本机播放 + 广播附近玩家”逻辑；可复用本仓库或 CGC 的网络消息层。
- 结论：可接入；需要按 CGC 的 `SoundPlayManager`/`ObjectAnimationSoundChannel`/`ResourceSoundInstance` 重写挂点。

## 核对结果与实现（CGC `core1.20.1`）

- **CGC 现状**：服务端仅 `_DefaultGunFire` 通过 `SoundManager#sendSoundToNearby` 广播远程射击音（`S2CMessageResourceSound`）；换弹、检视、拉栓、切枪、切火模式、近战、空击、配件装卸与动画音效均只在本地 `SoundPlayManager` 播放，其他玩家听不到。`S2CMessageResourceSound` 客户端处理依赖枪械显示资源与 `GunSoundType` 名称，无法承载动画通道/配件等任意资源声音路径。
- **实现**：
  - 配置：`TweaksConfig` 新增 `audioAndVisuals.audio.broadcastFirstPersonGunSounds`（默认 `false`）。
  - 网络：`core/network/TweaksNetwork` 通过 `NetworkHandlerAccessor` 取得 CGC 既有适配器，在同一个 `SimpleChannel` 上注册 `C2SMessageBroadcastSound`/`S2CMessageBroadcastSound`（ID 64/65）；`C2S` 在服务端校验配置与参数后按距离向附近玩家（排除发送者）转发 `S2C`，客户端 `_S2CMessageBroadcastSound` 复用 `SoundPlayManager#playClientSound` 播放。未新建独立网络通道。
  - 客户端 Mixin：`client/mixin/feature/audio/broadcast/SoundPlayManagerMixin`，在 `playClientSound` 的 `RETURN` 仅对本地玩家且成功播放的资源声音发送 C2S；`playShootSound` 重定向抑制射击音广播并仅对空击音（`DRY_FIRE_SOUND`）广播；`_LocalHitHandler` 的命中/击杀反馈音在 `SoundBroadcastGuard` 抑制下不广播。
  - 已在 `cgcmtweaks.mixins.json` / `cgcmtweaksclient.mixins.json` 登记。
