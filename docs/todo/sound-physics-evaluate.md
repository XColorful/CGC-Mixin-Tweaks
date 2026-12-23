# 声音物理评估（Sound Physics Evaluate）

- **分类**：Audio / 兼容（Sound Physics Remastered）
- **配置项**：无独立开关（由旧版 `bullet_sounds` 的 `airspace` 规则触发，缺失模组时提示）
- **迁移状态**：未开始
- **CGC 接入结论**：部分可接入

## 功能说明

为数据驱动的子弹空气声（airspace）提供声音物理评估能力：

- 通过 `SoundPhysicsManager`（继承 `ModCompatibilityManager`，`modId = "sound_physics_remastered"`）探测 Sound Physics Remastered，并按模组版本分发 mixin（`SoundPhysicsMixin_1_1_1`/`1_5_0`/`1_5_2` 等）
- 构造 `SoundPhysicsEvaluationSoundInstance`（自定义声音 `tacztweaks:sound_physics_evaluation`）提交给原版 `SoundEngine`，经 SoundPhysics 混音/处理流程计算后，回调返回 `airspace`、`occlusionAccumulation`、`reflectivity`
- `BulletSoundsManager` 根据评估结果选择对应距离档位的 airspace 音效，并通过 `ServerMessageAirspaceSounds` 下发；`ChannelMixin`/`SoundEngineMixin` 负责挂接评估上下文

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/sound_physics_evaluate/SoundPhysicsManager.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/sound_physics_evaluate/SoundPhysicsEvaluationSoundInstance.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/core/compatibility/ModCompatibilityManager.kt`
- Mixin：
  - `mixin/feature/sound_physics_evaluate/SoundEngineMixin.java`、`ChannelMixin.java`
  - `mixin/feature/sound_physics_evaluate/SoundPhysicsMixin.java`、`_1_1_1.java`、`_1_5_0.java`、`_1_5_2.java`
- 资源：`assets/tacztweaks/sounds.json`、`assets/tacztweaks/sounds/sound_physics_evaluation.ogg`
- 网络：`network/message/ServerMessageAirspaceSounds.kt`、`ServerMessageSoundPhysicsRequired.kt`

## 接入 CGC 评估

- 核心 mixin 目标为外部模组 `SoundPhysics` 与原版 `SoundEngine`/`Channel`，不依赖 TaCZ 类型；`SoundPhysicsEvaluationSoundInstance` 与 `StereoToMonoMixer` 类似，是自包含的音频处理，可在 CGC 环境复用（需确认 CGC 是否混入原版 `SoundEngine` 或自带声音管线）。
- 但它的业务触发依赖旧版 `bullet_sounds` 数据包管理器（`BulletSoundsManager` 的 `airspace` 类型）与 TaCZ Tweaks 网络消息；CGC 没有数据包音效系统，声音播放走 `client/sound/SoundPlayManager.java`、`core/sound/SoundManager.java`，且没有 SoundPhysics 兼容。
- 结论：部分可接入；评估与混音核心可移植，完整功能需要随数据包声音系统与 CGC 声音/网络链路一起重做。按要求暂不展开适配设计。
