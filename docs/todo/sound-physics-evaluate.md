# 声音物理评估（Sound Physics Evaluate）

- **分类**：Audio / 兼容（Sound Physics Remastered）
- **配置项**：无独立开关（由旧版 `bullet_sounds` 的 `airspace` 规则触发，缺失模组时提示）
- **迁移状态**：已评估，暂缓（未实现；阻塞于缺失的 CGC 数据包音效 / airspace 触发链路，见下方“评估结论”）
- **CGC 接入结论**：部分可接入（当前无可落地的完整链路，暂缓）

## 功能说明

为数据驱动的子弹空气声（airspace）提供声音物理评估能力：

- 通过 `SoundPhysicsManager`（继承 `ModCompatibilityManager`，`modId = "sound_physics_remastered"`）探测 Sound Physics Remastered，并按模组版本分发 mixin（`SoundPhysicsMixin_1_1_1`/`1_5_0`/`1_5_2` 等）
- 构造 `SoundPhysicsEvaluationSoundInstance`（自定义声音 `tacztweaks:sound_physics_evaluation`）提交给原版 `SoundEngine`，经 SoundPhysics 混音/处理流程计算后，回调返回 `airspace`、`occlusionAccumulation`、`reflectivity`
- `BulletSoundsManager` 根据评估结果选择对应距离档位的 airspace 音效，并通过 `ServerMessageAirspaceSounds` 下发；`ChannelMixin`/`SoundEngineMixin` 负责挂接评估上下文

## TaCZ Tweaks 源码位置

- `src/main/kotlin/me/muksc/tacztweaks/feature/sound_physics_evaluate/SoundPhysicsManager.kt`
- `src/main/kotlin/me/muksc/tacztweaks/feature/sound_physics_evaluate/SoundPhysicsEvaluationSoundInstance.kt`
- `src/main/kotlin/me/muksc/tacztweaks/core/compatibility/ModCompatibilityManager.kt`
- Mixin：
  - `mixin/feature/sound_physics_evaluate/SoundEngineMixin.java`、`ChannelMixin.java`
  - `mixin/feature/sound_physics_evaluate/SoundPhysicsMixin.java`、`_1_1_1.java`、`_1_5_0.java`、`_1_5_2.java`
- 资源：`assets/tacztweaks/sounds.json`、`assets/tacztweaks/sounds/sound_physics_evaluation.ogg`
- 网络：`network/message/ServerMessageAirspaceSounds.kt`、`ServerMessageSoundPhysicsRequired.kt`

## 接入 CGC 评估

- 核心 mixin 目标为外部模组 `SoundPhysics` 与原版 `SoundEngine`/`Channel`，不依赖 TaCZ 类型；`SoundPhysicsEvaluationSoundInstance` 与 `StereoToMonoMixer` 类似，是自包含的音频处理，可在 CGC 环境复用（需确认 CGC 是否混入原版 `SoundEngine` 或自带声音管线）。
- 但它的业务触发依赖旧版 `bullet_sounds` 数据包管理器（`BulletSoundsManager` 的 `airspace` 类型）与 TaCZ Tweaks 网络消息；CGC 没有数据包音效系统，声音播放走 `client/sound/SoundPlayManager.java`、`core/sound/SoundManager.java`，且没有 SoundPhysics 兼容。
- 结论：部分可接入；评估与混音核心可移植，完整功能需要随数据包声音系统与 CGC 声音/网络链路一起重做。按要求暂不展开适配设计。


## 评估结论（当前分支 `feature/interface-and-misc`）

- **未新增代码、配置项、网络消息或音频资源**，本项暂缓实现。
- 原因：
  1. 上游功能的触发源是旧版 `bullet_sounds` 数据包中的 `airspace` 规则（`BulletSoundsManager`），由 `ServerMessageAirspaceSounds` / `ServerMessageSoundPhysicsRequired` 下发；CGC 没有数据包音效系统（对应 F63 已标记 `❌ 阻塞`），也没有任何读取 airspace 规则或请求评估的入口。
  2. CGC 现有声音链路仅为枪包资源声音播放（`core/sound/SoundManager` 的服务端 `S2CMessageResourceSound` 广播与客户端 `SoundPlayManager` / `ResourceSoundInstance`），未混入原版 `SoundEngine` 或接入 Sound Physics Remastered；上游对 `SoundPhysics` 内部版本化 mixin（`evaluateEnvironment`、`ReflectedAudio`、`bounceReflectivityRatio` 等）也没有稳定的 CGC 侧调用上下文。
  3. 上游评估音效资源 `assets/tacztweaks/sounds/sound_physics_evaluation.ogg` 为 CC-BY-NC-ND 许可，本仓库不新增/复制美术音频资源，需另行提供合法资源或合成方案。
- Sound Physics Remastered 本身会处理原版声音引擎中的普通枪声资源播放；在没有 airspace 规则选择与触发的前提下，单独移植评估 SoundInstance 不会产生任何游戏内行为，属死代码，故不在本分支伪造实现。
- 后续若 F63 数据包音效落地或 CGC 提供声音评估/兼容入口，可在该基础上重新评估移植 `SoundPhysicsManager` 与评估 SoundInstance。
