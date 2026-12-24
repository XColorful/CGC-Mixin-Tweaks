# 测试清单（TESTING）

> 本文件只列出**你可以手动在游戏中验证**的项目；日志、Mixin 注入等由 Agent 检查，不列在这里。
> 条目格式：`- [ ]` 待测试，`- [!]` 未通过（在条目下补充现象）。
> 根目录清单分为两节：`## 当前测试` 记录当前分支新增功能的待测试项；`## 堆积测试` 记录早期分支累积且尚未测试的项目，并保留来源分支标签与记录链接。
> 测试通过（`[x]`）后条目会移出本文件并归档到对应分支记录文档；分支提交记录、已知限制与 PR 进度见 `docs/branchs/<分支名>.md`。

## 当前测试

> 当前分支：`feature/visual-handling`（分支记录：[docs/branchs/feature/visual-handling.md](docs/branchs/feature/visual-handling.md)）。
> 2026-12-24：F53、F54、F57 前两项与 F22 已通过并归档到分支记录；本轮新增音频功能 F48–F52（配置/代码已构建，待游戏内手动测试）。F21（CGC 已内置）、F23（不适用）无运行时可见行为，无测试项。

配置位于 `config/cgcmtweaks-server.toml`（服务端配置，修改后需重启/重新进入世界使客户端同步）。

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
