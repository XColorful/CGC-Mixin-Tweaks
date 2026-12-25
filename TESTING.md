# 测试清单（TESTING）

> 本文件只列出**你可以手动在游戏中验证**的项目；日志、Mixin 注入等由 Agent 检查，不列在这里。
> 条目格式：`- [ ]` 待测试，`- [!]` 未通过（在条目下补充现象）。
> 根目录清单分为两节：`## 当前测试` 记录当前分支新增功能的待测试项；`## 堆积测试` 记录早期分支累积且尚未测试的项目，并保留来源分支标签与记录链接。
> 测试通过（`[x]`）后条目会移出本文件并归档到对应分支记录文档；分支提交记录、已知限制与 PR 进度见 `docs/branchs/<分支名>.md`。

## 当前测试

> 当前分支：`feature/attribute-system`（分支记录：[docs/branchs/feature/attribute-system.md](docs/branchs/feature/attribute-system.md)）。
> 2026-12-25：本分支新增 F03 自定义属性系统（枪械伤害属性、能力/操作布尔属性、属性工具提示），并新增配置项 `gameplay.handling.shootWhileSprinting` / `reloadWhileSprinting` 与其 V2 迁移。
> 以下同时保留此前 `feature/core-infrastructure` 分支（分支记录：[docs/branchs/feature/core-infrastructure.md](docs/branchs/feature/core-infrastructure.md)）、`feature/handling-extensions` 分支（分支记录：[docs/branchs/feature/handling-extensions.md](docs/branchs/feature/handling-extensions.md)）、`feature/interface-and-misc` 分支（分支记录：[docs/branchs/feature/interface-and-misc.md](docs/branchs/feature/interface-and-misc.md)）、`feature/behaviour-extensions` 分支（分支记录：[docs/branchs/feature/behaviour-extensions.md](docs/branchs/feature/behaviour-extensions.md)）、`feature/behaviour-handling` 分支（分支记录：[docs/branchs/feature/behaviour-handling.md](docs/branchs/feature/behaviour-handling.md)）与 `feature/visual-handling` 分支尚未归档的待测试项。

配置文件为 `config/cgcmtweaks.json`（JSON，`version=1`；服务器配置，登录时下发客户端，客户端断线后恢复本地配置；旧 `config/cgcmtweaks-server.toml` 不再使用）。

### F01 配置系统（JSON / 迁移 / 同步）

涉及文件：`config/cgcmtweaks.json`；新增客户端指令 `/cgcmtweaks config get <path>`、`/cgcmtweaks config set <path> <value>`。
未实现 YACL 图形配置界面（不引入外部依赖），以下为可验证项。

- [ ] 首次启动：生成 `config/cgcmtweaks.json`，包含 `version: 1` 与现有全部配置分组/路径（如 `gameplay.handling.manualBolting`、`audioAndVisuals.audio.broadcastFirstPersonGunSounds`、`balancing.damage.addend`），日志出现 `[cgcmtweaks-debug] Loaded config ... (version 1, migrated 0 legacy entries)`；修改 JSON 中已有开关（如 `gameplay.handling.disableUnderwater`）并重启/重进世界后行为与旧 TOML 配置一致
- [ ] V2 旧配置迁移：在 `config/cgcmtweaks.json` 放入无 `version` 字段的 V2 旧格式配置（如 `gun.disableUnderwater=true`、`gun.manualBolting=true`、`gun.reloadDiscardsMagazine=true`、`gun.shootWhileSprinting=false`、`gun.sprintWhileReloading=false`、`tweaks.audibleFirstPersonGunSounds=true`、`tweaks.suppressHeadHitSounds=true`、`crawl.dynamicPitchLimit=true`、`modifiers.damage.addend=2.0` 等旧键），启动后日志出现 `migrated N legacy entries`，文件重写为 `version: 1` 且对应新路径值一致（`gun.manualBolting=true` 转为 `ENABLED`，`gun.shootWhileSprinting` 迁至 `gameplay.handling.shootWhileSprinting`，`gun.sprintWhileReloading` 迁至 `gameplay.handling.reloadWhileSprinting`）；无法对应的旧键（如 `tweaks.rps`）被忽略且不崩溃
- [ ] 非法配置容错：把 `config/cgcmtweaks.json` 写成非法 JSON 或非对象根节点后启动，游戏使用默认值并输出错误日志，原文件不被覆盖；把某项改成非法类型/越界值（如把 `keyActions.reduceSensitivity.sensitivityMultiplier` 设为字符串），该项使用默认值或按范围夹取，其余项正常加载
- [ ] 客户端本地配置与同步：单人游戏或未连接服务端时执行 `/cgcmtweaks config set gameplay.handling.disableUnderwater true`：聊天提示 `Updated local config: ...`，日志出现 `[cgcmtweaks-debug] Updated local config: ...`，`config/cgcmtweaks.json` 立即更新；`/cgcmtweaks config get gameplay.handling.disableUnderwater` 显示生效值与本地值
- [ ] 登录同步与断线恢复（需专用服务器双端安装）：客户端本地把 `gameplay.handling.disableUnderwater` 设为 `false`，服务端 JSON 设为 `true`，客户端登录后日志出现服务端 `[cgcmtweaks-debug] Sent config sync to <玩家>` 与客户端 `[cgcmtweaks-debug] Synced config from server (N entries)`；`get` 显示生效值 `true`（local=false，synced），游戏行为按服务端值生效；断线后日志出现 `[cgcmtweaks-debug] Reset config to local values after disconnect`，`get` 恢复本地值 `false`
- [ ] 权限等级 2 客户端修改服务端配置：管理员账号（权限等级 2）在专用服务器连接状态下执行 `/cgcmtweaks config set gameplay.handling.disableUnderwater true`：客户端日志 `Sent config update to server: ...`，服务端日志 `Applied config sync from <玩家> (N entries)`，服务端 `config/cgcmtweaks.json` 写为 `true`，其他在线客户端收到 `S2CMessageSyncConfig` 并日志 `Synced config from server` 且生效值更新
- [ ] 权限不足拒绝：普通玩家（权限等级 < 2）在连接状态下执行同一指令：客户端提示需要权限等级 2 且不发送；若绕过客户端发送 C2S 同步包，服务端日志 `Rejected config sync from <玩家>: permission level 2 required` 且服务端 JSON 不变
- [ ] 同步配置影响既有功能：通过上述指令在多人游戏中切换 `general.fixes.disableBulletCulling` / `audioAndVisuals.audio.broadcastFirstPersonGunSounds` / `keyActions.unload.enabled` 等，客户端与服务端行为随新值同步变化且重进世界保持一致
- [ ] （说明）无 YACL 图形界面测试项；配置界面由 JSON 文件与 `/cgcmtweaks config` 指令替代，分支记录将图形界面列为未实现项

### F02 网络消息与同步框架

- 配置同步消息 `C2SMessageSyncConfig` / `S2CMessageSyncConfig` 的登录下发、权限校验与断线恢复已包含在 F01 测试项中。
- 第一人称枪声广播由 F49 的 `C2SMessageBroadcastSound` / `S2CMessageBroadcastSound` 覆盖，测试项见下方 F49。
- 滑铲状态同步、airspace 音效与声音物理缺失提示未实现代码与消息（分别阻塞于 F47、F63/F68），无运行时测试项。

### F03 自定义属性系统（Custom Attributes）

属性 ID（命名空间 `cgcmtweaks:`）：`stats.damage`、`capability.enabled`、`capability.shooting`、`capability.reloading`、`capability.refitting`、`handling.shoot_while_sprinting`、`handling.sprint_while_reloading`。
可用原版 `/attribute` 指令测试（例如 `/attribute @s cgcmtweaks:capability.shooting base set 0`，恢复时 `base set 1` 或 `base reset`；`/attribute @s cgcmtweaks:stats.damage modifier add cgcmtweaks:test 2 multiply` 等，移除用 `modifier remove cgcmtweaks:test`）；专用服务器需双端安装本模组。

- [ ] 属性注册：进入世界后执行 `/attribute @s cgcmtweaks:capability.enabled get` 等 7 个属性均能查询到（默认值：伤害为 `1`，6 个布尔属性为 `0` 或 `1`，其中配置默认均为 `true` 时按 `1`）；`/attribute` 补全列表或标签页切换正常，无 Mixin 应用失败日志
- [ ] 工具提示：主手持枪并打开物品栏悬停枪械物品，提示框基础信息区域显示 “伤害：<数值>”（英文 `Damage: <数值>`），数值与当前枪械伤害（含配件/开火模式修正，开启 `balancing.damage` 时按修正后数值）一致；通过 `/attribute @s cgcmtweaks:capability.shooting base set 0` 修改后，提示框追加 “可射击：禁用”（绿色/红色专用格式），恢复后该行消失
- [ ] `capability.enabled`：`/attribute @s cgcmtweaks:capability.enabled base set 0` 后无法射击、瞄准、拉栓、换弹、近战、趴下、切开火模式、缩放、检视、打开改装界面与卸弹（行为与缴械效果一致）；恢复 `1` 后全部恢复
- [ ] `capability.shooting`：`base set 0` 后无法射击与开火，仍可瞄准/换弹/改装；恢复 `1` 后可正常射击；专用服务器上绕过客户端发送射击请求仍被服务端拒绝
- [ ] `capability.reloading`：`base set 0` 后按换弹键不开始换弹（客户端无换弹动画、服务端拒绝），射击仍正常；恢复 `1` 后换弹正常
- [ ] `capability.refitting`：`base set 0` 后按改装键无法打开改装界面，改装界面内的配件安装/卸载消息也被拒绝（重开后仍无法打开）；恢复 `1` 后改装恢复正常
- [ ] `handling.shoot_while_sprinting` 个体覆盖：默认（配置 `true`）下冲刺时可射击；`/attribute @s cgcmtweaks:handling.shoot_while_sprinting base set 0` 后冲刺中无法射击（客户端拦截且服务端拒绝），停止冲刺后可射击；恢复后恢复冲刺射击。将配置 `gameplay.handling.shootWhileSprinting` 设为 `false` 并重启后默认禁止冲刺射击，此时把该属性 `base reset` 后设为 `1`（或添加 modifier）可个体放行
- [ ] `handling.sprint_while_reloading` 个体覆盖：默认（配置 `true`）下换弹时可继续冲刺且换弹不被打断；`/attribute @s cgcmtweaks:handling.sprint_while_reloading base set 0` 后换弹期间尝试冲刺被阻止（换弹继续）；恢复后恢复冲刺换弹。将配置 `gameplay.handling.reloadWhileSprinting` 设为 `false` 并重启后默认禁止换弹时冲刺，此时把该属性设为 `1` 可个体放行；专用服务器双端行为一致
- [ ] `stats.damage` 伤害属性：对生物射击记录基础伤害；`/attribute @s cgcmtweaks:stats.damage modifier add cgcmtweaks:test 1 multiply` 后同一枪械对同一目标伤害约为基础值的 2 倍，工具提示伤害同步翻倍；`modifier add cgcmtweaks:test2 5 addition` 等其他 modifier 生效；移除 modifier 后伤害与提示恢复。切换枪械/安装或卸载配件/切换开火模式后属性基础值更新为新枪械缓存伤害（`/attribute @s cgcmtweaks:stats.damage get` 与提示一致）
- [ ] 多人/同步：服务端对目标玩家执行 `/attribute <玩家> cgcmtweaks:capability.shooting base set 0` 后，客户端属性面板/行为同步为禁用；重进世界后属性基础值与 modifier 保持；断线重连无异常日志

### F34 手动拉栓（Manual Bolting）

配置项：`gameplay.handling.manualBolting`（`DISABLED` / `ENABLED` / `ENABLED_KEY_ONLY`，默认 `DISABLED`）。
需在控制设置（分类“自定义枪械永续: 射手”）为 “拉栓 / Bolt” 绑定按键（默认未绑定）；使用 CGC `manual_action`（拉栓式）枪械，如栓动狙击枪。

- [ ] `DISABLED` 对照：射击后膛内无弹时后台自动拉栓，行为与 CGC 原版一致；绑定拉栓键后按拉栓键不产生额外行为
- [ ] `ENABLED`：射击后不自动拉栓；再次点击开火（空膛）触发拉栓动画/音效并上膛，拉栓期间不能射击；拉栓结束后可正常射击
- [ ] `ENABLED`：膛内无弹但仍有备弹（弹匣/背包直读/虚拟备弹）时按换弹键：先自动拉栓，拉栓完成后自动续接换弹；换弹期间枪膛保持有弹
- [ ] `ENABLED_KEY_ONLY`：射击后不自动拉栓；空膛点击开火不触发拉栓；按绑定后的拉栓键才拉栓，拉栓结束后可射击
- [ ] `ENABLED_KEY_ONLY`：膛内无弹但仍有备弹时按换弹键不触发自动拉栓或换弹；先按拉栓键上膛后再按换弹键可正常换弹
- [ ] 切换枪械/切枪后未完成的“先拉栓再换弹”待办被清除（切枪后不会自动继续换弹）；开膛 / 闭膛待击枪械始终保持 CGC 原有行为
- [ ] 弹匣与枪膛均无弹时换弹：正常空仓换弹，换弹结束时由 CGC 自动上膛（已知限制，无需额外拉栓）；关闭配置后恢复 CGC 原自动拉栓行为
- [ ] 持有缴械效果或划船禁枪等状态时按拉栓键不生效；专用服务器双端安装时拉栓与换弹流程状态同步正常，无状态锁残留

### F37 趴下移动时禁用射击（Disable While Moving Prone）

配置项：`gameplay.handling.disableWhileMovingProne`（默认 `false`）。需客户端与服务端均安装本模组。
需使用 `enable_prone` 为 `true` 的枪械并按 CGC 趴下键（默认 C）进入趴姿。

- [ ] 关闭配置对照：CGC 趴下并按住任意移动键时仍可正常射击
- [ ] 开启配置并重启/重进世界：趴下静止（不按移动键）可正常射击；趴下按住 W/A/S/D 移动时无法射击（无射击动画/枪声，服务端也拒绝）
- [ ] 趴下移动中松开移动键立即恢复射击；起身后无论是否移动均可射击；原版游泳/鞘翅飞行不视为 CGC 趴姿，不触发禁射
- [ ] 服务端校验：开启配置后，趴下移动时即使绕过客户端发送开火请求仍被服务端拒绝；状态变化时服务端日志输出 `[cgcmtweaks-debug] Moving-prone state for <玩家>: <true/false>`，客户端日志输出 `[cgcmtweaks-debug] Synced moving-prone state: <true/false>`
- [ ] 专用服务器双端安装多人测试：状态同步正确，不出现静止无法射击或移动仍可射击的残留；配置同步一致，仅限制射击不影响换弹/瞄准等其他操作

### F58 隐藏命中标记（当前无运行时可见行为）

配置项：`audioAndVisuals.visuals.hideHitMarkers`（默认 `false`）。

- [ ] 开启配置并重启/重进世界后，使用枪械命中/爆头/击杀生物与其他玩家：游戏不崩溃，准心与 HUD 正常（CGC core1.20.1 本身不渲染命中标记，开启后无可见变化，属预期；本项用于确认 Mixin 注入无运行时错误）
- [ ] 关闭配置时作为对照：准心与 HUD 同样正常，无 Mixin 应用失败日志

### F59 全局属性修正器（Balancing Modifiers）

配置项：`balancing.<key>.addend`（默认 `0.0`）、`multiplier`（默认 `1.0`）、`function`（默认空；Lua 脚本给全局变量 `y` 赋值，`x` 为加值/倍率处理后值、`r` 为原值，例如 `y = x * 2`、`y = r + 5`）。
修改后需重启/重新进入世界同步配置。

- [ ] 全部配置保持默认（`addend=0`、`multiplier=1`、`function=""`）并重启：射击伤害、爆头倍率、射速、换弹容量、散布、后坐力、重量/瞄准时间、弹速、重力/摩擦、爆炸伤害与 HUD/物品提示显示均与未改动前一致，无额外日志报错
- [ ] 设置 `balancing.damage.addend=2` 或 `multiplier=2`（先重启同步）：枪弹伤害明显按 `(原伤害 + 2) * 1` 或 `原伤害 * 2` 变化；设置 `balancing.headshot.multiplier=2` 时爆头额外伤害同步变化；设置 `balancing.armorIgnore.addend=0.5` 时对有护甲目标穿透提高（护甲减伤降低）
- [ ] 设置 `balancing.playerDamage.addend=1`（分别测试命中玩家与普通生物）：仅玩家受到的枪弹伤害增加，普通生物伤害不变；设置 `playerHeadshot.multiplier=2` 仅命中玩家爆头时生效；设置 `playerExplosionDamage` 与 `explosionDamage` 可分别影响玩家与其他实体的爆炸伤害
- [ ] 设置 `balancing.rpm.multiplier=2`、`capacity.addend=10`、`aimTime.multiplier=0.5`、`weight.multiplier=0.5`、`speed.multiplier=1.5`：射速加快、弹匣容量与换弹/供弹容量增加 10（HUD 与物品提示同步）、瞄准时间缩短、重量修正、弹速提高；`capacity` 设为负值或使结果小于 0 时容量下限为 0 且不崩溃
- [ ] 设置 `balancing.gravity.multiplier=0.5`、`friction.multiplier=0.5`：子弹下坠与空气阻力变化，且开启零化时 `GunZeroingAddon` 预览按修正后的重力/摩擦计算
- [ ] 散布类：设置 `balancing.inaccuracy.multiplier=2` 时站/瞄/潜/趴各状态散布整体翻倍；分别设置 `standInaccuracy`（站立）、`aimInaccuracy`（瞄准）、`sneakInaccuracy`（潜行）、`crawlInaccuracy`（趴姿）仅在对应状态生效；另开 F39 真实化散布时设置 `moveInaccuracy.multiplier=2`，移动状态额外叠加明显，未开 F39 时 `moveInaccuracy` 无独立效果（已知限制）
- [ ] 后坐力类：分别设置 `verticalRecoil` / `horizontalRecoil` 的 `multiplier=0` 或 `2` 观察垂直/水平后坐力变化；`aimVerticalRecoil` / `aimHorizontalRecoil` 随瞄准进度渐入；趴姿下 `crawlVerticalRecoil` / `crawlHorizontalRecoil` 生效；参数为 0 时对应方向后坐力归零
- [ ] Lua 函数：在 `balancing.damage.function` 填入 `y = x * 2` 并重启后枪弹伤害翻倍；填入 `y = r + 5` 时以原值加 5 计算（验证 `x`、`r` 语义）；同时设置 `addend`/`multiplier` 与 `function` 时确认函数接收的是加值/倍率处理后的 `x`；填入语法错误脚本时游戏不崩溃，该属性维持处理后的值并输出错误日志
- [ ] 多人/专用服务器（双端安装本模组）：服务端配置同步后，客户端画面（HUD 容量、物品提示、后坐力、零化预览）与服务端结算（伤害、射速、弹速、换弹容量等）一致

### F68 声音物理评估（已评估暂缓，无运行时测试项）

本分支未新增任何代码、配置项或资源；F68 阻塞于缺失的 CGC 数据包音效 / airspace 链路（详见 [docs/todo/sound-physics-evaluate.md](docs/todo/sound-physics-evaluate.md)），无需进行游戏内测试。

### F57 取消检视（剩余项）

配置项：`audioAndVisuals.visuals.cancelInspection`（默认 `true`）。

- [ ] 使用默认 TaCZ Lua 脚本的枪械可正常取消检视；使用自定义 Lua 脚本且未处理 `inspect_retreat` 时仅确认输入不会叠加/重播检视（动画与准星会取消，但脚本状态机未退出检视态属已知限制）

### F48 声音混为单声道

配置项：`audioAndVisuals.system.mixToMono`（默认 `true`）。

- [ ] 开启配置并重启（或 F3+T 重载音频）后，使用立体声枪包声音（本机第一人称枪声与其他玩家枪声均可）：声音左右声道被平均混为单声道，不再偏向单侧或丢弃一个声道
- [ ] 关闭配置并重启（或 F3+T 重载音频）后，枪包资源声音恢复 CGC 原版立体声播放

### F49 广播第一人称枪声

配置项：`audioAndVisuals.audio.broadcastFirstPersonGunSounds`（默认 `false`）。
需至少 2 名玩家（专用服务器或局域网，双方均安装本模组）。

- [ ] 开启配置后，玩家 A 执行换弹、检视、拉栓、切枪、切换开火模式、近战、空击（无弹匣/空仓）或配件装卸：玩家 B 在对应声音距离内能听到该音效，A 本机正常播放且射击枪声不重复广播（射击仍走 CGC 远程枪声）
- [ ] 关闭配置后，玩家 B 听不到 A 的第一人称动作音效（与 CGC 原版一致）

### F50 强制第一人称射击音

配置项：`audioAndVisuals.audio.forceFirstPersonShootingSound`（默认 `false`）。
需至少 2 名玩家。

- [ ] 开启配置后，玩家 B 听到玩家 A 开枪时播放该枪第一人称射击音（普通为 `shoot`，消音器为 `silence`），不再播放第三人称射击音（`shoot_3p` / `silence_3p`）
- [ ] 关闭配置后，玩家 B 恢复听到 CGC 原版第三人称射击音

### F51 强制默认命中与击杀音效

配置项：`audioAndVisuals.audio.forceDefaultHitAndKillSounds`（默认 `false`）。

- [ ] 开启配置后，使用配置了自定义命中 / 爆头 / 击杀音效的枪械命中、爆头或击杀生物：分别播放默认音效 `tacz:flesh_hit` / `tacz:head_hit` / `tacz:kill`，不再播放枪械自定义音效；关闭配置后恢复枪械自定义音效

### F52 抑制命中 / 爆头 / 击杀音效

配置项（均默认 `false`）：
- `audioAndVisuals.audio.suppressHeadshotSounds`
- `audioAndVisuals.audio.suppressHitSounds`
- `audioAndVisuals.audio.suppressKillSounds`

- [ ] 分别开启三个开关并命中 / 爆头 / 击杀生物：仅对应反馈音效不再播放，命中与击杀标记（准星反馈）及其他音效不受影响；同时开启 `forceDefaultHitAndKillSounds` 时抑制优先生效
- [ ] 上例开关全部关闭后，命中 / 爆头 / 击杀反馈音效恢复 CGC 原版播放

### F26 动态配件槽

配置项：`general.miscellaneous.dynamicAttachmentSlots`（默认 `false`）。

- [ ] 开启配置并重启/重进世界后，手持枪械打开改装界面：仅显示该枪 `allow_attachment_types` 允许的类别槽位按钮，不允许类别的槽位按钮不再显示（原有槽位坐标保留空位，便于与背包配件列表对齐）
- [ ] 选择允许的类别后，背包可用配件列表仍与所选槽位按钮上下对齐，安装 / 卸载 / 切换类别与关闭配置时一致；切换手持枪械（不同允许类别）重新打开界面后显示的槽位随之变化
- [ ] 关闭配置后恢复 CGC 原版行为：所有类别槽位按钮均显示（不允许类别显示空槽位图标，点击返回概览）

### F27 RPS 显示

配置项：无（未迁移）。

- 无运行时可见行为，无测试项：CGC `core1.20.1` 的枪械提示框 `GunBaseInfoPart` 为空扩展挂点且改装界面无属性面板，不存在 RPM 显示数值与 `%rpm` 提示文本，无法接入（见 `docs/todo/misc-rps.md`）

### F56 更平滑的爬行动画

配置项：`audioAndVisuals.visuals.smootherCrawlAnimation`（默认 `true`）。

- [ ] 默认开启配置：手持允许趴下的枪械在第三人称（F5）趴下 / 起身：站姿与趴姿之间的位移植平滑过渡，不再在姿态切换瞬间跳变
- [ ] 对比关闭配置：趴下 / 起身的位移植恢复 CGC 原版瞬移 / 跳变行为
- [ ] 默认开启配置：原版游泳（入水游泳 / 上岸）第三人称过渡同样平滑（本功能作用于所有玩家 `PlayerRenderer` 的游泳姿态过渡，包含非枪械游泳；关闭配置后恢复原版）
- [ ] 多人 / 旁观视角观察其他玩家趴下 / 起身与游泳：过渡平滑，无模型位置或朝向异常

### F39 真实化散布（Realistic Inaccuracy）

配置项：`gameplay.behaviour.realisticInaccuracy`（默认 `false`）。

- [ ] 关闭配置时作为对照：使用一张 `inaccuracy.stand`/`move`/`sneak`/`prone`/`aim` 差异明显的枪械（如狙击枪、霰弹枪），确认保持 CGC 原版单状态散布
- [ ] 开启配置并重启/重进世界后，分别站立静止、移动、潜行、趴下、满瞄准进度、同时移动+瞄准/潜行射击：散布按所有激活状态相对站立值叠加（站立值 > 0 时叠乘，站立值设为 0 时相加），不再只取单一状态
- [ ] 使用 `inaccuracy.move` 与 `stand` 明显不同的枪械对比开关配置：开启后移动散布使用 `move` 槽位数值（CGC 原版 MOVE 会落到 `OTHER_INACCURACY`/站立档），且安装影响 `OTHER_INACCURACY` 的配件会按比例同步影响移动散布
- [ ] 连续射击使过热值上升：开启后散布仍随 CGC 过热倍率增大，与关闭时过热增长趋势一致
- [ ] 同时开启 F40：站立按倾斜键后散布按潜行档位降低；满瞄准或趴姿时不额外叠加倾斜档位；关闭 F39 仅开 F40 时，倾斜仍按潜行档位重算散布

### F40 倾斜机制重做（Tilt Rework）

配置项：`gameplay.behaviour.tiltRework`（默认 `false`）。
需先在控制设置中为“倾斜枪械”绑定按键；使用 `enable_tilting=true` 且 Lua 脚本读取 `shouldTilting()` / `shouldSlide()` 的枪械。

- [ ] 关闭配置时作为对照：CGC 原版蹲伏触发的倾斜与 F09 倾斜键行为不变
- [ ] 开启配置并重启/重进世界后，蹲下不再自动倾斜（即使 `DisableGunTilting=false`）；站立/移动时按住/切换倾斜键可倾斜，松开（`HOLD`）或再次按键（`TOGGLE`）恢复
- [ ] 倾斜状态变化时客户端出现 `[cgcmtweaks-debug] Synced tilt state: true/false`，服务端出现 `[cgcmtweaks-debug] Tilt state for <玩家名>: true/false`；倾斜期间服务端约每 20 tick 收到一次保持同步
- [ ] 服务端散布校验：开启配置后，站立按倾斜键射击的散布按潜行档位降低（与不倾斜对比）；`enable_tilting=false` 的枪械按倾斜键不进入倾斜且服务端不按潜行档位计算
- [ ] 同时开启 F39（真实化散布）：倾斜作为潜行状态与其他激活状态叠加；满瞄准或趴姿时倾斜不覆盖原有状态
- [ ] 重新进入世界/切换维度后倾斜状态正确复位；切换枪械或打开界面后倾斜状态不残留

### F41 弹匣式换弹（Magazine-Style Reloading）

配置项：`gameplay.behaviour.magazineStyleReloading`（默认 `false`）；`magazineStyleReloadingExclusions`（默认 `tacz:m870`、`tacz:db_short`、`tacz:db_long`）。

- [ ] 关闭配置时作为对照：弹匣为 16/32 时换弹只消耗 16 发备弹并补满至 32/32（CGC 原版行为）
- [ ] 开启配置并重启/重进世界后，弹匣为 16/32 时换弹：消耗 32 发备弹并补满至 32/32；服务端日志出现 `[cgcmtweaks-debug] Discarded magazine for <玩家名> (<枪械ID>): 16->0`
- [ ] 备弹不足时（如弹匣 16/32、备弹仅 10）：换弹后为 10/32（旧弹匣被丢弃，消耗全部 10 发）；备弹为 0 时无法开始换弹
- [ ] 排除列表中的枪械（默认 `tacz:m870` / `tacz:db_short` / `tacz:db_long`，或把测试枪械 ID 加入排除列表）：换弹不丢弃余弹，恢复 16/32 只消耗 16 发的原版行为且无丢弃日志
- [ ] 非 `MAGAZINE` 供弹类型（手动逐发 / 燃料 / 背包直读）枪械不受影响：换弹不丢弃弹匣余弹
- [ ] 已知限制核对：换弹开始后中途取消/切枪打断，旧弹匣余弹不会返还；客户端 HUD 可能短暂显示 0 后同步
- [ ] 创造模式/无限弹药/`free_ammo_feed` 枪械换弹仍可补满且不消耗备弹

### F42 消音器隐藏死亡消息（Suppressors Hide Death Messages）

配置项：`gameplay.behaviour.suppressorsHideDeathMessages`（默认 `false`）。

- [ ] 关闭配置时作为对照：玩家/可驯服动物被消音枪械击杀时，聊天栏正常显示死亡消息
- [ ] 开启配置并重启/重进世界后，使用安装消音（`SILENCED`）或静音（`MUTED`）枪口的枪械击杀另一名玩家：其他玩家聊天栏不再收到该玩家的死亡消息；被击杀玩家自己的死亡界面仍正常显示
- [ ] 开启配置后，消音枪械击杀可驯服动物（狼/猫等）：动物主人不再收到该动物的死亡消息；非消音枪械击杀仍正常显示
- [ ] 非消音枪械或爆炸/间接伤害击杀玩家：聊天栏死亡消息与原来一致

### F43 枪弹保护附魔（Bullet Protection）

配置项：`gameplay.behaviour.bulletProtection`（默认 `false`）。
需在配置文件中确认新键位于 `[gameplay.behaviour]` 段（该段结构本次一并修正，旧分支 F39–F42 的 `gameplay.behaviour.*` 键现与文档路径一致）。

- [ ] 关闭配置时作为对照：玩家穿戴弹射物保护 IV 护甲被 CGC 枪械击中：受到的枪弹伤害与不穿该附魔时一致（不减免）；被骷髅箭等原版弹射物命中仍按原版减免
- [ ] 开启配置并重启/重进世界后，同样穿戴弹射物保护 IV 护甲被 CGC 枪械（`customgun:bullet` / `piercer` 伤害）击中：伤害按附魔等级减免（每级约 8%，IV 约 32%），不穿/穿非弹射物保护附魔护甲时无额外减免
- [ ] 保护（`ALL`）/火焰保护/摔落保护/爆炸保护附魔对枪弹伤害不额外生效（仅弹射物保护生效）；枪械近战/爆炸等非子弹伤害不受影响
- [ ] （说明）`customgun:breaker` / `customgun:overrider` 属原版无视无敌伤害标签，即使在弹射物保护下仍不减免，属预期行为

### F44 末影人躲避子弹

配置项：`gameplay.behaviour.endermenEvadeBullets`（默认 `false`）。

- [ ] 关闭配置时作为对照：使用 CGC 枪械射击末影人：末影人不瞬移，正常受到枪弹伤害（可被击杀）
- [ ] 开启配置并重启/重进世界后，使用 CGC 枪械射击末影人：末影人在子弹命中时触发原版瞬移躲避、不结算该次枪弹伤害（近距离/贴脸情形可能仍命中，属原版瞬移随机失败逻辑）
- [ ] 开启配置后，原版弹射物（箭/雪球/三叉戟等）仍会被末影人躲避；近战、爆炸等非弹射物伤害仍正常伤害末影人
- [ ] 对照更换枪械伤害类型（普通/穿甲/破甲类枪弹）均会触发躲避；关闭配置后恢复不躲避

### F45 无限弹药底部弹匣（Infinite Ammo Disables Consumption）

配置项：`gameplay.behaviour.infiniteAmmoDisablesConsumption`（默认 `false`）。
测试用创造/无限供弹弹药盒可通过指令获得：`/give @s customgun:ammo_box{ammo_count:1,infinite_feed:1b,almighty_ammo:1b}`（全能无限供弹盒，匹配任意枪械；也可用 `ammo_rl:"<枪械弹药资源 ID>"` 指定弹种并去掉 `almighty_ammo`）。

- [ ] 关闭配置时作为对照：背包持有匹配主手枪械的无限供弹弹药盒并射击，弹匣子弹仍正常逐发减少，并消耗备弹
- [ ] 开启配置并重启/重进世界后，主手持枪、背包持有匹配的无限供弹弹药盒（含全能无限盒）连续射击：弹匣内子弹数量保持不变、枪管/备弹不减少，无需换弹；击杀/命中与枪声等正常
- [ ] 将弹药盒换成非无限供弹的普通弹药盒，或换成不匹配当前枪械弹种的无限供弹盒：弹匣仍正常消耗；背包移除弹药盒后立即恢复消耗
- [ ] （已知限制）弹匣为 0 时仍需换弹一次（CGC 开火前检查可消耗弹药数量），补入至少 1 发后即可无限射击；换弹本身仍按 CGC 原流程消耗/补充
- [ ] 多人/专用服务器（双端均安装本模组）：客户端预测与服务端结果一致，不会出现客户端不扣弹而服务端扣弹或反之

### F46 动态俯仰限制（Dynamic Pitch Limit）

配置项：`gameplay.crawl.dynamicPitchLimit`（默认 `false`）。
需使用 CGC Prone（手持 `enable_prone` 为 `true` 的枪械并趴下），且 CGC 客户端配置 `enablePronePitchLimit=true`（默认）、`maxPronePitch=25`（默认）。

- [ ] 关闭配置时作为对照：趴下持枪，鼠标上抬时仰角限制在 CGC 固定上限（默认 25°），向下限制在 `minPronePitch`（默认 -20°）
- [ ] 开启配置并重启/重进世界后，在开阔处趴下（沿视线向前 1.5 格内未命中方块）：俯仰限制与关闭配置一致
- [ ] 开启配置后，面向约 1 格及更远的方块趴下：鼠标上抬被收紧到更小仰角（命中距离约 1 格及以上时上限接近水平 0°；命中距离约 0.95 格时约 18°），无法再抬到固定 25°；向下限制 -20° 不变
- [ ] 转身离开方块使视线 1.5 格内未命中方块后，仰角上限恢复 25°；方块被移除/放置后限制随下一帧射线检测更新
- [ ] 未趴下、未持枪、或 CGC `enablePronePitchLimit=false` 时动态限制不生效；关闭配置后恢复 CGC 固定限制
- [ ] 服务端校验：开启配置并面向近处方块、仰角处于动态上限与固定上限之间时尝试射击：客户端视角被夹取，服务端也按动态上限拒绝越界射击；正常允许角度内可射击（方块边缘因朝向同步可能存在极少数误判，范围沿用 CGC 5° 容差）
- [ ] （说明）命中距离小于 `cos(maxPronePitch)`（默认约 0.906 格）时动态角度大于固定上限，仍按固定上限限制；这是对上游 `acos(距离)` 公式做单位/定义域修正后的预期行为

### F07 卸弹（Unload）

配置项（均默认 `true`）：`keyActions.unload.enabled`、`keyActions.unload.unloadRoundInChamber`。
需先在控制设置（分类“自定义枪械永续: 射手”）为“卸弹”绑定按键；默认不绑定。

- [ ] 手持装填了弹匣与膛内弹的枪械，在空闲状态按卸弹键：弹匣子弹按 CGC 既有流向退到背包，背包放不下时掉落到世界；枪管子弹被清空（`unloadRoundInChamber=true`），服务端日志出现 `[cgcmtweaks-debug] Unloaded gun for ...`（CGC 无卸弹动画/音效，属已知限制）
- [ ] 将 `unloadRoundInChamber` 改为 `false` 并重启/重进世界后重复卸弹：弹匣子弹仍被卸出，枪管子弹保留不变
- [ ] 将 `enabled` 改为 `false` 后按卸弹键：不触发卸弹；恢复 `true` 后生效
- [ ] 换弹、瞄准、拉栓、近战前摇、冲刺或持有 `cgcmtweaks:disarm` 效果（含 Cuffed 束缚禁用物品时）按卸弹键：不触发卸弹；解除状态后可正常卸弹
- [ ] （已知限制核对）使用虚拟备弹、燃料供弹或背包直读供弹的枪械：不崩溃；燃料/背包直读不返还子弹，虚拟备弹沿用 CGC `retrieveAmmoFromGun` 行为（弹匣不自动清零）

### F08 降低灵敏度（Reduce Sensitivity）

配置项：`keyActions.reduceSensitivity.type`（`HOLD`/`TOGGLE`，默认 `HOLD`）、`sensitivityMultiplier`（0.0–1.0，默认 `0.5`）、`disableWhileAiming`（默认 `false`）。
需先在控制设置（分类“自定义枪械永续: 射手”）为“降低灵敏度”绑定按键；默认不绑定。

- [ ] 主手持枪并按住降低灵敏度键（`HOLD`）：鼠标视角移动明显按 `0.5` 倍变慢；松开后恢复正常；主手非枪械时按键不改变灵敏度
- [ ] 将 `type` 改为 `TOGGLE` 并重启/重进世界后按一次降低灵敏度键：保持降低灵敏度；再按一次恢复；打开背包/暂停界面后返回仍保持之前切换状态
- [ ] 将 `sensitivityMultiplier` 改为 `0.2`：降低效果随之变化；改为 `1.0` 时恢复原灵敏度
- [ ] 将 `disableWhileAiming` 改为 `true` 并按住降低灵敏度键：开始瞄准过程中灵敏度逐步恢复到正常值（瞄准进度满时接近正常），退出瞄准后重新降低
- [ ] 与 CGC 原有开镜缩放同时使用（默认 `HOLD`）：开镜时灵敏度缩放与降低灵敏度叠加正常，无视角跳动/反转或趴姿俯仰限制失效

### F09 倾斜枪械（Tilt Gun）

配置项：`keyActions.tiltGun.type`（`HOLD`/`TOGGLE`，默认 `HOLD`）、`cancelSprint`（默认 `true`）、`reduceSensitivity`（默认 `true`）。
需先在控制设置（分类“自定义枪械永续: 射手”）为“倾斜枪械”绑定按键；默认不绑定。

- [ ] 使用 `enable_tilting` 为 `true` 且 Lua 动画脚本读取 `shouldTilting()` / `shouldSlide()` 的枪械，站立并按住倾斜键：枪械进入倾斜姿态；松开恢复（`HOLD`）；蹲伏原有倾斜行为保持不变
- [ ] 将 `type` 改为 `TOGGLE` 后按一次倾斜键保持倾斜，再按一次恢复
- [ ] `cancelSprint=true`：斜向移动/前进冲刺时按住倾斜键，立即取消冲刺，并在按住期间无法重新开始冲刺；设为 `false` 后冲刺时按倾斜键不进入倾斜（上游语义），停止冲刺后可正常倾斜；同时验证 `LocalPlayer` 无法开始冲刺
- [ ] `reduceSensitivity=true`（默认）并绑定/按住倾斜键：倾斜同时鼠标灵敏度按 F08 倍率降低；将其设为 `false` 后倾斜不再降低灵敏度
- [ ] 将 CGC 客户端配置 `DisableGunTilting` 设为 `true`（默认）：蹲伏不再倾斜，但站立按倾斜键仍可倾斜（倾斜键为独立主动触发来源）；再验证 `enable_tilting=false` 的枪械无论蹲伏或按键均不倾斜
- [ ] 对照测试：CGC 无服务端倾斜状态同步（仅客户端视觉/动画），不影响服务端射击、命中与移动判定

### F14 Cuffed 兼容

配置项：`general.compatibility.cuffedCompat`（默认 `true`）。

- 未安装 Cuffed 时无运行时可见行为，无测试项；仅确认正常启动与持枪操作不崩溃、日志无 Cuffed 相关异常。
- 已安装 Cuffed 时：
  - [ ] 被 Cuffed 束缚且 `restraintsDisabledItemUse()` 为 `true` 时，尝试瞄准/缩放、射击、换弹、拉栓、近战、趴下、切换开火模式、检视、改装与 F07 卸弹：均被禁止（与持有 `cgcmtweaks:disarm` 效果一致）
  - [ ] 将 `general.compatibility.cuffedCompat` 改为 `false` 并重启/重进世界：同样的 Cuffed 束缚状态不再阻止枪械操作
  - [ ] 未安装 Cuffed 或使用不匹配版本时：不崩溃；版本/API 不符时日志最多出现一次 `[cgcmtweaks-debug] Cuffed compatibility disabled: ...` 并自动降级（不刷屏）

## 堆积测试

### 来源：`feature/status-effects-and-command`

> 归档记录：[docs/branchs/feature/status-effects-and-command.md](docs/branchs/feature/status-effects-and-command.md)

#### F04 缴械（Disarm）

- [x] 牛奶等常规方式不能清除该效果

#### F06 指令 `/cgcmtweaks refill_ammo`

- [x] 无权限（权限等级 < 2）执行被拒绝

## 调试指令

指令需要权限等级 2：

| 指令 | 用途 |
| --- | --- |
| `/cgcmtweaks refill_ammo [targets]` | F06：补满目标枪械弹匣与枪管子弹 |
| `/cgcmtweaks debug status` | 输出效果注册与执行者当前效果状态 |
| `/cgcmtweaks debug disarm <seconds>` | 给执行者施加 `cgcmtweaks:disarm` 效果（F04） |
| `/cgcmtweaks debug endless_ammo <seconds>` | 给执行者施加 `cgcmtweaks:endless_ammo` 效果（F05） |
| `/cgcmtweaks debug clear` | 移除执行者身上的测试效果 |
