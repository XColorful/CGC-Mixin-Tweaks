[English](#English)

# 功能说明
> wiki 版本：`0.0.0`.1

本模组需要与 [Custom Gun Continued](https://github.com/XColorful/Custom-Gun-Continued) 一同安装，且服务端与客户端都需要安装本模组。

## 功能列表

| 编号 | 功能 | 说明 |
| --- | --- | --- |
| F04 | 缴械效果（Disarm） | 注册状态效果 `cgcmtweaks:disarm`。持有期间服务端与客户端均禁止瞄准/缩放、拉栓、趴下、近战、换弹、切换开火模式、射击、检视、改装与配件装卸；该效果为标记效果，不能通过牛奶等常规方式清除 |
| F05 | 无尽弹药效果（Endless Ammo） | 注册状态效果 `cgcmtweaks:endless_ammo`。持有期间射击不消耗弹药（含枪管与弹匣），换弹不消耗备弹并补满弹匣 |
| F06 | 指令 `/cgcmtweaks refill_ammo` | 权限等级 2，补满目标玩家背包内全部枪械的弹匣与枪管子弹，支持 `[targets]` 多目标选择 |

## 状态效果

- `cgcmtweaks:disarm`：有害效果，仅作为标记使用，不可被常规方式清除
- `cgcmtweaks:endless_ammo`：有益效果，仅作为标记使用，不可被常规方式清除

状态效果暂未提供自定义图标贴图。

# English
> wiki version: `0.0.0`.1

This mod requires [Custom Gun Continued](https://github.com/XColorful/Custom-Gun-Continued) and must be installed on both the server and the client.

## Features

| ID | Feature | Description |
| --- | --- | --- |
| F04 | Disarm effect | Registers status effect `cgcmtweaks:disarm`. While active, both server and client block aiming/zooming, bolting, going prone, melee, reloading, switching fire mode, shooting, inspecting, refitting and attachment install/removal; it is a flag effect and cannot be removed by milk or other regular means |
| F05 | Endless Ammo effect | Registers status effect `cgcmtweaks:endless_ammo`. While active, shooting does not consume ammo (barrel or magazine), and reloading does not consume reserve ammo and refills the magazine |
| F06 | `/cgcmtweaks refill_ammo` command | Permission level 2; refills magazine and barrel ammo for all guns in target players' inventories, supports `[targets]` selection |

## Status effects

- `cgcmtweaks:disarm`: harmful flag-only effect, not removable by regular means
- `cgcmtweaks:endless_ammo`: beneficial flag-only effect, not removable by regular means

Custom effect icons are not included yet.
