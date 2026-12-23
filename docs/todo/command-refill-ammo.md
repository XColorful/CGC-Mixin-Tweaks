# 指令 `/cgcmtweaks refill_ammo`

- **分类**：指令
- **配置项**：无
- **迁移状态**：已迁移
- **CGC 接入结论**：可接入

## 功能说明

管理员指令（权限等级 2）：

```
/cgcmtweaks refill_ammo [<targets>]
```

为指定玩家（默认执行者自己）背包内所有枪械补满弹匣与枪管子弹：设置 `bulletInBarrel=true`，并把当前弹药设为配件加成后的最大容量。

> 注：当前 CGC 实现使用 `/cgcmtweaks` 作为指令根（与 modid 一致），不沿用旧模组的 `/tacztweaks` 前缀。

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/command/RootCommand.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/command/BaseCommand.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/command/admin/RefillAmmoCommand.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/core/tacz/GunStack.kt`
- 语言键：`tacztweaks.commands.refill_ammo.success.*`

## 接入 CGC 评估

- CGC 的指令由平台注册（`core/init/CommandRegistry.java` 只注册自身指令，本仓库可在 `forge-compat` 监听 `RegisterCommandsEvent` 注册自己的指令）。
- CGC 提供枪械与弹药 API：`core/api/item/IGun.java`、`core/api/item/gun/IGunAmmoDataAccess.java`（`setMagAmmoCount`、`setBarrelAmmoCount`、查询配件下弹匣容量）、`core/api/resource/ResourceApi.java`；枪械判定可用 `IGunGetter`。
- 结论：可接入，只需把 TaCZ 的 `TimelessAPI`/`AttachmentDataUtils` 调用换成 CGC 的 `ResourceApi`/`IGun` API；背包遍历可复用原版或 CGC `InventoryUtils`。
