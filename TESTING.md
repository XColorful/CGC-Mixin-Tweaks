# 测试清单（TESTING）

> 本文件只列出**你可以手动在游戏中验证**的项目；日志、Mixin 注入等由 Agent 检查，不列在这里。
> 条目格式：`- [ ]` 待测试，`- [!]` 未通过（在条目下补充现象）。
> 根目录清单分为两节：`## 当前测试` 记录当前分支新增功能的待测试项；`## 堆积测试` 记录早期分支累积且尚未测试的项目，并保留来源分支标签与记录链接。
> 测试通过（`[x]`）后条目会移出本文件并归档到对应分支记录文档；分支提交记录、已知限制与 PR 进度见 `docs/branchs/<分支名>.md`。

## 当前测试

> 当前分支：`feature/visual-handling`（分支记录：[docs/branchs/feature/visual-handling.md](docs/branchs/feature/visual-handling.md)）。
> 2026-12-24：F53、F54、F57 已实现并完成编译/重混淆，待游戏内手动测试；本轮另处理 F21（CGC 已内置，无需测试）、F22（禁用子弹剔除，新增待测项）、F23（不适用，无需测试）。

配置位于 `config/cgcmtweaks-server.toml`（服务端配置，修改后需重启/重新进入世界使客户端同步）。

### F53 换弹时停止瞄准

配置项：`audioAndVisuals.visuals.stopAimingWhileReloading`（默认 `false`）。

- [x] 开启配置后，在瞄准状态下开始换弹（或换弹期间尝试瞄准）：换弹期间退出瞄准且无法进入瞄准，客户端与服务端瞄准状态一致
- [x] 换弹结束前约 500ms（收尾阶段）或换弹完成后可重新进入瞄准；按住瞄准模式下换弹结束后保持按住可自动恢复瞄准，切换瞄准模式下再次按瞄准键可恢复
- [x] 关闭配置后，换弹期间瞄准行为与 CGC 原版一致

### F54 拉栓时停止瞄准

配置项：`audioAndVisuals.visuals.stopAimingWhileBolting`（默认 `false`）。

- [x] 开启配置后，使用栓动枪在瞄准状态下射击触发拉栓：拉栓期间退出瞄准且无法进入瞄准，客户端与服务端瞄准状态一致
- [x] 拉栓结束后可重新进入瞄准；关闭配置后拉栓期间瞄准行为与 CGC 原版一致

### F57 取消检视

配置项：`audioAndVisuals.visuals.cancelInspection`（默认 `true`）。

- [ ] 开启配置后，按检视键开始检视，3 秒内再次按检视键：检视动画取消并回到闲置状态、准星恢复、检视音效停止，不会重新播放检视动画（待重测；上次失败现象：3秒内再按一次无反应，按第二次会重新检视）
- [x] 超过 3 秒窗口后再次按检视键会重新开始检视动画；关闭配置后再次按检视键的行为与 CGC 原版一致
- [ ] 使用默认 TaCZ Lua 脚本的枪械可正常取消检视；使用自定义 Lua 脚本且未处理 `inspect_retreat` 时仅确认输入不会叠加/重播检视（动画与准星会取消，但脚本状态机未退出检视态属已知限制）

### F22 禁用子弹剔除

配置项：`general.fixes.disableBulletCulling`（默认 `true`）。

- [ ] 开启配置后，快速射击/连续射击并在视野边缘观察曳光弹与弹丸：子弹在靠近屏幕边缘及离屏时仍持续渲染，不因视锥剔除突然消失；大量同屏子弹下无明显卡顿
- [ ] 关闭配置并重启/重新进入世界后，子弹恢复 CGC 原版视锥剔除行为（视野外子弹不再渲染）
- [ ] F21（配件兼容性检查）与 F23（枪械工作台界面崩溃）在 CGC 上无对应可运行行为，无需游戏内测试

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
