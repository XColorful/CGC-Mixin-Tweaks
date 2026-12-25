# TaCZ 问题修复与开关补齐清单

> 用途：供 CGC 统一集中修复/查看上游 TaCZ 缺陷与缺失开关。仅收录「修复 TaCZ 问题」与「为 TaCZ 无法禁用/缺少开关的行为添加开关」两类功能；全新功能不在本清单内。
>
> 路径约定：Mixin 路径均相对 `core/src/main/java/dev/xcolorful/cgcmixin/tweaks/`。下列通用访问器/基础设施 Mixin 被多项功能共用，不计入条目内的功能 Mixin 数，仅在条目中注明依赖：`client/mixin/accessor/LocalShooterAspectAccessor`、`client/mixin/accessor/LocalShooterPropertyAccessor`、`core/mixin/accessor/LivingShooterAspectAccessor`、`core/mixin/accessor/NetworkHandlerAccessor`。本模组没有 forge 侧 Mixin（`forge-compat/src/main/resources/cgcmtweaksforge*.mixins.json` 为空）。

## 一、修复 TaCZ 问题 / Bug

### 1. 禁用子弹剔除（Disable Bullet Culling）
- **配置项**：`general.fixes.disableBulletCulling`（默认 `true`）
- **TaCZ 问题**：TaCZ 子弹渲染器（上游 `EntityBulletRenderer#shouldRender`）按视锥剔除子弹，曳光弹/弹丸在视野边缘或高速移动时可能直接消失；CGC 对应 `client/renderer/entity/GunProjectileRenderer#shouldRender`（L73-85）只跳过了渲染距离限制，仍执行 `frustum.isVisible(aabb)`，问题仍在。
- **实现方式**：Mixin 1 个（`client/mixin/feature/fixes/disablebulletculling/GunProjectileRendererMixin`，`HEAD` 注入 `shouldRender`，开启配置时直接返回 `true`）；CGC API：无（仅注入 CGC 渲染器类与配置读取）。

### 2. 混为单声道（Mix to Mono）
- **配置项**：`audioAndVisuals.system.mixToMono`（默认 `true`）
- **TaCZ 问题**：TaCZ 的立体声转单声道实现直接丢弃一个声道，导致左右声道内容丢失；CGC 的枪包资源声音（`cgc_sounds/`、`tacz_sounds/`，经 `ResourceSound#getPath` 交给原版 `SoundBufferLibrary#getCompleteBuffer`）没有单声道混音处理。
- **实现方式**：Mixin 1 个（`client/mixin/feature/audio/mono/SoundBufferLibraryMixin`，`HEAD` 接管 `getCompleteBuffer`，对匹配路径的 8/16-bit 双声道 PCM 用 `client/audio/GunSoundMonoMixer` 求左右声道平均并写回原缓存）；CGC API：仅使用 CGC `AssetsFolderName.MOD_SOUNDS` / `MOD_SOUNDS_OLD1` 常量识别枪包资源路径，其余为原版音频接口。

## 二、为 TaCZ 无法禁用 / 缺少开关的行为添加开关

### 1. 动态配件槽（Dynamic Attachment Slots）
- **配置项**：`general.miscellaneous.dynamicAttachmentSlots`（默认 `false`）
- **TaCZ 缺失开关**：CGC/TaCZ 的改装界面 `client/gui/screen/GunRefitScreen#_addAttachmentCategoryButtons` 无论当前枪械是否允许某类别（`isCategoryEnabled=false`）都会创建并显示对应 `AttachmentCategorySlot` 按钮；TaCZ 没有隐藏不允许类别槽位按钮的开关。
- **实现方式**：Mixin 1 个（`client/mixin/feature/misc/dynamicattachmentslots/GunRefitScreenMixin`，方法返回后调用 `removeWidget` 移除 `isCategoryEnabled=false` 的槽位按钮并保留坐标占位）；CGC API：读取 CGC `AttachmentCategorySlot#isCategoryEnabled()`，未使用 CGC 事件/公开 API。

### 2. 换弹打断射击（Reload Interrupts Shooting）
- **配置项**：`gameplay.handling.reloadInterruptsShooting`（默认 `true`）
- **TaCZ 缺失开关**：CGC/TaCZ 换弹入口在射击期间或射击冷却期间检查射击状态锁与最近射击时间戳并阻止换弹（`LivingShooterReload#reload` 的 `LivingShooterShoot#getShootCooldown` / `ShooterProperty#lastShootTimestamp`，`LocalShooterReload#reload` 的 `LocalShooterProperty#clientStateLock` / `clientShootTimestamp`），TaCZ 没有允许在射击中开始换弹的开关。
- **实现方式**：Mixin 2 个（`core/mixin/feature/handling/reload/LivingShooterReloadMixin`、`client/mixin/feature/handling/reload/LocalShooterReloadMixin`）；另共用访问器 `client/mixin/accessor/LocalShooterPropertyAccessor`（读取客户端主状态）；CGC API：无（重定向 CGC 内部状态锁与冷却字段访问）。

### 3. 切换开火模式打断射击（Fire Select Interrupts Shooting）
- **配置项**：`gameplay.handling.fireSelectInterruptsShooting`（默认 `true`）
- **TaCZ 缺失开关**：CGC/TaCZ 客户端切换开火模式 `LocalShooterSwitchFireMode#switchFireMode` 通过 `LocalShooterProperty#clientStateLock` 在 `SHOOT_STATE` 期间阻止切换（服务端切换开火模式本身无射击门控），TaCZ 没有对应开关。
- **实现方式**：Mixin 1 个（`client/mixin/feature/handling/fireselect/LocalShooterSwitchFireModeMixin`）；另共用访问器 `client/mixin/accessor/LocalShooterPropertyAccessor`；CGC API：无。

### 4. 手动拉栓（Manual Bolting）
- **配置项**：`gameplay.handling.manualBolting`（`DISABLED` / `ENABLED` / `ENABLED_KEY_ONLY`，默认 `DISABLED`）；新增「拉栓」键（`keyActions` 无独立配置，默认未绑定）
- **TaCZ 缺失开关**：拉栓式枪械（`BoltType.MANUAL_ACTION`）由客户端 `LocalShooterBolt#canAutoBolt` / `tickAutoBolt`、`LocalShooterShoot#_onShooterFireFailed`（空膛自动 `cgc$bolt()`）及换弹流程自动完成拉栓；TaCZ 无法禁用自动拉栓，也没有仅由按键拉栓的模式或拉栓键。
- **实现方式**：Mixin 5 个（`client/mixin/feature/handling/manualbolting/LocalShooterBoltMixin`、`LocalShooterDrawMixin`、`LocalShooterPropertyMixin`、`LocalShooterReloadMixin`、`LocalShooterShootMixin`）；另共用访问器 `client/mixin/accessor/LocalShooterAspectAccessor`；CGC API：`ILocalShooterGetter#cgc$bolt()` / `cgc$reload()`（拉栓键与续接换弹）、`IGun#hasBarrelAmmo` / `getConsumableAmmoCount`、`ResourceApi.getGunIndexInstance`、`GunData#getBoltType`（`ManualBoltingManager`），按键复用 CGC `InputKey` 框架。

### 5. 水下禁用枪械（Disable Underwater）
- **配置项**：`gameplay.handling.disableUnderwater`（默认 `false`）
- **TaCZ 缺失开关**：CGC/TaCZ 双端射击入口 `LivingShooterShoot#isIllegalShootState` 不检查 `LivingEntity#isUnderWater`，水下可正常射击，没有开关禁用。
- **实现方式**：Mixin 1 个（`core/mixin/feature/handling/underwater/LivingShooterShootMixin`，`isIllegalShootState` 头部返回 `true`）；CGC API：无（仅用原版 `isUnderWater()`）。

### 6. 划船时禁用枪械（Disable While Rowing）
- **配置项**：`gameplay.handling.disableWhileRowing`（默认 `false`）
- **TaCZ 缺失开关**：CGC/TaCZ 在乘坐船并划桨时仍允许射击、换弹、瞄准等枪械操作，没有划船禁枪开关；上游仅检查 `Boat#getPaddleState`，本实现补充 `entity.zza < 0` 以覆盖原版 `Boat#controlBoat` 不反映在桨状态中的后退划桨。
- **实现方式**：新增 Mixin 0 个；在 `core/feature/disarm/DisarmManager#getStatus` 中合并划船判定，复用 F04 缴械门控 Mixin 16 个（`client/mixin/feature/disarm/LocalShooter{Aim,Bolt,Inspect,Melee,Reload,SwitchFireMode,Zoom}Mixin` 7 个、`core/mixin/feature/disarm/LivingShooter{Aim,Bolt,Melee,Prone,Refit,Reload,Shoot,SwitchFireMode,Zoom}Mixin` 9 个，另依赖其共用访问器 `LocalShooterAspectAccessor` / `LivingShooterAspectAccessor`，均与 F04 共用）；CGC API：无（仅用原版 `Entity#getControlledVehicle`、`Boat#getPaddleState`、`LivingEntity#zza`；F07 卸弹经 `DisarmManager` 也被自动拦截）。

### 7. 趴下移动时禁用射击（Disable While Moving Prone）
- **配置项**：`gameplay.handling.disableWhileMovingProne`（默认 `false`）
- **TaCZ 缺失开关**：CGC/TaCZ 在趴下（CGC Prone）且移动时仍可射击，`LocalShooterShoot#_shouldForceDisableShoot` 与 `LivingShooterShoot#isIllegalShootState` 均无对应限制；上游使用 `isVisuallyCrawling()` + 移动输入，CGC 适配为 forced pose `LivingShooterProne.PRONE_POSE` + `ClientInputUtils.Key.moving`，并因服务端无移动输入而新增状态同步。
- **实现方式**：Mixin 3 个（`client/mixin/feature/handling/movingprone/LocalShooterShootMixin`、`core/mixin/feature/handling/movingprone/LivingShooterShootMixin`、`core/mixin/feature/handling/movingprone/ServerPlayerMovingProneStateMixin`）；另共用访问器 `client/mixin/accessor/LocalShooterAspectAccessor`；CGC API：`ClientInputUtils.Key.moving`、`LivingShooterProne.PRONE_POSE` / `ServerPlayer#getForcedPose`、`IMessage` / `SendUtils` 经既有 CGC 通道发送 `C2SMessageMovingProneState`（共用 `NetworkHandlerAccessor` 网络基础设施）。

### 8. 冒险模式禁用改装（Disable Refit on Adventure）
- **配置项**：`gameplay.handling.disableRefitOnAdventure`（默认 `false`）
- **TaCZ 缺失开关**：CGC/TaCZ 在冒险模式仍允许打开改装界面与改装配件（`LocalShooterRefit#_shouldForceDisableRefit`、`LivingShooterRefit#isIllegalRefitState` 无冒险模式判断），没有开关禁用。
- **实现方式**：Mixin 2 个（`client/mixin/feature/handling/refit/LocalShooterRefitAdventureMixin`、`core/mixin/feature/handling/refit/LivingShooterRefitAdventureMixin`，分别按 `MultiPlayerGameMode#getPlayerMode` 与 `ServerPlayer#gameMode` 返回禁用）；CGC API：无（仅原版游戏模式 API）。

### 9. 真实化散布（Realistic Inaccuracy）
- **配置项**：`gameplay.behaviour.realisticInaccuracy`（默认 `false`）
- **TaCZ 缺失开关**：CGC/TaCZ 的一次散布计算只按单一 `ShootState` 选取一种散布值（CGC `_DefaultGunFire#_getGunFireContext` 在 `AIM`/`SNEAK`/`PRONE`/`OTHER_INACCURACY` 中取其一），无法同时叠加移动、潜行、趴姿、满瞄准与倾斜状态，也没有对应开关。
- **实现方式**：Mixin 1 个（`core/mixin/feature/behaviour/inaccuracy/DefaultGunFireInaccuracyMixin`，与 F40 共用；在 `_getGunFireContext` 返回后重算 `context.inaccuracy` 并保留 `_HeatData` 过热倍率）；CGC API：`ILivingShooter#cgc$getGunModifierCache`、`IOtherInaccuracyModifier` / `ISneakInaccuracyModifier` / `IProneInaccuracyModifier` / `IAimInaccuracyModifier`、`_InaccuracyData`、`IEntityHitboxHistoryGetter#cgc$getHistoryVelocity`、同步瞄准进度 `ILivingShooter#cgc$getSynAimingProgress`。

### 10. 倾斜机制重做（Tilt Rework）
- **配置项**：`gameplay.behaviour.tiltRework`（默认 `false`）；需绑定 F09 的倾斜枪械键（默认未绑定）才能手动触发倾斜
- **TaCZ 缺失开关**：CGC/TaCZ 的倾斜由蹲伏自动触发（`GunAnimStateContext#shouldTilting()` / `shouldSlide()` 读取 `isCrouching()`、`RenderConfig.DISABLE_GUN_TILTING`、`GunData#getEnableTilting`），没有“禁用蹲伏自动倾斜、改为按键触发”的开关，也没有服务端倾斜状态同步与倾斜散布档位。
- **实现方式**：Mixin 3 个（`client/mixin/feature/keyactions/tiltgun/GunAnimStateContextMixin`（与 F09 倾斜键共用，开启后移除蹲伏触发）、`core/mixin/feature/behaviour/inaccuracy/DefaultGunFireInaccuracyMixin`（与 F39 共用，倾斜时按潜行档位计算）、`core/mixin/feature/behaviour/tiltrework/ServerPlayerTiltStateMixin`（保存同步状态））；CGC API：`IMessage` / `SendUtils` 经既有 CGC 通道发送 `C2SMessageTiltState`（共用 `NetworkHandlerAccessor`）、`GunAnimStateContext`、`RenderConfig.DISABLE_GUN_TILTING`、`GunData#getEnableTilting`、`ClientResourceApi`、`IGunGetter`。

### 11. 弹匣式换弹（Magazine-Style Reloading）
- **配置项**：`gameplay.behaviour.magazineStyleReloading`（默认 `false`）；`gameplay.behaviour.magazineStyleReloadingExclusions`（默认 `tacz:m870`、`tacz:db_short`、`tacz:db_long`）
- **TaCZ 缺失开关**：CGC/TaCZ 默认保留弹匣余弹（战术换弹，只补差额），`IGun#startReload` 后按 `getMagAmmoCount` 计算补弹；没有“换弹时丢弃旧弹匣余弹、按满弹匣消耗备弹”的开关或枪械排除列表。
- **实现方式**：Mixin 1 个（`core/mixin/feature/behaviour/magazine/LivingShooterReloadMagazineMixin`，重定向 `LivingShooterReload#reload` 中 `IGun#startReload`，成功后清空弹匣余弹）；CGC API：`IGun#startReload` / `getGunLocation` / `getMagAmmoCount` / `setMagAmmoCount`、`ResourceApi.getGunIndexInstance`、`GunData#getReloadData`、`_ReloadData#getAmmoFeedType`（仅 `AmmoFeedType.MAGAZINE`）。

### 12. 消音器隐藏死亡消息（Suppressors Hide Death Messages）
- **配置项**：`gameplay.behaviour.suppressorsHideDeathMessages`（默认 `false`）
- **TaCZ 缺失开关**：CGC/TaCZ 被消音/静音枪射物击杀时仍会广播玩家聊天死亡消息、并向可驯服动物主人发送死亡消息，没有关闭消音击杀死亡消息的开关；CGC 没有 TaCZ 的 `SilenceModifier` 与 `EntityKineticBullet`，需在开火链路补充消音标记。
- **实现方式**：Mixin 4 个（`core/mixin/feature/behaviour/suppressors/DefaultGunFireSilencedMixin`、`GunProjectileSilencedMixin`、`ServerPlayerDeathMessageMixin`、`TamableAnimalDeathMessageMixin`）；CGC API：无公开事件，`DefaultGunFireSilencedMixin` 读取 CGC 开火上下文内部字段 `context.silenceSound` 并重定向 `GunProjectile#create` 写入标记，死亡消息侧重定向 `PlayerList` / `TamableAnimal` 原版发送调用。

### 13. 枪弹保护附魔（Bullet Protection）
- **配置项**：`gameplay.behaviour.bulletProtection`（默认 `false`）
- **TaCZ 缺失开关**：CGC/TaCZ 枪弹伤害类型不在原版 `minecraft:is_projectile` 标签中（CGC `ModDamageTypes.BULLET_DAMAGE` 聚合 `customgun:bullet` / `piercer` / `breaker` / `overrider`），原版弹射物保护附魔不减免枪弹伤害，也没有开关让该附魔对枪弹生效。
- **实现方式**：Mixin 1 个（`core/mixin/feature/behaviour/bulletprotection/ProtectionEnchantmentMixin`，重定向 `ProtectionEnchantment#getDamageProtection` 的原版 `IS_PROJECTILE` 判定，开启时把 `BULLET_DAMAGE` 视作弹射物伤害）；CGC API：读取 CGC `ModDamageTypes.BULLET_DAMAGE` 标签常量，无事件。

### 14. 末影人躲避子弹（Endermen Evade Bullets）
- **配置项**：`gameplay.behaviour.endermenEvadeBullets`（默认 `false`）
- **TaCZ 缺失开关**：上游 TaCZ 默认在子弹伤害源上对末影人改用魔法伤害（`EntityKineticBullet.USE_MAGIC_DAMAGE_ON`），使末影人不触发瞬移躲避；CGC 无该魔法伤害特判，但 `BULLET_DAMAGE` 未加入 `is_projectile` 标签，`EnderMan#hurt` 仍不会躲避，TaCZ 缺少让末影人按原版弹射物规则躲避的开关。
- **实现方式**：Mixin 1 个（`core/mixin/feature/behaviour/endermen/EndermanEvadeBulletsMixin`，重定向 `EnderMan#hurt` 的 `DamageSource#is(TagKey)`，开启时把 `BULLET_DAMAGE` 视作弹射物伤害；上游 `EntityKineticBulletMixin` 在 CGC 无对应目标，未移植）；CGC API：读取 CGC `ModDamageTypes.BULLET_DAMAGE` 标签常量，无事件。

### 15. 无限弹药底部弹匣（Infinite Ammo Disables Consumption）
- **配置项**：`gameplay.behaviour.infiniteAmmoDisablesConsumption`（默认 `false`）
- **TaCZ 缺失开关**：CGC/TaCZ 中创造/全能无限供弹弹药盒只提供备弹，弹匣仍消耗子弹且需换弹；CGC 对应 `IAmmoBox#hasInfiniteFeed` / `isAlmightyAmmo` 与 `LivingShooterAmmoCheck#bypassGunFireConsumption`，没有“有匹配无限弹药盒时射击不消耗弹药”的开关。
- **实现方式**：Mixin 1 个（`core/mixin/feature/behaviour/infiniteammo/LivingShooterAmmoCheckInfiniteAmmoMixin`，`HEAD` 注入 `bypassGunFireConsumption`）；另共用访问器 `core/mixin/accessor/LivingShooterAspectAccessor`；CGC API：`CustomGun.getCapabilityProvider().getItemHandler`、`IAmmoBoxGetter`、`IAmmoBox#hasInfiniteFeed`、`IGunGetter`、`IGun#isMatchedAmmo` / `getGunLocation`。

### 16. 动态俯仰限制（Dynamic Pitch Limit）
- **配置项**：`gameplay.crawl.dynamicPitchLimit`（默认 `false`）
- **TaCZ 缺失开关**：CGC/TaCZ 趴姿/爬行俯仰限制是固定上限（CGC `SyncConfig.ENABLE_PRONE_PITCH_LIMIT` / `MAX_PRONE_PITCH` / `MIN_PRONE_PITCH`，`LivingShooterShoot#isIllegalShootState` 双端校验），TaCZ 没有按前方方块碰撞动态收紧仰角上限的开关；上游直接对 0~1.5 格距离调用 `Math.acos` 还有定义域/弧度/取 `max` 问题，本适配已修正为夹取距离、转角度并与固定上限取 `min`。
- **实现方式**：Mixin 2 个（`client/mixin/feature/crawl/dynamicpitchlimit/EntityTurnPitchLimitMixin`（`Entity#turn` 调整 `LocalPlayer` 俯仰增量）、`core/mixin/feature/crawl/dynamicpitchlimit/LivingShooterShootPitchLimitMixin`（`isIllegalShootState` 服务端/双端校验））；CGC API：`LivingShooterProne#isPronePitchLimited`、`SyncConfig.getMaxPronePitch` / `MAX_PRONE_PITCH` / `MIN_PRONE_PITCH`、`LivingShooterAspect.PRONE_PITCH_UPPER_TOLERANCE` / `LOWER_TOLERANCE`，方块射线为原版 `ClipContext`。

### 17. 强制第一人称射击音（Force First-Person Shooting Sound）
- **配置项**：`audioAndVisuals.audio.forceFirstPersonShootingSound`（默认 `false`）
- **TaCZ 缺失开关**：其他玩家开枪时 CGC/TaCZ 固定播放第三人称射击音 `SHOOT_3P_SOUND` / `SILENCE_3P_SOUND`（`_DefaultGunFire` 经 `SoundManager#sendSoundToNearby` 发送，`_S2CMessageResourceSound#playSound` 按 `GunSoundType` 取音效），没有改用第一人称射击音的开关。
- **实现方式**：Mixin 1 个（`client/mixin/feature/audio/forcefirstperson/S2CMessageResourceSoundMixin`，重定向 `_S2CMessageResourceSound#playSound` 的 `GunSoundType.fromString`，把 3P 类型映射为 `SHOOT_SOUND` / `SILENCE_SOUND`）；CGC API：读取/映射 `GunSoundType` 常量，无事件。

### 18. 强制默认命中与击杀音效（Force Default Hit and Kill Sounds）
- **配置项**：`audioAndVisuals.audio.forceDefaultHitAndKillSounds`（默认 `false`）
- **TaCZ 缺失开关**：CGC/TaCZ 命中/爆头/击杀使用枪械显示资源中的自定义反馈音效（`GunDisplayInstance#getGunSound`），TaCZ 没有强制改用默认 `tacz:flesh_hit` / `tacz:head_hit` / `tacz:kill` 的开关（CGC 的 `GunDisplayInstance` 也不再自动补默认值）。
- **实现方式**：Mixin 1 个（`client/mixin/feature/audio/hitandkill/LocalHitHandlerMixin`，与 F52 共用；重定向 `_LocalHitHandler#onProjectileHitEntityFinish` / `onProjectileKillEntity` 的 `getGunSound`，开启时返回默认资源位置）；CGC API：`CustomGun.getMcRegistry().createResourceLocation`、`_LocalHitHandler`、`GunSoundType`，无事件。

### 19. 抑制命中 / 爆头 / 击杀音效（Suppress Hit / Headshot / Kill Sounds）
- **配置项**：`audioAndVisuals.audio.suppressHeadshotSounds`、`suppressHitSounds`、`suppressKillSounds`（默认均 `false`）
- **TaCZ 缺失开关**：CGC/TaCZ 命中、爆头、击杀时由 `_LocalHitHandler` 固定播放对应反馈音效，TaCZ 没有分别关闭这三类音效的开关（且关闭音效不应影响命中/击杀标记）。
- **实现方式**：Mixin 1 个（`client/mixin/feature/audio/hitandkill/LocalHitHandlerMixin`，与 F51 共用；对应开关开启时让 `getGunSound` 返回 `null` 并跳过 `SoundPlayManager#playGunSound`，同时用 `SoundBroadcastGuard` 避免 F49 广播）；CGC API：`_LocalHitHandler`、`GunSoundType`、`SoundPlayManager`，无事件。

### 20. 换弹时停止瞄准（Stop Aiming While Reloading）
- **配置项**：`audioAndVisuals.visuals.stopAimingWhileReloading`（默认 `false`）
- **TaCZ 缺失开关**：CGC/TaCZ 换弹期间不会强制退出瞄准（上游仅在枪械数据中提供 `isForceAimExitOnReload` 这一逐枪字段，CGC `GunData` 无该字段），TaCZ 缺少全局开关让换弹期间退出并禁止瞄准。
- **实现方式**：Mixin 1 个（`client/mixin/feature/visual/stopaiming/LocalShooterAimMixin`，与 F54 共用；在 `aim` / `_aimProgressCalculate` 阻止瞄准并在 `tickAimingProgress` 中调用 `aim(false)` 退出瞄准，换弹结束前 500ms 提前恢复）；另共用访问器 `LocalShooterAspectAccessor`、`LocalShooterPropertyAccessor`；CGC API：`ILivingShooterGetter.cgc$fromLivingEntity(player).cgc$getSynReloadState()`、`ReloadState#getStateType().isReloading()` / `getCountDown()`、`LocalShooterReload.RELOAD_STATE`。

### 21. 拉栓时停止瞄准（Stop Aiming While Bolting）
- **配置项**：`audioAndVisuals.visuals.stopAimingWhileBolting`（默认 `false`）
- **TaCZ 缺失开关**：CGC/TaCZ 拉栓期间不会强制退出瞄准（上游仅有逐枪数据 `isForceAimExitOnBolt`，CGC 无该字段），TaCZ 缺少全局开关让拉栓期间退出并禁止瞄准。
- **实现方式**：Mixin 1 个（`client/mixin/feature/visual/stopaiming/LocalShooterAimMixin`，与 F53 共用同一 Mixin）；另共用访问器 `LocalShooterAspectAccessor`、`LocalShooterPropertyAccessor`；CGC API：`LocalShooterProperty#isBolting`、`ILivingShooterGetter.cgc$fromLivingEntity(player).cgc$getSynIsBolting()`。

### 22. 更平滑的爬行动画（Smoother Crawl Animation）
- **配置项**：`audioAndVisuals.visuals.smootherCrawlAnimation`（默认 `true`）
- **TaCZ 缺失开关**：进入/退出爬行或游泳姿态时姿态立即切换而 `swimAmount` 需约 11 tick 渐变，原版 `PlayerRenderer#setupRotations` 仅在 `isVisuallySwimming()` 为真时执行位移植，导致过渡瞬间位移植跳变；TaCZ 没有平滑该过渡的开关。CGC 中 CGC Prone 与原版游泳共用 `Pose.SWIMMING`，因此该 Mixin 作用于所有玩家的游泳/趴下过渡（含非枪械游泳）。
- **实现方式**：Mixin 1 个（`client/mixin/feature/visual/smoothercrawlanimation/PlayerRendererMixin`，重定向 `isVisuallySwimming`、记录 `Mth.lerp` 的 `swimAmount` 并修改 `PoseStack#translate` 的 Y/Z 参数）；CGC API：无（仅原版渲染类与配置读取）。

### 23. 取消检视（Cancel Inspection）
- **配置项**：`audioAndVisuals.visuals.cancelInspection`（默认 `true`）
- **TaCZ 缺失开关**：CGC/TaCZ 检视动画无法通过再次按检视键取消（上游 `LocalPlayerInspect#_doInspect` 只触发检视、等待自然结束），TaCZ 缺少取消检视的开关与对应动作；CGC 对应 `LocalShooterInspect#_doInspect` 与 Lua 状态机的 `inspect_retreat` 入口。
- **实现方式**：Mixin 2 个（`client/mixin/feature/visual/inspect/LocalShooterInspectMixin`、`client/mixin/accessor/AnimControllerAccessor`（仅本功能使用，读取 `AnimController#currentRunners` 并移除仍在播放的 `inspect*` 动画））；另共用访问器 `LocalShooterAspectAccessor`；CGC API：`ClientResourceApi.getGunDisplayInstance`、`GunDisplayInstance#getAnimStateMachine`、`LuaAnimStateMachine#trigger("inspect_retreat")`、`GunAnimStateContext#setShouldHideCrossHair`、`SoundPlayManager#get().stopMainTrackSound()`、`AnimController#removeAnimation`。

### 24. 隐藏命中标记（Hide Hit Markers）
- **配置项**：`audioAndVisuals.visuals.hideHitMarkers`（默认 `false`）
- **TaCZ 缺失开关**：TaCZ 通过 `RenderCrosshairEvent#renderHitMarker` 显示命中/爆头/击杀标记，没有隐藏开关；CGC 对应 `_LocalHitHandler` 将命中/爆头/击杀时间戳写入 `OverlayStateAccessor`。当前 CGC `core1.20.1` 尚无消费这些时间戳的命中标记渲染器，因此本实现目前只拦截时间戳写入、游戏内暂无可见效果（前向兼容）。
- **实现方式**：Mixin 1 个（`client/mixin/feature/visual/hidehitmarkers/LocalHitHandlerHideMarkersMixin`，重定向 `_LocalHitHandler#onProjectileHitEntityFinish` / `onProjectileKillEntity` 中的 `setHitTimestamp` / `setHeadshotTimestamp` / `setKillTimestamp`）；CGC API：`OverlayStateAccessor`、`_LocalHitHandler`，无事件。

## 备注：尚未实现 / 不适用的修复项（非活跃条目）

- F20 第三人称持枪渲染修复：阻塞，目标为 TaCZ 专属 `ItemInHandLayerMixin` 与渲染类，CGC 渲染体系不同。
- F21 配件兼容性检查修复：CGC `GunDataAccessor#canInstallAttachment` 已内置槽位类型校验，受影响的提示框/工作台/JEI 入口在 CGC 不存在，无需迁移。
- F23 枪械工作台界面崩溃修复：CGC `GunSmithTableScreen` / `GunSmithTableMenu` 为空占位，不存在 `selectedRecipeList` / `mouseScrolled` 崩溃路径，不适用。
- F24 射击动画抖动修复：阻塞，CGC `PlayerAnimatorCompat` 为空骨架，无 TaCZ `AnimationManager` 对应目标。
- F25 爬行冷却修复：上游 TaCZ Tweaks V3 已移除该功能与配置。
- F30 / F31 冲刺时射击 / 换弹：CGC 原生已有 `SyncConfig.ENABLE_SPRINT_WHILE_SHOOTING` / `ENABLE_SPRINT_WHILE_RELOADING`（本模组仅将其作为 F03 自定义属性默认值来源）。
- 其余阻塞项（F11–F13、F15–F19、F27、F29、F47、F55、F60–F68）未实现，不列入本清单。
