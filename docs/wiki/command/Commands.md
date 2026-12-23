[English](#English)

# 指令说明
> wiki 版本：`0.0.0`.1

## 补满弹药
> _/cgcmtweaks refill_ammo [targets]_

权限等级 2。补满目标玩家背包内全部枪械的弹匣（`getMagAmmoLimit`）与枪管子弹；未指定目标时作用于执行者。

## 调试指令

以下指令需要权限等级 2，执行结果会以 `[cgcmtweaks-debug]` 前缀写入日志。

### 查看状态
> _/cgcmtweaks debug status_

输出状态效果注册状态、执行者当前是否持有 `disarm` / `endless_ammo`。

### 给予缴械效果
> _/cgcmtweaks debug disarm [seconds]_

给执行者施加指定秒数的 `cgcmtweaks:disarm` 效果。
- `seconds`（整数，1–3600）：持续时间（秒）

### 给予无尽弹药效果
> _/cgcmtweaks debug endless_ammo [seconds]_

给执行者施加指定秒数的 `cgcmtweaks:endless_ammo` 效果。
- `seconds`（整数，1–3600）：持续时间（秒）

### 清除测试效果
> _/cgcmtweaks debug clear_

移除执行者身上的 `disarm` 与 `endless_ammo` 效果。

# English
> wiki version: `0.0.0`.1

## Refill ammo
> _/cgcmtweaks refill_ammo [targets]_

Permission level 2. Refills magazine (`getMagAmmoLimit`) and barrel ammo for all guns in target players' inventories; defaults to the executor when no target is given.

## Debug commands

The following commands require permission level 2 and log with the `[cgcmtweaks-debug]` prefix.

### Show status
> _/cgcmtweaks debug status_

Prints effect registration status and whether the executor currently has `disarm` / `endless_ammo`.

### Apply disarm effect
> _/cgcmtweaks debug disarm [seconds]_

Applies `cgcmtweaks:disarm` to the executor for the given duration.
- `seconds` (integer, 1–3600): Duration in seconds

### Apply endless ammo effect
> _/cgcmtweaks debug endless_ammo [seconds]_

Applies `cgcmtweaks:endless_ammo` to the executor for the given duration.
- `seconds` (integer, 1–3600): Duration in seconds

### Clear test effects
> _/cgcmtweaks debug clear_

Removes `disarm` and `endless_ammo` from the executor.
