# 杂项：RPS 显示（RPM → RPS）

- **分类**：General / Miscellaneous
- **配置项**：`general.miscellaneous.rps`（默认 `false`）
- **迁移状态**：未开始
- **CGC 接入结论**：可接入

## 功能说明

把枪械属性面板中的射速单位从 RPM（每分钟发数）改为 RPS（每秒发数）：数值除以 60，速率条上限 1200 改为 20，并替换提示文本 `%drpm` 等为 `%drps`。

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`General.Miscellaneous.rps`）
- Mixin：`mixin/feature/general/misc/rps/RpmModifierMixin.java`（目标 TaCZ `RpmModifier.getPropertyDiagramsData`）

## 接入 CGC 评估

- CGC 有自己的修饰器与提示组件：`core/item/attachment/modifier/RpmModifier.java`、`client/gui/tooltip/gun/GunBaseInfoPart.java`、`GunDetailInfoPart.java`、`ClientGunTooltip.java`，以及 `core/resource/data/**` 的 GunData rpm 值。
- 原 mixin 目标 `com.tacz.guns.resource.modifier.custom.RpmModifier` 不存在于 CGC，但可以在 CGC 的工具提示/属性展示（文本与数值计算处）实现同样的“除以 60 并换单位”逻辑。
- 结论：可接入；属于客户端展示层的适配项，需定位 CGC 当前射速显示位置后重写。
