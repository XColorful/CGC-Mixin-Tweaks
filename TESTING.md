# 测试清单（TESTING）

> 本文件是游戏内测试的主清单，测试时直接勾选：`- [x]` 通过，`- [!]` 未通过（在条目下补充现象或日志片段），保持 `- [ ]` 表示待测试。
> 分支提交记录、已知限制与 PR 进度见 [docs/branchs/feature/status-effects-and-command.md](docs/branchs/feature/status-effects-and-command.md)。
> 当前分支：`feature/status-effects-and-command`；已完成编译与 jar 构建验证，以下 **全部为待运行时测试**。

## 测试环境与调试指令

- 构建产物：`forge-compat/build/libs/` 下的 jar；需与 Custom Gun Continued 一起安装，且**客户端与服务端同时安装**。
- 测试后检查游戏目录的 `debug.log` 是否有新增内容，搜索 `[cgcmtweaks-debug]`、`ERROR`、`Exception`、`Mixin`。
- 指令需要权限等级 2：

| 指令 | 用途 |
| --- | --- |
| `/tacztweaks refill_ammo [targets]` | F06：补满目标枪械弹匣与枪管子弹 |
| `/tacztweaks debug status` | 输出效果注册与执行者当前效果状态 |
| `/tacztweaks debug disarm <seconds>` | 给执行者施加 `cgcmtweaks:disarm` 效果（F04） |
| `/tacztweaks debug endless_ammo <seconds>` | 给执行者施加 `cgcmtweaks:endless_ammo` 效果（F05） |
| `/tacztweaks debug clear` | 移除执行者身上的测试效果 |

## F04 缴械（Disarm）

- [ ] 效果可正常注册，`/tacztweaks debug disarm 60`（或 `/effect give <player> cgcmtweaks:disarm`）生效，`/tacztweaks debug status` 显示 `disarm=true`
- [ ] 牛奶等常规方式不能清除该效果
- [ ] 持有期间服务端与客户端均禁止：瞄准/缩放、拉栓、趴下、近战、换弹、切换开火模式、射击、检视
- [ ] 持有期间禁止改装与配件装卸（客户端按键与服务端消息校验都应拦截）
- [ ] 效果结束后各项枪械操作恢复正常（可用 `/tacztweaks debug clear` 或等待持续时间结束）

## F05 无尽弹药（Endless Ammo）

- [ ] `/tacztweaks debug endless_ammo 60` 生效，`/tacztweaks debug status` 显示 `endlessAmmo=true`
- [ ] 持有期间射击不消耗背包弹药/弹匣/枪管子弹，且可连续射击
- [ ] 持有期间换弹不消耗备弹并补满弹匣
- [ ] 无该效果时行为与 CGC 原版一致（含创造模式绕过逻辑不变）

## F06 指令 `/tacztweaks refill_ammo`

- [ ] 无权限（权限等级 < 2）执行被拒绝
- [ ] `/tacztweaks refill_ammo` 补满执行者背包内全部枪械的弹匣与枪管子弹
- [ ] `/tacztweaks refill_ammo <targets>` 支持多目标与选择器
- [ ] 配件扩容后的弹匣容量计算正确
- [ ] 中英文成功提示文本显示正常

## 调试指令与日志

- [ ] `/tacztweaks debug status`、`disarm`、`endless_ammo`、`clear` 均可执行并输出预期提示
- [ ] 执行 debug 指令后 `debug.log` 出现对应 `[cgcmtweaks-debug]` 日志行
