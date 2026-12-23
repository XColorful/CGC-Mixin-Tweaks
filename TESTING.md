# 测试清单（TESTING）

> 本文件只列出**你可以手动在游戏中验证**的项目；日志、Mixin 注入等由 Agent 检查，不列在这里。
> 测试时直接勾选：`- [x]` 通过，`- [!]` 未通过（在条目下补充现象），保持 `- [ ]` 表示待测试。
> 分支提交记录、已知限制与 PR 进度见 [docs/branchs/feature/status-effects-and-command.md](docs/branchs/feature/status-effects-and-command.md)。
> 当前分支：`feature/status-effects-and-command`；目前尚未进行运行时测试。

## 调试指令

指令需要权限等级 2：

| 指令 | 用途 |
| --- | --- |
| `/cgcmtweaks refill_ammo [targets]` | F06：补满目标枪械弹匣与枪管子弹 |
| `/cgcmtweaks debug status` | 输出效果注册与执行者当前效果状态 |
| `/cgcmtweaks debug disarm <seconds>` | 给执行者施加 `cgcmtweaks:disarm` 效果（F04） |
| `/cgcmtweaks debug endless_ammo <seconds>` | 给执行者施加 `cgcmtweaks:endless_ammo` 效果（F05） |
| `/cgcmtweaks debug clear` | 移除执行者身上的测试效果 |

## 手动测试

### F04 缴械（Disarm）

- [ ] 效果可正常注册，`/cgcmtweaks debug disarm 60`（或 `/effect give <player> cgcmtweaks:disarm`）生效
- [ ] 牛奶等常规方式不能清除该效果
- [ ] 持有期间服务端与客户端均禁止：瞄准/缩放、拉栓、趴下、近战、换弹、切换开火模式、射击、检视
- [ ] 持有期间禁止改装与配件装卸（客户端按键与服务端消息校验都应拦截）
- [ ] 效果结束后各项枪械操作恢复正常（可用 `/cgcmtweaks debug clear` 或等待持续时间结束）

### F05 无尽弹药（Endless Ammo）

- [ ] `/cgcmtweaks debug endless_ammo 60` 生效
- [ ] 持有期间射击不消耗背包弹药/弹匣/枪管子弹，且可连续射击
- [ ] 持有期间换弹不消耗备弹并补满弹匣
- [ ] 无该效果时行为与 CGC 原版一致（含创造模式绕过逻辑不变）

### F06 指令 `/cgcmtweaks refill_ammo`

- [ ] 无权限（权限等级 < 2）执行被拒绝
- [ ] `/cgcmtweaks refill_ammo` 补满执行者背包内全部枪械的弹匣与枪管子弹
- [ ] `/cgcmtweaks refill_ammo <targets>` 支持多目标与选择器
- [ ] 配件扩容后的弹匣容量计算正确
- [ ] 中英文成功提示文本显示正常

### 调试指令

- [ ] `/cgcmtweaks debug status`、`disarm`、`endless_ammo`、`clear` 均可执行并显示预期提示
