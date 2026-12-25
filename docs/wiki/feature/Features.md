[English](#English)

# 功能说明
> wiki 版本：`0.0.0`.20

本模组需要与 [Custom Gun Continued](https://github.com/XColorful/Custom-Gun-Continued) 一同安装，且服务端与客户端都需要安装本模组。

## 功能列表

| 编号 | 功能 | 说明 |
| --- | --- | --- |
| F01 | 配置系统（JSON / 迁移 / 同步） | 配置持久化于 `config/cgcmtweaks.json`（`version=1`），支持 TaCZ Tweaks V2 旧键名迁移；登录时下发服务端配置，断线恢复本地配置，权限等级 2 客户端可提交修改服务端配置；不包含 YACL 图形界面，使用客户端指令 `/cgcmtweaks config get\|set` 查看与修改（见[调试指令](https://github.com/XColorful/CGC-Mixin-Tweaks/wiki/Debug-command)） |
| F02 | 网络消息与同步框架 | 复用 CGC 消息通道注册配置同步消息（C2S ID 69 / S2C ID 70）；第一人称枪声广播由 F49 实现；滑铲状态、airspace 音效与声音物理缺失提示分别阻塞于 F47 / F63 / F68 |
| F03 | 自定义属性系统 | 注册 `cgcmtweaks:stats.damage`（枪械伤害属性，随枪械修饰缓存更新并缩放子弹伤害，在枪械工具提示中显示）、能力布尔属性 `capability.enabled` / `capability.shooting` / `capability.reloading` / `capability.refitting` 与操作布尔属性 `handling.shoot_while_sprinting` / `handling.sprint_while_reloading`（0/1 数值，默认值来自配置 `gameplay.handling.shootWhileSprinting` / `reloadWhileSprinting`，可用 `/attribute` 修改） |
| F04 | 缴械效果（Disarm） | 注册状态效果 `cgcmtweaks:disarm`。持有期间服务端与客户端均禁止瞄准/缩放、拉栓、趴下、近战、换弹、切换开火模式、射击、检视、改装与配件装卸；该效果为标记效果，不能通过牛奶等常规方式清除 |
| F05 | 无尽弹药效果（Endless Ammo） | 注册状态效果 `cgcmtweaks:endless_ammo`。持有期间射击不消耗弹药（含枪管与弹匣），换弹不消耗备弹并补满弹匣 |
| F06 | 指令 `/cgcmtweaks refill_ammo` | 权限等级 2，补满目标玩家背包内全部枪械的弹匣与枪管子弹，支持 `[targets]` 多目标选择 |
| F07 | 卸弹（Unload） | 新增“卸弹”按键（默认未绑定，位于控制设置的 CGC 射手分类），按下后卸出主手枪械弹匣弹药，并可选择是否一并处理膛内子弹（配置 `keyActions.unload.enabled` / `keyActions.unload.unloadRoundInChamber`，默认均开启；CGC 无卸弹动画/音效，虚拟备弹/燃料/背包直读供弹按 CGC 既有语义处理） |
| F08 | 降低灵敏度（Reduce Sensitivity） | 新增“降低灵敏度”按键（默认未绑定），主手持枪时按倍率缩放鼠标灵敏度，支持按住/切换与瞄准时随进度恢复（配置 `keyActions.reduceSensitivity.type` / `sensitivityMultiplier` / `disableWhileAiming`；倾斜枪械按键也可同时触发） |
| F09 | 倾斜枪械（Tilt Gun） | 新增“倾斜枪械”按键（默认未绑定），接入 CGC Lua 上下文 `shouldTilting()` / `shouldSlide()` 倾斜判定；可取消并阻止冲刺与联动降低灵敏度（配置 `keyActions.tiltGun.type` / `cancelSprint` / `reduceSensitivity`）；默认仅客户端视觉，开启 F40 时同步倾斜状态供服务端散布计算 |
| F14 | Cuffed 兼容 | 安装 Cuffed 且被束缚禁用物品时，通过反射调用其 API 并入缴械禁枪判定（配置 `general.compatibility.cuffedCompat`，默认开启；未安装或版本不符时安全降级，首次失败记录日志后熔断） |
| F32 | 换弹打断射击 | 允许在射击期间或射击冷却期间开始换弹（配置项 `gameplay.handling.reloadInterruptsShooting`，默认开启） |
| F33 | 切换开火模式打断射击 | 允许在射击期间切换开火模式（配置项 `gameplay.handling.fireSelectInterruptsShooting`，默认开启） |
| F34 | 手动拉栓（Manual Bolting） | 配置 `gameplay.handling.manualBolting`（`DISABLED`/`ENABLED`/`ENABLED_KEY_ONLY`，默认 `DISABLED`），新增“拉栓”按键（默认未绑定）；仅作用于 `manual_action` 拉栓式枪械，禁用或限制自动拉栓：`ENABLED` 可用开火或换弹流程手动拉栓，`ENABLED_KEY_ONLY` 仅拉栓键可拉栓 |
| F35 | 水下禁用枪械 | 眼部浸入水中时禁止射击（配置项 `gameplay.handling.disableUnderwater`，默认关闭） |
| F36 | 划船时禁用枪械 | 乘船前进、转向或后退划桨时禁用射击、换弹、瞄准等枪械操作（配置项 `gameplay.handling.disableWhileRowing`，默认关闭） |
| F37 | 趴下移动时禁用射击（Disable While Moving Prone） | CGC 趴姿下按住移动键移动时禁止射击；客户端拦截并经 C2S 消息同步趴下移动状态到服务端校验（配置项 `gameplay.handling.disableWhileMovingProne`，默认关闭；需双端安装本模组） |
| F38 | 冒险模式禁用改装 | 冒险模式下禁止打开改装界面与进行配件改装（配置项 `gameplay.handling.disableRefitOnAdventure`，默认关闭） |
| F39 | 真实化散布（Realistic Inaccuracy） | 同时按移动、潜行、趴姿、满瞄准与倾斜状态叠加散布（站立值 > 0 时叠乘，为 0 时相加），保留过热倍率（配置项 `gameplay.behaviour.realisticInaccuracy`，默认关闭；倾斜状态依赖 F40） |
| F40 | 倾斜机制重做（Tilt Rework） | 关闭蹲伏自动倾斜，改由倾斜键触发；倾斜状态经 C2S 同步服务端，可按潜行档位计算散布并与 F39 叠加（配置项 `gameplay.behaviour.tiltRework`，默认关闭；需绑定倾斜枪械键） |
| F41 | 弹匣式换弹（Magazine-Style Reloading） | 换弹开始时丢弃弹匣内剩余子弹，按满弹匣消耗备弹（仅 `MAGAZINE` 供弹）；可按枪械 ID 排除（配置项 `gameplay.behaviour.magazineStyleReloading` 默认关闭、`magazineStyleReloadingExclusions` 默认 `tacz:m870`、`tacz:db_short`、`tacz:db_long`） |
| F42 | 消音器隐藏死亡消息（Suppressors Hide Death Messages） | 被消音/静音枪射物击杀的玩家不再广播聊天死亡消息（保留个人死亡界面），可驯服动物不再向主人发送死亡消息；不影响爆炸/间接伤害（配置项 `gameplay.behaviour.suppressorsHideDeathMessages`，默认关闭） |
| F43 | 枪弹保护附魔（Bullet Protection） | 弹射物保护附魔同时减免 CGC 枪弹伤害（`BULLET_DAMAGE` 标签中的 `bullet` / `piercer` 等；无视无敌的 `breaker` / `overrider` 仍不减免）（配置项 `gameplay.behaviour.bulletProtection`，默认关闭） |
| F44 | 末影人躲避子弹（Endermen Evade Bullets） | 末影人将 CGC 枪弹伤害视为弹射物并触发原版瞬移躲避，不结算该次枪弹伤害；不影响原版弹射物与其他伤害（配置项 `gameplay.behaviour.endermenEvadeBullets`，默认关闭） |
| F45 | 无限弹药底部弹匣（Infinite Ammo Disables Consumption） | 背包中存在与主手枪械匹配的无限供弹弹药盒（或全能无限盒）时射击不消耗弹药；空弹匣仍需先换弹一次（配置项 `gameplay.behaviour.infiniteAmmoDisablesConsumption`，默认关闭） |
| F46 | 动态俯仰限制（Dynamic Pitch Limit） | CGC 趴姿俯仰限制生效时，从眼位沿视线向前 1.5 格检测方块，命中后以 `acos(距离)` 换算角度并与固定上限取较严值收紧向上仰角上限；仅收紧不放松，客户端与服务端同步校验（配置项 `gameplay.crawl.dynamicPitchLimit`，默认关闭） |
| F53 | 换弹时停止瞄准 | 换弹期间退出并禁止瞄准，换弹结束前 500ms 可提前恢复（配置项 `audioAndVisuals.visuals.stopAimingWhileReloading`，默认关闭） |
| F54 | 拉栓时停止瞄准 | 拉栓期间退出并禁止瞄准，拉栓结束后恢复（配置项 `audioAndVisuals.visuals.stopAimingWhileBolting`，默认关闭） |
| F57 | 取消检视 | 检视开始后 3 秒内再次按检视键可立即取消检视动画、恢复准星并停止检视音效；不处理 `inspect_retreat` 的自定义 Lua 脚本可能不会退出检视状态机（配置项 `audioAndVisuals.visuals.cancelInspection`，默认开启） |
| F48 | 声音混为单声道 | 将 CGC 枪包资源声音（`cgc_sounds/`、`tacz_sounds/`）的 8/16-bit 立体声解码后左右声道平均混为单声道（配置 `audioAndVisuals.system.mixToMono`，默认开启；修改后需重启或 F3+T 重载音频） |
| F49 | 广播第一人称枪声 | 将本地玩家播放的第一人称动作/动画/切枪/配件/空击等资源声音按声音距离广播给附近其他玩家；射击枪声仍由 CGC 远程枪声广播，不重复广播；需客户端与服务端均安装本模组（配置 `audioAndVisuals.audio.broadcastFirstPersonGunSounds`，默认关闭） |
| F50 | 强制第一人称射击音 | 其他玩家听到的射击音效改用枪械第一人称射击音（`shoot` / `silence`），而非第三人称射击音；枪械需配置对应第一人称音效（配置 `audioAndVisuals.audio.forceFirstPersonShootingSound`，默认关闭） |
| F51 | 强制默认命中与击杀音效 | 命中、爆头、击杀时强制播放默认音效 `tacz:flesh_hit` / `tacz:head_hit` / `tacz:kill`，不使用枪械自定义反馈音；默认音效资源需由枪包提供（配置 `audioAndVisuals.audio.forceDefaultHitAndKillSounds`，默认关闭） |
| F52 | 抑制命中 / 爆头 / 击杀音效 | 可分别关闭爆头、命中、击杀反馈音效，不影响命中/击杀标记（准星反馈）与其他音效；同时开启 F51 时抑制优先（配置 `audioAndVisuals.audio.suppressHeadshotSounds` / `suppressHitSounds` / `suppressKillSounds`，默认均关闭） |
| F58 | 隐藏命中标记 | 开启时拦截命中/爆头/击杀时间戳写入；当前 CGC core1.20.1 无命中标记渲染器，启用后暂无可见效果（配置 `audioAndVisuals.visuals.hideHitMarkers`，默认关闭） |
| F59 | 全局属性修正器（26 组） | 通过 `balancing.<key>.{addend,multiplier,function}` 对 26 项枪械属性做全局加值、倍率与 Lua 函数修正：先按 `(原值 + addend) × multiplier`（倍率下限 0）处理，再执行 Lua 函数（`x` 为处理后值、`r` 为原值、`y` 为结果）；默认不修改原值。`moveInaccuracy` 仅在开启 F39 真实化散布时生效，容量修正未覆盖兼容脚本接口 |
| F26 | 动态配件槽 | 改装界面只显示当前枪械允许类别的配件槽位按钮，隐藏不允许类别的槽位并保留坐标占位以对齐背包配件列表（配置 `general.miscellaneous.dynamicAttachmentSlots`，默认关闭） |
| F56 | 更平滑的爬行动画 | 按 `swimAmount` 平滑玩家游泳 / 趴下姿态过渡中的模型位移植；作用于所有玩家（含 CGC Prone 与原版游泳），关闭后恢复原版行为（配置 `audioAndVisuals.visuals.smootherCrawlAnimation`，默认开启） |
| F22 | 禁用子弹剔除 | 关闭子弹实体的视锥体剔除，避免曳光弹/弹丸在视野边缘或快速移动时消失（配置项 `general.fixes.disableBulletCulling`，默认开启） |

## 配置

配置文件：`config/cgcmtweaks.json`（JSON，`version=1`；服务端配置，登录时下发客户端，客户端断线后恢复本地配置；兼容 TaCZ Tweaks V2 旧键名迁移；旧 `config/cgcmtweaks-server.toml` 不再使用）。

权限等级 2 的客户端可通过 `/cgcmtweaks config set <路径> <值>` 修改服务端配置并广播给所有客户端；未连接服务端时修改本地配置（详见[调试指令](https://github.com/XColorful/CGC-Mixin-Tweaks/wiki/Debug-command)）。

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `gameplay.handling.reloadInterruptsShooting` | `true` | 允许在射击期间或射击冷却期间开始换弹 |
| `gameplay.handling.fireSelectInterruptsShooting` | `true` | 允许在射击期间切换开火模式 |
| `gameplay.handling.disableUnderwater` | `false` | 眼部浸入水中时禁止射击 |
| `gameplay.handling.disableWhileRowing` | `false` | 乘船前进、转向或后退划桨时禁止枪械操作 |
| `gameplay.handling.disableRefitOnAdventure` | `false` | 冒险模式下禁止枪械改装 |
| `gameplay.handling.shootWhileSprinting` | `true` | 冲刺时射击的默认开关（`cgcmtweaks:handling.shoot_while_sprinting` 属性默认来源） |
| `gameplay.handling.reloadWhileSprinting` | `true` | 换弹时冲刺的默认开关（`cgcmtweaks:handling.sprint_while_reloading` 属性默认来源） |
| `gameplay.handling.manualBolting` | `DISABLED` | 手动拉栓模式（`DISABLED` 原版自动 / `ENABLED` 禁用自动拉栓并由开火或换弹触发 / `ENABLED_KEY_ONLY` 仅拉栓键触发；仅作用于拉栓式枪械） |
| `gameplay.handling.disableWhileMovingProne` | `false` | CGC 趴姿下移动时禁止射击（客户端拦截 + 服务端状态同步校验） |
| `gameplay.behaviour.realisticInaccuracy` | `false` | 按移动、潜行、趴姿、瞄准与倾斜状态叠加计算散布（保留过热倍率） |
| `gameplay.behaviour.tiltRework` | `false` | 关闭蹲伏自动倾斜，倾斜键状态同步服务端并按潜行档位计算散布 |
| `gameplay.behaviour.magazineStyleReloading` | `false` | 换弹开始时丢弃弹匣余弹，仅对 `MAGAZINE` 供弹生效 |
| `gameplay.behaviour.magazineStyleReloadingExclusions` | `tacz:m870`、`tacz:db_short`、`tacz:db_long` | 不应用弹匣式换弹的枪械 ID 列表 |
| `gameplay.behaviour.suppressorsHideDeathMessages` | `false` | 消音/静音枪射物击杀时隐藏死亡消息 |
| `gameplay.behaviour.bulletProtection` | `false` | 弹射物保护附魔减免 CGC 枪弹伤害 |
| `gameplay.behaviour.endermenEvadeBullets` | `false` | 末影人瞬移躲避 CGC 枪弹 |
| `gameplay.behaviour.infiniteAmmoDisablesConsumption` | `false` | 背包有匹配主手枪械的无限供弹弹药盒时射击不消耗弹药 |
| `gameplay.crawl.dynamicPitchLimit` | `false` | 趴姿下按前方 1.5 格方块碰撞动态收紧向上仰角上限 |
| `audioAndVisuals.visuals.stopAimingWhileReloading` | `false` | 换弹期间退出并禁止瞄准，换弹结束前 500ms 可提前恢复 |
| `audioAndVisuals.visuals.stopAimingWhileBolting` | `false` | 拉栓期间退出并禁止瞄准，拉栓结束后恢复 |
| `audioAndVisuals.visuals.cancelInspection` | `true` | 检视开始后 3 秒内再次按检视键取消检视动画 |
| `audioAndVisuals.visuals.smootherCrawlAnimation` | `true` | 平滑玩家游泳 / 趴下姿态过渡中的模型位移植（含 CGC Prone 与原版游泳） |
| `audioAndVisuals.visuals.hideHitMarkers` | `false` | 开启时拦截命中/爆头/击杀时间戳写入（当前 CGC 无命中标记渲染器，暂无可见效果） |
| `audioAndVisuals.visuals.hideHitMarkers` | `false` | Suppress hit/headshot/kill timestamp writes (no hit marker renderer in current CGC, no visible effect yet) |
| `audioAndVisuals.system.mixToMono` | `true` | 将 CGC 枪包资源声音混为单声道 |
| `audioAndVisuals.audio.broadcastFirstPersonGunSounds` | `false` | 向附近玩家广播本地第一人称枪械资源声音（不含射击枪声） |
| `audioAndVisuals.audio.forceFirstPersonShootingSound` | `false` | 远程射击使用第一人称射击音 |
| `audioAndVisuals.audio.forceDefaultHitAndKillSounds` | `false` | 命中/爆头/击杀强制播放默认音效 `tacz:flesh_hit` / `tacz:head_hit` / `tacz:kill` |
| `audioAndVisuals.audio.suppressHeadshotSounds` | `false` | 抑制爆头反馈音效 |
| `audioAndVisuals.audio.suppressHitSounds` | `false` | 抑制命中反馈音效 |
| `audioAndVisuals.audio.suppressKillSounds` | `false` | 抑制击杀反馈音效 |
| `general.fixes.disableBulletCulling` | `true` | 关闭子弹实体的视锥体剔除，始终渲染子弹 |
| `general.miscellaneous.dynamicAttachmentSlots` | `false` | 在改装界面隐藏当前枪械不允许类别的配件槽位按钮 |
| `keyActions.unload.enabled` | `true` | 允许使用卸弹键卸下主手枪械弹药 |
| `keyActions.unload.unloadRoundInChamber` | `true` | 卸弹时一并清空膛内子弹（可返还供弹类型会尝试返还） |
| `keyActions.reduceSensitivity.type` | `HOLD` | 降低灵敏度键触发方式（`HOLD` 按住 / `TOGGLE` 切换） |
| `keyActions.reduceSensitivity.sensitivityMultiplier` | `0.5` | 降低灵敏度时的鼠标灵敏度倍率（0.0–1.0） |
| `keyActions.reduceSensitivity.disableWhileAiming` | `false` | 瞄准时随瞄准进度线性恢复灵敏度 |
| `keyActions.tiltGun.type` | `HOLD` | 倾斜枪械键触发方式（`HOLD` 按住 / `TOGGLE` 切换） |
| `keyActions.tiltGun.cancelSprint` | `true` | 倾斜枪械时取消并阻止冲刺 |
| `keyActions.tiltGun.reduceSensitivity` | `true` | 倾斜枪械时同时降低灵敏度 |
| `general.compatibility.cuffedCompat` | `true` | 被 Cuffed 束缚且禁用物品时禁止枪械操作（未安装/版本不符自动降级） |
| `balancing.<key>.addend` | `0.0` | 全局属性修正加值（`<key>` 为 26 项属性之一：`damage`、`playerDamage`、`explosionDamage`、`playerExplosionDamage`、`headshot`、`playerHeadshot`、`armorIgnore`、`rpm`、`capacity`、`weight`、`speed`、`gravity`、`friction`、`aimTime`、`inaccuracy`、`standInaccuracy`、`aimInaccuracy`、`moveInaccuracy`、`sneakInaccuracy`、`crawlInaccuracy`、`verticalRecoil`、`horizontalRecoil`、`aimVerticalRecoil`、`aimHorizontalRecoil`、`crawlVerticalRecoil`、`crawlHorizontalRecoil`；默认不修改原值） |
| `balancing.<key>.multiplier` | `1.0` | 全局属性修正倍率（在加值后相乘，结果倍率下限为 0） |
| `balancing.<key>.function` | `""` | 全局属性修正 Lua 函数（`x` 为加值/倍率处理后值、`r` 为原值，给全局变量 `y` 赋值输出，如 `y = x * 2`） |

## 状态效果

- `cgcmtweaks:disarm`：有害效果，仅作为标记使用，不可被常规方式清除
- `cgcmtweaks:endless_ammo`：有益效果，仅作为标记使用，不可被常规方式清除

状态效果暂未提供自定义图标贴图。

## 自定义属性

注册以下同步属性到所有生物（含玩家），可用原版 `/attribute` 指令或数据包修改：

- `cgcmtweaks:stats.damage`：当前枪械最大单发伤害（随切枪 / 改装 / 切换开火模式的枪械修饰缓存刷新）；外部属性 modifier（如 `multiply`、`addition`）按当前值相对基础值的倍率缩放子弹伤害，并在枪械工具提示中展示
- `cgcmtweaks:capability.enabled`：为 0 时禁止持枪与全部枪械操作（与缴械效果相同）
- `cgcmtweaks:capability.shooting` / `capability.reloading` / `capability.refitting`：为 0 时分别禁止射击 / 开始换弹 / 改装
- `cgcmtweaks:handling.shoot_while_sprinting`：控制是否允许冲刺时射击（默认值来自 `gameplay.handling.shootWhileSprinting`）
- `cgcmtweaks:handling.sprint_while_reloading`：控制是否允许换弹时冲刺（默认值来自 `gameplay.handling.reloadWhileSprinting`）

布尔属性使用 0/1 数值；在枪械工具提示中，被修改的布尔属性以启用 / 禁用（`Enabled` / `Disabled`）专用格式显示。

# English
> wiki version: `0.0.0`.20

This mod requires [Custom Gun Continued](https://github.com/XColorful/Custom-Gun-Continued) and must be installed on both the server and the client.

## Features

| ID | Feature | Description |
| --- | --- | --- |
| F01 | Config system (JSON / migration / sync) | Persists config to `config/cgcmtweaks.json` (`version=1`) with TaCZ Tweaks V2 key-name migration; pushes server config on login, restores local config on disconnect, and lets permission level 2 clients submit server config updates; no YACL GUI — use the client command `/cgcmtweaks config get\|set` (see [Debug command](https://github.com/XColorful/CGC-Mixin-Tweaks/wiki/Debug-command#English)) |
| F02 | Network messages and sync framework | Reuses the CGC message channel for config sync messages (C2S ID 69 / S2C ID 70); first-person gun sound broadcast is covered by F49; slide state, airspace sounds and sound-physics notice remain blocked by F47 / F63 / F68 |
| F03 | Custom attribute system | Registers `cgcmtweaks:stats.damage` (gun damage attribute, refreshed from the gun modifier cache and scaling bullet damage, shown in gun tooltips), capability boolean attributes `capability.enabled` / `capability.shooting` / `capability.reloading` / `capability.refitting` and handling boolean attributes `handling.shoot_while_sprinting` / `handling.sprint_while_reloading` (0/1 values, defaults from config `gameplay.handling.shootWhileSprinting` / `reloadWhileSprinting`, editable with `/attribute`) |
| F04 | Disarm effect | Registers status effect `cgcmtweaks:disarm`. While active, both server and client block aiming/zooming, bolting, going prone, melee, reloading, switching fire mode, shooting, inspecting, refitting and attachment install/removal; it is a flag effect and cannot be removed by milk or other regular means |
| F05 | Endless Ammo effect | Registers status effect `cgcmtweaks:endless_ammo`. While active, shooting does not consume ammo (barrel or magazine), and reloading does not consume reserve ammo and refills the magazine |
| F06 | `/cgcmtweaks refill_ammo` command | Permission level 2; refills magazine and barrel ammo for all guns in target players' inventories, supports `[targets]` selection |
| F07 | Unload | Adds an Unload key (unbound by default, in the CGC Shooter category in Controls) that unloads the held gun's magazine and optionally handles the round in the chamber (config `keyActions.unload.enabled` / `keyActions.unload.unloadRoundInChamber`, both enabled by default; CGC has no unload animation/sound, and dummy/fuel/inventory-feed guns follow CGC's existing semantics) |
| F08 | Reduce Sensitivity | Adds a Reduce Sensitivity key (unbound by default) that scales mouse sensitivity while holding a gun, with hold/toggle modes and progressive restore while aiming (config `keyActions.reduceSensitivity.type` / `sensitivityMultiplier` / `disableWhileAiming`; the Tilt Gun key can also trigger it) |
| F09 | Tilt Gun | Adds a Tilt Gun key (unbound by default) mapped into CGC Lua context `shouldTilting()` / `shouldSlide()`; optionally cancels/blocks sprinting and triggers sensitivity reduction (config `keyActions.tiltGun.type` / `cancelSprint` / `reduceSensitivity`); client-side visuals only unless F40 is enabled, which syncs tilt state for server-side inaccuracy |
| F14 | Cuffed compatibility | When Cuffed is installed and restrained item use is disabled, reflectively calls its API and merges the check into the Disarm gun-blocking gate (config `general.compatibility.cuffedCompat`, enabled by default; safely degrades when absent or incompatible, logging once and tripping a circuit breaker) |
| F32 | Reload interrupts shooting | Allows starting a reload while shooting or during the shoot cooldown (config `gameplay.handling.reloadInterruptsShooting`, enabled by default) |
| F33 | Fire select interrupts shooting | Allows switching fire mode while shooting (config `gameplay.handling.fireSelectInterruptsShooting`, enabled by default) |
| F34 | Manual Bolting | Config `gameplay.handling.manualBolting` (`DISABLED` / `ENABLED` / `ENABLED_KEY_ONLY`, default `DISABLED`) and a new Bolt key (unbound by default); applies only to `manual_action` bolt-action guns and disables or restricts auto-bolting: `ENABLED` allows manual bolting via shooting or reloading, `ENABLED_KEY_ONLY` allows bolting only with the Bolt key |
| F35 | Disable guns underwater | Disables shooting while the shooter's eyes are underwater (config `gameplay.handling.disableUnderwater`, disabled by default) |
| F36 | Disable guns while rowing | Disables shooting, reloading, aiming and other gun handling while paddling a boat forward, turning or backward (config `gameplay.handling.disableWhileRowing`, disabled by default) |
| F37 | Disable while moving prone | Disables shooting while prone and holding a movement key in CGC prone; blocks on the client and syncs the moving-prone state to the server for validation (config `gameplay.handling.disableWhileMovingProne`, disabled by default; requires the mod on both sides) |
| F38 | Disable refit on Adventure | Blocks opening the refit screen and refitting attachments in Adventure mode (config `gameplay.handling.disableRefitOnAdventure`, disabled by default) |
| F39 | Realistic Inaccuracy | Combines movement, sneak, prone, full-aim and tilt states when calculating inaccuracy (multiplies ratios when stand > 0, adds values when stand is 0) while preserving the heat multiplier (config `gameplay.behaviour.realisticInaccuracy`, disabled by default; tilt requires F40) |
| F40 | Tilt Rework | Crouching no longer triggers tilting; the Tilt Gun key triggers it instead. Tilt state is synced to the server and uses sneak inaccuracy, combining with F39 (config `gameplay.behaviour.tiltRework`, disabled by default; requires a bound Tilt Gun key) |
| F41 | Magazine-Style Reloading | Discards remaining rounds in the magazine when reload starts so a full magazine is consumed (MAGAZINE feed only); guns can be excluded by ID (config `gameplay.behaviour.magazineStyleReloading`, disabled by default; `magazineStyleReloadingExclusions` defaults to `tacz:m870`, `tacz:db_short`, `tacz:db_long`) |
| F42 | Suppressors Hide Death Messages | Kills by silenced/muted gun projectiles no longer broadcast player chat death messages (personal death screen remains) and do not notify tamable animal owners; explosions/indirect damage are unaffected (config `gameplay.behaviour.suppressorsHideDeathMessages`, disabled by default) |
| F43 | Bullet Protection | The Projectile Protection enchantment also reduces CGC gun bullet damage (`bullet` / `piercer` in the `BULLET_DAMAGE` tag; invulnerability-bypassing `breaker` / `overrider` remain unaffected) (config `gameplay.behaviour.bulletProtection`, disabled by default) |
| F44 | Endermen Evade Bullets | Endermen treat CGC gun bullet damage as projectile damage and trigger vanilla teleport evasion without taking that hit; vanilla projectiles and other damage are unaffected (config `gameplay.behaviour.endermenEvadeBullets`, disabled by default) |
| F45 | Infinite Ammo Disables Consumption | Shooting does not consume ammo while the inventory contains an infinite-feed ammo box matching the held gun (including an all-type infinite box); an empty magazine still needs one reload first (config `gameplay.behaviour.infiniteAmmoDisablesConsumption`, disabled by default) |
| F46 | Dynamic Pitch Limit | While CGC prone pitch limiting is active, casts a 1.5-block ray along the view direction; on a block hit, converts `acos(distance)` to an upward pitch cap and takes the stricter of that and the fixed limit; only tightens and is validated on both client and server (config `gameplay.crawl.dynamicPitchLimit`, disabled by default) |
| F53 | Stop aiming while reloading | Exits and blocks aiming while reloading; aiming can be restored 500ms before reload ends (config `audioAndVisuals.visuals.stopAimingWhileReloading`, disabled by default) |
| F54 | Stop aiming while bolting | Exits and blocks aiming while bolting and restores aiming after bolting ends (config `audioAndVisuals.visuals.stopAimingWhileBolting`, disabled by default) |
| F57 | Cancel inspection | Pressing the inspect key again within 3 seconds after starting an inspection immediately cancels the inspect animation, restores the crosshair and stops the inspect sound; custom Lua scripts that do not handle `inspect_retreat` may not exit the inspect state machine (config `audioAndVisuals.visuals.cancelInspection`, enabled by default) |
| F48 | Mix gun sounds to mono | Decodes 8/16-bit stereo CGC gunpack resource sounds (`cgc_sounds/`, `tacz_sounds/`) and averages left/right channels into mono (config `audioAndVisuals.system.mixToMono`, enabled by default; restart or press F3+T to reload audio after changing) |
| F49 | Broadcast first-person gun sounds | Broadcasts resource sounds played locally by the local player (handling/animation/weapon switch/attachments/dry fire etc.) to nearby players within sound distance; shooting sounds are still broadcast by CGC's remote gunshot and are not duplicated; requires the mod on both client and server (config `audioAndVisuals.audio.broadcastFirstPersonGunSounds`, disabled by default) |
| F50 | Force first-person shooting sound | Uses the gun's first-person shooting sound (`shoot` / `silence`) instead of the third-person shooting sound for other players; the gun must define a first-person shooting sound (config `audioAndVisuals.audio.forceFirstPersonShootingSound`, disabled by default) |
| F51 | Force default hit and kill sounds | Forces default sounds `tacz:flesh_hit` / `tacz:head_hit` / `tacz:kill` on hit, headshot and kill instead of the gun's custom feedback sounds; the default sound resources must be provided by a gunpack (config `audioAndVisuals.audio.forceDefaultHitAndKillSounds`, disabled by default) |
| F52 | Suppress hit/headshot/kill sounds | Allows separately disabling headshot, hit and kill feedback sounds without affecting hit/kill markers (crosshair feedback) or other sounds; suppression takes precedence over F51 (config `audioAndVisuals.audio.suppressHeadshotSounds` / `suppressHitSounds` / `suppressKillSounds`, all disabled by default) |
| F58 | Hide hit markers | Suppresses hit/headshot/kill timestamp writes when enabled; current CGC core1.20.1 has no hit marker renderer, so enabling it has no visible effect yet (config `audioAndVisuals.visuals.hideHitMarkers`, disabled by default) |
| F59 | Global balancing modifiers (26 groups) | Applies global addend, multiplier and Lua function modifiers to 26 gun attributes via `balancing.<key>.{addend,multiplier,function}`: computes `(raw value + addend) × multiplier` (multiplier clamped to >= 0), then runs the Lua function (`x` = processed value, `r` = raw value, `y` = result); defaults leave values unchanged. `moveInaccuracy` only takes effect with F39 realistic inaccuracy enabled, and capacity modifiers do not cover the back-compat script interface |
| F26 | Dynamic attachment slots | The refit screen only shows attachment category slot buttons allowed by the held gun, hiding disallowed categories while keeping their grid positions so the inventory attachment list stays aligned (config `general.miscellaneous.dynamicAttachmentSlots`, disabled by default) |
| F56 | Smoother crawl animation | Smooths the model translation during swim/prone pose transitions using `swimAmount`; applies to all players (CGC Prone and vanilla swimming) and restores vanilla behavior when disabled (config `audioAndVisuals.visuals.smootherCrawlAnimation`, enabled by default) |
| F22 | Disable bullet culling | Disables frustum culling for bullet entities so tracers/projectiles do not disappear near screen edges or when moving fast (config `general.fixes.disableBulletCulling`, enabled by default) |

## Configuration

Config file: `config/cgcmtweaks.json` (JSON, `version=1`; server config pushed to clients on login, clients restore local config on disconnect; TaCZ Tweaks V2 key-name migration is supported; the old `config/cgcmtweaks-server.toml` is no longer used).

Clients with permission level 2 can modify the server config and broadcast it to all clients via `/cgcmtweaks config set <path> <value>`; when not connected to a server the command edits the local config (see [Debug command](https://github.com/XColorful/CGC-Mixin-Tweaks/wiki/Debug-command#English)).

| Option | Default | Description |
| --- | --- | --- |
| `gameplay.handling.reloadInterruptsShooting` | `true` | Allow starting a reload while shooting or during the shoot cooldown |
| `gameplay.handling.fireSelectInterruptsShooting` | `true` | Allow switching fire mode while shooting |
| `gameplay.handling.disableUnderwater` | `false` | Disable shooting while the shooter's eyes are underwater |
| `gameplay.handling.disableWhileRowing` | `false` | Disable gun handling while paddling a boat forward, turning or backward |
| `gameplay.handling.disableRefitOnAdventure` | `false` | Disable gun refitting in Adventure mode |
| `gameplay.handling.shootWhileSprinting` | `true` | Default for shooting while sprinting (default source of the `cgcmtweaks:handling.shoot_while_sprinting` attribute) |
| `gameplay.handling.reloadWhileSprinting` | `true` | Default for sprinting while reloading (default source of the `cgcmtweaks:handling.sprint_while_reloading` attribute) |
| `gameplay.handling.manualBolting` | `DISABLED` | Manual bolting mode (`DISABLED` default auto-bolt / `ENABLED` disable auto-bolt, bolt via shooting or reloading / `ENABLED_KEY_ONLY` bolt only with the Bolt key; applies to bolt-action guns) |
| `gameplay.handling.disableWhileMovingProne` | `false` | Disable shooting while prone and moving in CGC prone (client interception plus server-synced validation) |
| `gameplay.behaviour.realisticInaccuracy` | `false` | Combine movement, sneak, prone, aim and tilt states when calculating inaccuracy (keeps the heat multiplier) |
| `gameplay.behaviour.tiltRework` | `false` | Disable crouch tilting; sync Tilt Gun key state to the server and use sneak inaccuracy while tilting |
| `gameplay.behaviour.magazineStyleReloading` | `false` | Discard remaining magazine rounds when a reload starts (MAGAZINE feed only) |
| `gameplay.behaviour.magazineStyleReloadingExclusions` | `tacz:m870`, `tacz:db_short`, `tacz:db_long` | Gun IDs excluded from magazine-style reloading |
| `gameplay.behaviour.suppressorsHideDeathMessages` | `false` | Hide death messages for kills by silenced/muted gun projectiles |
| `gameplay.behaviour.bulletProtection` | `false` | Projectile Protection enchantment reduces CGC gun bullet damage |
| `gameplay.behaviour.endermenEvadeBullets` | `false` | Endermen teleport away from CGC gun bullets |
| `gameplay.behaviour.infiniteAmmoDisablesConsumption` | `false` | Shooting does not consume ammo while holding a gun with a matching infinite-feed ammo box |
| `gameplay.crawl.dynamicPitchLimit` | `false` | Dynamically tighten the prone upward pitch limit based on block collisions within 1.5 blocks ahead |
| `audioAndVisuals.visuals.stopAimingWhileReloading` | `false` | Exit and block aiming while reloading; restore aiming 500ms before reload ends |
| `audioAndVisuals.visuals.stopAimingWhileBolting` | `false` | Exit and block aiming while bolting; restore aiming after bolting ends |
| `audioAndVisuals.visuals.cancelInspection` | `true` | Press the inspect key again within 3 seconds after starting an inspection to cancel the inspect animation |
| `audioAndVisuals.visuals.smootherCrawlAnimation` | `true` | Smooth the model translation during swim/prone pose transitions (CGC Prone and vanilla swimming) |
| `audioAndVisuals.system.mixToMono` | `true` | Mix CGC gunpack resource sounds to mono |
| `audioAndVisuals.audio.broadcastFirstPersonGunSounds` | `false` | Broadcast local first-person gun resource sounds to nearby players (excluding shooting sounds) |
| `audioAndVisuals.audio.forceFirstPersonShootingSound` | `false` | Use first-person shooting sound for remote gunshots |
| `audioAndVisuals.audio.forceDefaultHitAndKillSounds` | `false` | Force default `tacz:flesh_hit` / `tacz:head_hit` / `tacz:kill` sounds on hit/headshot/kill |
| `audioAndVisuals.audio.suppressHeadshotSounds` | `false` | Suppress headshot feedback sound |
| `audioAndVisuals.audio.suppressHitSounds` | `false` | Suppress hit feedback sound |
| `audioAndVisuals.audio.suppressKillSounds` | `false` | Suppress kill feedback sound |
| `general.fixes.disableBulletCulling` | `true` | Disable frustum culling of bullet entities so bullets are always rendered |
| `general.miscellaneous.dynamicAttachmentSlots` | `false` | Hide attachment category slot buttons not allowed by the held gun in the refit screen |
| `keyActions.unload.enabled` | `true` | Allow unloading the held gun with the unload key |
| `keyActions.unload.unloadRoundInChamber` | `true` | Also clear the round in the chamber when unloading (refundable feed types attempt to return it) |
| `keyActions.reduceSensitivity.type` | `HOLD` | Trigger mode of the reduce sensitivity key (`HOLD` / `TOGGLE`) |
| `keyActions.reduceSensitivity.sensitivityMultiplier` | `0.5` | Mouse sensitivity multiplier while reducing sensitivity (0.0–1.0) |
| `keyActions.reduceSensitivity.disableWhileAiming` | `false` | Restore sensitivity progressively along with aiming progress |
| `keyActions.tiltGun.type` | `HOLD` | Trigger mode of the tilt gun key (`HOLD` / `TOGGLE`) |
| `keyActions.tiltGun.cancelSprint` | `true` | Cancel and block sprinting while tilting the gun |
| `keyActions.tiltGun.reduceSensitivity` | `true` | Also reduce sensitivity while tilting the gun |
| `general.compatibility.cuffedCompat` | `true` | Block gun handling while restrained by Cuffed and item use is disabled (degrades automatically when absent/incompatible) |
| `balancing.<key>.addend` | `0.0` | Addend for a global attribute modifier (`<key>` is one of 26 attributes: `damage`, `playerDamage`, `explosionDamage`, `playerExplosionDamage`, `headshot`, `playerHeadshot`, `armorIgnore`, `rpm`, `capacity`, `weight`, `speed`, `gravity`, `friction`, `aimTime`, `inaccuracy`, `standInaccuracy`, `aimInaccuracy`, `moveInaccuracy`, `sneakInaccuracy`, `crawlInaccuracy`, `verticalRecoil`, `horizontalRecoil`, `aimVerticalRecoil`, `aimHorizontalRecoil`, `crawlVerticalRecoil`, `crawlHorizontalRecoil`; defaults leave values unchanged) |
| `balancing.<key>.multiplier` | `1.0` | Multiplier for a global attribute modifier (applied after addend, clamped to >= 0) |
| `balancing.<key>.function` | `""` | Lua function for a global attribute modifier (`x` = value after addend/multiplier, `r` = raw value; assign the result to global `y`, e.g. `y = x * 2`) |

## Status effects

- `cgcmtweaks:disarm`: harmful flag-only effect, not removable by regular means
- `cgcmtweaks:endless_ammo`: beneficial flag-only effect, not removable by regular means

Custom effect icons are not included yet.

## Custom attributes

The following synced attributes are registered for all living entities (including players) and can be modified with vanilla `/attribute` or data packs:

- `cgcmtweaks:stats.damage`: maximum single-shot damage of the current gun (refreshed from the gun modifier cache on gun switch / refit / fire mode change); external attribute modifiers (e.g. `multiply`, `addition`) scale bullet damage by the ratio of current value to base value, and the value is shown in gun tooltips
- `cgcmtweaks:capability.enabled`: when 0, blocks holding guns and all gun handling (same as the Disarm effect)
- `cgcmtweaks:capability.shooting` / `capability.reloading` / `capability.refitting`: when 0, block shooting / starting a reload / refitting respectively
- `cgcmtweaks:handling.shoot_while_sprinting`: controls whether shooting while sprinting is allowed (default from `gameplay.handling.shootWhileSprinting`)
- `cgcmtweaks:handling.sprint_while_reloading`: controls whether sprinting while reloading is allowed (default from `gameplay.handling.reloadWhileSprinting`)

Boolean attributes use 0/1 values; in gun tooltips, modified boolean attributes are displayed with the dedicated Enabled / Disabled formatting.
