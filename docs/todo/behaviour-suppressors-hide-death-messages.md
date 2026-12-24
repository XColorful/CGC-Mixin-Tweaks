# 行为：消音器隐藏死亡消息（Suppressors Hide Death Messages）

- **分类**：Gameplay / Behaviour
- **配置项**：`gameplay.behaviour.suppressorsHideDeathMessages`（默认 `false`）
- **迁移状态**：已迁移（配置 `gameplay.behaviour.suppressorsHideDeathMessages`，默认 `false`；开火时按 `context.silenceSound` 标记 `GunProjectile`，玩家/可驯服动物死亡时抑制聊天死亡消息）
- **CGC 接入结论**：部分可接入

## 功能说明

被消音武器击杀时不在聊天栏显示死亡消息（玩家与可驯服动物均处理）。TaCZ Tweaks 在子弹创建时读取枪械配件的 `SilenceModifier` 缓存并标记该子弹是否消音，死亡时若直接伤害来源是被标记为消音的子弹则抑制死亡消息。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Gameplay.Behaviour.suppressorsHideDeathMessages`）
- Mixin：
  - `mixin/feature/gameplay/behaviour/suppressors_hide_death_messages/EntityKineticBulletMixin.java`
  - `ServerPlayerMixin.java`
  - `TamableAnimalMixin.java`
- 接口：`mixininterface/feature/gameplay/behaviour/suppressors_hide_death_messages/BulletWithSuppressor.java`

## 接入 CGC 评估

- CGC 已有消音判定：`core/gun/attack/_DefaultGunFire.java` 根据枪口 `_MuzzleModifierData` 的 `FireSoundType.SILENCED/MUTED` 设置 `context.silenceSound`；CGC 枪射物 `GunProjectile` 的字段定义在 `core/api/entity/IGunProjectile.java`，击杀/命中事件为 `ProjectileKillEntityEvent`/`ProjectileHitEntityFinishEvent`。
- 但 CGC 没有 TaCZ `EntityKineticBullet` 与 `SilenceModifier`，也没有把“本次射击是否消音”传递到枪射物实体上的现成字段；原 `ServerPlayerMixin`/`TamableAnimalMixin` 修改原版死亡消息判断的方式可借鉴，但需改为检查 CGC 伤害源直接实体（`GunProjectile`）携带的消音标记。
- 结论：部分可接入；需在 CGC 开火到枪射物生成链路上补充消音状态，并在原版死亡消息判断或 CGC 击杀事件处抑制对应消息。

## 核对结果与实现（CGC `core1.20.1`）

- **CGC 现状**：`_DefaultGunFire#_getGunFireContext` 在枪口为 `SILENCED`/`MUTED` 时设置 `context.silenceSound = true`（`FireSoundType#isSoundSuppressed`）；`doGunFire` 通过 `GunProjectile.create` 生成枪射物；`_ProjectileHit` 以枪射物为直接伤害来源调用 `EntityUtils#hurt`，伤害结算后由原版死亡流程发送消息。
- **实现**：
  - 配置：`gameplay.behaviour.suppressorsHideDeathMessages`（默认 `false`）。
  - 枪射物标记：`DefaultGunFireSilencedMixin` 在 `doGunFire` 开始时用 `ThreadLocal` 捕获 `context.silenceSound`（且配置开启），重定向 `GunProjectile.create` 调用给新枪射物写入 `SilencedGunProjectile` 标记；`GunProjectileSilencedMixin` 在 `GunProjectile` 上保存该标记。
  - 死亡消息抑制：`ServerPlayerDeathMessageMixin` 与 `TamableAnimalDeathMessageMixin` 在 `die(DamageSource)` 开始/返回时设置/清理线程内抑制标记；当伤害源直接实体是带消音标记的枪射物时，跳过原版 `PlayerList` 的聊天/团队死亡消息广播，以及 `TamableAnimal` 向主人发送的死亡消息。玩家自己的死亡界面数据包不受影响。
- **限制**：
  - 只处理直接伤害来源为消音 `GunProjectile` 的击杀；爆炸、反弹或其他间接伤害不抑制死亡消息。
  - 保留玩家死亡界面显示；其他模组自定义的死亡消息发送路径不在拦截范围内。
  - 未做运行时验证。