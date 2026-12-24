# 测试清单（TESTING）

> 本文件只列出**你可以手动在游戏中验证**的项目；日志、Mixin 注入等由 Agent 检查，不列在这里。
> 条目格式：`- [ ]` 待测试，`- [!]` 未通过（在条目下补充现象）。
> 根目录清单分为两节：`## 当前测试` 记录当前分支新增功能的待测试项；`## 堆积测试` 记录早期分支累积且尚未测试的项目，并保留来源分支标签与记录链接。
> 测试通过（`[x]`）后条目会移出本文件并归档到对应分支记录文档；分支提交记录、已知限制与 PR 进度见 `docs/branchs/<分支名>.md`。

## 当前测试

> 当前分支：`feature/visual-handling`（分支记录：[docs/branchs/feature/visual-handling.md](docs/branchs/feature/visual-handling.md)）。
> 2026-12-24：F53、F54、F57 前两项与 F22 已通过并归档到分支记录；本轮新增音频功能 F48–F52（配置/代码已构建，待游戏内手动测试）。F21（CGC 已内置）、F23（不适用）、F27（阻塞，CGC 无射速显示，无运行时可见行为）无测试项；本轮新增 F26 动态配件槽与 F56 更平滑的爬行动画（配置/代码已构建，待游戏内手动测试）。本轮另新增按键动作 F07–F09 与 Cuffed 兼容 F14（配置/代码已构建，待游戏内手动测试；F14 未安装 Cuffed 时无运行时可见行为）。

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
