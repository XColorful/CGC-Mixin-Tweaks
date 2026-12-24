# 测试清单（TESTING）

> 本文件只列出**你可以手动在游戏中验证**的项目；日志、Mixin 注入等由 Agent 检查，不列在这里。
> 条目格式：`- [ ]` 待测试，`- [!]` 未通过（在条目下补充现象）。
> 根目录清单分为两节：`## 当前测试` 记录当前分支新增功能的待测试项；`## 堆积测试` 记录早期分支累积且尚未测试的项目，并保留来源分支标签与记录链接。
> 测试通过（`[x]`）后条目会移出本文件并归档到对应分支记录文档；分支提交记录、已知限制与 PR 进度见 `docs/branchs/<分支名>.md`。

## 当前测试

> 当前分支：`feature/gameplay-handling`（分支记录：[docs/branchs/feature/gameplay-handling.md](docs/branchs/feature/gameplay-handling.md)）。

### F32 换弹打断射击

配置项：`gameplay.handling.reloadInterruptsShooting`（默认 `true`，见 `config/cgcmtweaks-server.toml`）。

- [ ] 开启配置后，射击后立即按换弹键可在射击冷却/射击状态锁期间开始换弹，客户端与服务端均接受
- [ ] 关闭配置后，射击冷却期间按换弹键仍被阻止，行为与 CGC 原版一致

### F33 切换开火模式打断射击

配置项：`gameplay.handling.fireSelectInterruptsShooting`（默认 `true`，见 `config/cgcmtweaks-server.toml`）。

- [ ] 开启配置后，射击后立即按切换开火模式键可在射击状态锁期间切换开火模式，客户端表现与服务端状态一致
- [ ] 关闭配置后，射击状态锁期间切换开火模式仍被阻止，行为与 CGC 原版一致

### F35 水下禁用枪械

配置项：`gameplay.handling.disableUnderwater`（默认 `false`，见 `config/cgcmtweaks-server.toml`，修改后需重启）。

- [ ] 开启配置后，玩家眼部浸入水中（`Entity#isUnderWater`）时无法射击，客户端与服务端均拒绝
- [ ] 离开水面后可正常射击；关闭配置后水下射击行为与 CGC 原版一致

### F36 划船时禁用枪械

配置项：`gameplay.handling.disableWhileRowing`（默认 `false`，见 `config/cgcmtweaks-server.toml`，修改后需重启）。

- [ ] 开启配置后，乘坐船并拨桨（按住前进/转向键）时无法使用枪械操作（射击、换弹、瞄准、拉栓、近战、检视、改装等），双端表现一致
- [ ] 开启配置后，乘坐船按住后退键（S，含后退同时转向）划船时同样无法使用枪械操作，双端表现一致（2026-12-24 新增后退判定，需复测）
- [ ] 停止拨桨或仅乘船未拨桨时，枪械操作恢复可用
- [ ] 关闭配置后，划船时的枪械操作行为与 CGC 原版一致

### F38 冒险模式禁用改装

配置项：`gameplay.handling.disableRefitOnAdventure`（默认 `false`，见 `config/cgcmtweaks-server.toml`，修改后需重启）。

- [ ] 开启配置后，冒险模式下按改装键无法打开改装界面
- [ ] 开启配置后，冒险模式下服务端拒绝配件安装/卸载/激光颜色改装请求（无法绕过客户端）
- [ ] 生存 / 创造模式下仍可正常改装；关闭配置后冒险模式行为与 CGC 原版一致

## 堆积测试

### 来源：`feature/status-effects-and-command`

> 归档记录：[docs/branchs/feature/status-effects-and-command.md](docs/branchs/feature/status-effects-and-command.md)

#### F04 缴械（Disarm）

- [ ] 牛奶等常规方式不能清除该效果

#### F06 指令 `/cgcmtweaks refill_ammo`

- [ ] 无权限（权限等级 < 2）执行被拒绝

## 调试指令

指令需要权限等级 2：

| 指令 | 用途 |
| --- | --- |
| `/cgcmtweaks refill_ammo [targets]` | F06：补满目标枪械弹匣与枪管子弹 |
| `/cgcmtweaks debug status` | 输出效果注册与执行者当前效果状态 |
| `/cgcmtweaks debug disarm <seconds>` | 给执行者施加 `cgcmtweaks:disarm` 效果（F04） |
| `/cgcmtweaks debug endless_ammo <seconds>` | 给执行者施加 `cgcmtweaks:endless_ammo` 效果（F05） |
| `/cgcmtweaks debug clear` | 移除执行者身上的测试效果 |
