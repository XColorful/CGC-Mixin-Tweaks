# 数据包（旧版）：Bullet Sounds

- **分类**：Datapack / Legacy
- **配置项**：无独立开关（受 `general.debug.bulletSounds` 控制调试日志）
- **迁移状态**：未开始
- **CGC 接入结论**：不可直接接入

## 功能说明

通过数据包 `bullet_sounds` 目录配置子弹相关音效：

- 类型：`block`（命中/穿透/破坏）、`entity`（命中/穿透/击杀）、`constant`、`whizz`（飞过玩家附近）、`airspace`（按声音物理评估结果播放）
- 匹配条件：`Target`、方块/实体谓词、目标条件、优先级；支持音量、音高、传播距离与多级距离阈值
- `airspace` 依赖 Sound Physics Remastered：加载时发送缺失提示，运行时通过 `SoundPhysicsManager` 做声音物理评估并下发 `ServerMessageAirspaceSounds`

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/datapack/legacy/BulletSounds.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/datapack/legacy/manager/BulletSoundsManager.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/sound_physics_evaluate/*.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/network/message/ServerMessageAirspaceSounds.kt`、`ServerMessageSoundPhysicsRequired.kt`
- 调用方：`feature/raytracer/BulletHandler.kt`、`mixin/feature/datapack/bullet_sounds/*`

## 不可直接接入说明

- `BulletSoundsManager` 与射线处理依赖 TaCZ 的 `EntityKineticBullet`、`TacHitResult` 和 TaCZ Tweaks 自建射线追踪器；`ModernKineticGunScriptAPIMixin` 也混入 TaCZ 脚本 API。
- CGC 的声音系统是 `core/sound/SoundManager.java`、`client/sound/SoundPlayManager.java`、`core/network/message/resource/S2CMessageResourceSound.java`，没有数据包音效管理器或 `airspace` 声音物理评估流程。
- 结论：不可直接接入；需按 CGC 枪射物事件/资源/声音体系重写。按要求暂不研究适配方式。
