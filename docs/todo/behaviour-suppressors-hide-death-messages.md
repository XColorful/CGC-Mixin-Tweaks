# 行为：消音器隐藏死亡消息（Suppressors Hide Death Messages）

- **分类**：Gameplay / Behaviour
- **配置项**：`gameplay.behaviour.suppressorsHideDeathMessages`（默认 `false`）
- **迁移状态**：未开始
- **CGC 接入结论**：部分可接入

## 功能说明

被消音武器击杀时不在聊天栏显示死亡消息（玩家与可驯服动物均处理）。TaCZ Tweaks 在子弹创建时读取枪械配件的 `SilenceModifier` 缓存并标记该子弹是否消音，死亡时若直接伤害来源是被标记为消音的子弹则抑制死亡消息。

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Gameplay.Behaviour.suppressorsHideDeathMessages`）
- Mixin：
  - `mixin/feature/gameplay/behaviour/suppressors_hide_death_messages/EntityKineticBulletMixin.java`
  - `ServerPlayerMixin.java`
  - `TamableAnimalMixin.java`
- 接口：`mixininterface/feature/gameplay/behaviour/suppressors_hide_death_messages/BulletWithSuppressor.java`

## 接入 CGC 评估

- CGC 已有消音判定：`core/gun/attack/_DefaultGunFire.java` 根据枪口 `_MuzzleModifierData` 的 `FireSoundType.SILENCED/MUTED` 设置 `context.silenceSound`；CGC 枪射物 `GunProjectile` 的字段定义在 `core/api/entity/IGunProjectile.java`，击杀/命中事件为 `ProjectileKillEntityEvent`/`ProjectileHitEntityFinishEvent`。
- 但 CGC 没有 TaCZ `EntityKineticBullet` 与 `SilenceModifier`，也没有把“本次射击是否消音”传递到枪射物实体上的现成字段；原 `ServerPlayerMixin`/`TamableAnimalMixin` 修改原版死亡消息判断的方式可借鉴，但需改为检查 CGC 伤害源直接实体（`GunProjectile`）携带的消音标记。
- 结论：部分可接入；需在 CGC 开火到枪射物生成链路上补充消音状态，并在原版死亡消息判断或 CGC 击杀事件处抑制对应消息。
