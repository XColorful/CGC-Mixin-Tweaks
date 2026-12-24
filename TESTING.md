# 测试清单（TESTING）

> 本文件只列出**你可以手动在游戏中验证**的项目；日志、Mixin 注入等由 Agent 检查，不列在这里。
> 本文件只保留待验证的手动测试项：`- [ ]` 待测试，`- [!]` 未通过（在条目下补充现象）；已测试通过的项目已移出并记录在 [docs/branchs/feature/status-effects-and-command.md](docs/branchs/feature/status-effects-and-command.md)。
> 分支提交记录、已知限制与 PR 进度见同一分支文档。
> 当前分支：`feature/status-effects-and-command`；2026-12-24 首轮游戏内测试已通过项已归档。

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

- [ ] 牛奶等常规方式不能清除该效果

### F06 指令 `/cgcmtweaks refill_ammo`

- [ ] 无权限（权限等级 < 2）执行被拒绝
