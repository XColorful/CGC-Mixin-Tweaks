[English](#English)

# 调试指令
> wiki 版本：`0.0.0`.1

## 服务端指令

### 补满弹药
> _/cgcmtweaks refill_ammo [targets]_

补满目标玩家背包内全部枪械的弹匣与枪管子弹
- `targets`（目标选择器）：目标玩家列表，未指定时作用于执行者

### 查看状态
> _/cgcmtweaks debug status_

输出状态效果注册状态、执行者当前是否持有 `disarm` / `endless_ammo`
- 结果以 `[cgcmtweaks-debug]` 前缀写入日志

### 给予缴械效果
> _/cgcmtweaks debug disarm [seconds]_

给执行者施加指定秒数的 `cgcmtweaks:disarm` 效果
- `seconds`（整数，1~3600）：持续时间（秒）

### 给予无尽弹药效果
> _/cgcmtweaks debug endless_ammo [seconds]_

给执行者施加指定秒数的 `cgcmtweaks:endless_ammo` 效果
- `seconds`（整数，1~3600）：持续时间（秒）

### 清除测试效果
> _/cgcmtweaks debug clear_

移除执行者身上的 `disarm` 与 `endless_ammo` 效果

# English
> wiki version: `0.0.0`.1

## Server command

### Refill ammo
> _/cgcmtweaks refill_ammo [targets]_

Refill magazine and barrel ammo for all guns in target players' inventories
- `targets` (Target selector): Target player list; defaults to the executor when omitted

### Show status
> _/cgcmtweaks debug status_

Print effect registration status and whether the executor currently has `disarm` / `endless_ammo`
- The result is logged with the `[cgcmtweaks-debug]` prefix

### Apply disarm effect
> _/cgcmtweaks debug disarm [seconds]_

Apply `cgcmtweaks:disarm` to the executor for the given duration
- `seconds` (integer, 1~3600): Duration in seconds

### Apply endless ammo effect
> _/cgcmtweaks debug endless_ammo [seconds]_

Apply `cgcmtweaks:endless_ammo` to the executor for the given duration
- `seconds` (integer, 1~3600): Duration in seconds

### Clear test effects
> _/cgcmtweaks debug clear_

Remove `disarm` and `endless_ammo` from the executor
