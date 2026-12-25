# TODO

CGC Mixin Tweaks（上游基线：TaCZ Tweaks `v3` 分支 `3.0.0-alpha.12`）功能统计与 CGC 接入评估。

状态说明：

- **⚠️ 待办**：尚未在 CGC Mixin Tweaks 实现；CGC 侧具备对应结构，可通过 CGC 公开 API/事件或 Mixin CGC 内部实现接入。简述末尾标注“部分可接入”者，表示仅部分环节可直接接入，其余需按 CGC 自身结构另做处理。
- **✅ 已完成**：已在本仓库实现。
- **✅ CGC 已内置**：CGC 本体已提供等价功能，无需迁移。
- **❌ 阻塞**：不能直接接到 CGC，已在文档中留下说明，暂不研究适配方式。
- **❌ 不适用**：不属于 CGC 迁移范围（上游 V3 已移除，或仅服务于 TaCZ 原版/Crawl 体系）。

每个功能的详细说明、源码位置与接入判断见 `docs/todo/` 下对应文档。

各分支的处理记录、待测试项、测试状态与 PR 进度见 `docs/branchs/`（文件名对应分支名，如 [feature/status-effects-and-command](docs/branchs/feature/status-effects-and-command.md)）。

## 基础设施

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F01 | [配置系统（YACL / JSON / 服务端同步 / 迁移）](docs/todo/config-system.md) | ✅ 已完成 | JSON 持久化 `config/cgcmtweaks.json`（`version=1` + V2 旧键名迁移）、同步框架（登录下发、权限 2 客户端提交、断线恢复本地）、客户端指令 `/cgcmtweaks config get\|set`；YACL 图形界面因不引入依赖未实现 |
| F02 | [网络消息与同步框架](docs/todo/network-messages.md) | ✅ 已完成 | 配置同步已实现（C2S ID 69 / S2C ID 70）；第一人称枪声广播由 F49 覆盖；滑铲状态、airspace 音效、声音物理提示阻塞于 F47 / F63 / F68 |
| F03 | [自定义属性系统](docs/todo/attributes.md) | ✅ 已完成 | 注册 `cgcmtweaks:stats.damage`、4 个能力属性与 2 个操作属性；能力属性门控持枪/射击/换弹/改装，操作属性控制冲刺射击/冲刺换弹（配置 `gameplay.handling.shootWhileSprinting` / `reloadWhileSprinting` 为默认来源），伤害属性随修饰缓存更新并缩放子弹伤害，工具提示显示伤害与布尔属性专用格式 |

## 状态效果与指令

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F04 | [缴械效果（Disarm）](docs/todo/effect-disarm.md) | ✅ 已完成 | 状态效果：禁用持枪、射击、换弹等枪械操作 |
| F05 | [无尽弹药效果（Endless Ammo）](docs/todo/effect-endless-ammo.md) | ✅ 已完成 | 状态效果：消耗型弹药 / 弹匣换弹不扣除物品 |
| F06 | [指令 `/cgcmtweaks refill_ammo`](docs/todo/command-refill-ammo.md) | ✅ 已完成 | 补满目标玩家枪械弹药 |

## 按键动作

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F07 | [卸弹（Unload）](docs/todo/key-unload.md) | ✅ 已完成 | 配置 `keyActions.unload.enabled` / `unloadRoundInChamber`（默认开启），新增卸弹按键（默认未绑定），客户端 C2S 请求 + 服务端复用 CGC `IGun#unloadAmmo` 退弹并处理膛内弹（无卸弹动画/音效） |
| F08 | [降低灵敏度（Reduce Sensitivity）](docs/todo/key-reduce-sensitivity.md) | ✅ 已完成 | 配置 `keyActions.reduceSensitivity.*`（`HOLD`/`TOGGLE`、倍率、瞄准时禁用），在 `Entity#turn` 上叠加鼠标灵敏度缩放并读取同步瞄准进度 |
| F09 | [倾斜枪械（Tilt Gun）](docs/todo/key-tilt-gun.md) | ✅ 已完成 | 配置 `keyActions.tiltGun.*`（`HOLD`/`TOGGLE`、取消冲刺、降低灵敏度），映射到 CGC Lua 上下文 `shouldTilting()`（`shouldSlide()` 委托）；无服务端倾斜状态同步 |

## 模组兼容

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F10 | [强制禁用 Crawl](docs/todo/compat-force-disable-crawl.md) | ❌ 不适用 | 关闭 TaCZ Crawl 相关兼容行为；CGC 使用原生 Prone 体系与对应配置 |
| F11 | [FirstAid 兼容](docs/todo/compat-firstaid.md) | ❌ 阻塞 | 按身体部位伤害 / 护甲与枪械伤害联动 |
| F12 | [Legendary Survival Overhaul 兼容](docs/todo/compat-lso.md) | ❌ 阻塞 | 水分、体温等生存状态与枪械操作联动 |
| F13 | [Apothic Attributes 兼容](docs/todo/compat-apothic-attributes.md) | ❌ 阻塞 | 将枪械属性接入 Apothic Attributes |
| F14 | [Cuffed 兼容](docs/todo/compat-cuffed.md) | ✅ 已完成 | 配置 `general.compatibility.cuffedCompat`（默认开启），反射可选调用 Cuffed API 并入 `DisarmManager.getStatus` 禁枪判定；未安装或版本不符时降级熔断 |
| F15 | [Valkyrien Skies 兼容](docs/todo/compat-valkyrien-skies.md) | ❌ 阻塞 | 载具世界内射线 / 物理坐标处理 |
| F16 | [Sable / Create Aeronautics 兼容](docs/todo/compat-sable.md) | ❌ 阻塞 | 子世界射线、爆炸与物理兼容 |
| F17 | [Immersive Vehicles (MTS) 兼容](docs/todo/compat-mts.md) | ❌ 阻塞 | 枪击载具部件时的伤害修正 |
| F18 | [Pillagers Gun 兼容](docs/todo/compat-pillagers-gun.md) | ❌ 阻塞 | 掠夺者枪械与 TaCZ 枪械互操作 |
| F19 | [LRTactical 兼容](docs/todo/compat-lrtactical.md) | ❌ 阻塞 | LRTactical 武器与 TaCZ 枪械互操作 |

## 修复

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F20 | [第三人称持枪渲染修复](docs/todo/fix-third-person-gun-rendering.md) | ❌ 阻塞 | 第三人称枪械 / 手臂渲染纠正 |
| F21 | [配件兼容性检查修复](docs/todo/fix-attachment-compatibility-check.md) | ✅ CGC 已内置 | CGC `canInstallAttachment` 已同时校验槽位类型与安装关系；提示框可用枪械列表 / 工作台筛选 / JEI 在 CGC 中均无实现 |
| F22 | [禁用子弹剔除（Disable Bullet Culling）](docs/todo/fix-disable-bullet-culling.md) | ✅ 已完成 | 配置 `general.fixes.disableBulletCulling`（默认开启），混入 `GunProjectileRenderer#shouldRender` 跳过视锥剔除 |
| F23 | [枪械工作台界面崩溃修复](docs/todo/fix-gun-smith-table-crash.md) | ❌ 不适用 | CGC 工作台界面已拆出（`GunSmithTableScreen` 为空占位），不存在 `selectedRecipeList` / `mouseScrolled` 崩溃路径 |
| F24 | [射击动画抖动修复](docs/todo/fix-jittery-shooting-animation.md) | ❌ 阻塞 | 修复第一人称射击动画抖动（依赖 PlayerAnimator） |
| F25 | [爬行冷却修复（遗留）](docs/todo/legacy-crawl-cooldown-fix.md) | ❌ 不适用 | 上游 V3 已无对应配置与代码 |

## 杂项

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F26 | [动态配件槽（Dynamic Attachment Slots）](docs/todo/misc-dynamic-attachment-slots.md) | ✅ 已完成 | 配置 `general.miscellaneous.dynamicAttachmentSlots`（默认关闭），改装界面隐藏枪械未允许类别的配件槽按钮，保留槽位坐标占位以对齐背包配件列表 |
| F27 | [RPS 显示（RPM → RPS）](docs/todo/misc-rps.md) | ❌ 阻塞 | CGC `core1.20.1` 未实现枪械基础信息 / 属性面板（`GunBaseInfoPart` 为空扩展挂点、`RpmModifier` 仅参与数值修正），无射速显示数值与 `%rpm` 文本可替换；不新增配置与代码 |
| F28 | [始终按手持物品过滤（遗留）](docs/todo/legacy-always-filter-by-item-in-hand.md) | ❌ 不适用 | 旧版工作台过滤项；上游 V3 已移除，CGC 已有 `AUTO_SELECT_GUN_SMITH_TABLE_FILTER` |
| F29 | [调试日志开关](docs/todo/debug-logging.md) | ❌ 阻塞 | 旧版数据包各管理器的调试日志开关，依附缺失的数据包系统 |

## Gameplay Handling

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F30 | [冲刺时射击](docs/todo/handling-shoot-while-sprinting.md) | ✅ CGC 已内置 | 对应 `SyncConfig.ENABLE_SPRINT_WHILE_SHOOTING`（默认 true） |
| F31 | [冲刺时换弹](docs/todo/handling-reload-while-sprinting.md) | ✅ CGC 已内置 | CGC 已有对应配置（上游默认 true，CGC 默认 false） |
| F32 | [换弹打断射击](docs/todo/handling-reload-interrupts-shooting.md) | ✅ 已完成 | 换弹开始时中断射击流程 |
| F33 | [切换开火模式打断射击](docs/todo/handling-fire-select-interrupts-shooting.md) | ✅ 已完成 | 切换开火模式时中断射击流程 |
| F34 | [手动拉栓（Manual Bolting）](docs/todo/handling-manual-bolting.md) | ✅ 已完成 | 配置 `gameplay.handling.manualBolting`（`DISABLED`/`ENABLED`/`ENABLED_KEY_ONLY`，默认 `DISABLED`）与默认未绑定的拉栓键；仅作用于 `manual_action` 枪械，禁用/限制自动拉栓，`ENABLED` 可经开火或换弹手动拉栓，`ENABLED_KEY_ONLY` 仅拉栓键可拉栓 |
| F35 | [水下禁用枪械](docs/todo/handling-disable-underwater.md) | ✅ 已完成 | 水下禁止射击 |
| F36 | [划船时禁用枪械](docs/todo/handling-disable-while-rowing.md) | ✅ 已完成 | 乘船划桨时禁用枪械操作 |
| F37 | [趴下移动时禁用射击](docs/todo/handling-disable-while-moving-prone.md) | ✅ 已完成 | 配置 `gameplay.handling.disableWhileMovingProne`（默认关闭）；CGC 趴姿下移动时客户端拦截射击，并经 C2S 消息同步趴下移动状态到服务端校验 |
| F38 | [冒险模式禁用改装](docs/todo/handling-disable-refit-on-adventure.md) | ✅ 已完成 | 冒险模式禁止枪械改装 |

## Gameplay Behaviour

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F39 | [真实化散布（Realistic Inaccuracy）](docs/todo/behaviour-realistic-inaccuracy.md) | ✅ 已完成 | 配置 `gameplay.behaviour.realisticInaccuracy`（默认关闭），`_DefaultGunFire` 计算后按移动/潜行/趴姿/瞄准/倾斜状态叠加并保留过热倍率；倾斜状态依赖 F40 |
| F40 | [倾斜机制重做（Tilt Rework）](docs/todo/behaviour-tilt-rework.md) | ✅ 已完成 | 配置 `gameplay.behaviour.tiltRework`（默认关闭），关闭蹲伏自动倾斜；倾斜键经 C2S 消息同步服务端，倾斜按潜行档位散布并与 F39 联动 |
| F41 | [弹匣式换弹（Magazine-Style Reloading）](docs/todo/behaviour-magazine-style-reloading.md) | ✅ 已完成 | 配置 `gameplay.behaviour.magazineStyleReloading` / `magazineStyleReloadingExclusions`（默认排除 `tacz:m870`、`tacz:db_short`、`tacz:db_long`），服务端换弹开始时丢弃弹匣余弹（仅 `MAGAZINE` 供弹） |
| F42 | [消音器隐藏死亡消息](docs/todo/behaviour-suppressors-hide-death-messages.md) | ✅ 已完成 | 配置 `gameplay.behaviour.suppressorsHideDeathMessages`（默认关闭），消音/静音枪射物击杀抑制玩家聊天死亡消息与可驯服动物主人消息，保留个人死亡界面 |
| F43 | [枪弹保护附魔（Bullet Protection）](docs/todo/behaviour-bullet-protection.md) | ✅ 已完成 | 配置 `gameplay.behaviour.bulletProtection`（默认关闭），弹射物保护附魔将 `ModDamageTypes.BULLET_DAMAGE` 视作弹射物伤害（仅 `ProtectionEnchantment.Type.PROJECTILE`；无视无敌的 `breaker`/`overrider` 仍不减免） |
| F44 | [末影人躲避子弹](docs/todo/behaviour-endermen-evade-bullets.md) | ✅ 已完成 | 配置 `gameplay.behaviour.endermenEvadeBullets`（默认关闭），`EnderMan#hurt` 将 `BULLET_DAMAGE` 视作弹射物伤害触发瞬移；CGC 无对末影人改用魔法伤害的逻辑，枪射物侧无需修改 |
| F45 | [无限弹药底部弹匣](docs/todo/behaviour-infinite-ammo-disables-consumption.md) | ✅ 已完成 | 配置 `gameplay.behaviour.infiniteAmmoDisablesConsumption`（默认关闭），背包存在匹配主手枪械的无限供弹弹药盒（`hasInfiniteFeed`）时 `LivingShooterAmmoCheck#bypassGunFireConsumption` 返回 `true`，射击不消耗弹药（弹匣为空仍需先换弹一次） |

## Crawl / Slide

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F46 | [动态俯仰限制（Dynamic Pitch Limit）](docs/todo/crawl-dynamic-pitch-limit.md) | ✅ 已完成 | 配置 `gameplay.crawl.dynamicPitchLimit`（默认关闭），CGC 趴姿俯仰限制生效时沿视线 1.5 格射线检测方块并动态收紧仰角上限；客户端 `Entity#turn` 夹取 + 双端 `LivingShooterShoot#isIllegalShootState` 校验（上游 acos 单位/定义域问题已修正为角度换算并与固定上限取较严值） |
| F47 | [同步滑铲状态（Synced Slide）](docs/todo/synced-slide.md) | ❌ 阻塞 | 同步玩家滑铲状态供其他端与逻辑使用 |

## Audio and Visuals

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F48 | [声音系统：混为单声道（Mix to Mono）](docs/todo/audio-mix-to-mono.md) | ✅ 已完成 | 配置 `audioAndVisuals.system.mixToMono`（默认开启），混入 `SoundBufferLibrary` 将 CGC 枪包资源声音的立体声 PCM 左右声道平均混为单声道 |
| F49 | [广播第一人称枪声](docs/todo/audio-broadcast-first-person-gun-sounds.md) | ✅ 已完成 | 配置 `audioAndVisuals.audio.broadcastFirstPersonGunSounds`（默认关闭），复用 CGC 网络通道注册 C2S/S2C 声音消息向附近玩家广播本地第一人称动作音效 |
| F50 | [强制第一人称射击音](docs/todo/audio-force-first-person-shooting-sound.md) | ✅ 已完成 | 配置 `audioAndVisuals.audio.forceFirstPersonShootingSound`（默认关闭），远程枪声消息将 3P 射击音映射为 1P 射击音 |
| F51 | [强制默认命中与击杀音效](docs/todo/audio-force-default-hit-and-kill-sounds.md) | ✅ 已完成 | 配置 `audioAndVisuals.audio.forceDefaultHitAndKillSounds`（默认关闭），命中/爆头/击杀改用默认 `tacz:head_hit`/`tacz:flesh_hit`/`tacz:kill` |
| F52 | [抑制命中 / 爆头 / 击杀音效](docs/todo/audio-suppress-hit-sounds.md) | ✅ 已完成 | 配置 `audioAndVisuals.audio.suppressHeadshotSounds` / `suppressHitSounds` / `suppressKillSounds`（默认关闭），分别跳过对应反馈音效 |
| F53 | [换弹时停止瞄准](docs/todo/visual-stop-aiming-while-reloading.md) | ✅ 已完成 | 换弹期间退出 ADS（配置 `audioAndVisuals.visuals.stopAimingWhileReloading`，默认关闭） |
| F54 | [拉栓时停止瞄准](docs/todo/visual-stop-aiming-while-bolting.md) | ✅ 已完成 | 拉栓期间退出 ADS（配置 `audioAndVisuals.visuals.stopAimingWhileBolting`，默认关闭） |
| F55 | [爬行时倾斜枪械](docs/todo/visual-tilt-on-crawl.md) | ❌ 阻塞 | 爬行状态触发枪械倾斜 |
| F56 | [更平滑的爬行动画](docs/todo/visual-smoother-crawl-animation.md) | ✅ 已完成 | 配置 `audioAndVisuals.visuals.smootherCrawlAnimation`（默认开启），复用原版 `PlayerRenderer#setupRotations` 按 `swimAmount` 平滑游泳 / 趴下姿态过渡的位移（作用于所有玩家，含 CGC Prone 与原版游泳） |
| F57 | [取消检视（Cancel Inspection）](docs/todo/visual-cancel-inspection.md) | ✅ 已完成 | 3 秒内再次按检视键取消检视动画（配置 `audioAndVisuals.visuals.cancelInspection`，默认开启） |
| F58 | [隐藏命中标记](docs/todo/visual-hide-hit-markers.md) | ✅ 已完成 | 配置 `audioAndVisuals.visuals.hideHitMarkers`（默认关闭）开启时拦截命中/爆头/击杀时间戳写入；当前 CGC core1.20.1 无命中标记渲染器，启用后暂无可见效果（前向兼容实现） |

## Balancing

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F59 | [全局属性修正器（26 组 addend / multiplier / function）](docs/todo/balancing-modifiers.md) | ✅ 已完成 | 配置 `balancing.<key>.{addend,multiplier,function}`（26 组），对枪械属性全局叠加、乘积与 Lua 函数修正；已知限制见文档（`moveInaccuracy` 仅 F39 生效、容量脚本兼容未覆盖等） |

## DataPack 与枪射物系统

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F60 | [数据包 V3：Bullet Interaction 注册表](docs/todo/datapack-bullet-interactions-v3.md) | ❌ 阻塞 | 已注册数据包注册表但无运行时调用方（上游半成品） |
| F61 | [数据包（旧版）：Bullet Interactions](docs/todo/datapack-legacy-bullet-interactions.md) | ❌ 阻塞 | 子弹命中方块 / 实体的数据驱动交互 |
| F62 | [数据包（旧版）：Bullet Particles](docs/todo/datapack-legacy-bullet-particles.md) | ❌ 阻塞 | 命中时数据驱动粒子效果 |
| F63 | [数据包（旧版）：Bullet Sounds](docs/todo/datapack-legacy-bullet-sounds.md) | ❌ 阻塞 | 命中、空气声等数据驱动音效（含 airspace） |
| F64 | [数据包（旧版）：Melee Interactions](docs/todo/datapack-legacy-melee-interactions.md) | ❌ 阻塞 | 近战命中的数据驱动交互 |
| F65 | [数据包：自定义盾牌交互](docs/todo/datapack-custom-shield.md) | ❌ 阻塞 | 盾牌格挡的自定义结果（伤害 / 击退 / 耐久 / 禁用时长） |
| F66 | [射线追踪改造（Raytracer）](docs/todo/raytracer.md) | ❌ 阻塞 | 接管子弹方块 / 实体射线以逐次处理穿透与交互 |
| F67 | [方块破坏进度（Destroy Progress）](docs/todo/destroy-progress.md) | ❌ 阻塞 | 子弹伤害按进度逐步破坏方块并广播裂纹 |
| F68 | [声音物理评估（Sound Physics）](docs/todo/sound-physics-evaluate.md) | ❌ 阻塞 | 已评估暂缓：依赖缺失的数据包音效 / airspace 触发链路（F63 阻塞），CGC 无 SoundPhysics 接入与评估入口 |
