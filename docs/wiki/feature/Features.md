[English](#English)

# 功能说明
> wiki 版本：`0.0.0`.10

本模组需要与 [Custom Gun Continued](https://github.com/XColorful/Custom-Gun-Continued) 一同安装，且服务端与客户端都需要安装本模组。

## 功能列表

| 编号 | 功能 | 说明 |
| --- | --- | --- |
| F04 | 缴械效果（Disarm） | 注册状态效果 `cgcmtweaks:disarm`。持有期间服务端与客户端均禁止瞄准/缩放、拉栓、趴下、近战、换弹、切换开火模式、射击、检视、改装与配件装卸；该效果为标记效果，不能通过牛奶等常规方式清除 |
| F05 | 无尽弹药效果（Endless Ammo） | 注册状态效果 `cgcmtweaks:endless_ammo`。持有期间射击不消耗弹药（含枪管与弹匣），换弹不消耗备弹并补满弹匣 |
| F06 | 指令 `/cgcmtweaks refill_ammo` | 权限等级 2，补满目标玩家背包内全部枪械的弹匣与枪管子弹，支持 `[targets]` 多目标选择 |
| F32 | 换弹打断射击 | 允许在射击期间或射击冷却期间开始换弹（配置项 `gameplay.handling.reloadInterruptsShooting`，默认开启） |
| F33 | 切换开火模式打断射击 | 允许在射击期间切换开火模式（配置项 `gameplay.handling.fireSelectInterruptsShooting`，默认开启） |
| F35 | 水下禁用枪械 | 眼部浸入水中时禁止射击（配置项 `gameplay.handling.disableUnderwater`，默认关闭） |
| F36 | 划船时禁用枪械 | 乘船前进、转向或后退划桨时禁用射击、换弹、瞄准等枪械操作（配置项 `gameplay.handling.disableWhileRowing`，默认关闭） |
| F38 | 冒险模式禁用改装 | 冒险模式下禁止打开改装界面与进行配件改装（配置项 `gameplay.handling.disableRefitOnAdventure`，默认关闭） |
| F53 | 换弹时停止瞄准 | 换弹期间退出并禁止瞄准，换弹结束前 500ms 可提前恢复（配置项 `audioAndVisuals.visuals.stopAimingWhileReloading`，默认关闭） |
| F54 | 拉栓时停止瞄准 | 拉栓期间退出并禁止瞄准，拉栓结束后恢复（配置项 `audioAndVisuals.visuals.stopAimingWhileBolting`，默认关闭） |
| F57 | 取消检视 | 检视开始后 3 秒内再次按检视键可立即取消检视动画、恢复准星并停止检视音效；不处理 `inspect_retreat` 的自定义 Lua 脚本可能不会退出检视状态机（配置项 `audioAndVisuals.visuals.cancelInspection`，默认开启） |
| F22 | 禁用子弹剔除 | 关闭子弹实体的视锥体剔除，避免曳光弹/弹丸在视野边缘或快速移动时消失（配置项 `general.fixes.disableBulletCulling`，默认开启） |

## 配置

配置文件：`config/cgcmtweaks-server.toml`（服务端配置，Forge 自动同步到客户端）。

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `gameplay.handling.reloadInterruptsShooting` | `true` | 允许在射击期间或射击冷却期间开始换弹 |
| `gameplay.handling.fireSelectInterruptsShooting` | `true` | 允许在射击期间切换开火模式 |
| `gameplay.handling.disableUnderwater` | `false` | 眼部浸入水中时禁止射击 |
| `gameplay.handling.disableWhileRowing` | `false` | 乘船前进、转向或后退划桨时禁止枪械操作 |
| `gameplay.handling.disableRefitOnAdventure` | `false` | 冒险模式下禁止枪械改装 |
| `audioAndVisuals.visuals.stopAimingWhileReloading` | `false` | 换弹期间退出并禁止瞄准，换弹结束前 500ms 可提前恢复 |
| `audioAndVisuals.visuals.stopAimingWhileBolting` | `false` | 拉栓期间退出并禁止瞄准，拉栓结束后恢复 |
| `audioAndVisuals.visuals.cancelInspection` | `true` | 检视开始后 3 秒内再次按检视键取消检视动画 |
| `general.fixes.disableBulletCulling` | `true` | 关闭子弹实体的视锥体剔除，始终渲染子弹 |

## 状态效果

- `cgcmtweaks:disarm`：有害效果，仅作为标记使用，不可被常规方式清除
- `cgcmtweaks:endless_ammo`：有益效果，仅作为标记使用，不可被常规方式清除

状态效果暂未提供自定义图标贴图。

# English
> wiki version: `0.0.0`.10

This mod requires [Custom Gun Continued](https://github.com/XColorful/Custom-Gun-Continued) and must be installed on both the server and the client.

## Features

| ID | Feature | Description |
| --- | --- | --- |
| F04 | Disarm effect | Registers status effect `cgcmtweaks:disarm`. While active, both server and client block aiming/zooming, bolting, going prone, melee, reloading, switching fire mode, shooting, inspecting, refitting and attachment install/removal; it is a flag effect and cannot be removed by milk or other regular means |
| F05 | Endless Ammo effect | Registers status effect `cgcmtweaks:endless_ammo`. While active, shooting does not consume ammo (barrel or magazine), and reloading does not consume reserve ammo and refills the magazine |
| F06 | `/cgcmtweaks refill_ammo` command | Permission level 2; refills magazine and barrel ammo for all guns in target players' inventories, supports `[targets]` selection |
| F32 | Reload interrupts shooting | Allows starting a reload while shooting or during the shoot cooldown (config `gameplay.handling.reloadInterruptsShooting`, enabled by default) |
| F33 | Fire select interrupts shooting | Allows switching fire mode while shooting (config `gameplay.handling.fireSelectInterruptsShooting`, enabled by default) |
| F35 | Disable guns underwater | Disables shooting while the shooter's eyes are underwater (config `gameplay.handling.disableUnderwater`, disabled by default) |
| F36 | Disable guns while rowing | Disables shooting, reloading, aiming and other gun handling while paddling a boat forward, turning or backward (config `gameplay.handling.disableWhileRowing`, disabled by default) |
| F38 | Disable refit on Adventure | Blocks opening the refit screen and refitting attachments in Adventure mode (config `gameplay.handling.disableRefitOnAdventure`, disabled by default) |
| F53 | Stop aiming while reloading | Exits and blocks aiming while reloading; aiming can be restored 500ms before reload ends (config `audioAndVisuals.visuals.stopAimingWhileReloading`, disabled by default) |
| F54 | Stop aiming while bolting | Exits and blocks aiming while bolting and restores aiming after bolting ends (config `audioAndVisuals.visuals.stopAimingWhileBolting`, disabled by default) |
| F57 | Cancel inspection | Pressing the inspect key again within 3 seconds after starting an inspection immediately cancels the inspect animation, restores the crosshair and stops the inspect sound; custom Lua scripts that do not handle `inspect_retreat` may not exit the inspect state machine (config `audioAndVisuals.visuals.cancelInspection`, enabled by default) |
| F22 | Disable bullet culling | Disables frustum culling for bullet entities so tracers/projectiles do not disappear near screen edges or when moving fast (config `general.fixes.disableBulletCulling`, enabled by default) |

## Configuration

Config file: `config/cgcmtweaks-server.toml` (server config, automatically synced to clients by Forge).

| Option | Default | Description |
| --- | --- | --- |
| `gameplay.handling.reloadInterruptsShooting` | `true` | Allow starting a reload while shooting or during the shoot cooldown |
| `gameplay.handling.fireSelectInterruptsShooting` | `true` | Allow switching fire mode while shooting |
| `gameplay.handling.disableUnderwater` | `false` | Disable shooting while the shooter's eyes are underwater |
| `gameplay.handling.disableWhileRowing` | `false` | Disable gun handling while paddling a boat forward, turning or backward |
| `gameplay.handling.disableRefitOnAdventure` | `false` | Disable gun refitting in Adventure mode |
| `audioAndVisuals.visuals.stopAimingWhileReloading` | `false` | Exit and block aiming while reloading; restore aiming 500ms before reload ends |
| `audioAndVisuals.visuals.stopAimingWhileBolting` | `false` | Exit and block aiming while bolting; restore aiming after bolting ends |
| `audioAndVisuals.visuals.cancelInspection` | `true` | Press the inspect key again within 3 seconds after starting an inspection to cancel the inspect animation |
| `general.fixes.disableBulletCulling` | `true` | Disable frustum culling of bullet entities so bullets are always rendered |

## Status effects

- `cgcmtweaks:disarm`: harmful flag-only effect, not removable by regular means
- `cgcmtweaks:endless_ammo`: beneficial flag-only effect, not removable by regular means

Custom effect icons are not included yet.
