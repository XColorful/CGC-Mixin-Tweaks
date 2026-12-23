# 调试日志开关（Debug Logging）

- **分类**：General / Debug
- **配置项**：`general.debug.bulletInteractions`、`bulletParticles`、`bulletSounds`、`meleeInteractions`（均默认 `false`）
- **迁移状态**：未开始（随数据包系统暂缓）
- **CGC 接入结论**：不可直接接入（依附已缺失的数据包管理器）

## 功能说明

打开对应数据包管理器在加载/匹配过程中的调试日志：新版与旧版子弹交互、子弹粒子、子弹声音、近战交互。通过 `BaseDataManager.infoDebug` 在开关开启时输出 info 日志。

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`General.Debug`）
- 使用点：
  - `feature/datapack/legacy/manager/BaseDataManager.kt`
  - `BulletInteractionManager.kt`、`BulletParticlesManager.kt`、`BulletSoundsManager.kt`、`MeleeInteractionManager.kt`
- 语言键：`tacztweaks.config.option.general.debug.*`

## 接入 CGC 评估

- 这四个开关本身只是配置项，但唯一使用者是 TaCZ Tweaks 的数据包管理器（`feature/datapack/legacy/manager/**`），而这些管理器深度依赖 TaCZ 的 `EntityKineticBullet`、`ModernKineticGunItem`、`TacHitResult` 和 TaCZ Tweaks 自建射线追踪器。
- CGC 没有对应的数据包管理器体系（详见 [datapack-legacy-bullet-interactions.md](datapack-legacy-bullet-interactions.md) 等文档）；若未来不迁移数据包系统，这些调试开关没有挂载对象。
- 结论：不可直接接入，随数据包系统一起暂缓；若后续重写数据包系统，可一并保留日志开关设计。
