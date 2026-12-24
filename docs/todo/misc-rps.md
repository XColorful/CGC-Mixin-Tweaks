# 杂项：RPS 显示（RPM → RPS）

- **分类**：General / Miscellaneous
- **配置项**：`general.miscellaneous.rps`（默认 `false`）
- **迁移状态**：阻塞（CGC `core1.20.1` 尚未实现枪械基础信息 / 属性面板，不存在可改写的 RPM 显示数值与 `%rpm` 提示文本）
- **CGC 接入结论**：❌ 阻塞 / 不可直接接入（缺少展示层挂点）

## 功能说明

把枪械属性面板中的射速单位从 RPM（每分钟发数）改为 RPS（每秒发数）：数值除以 60，速率条上限 1200 改为 20，并替换提示文本 `%drpm` 等为 `%drps`。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`General.Miscellaneous.rps`）
- Mixin：`mixin/feature/general/misc/rps/RpmModifierMixin.java`（目标 TaCZ `RpmModifier.getPropertyDiagramsData`）

## 接入 CGC 评估

- CGC 有自己的修饰器与提示组件：`core/item/attachment/modifier/RpmModifier.java`、`client/gui/tooltip/gun/GunBaseInfoPart.java`、`GunDetailInfoPart.java`、`ClientGunTooltip.java`，以及 `core/resource/data/**` 的 GunData rpm 值。
- 原 mixin 目标 `com.tacz.guns.resource.modifier.custom.RpmModifier` 不存在于 CGC，但可以在 CGC 的工具提示/属性展示（文本与数值计算处）实现同样的“除以 60 并换单位”逻辑。
- 结论：可接入；属于客户端展示层的适配项，需定位 CGC 当前射速显示位置后重写。

## 核对结果（CGC `core1.20.1`）

- **枪械提示框无基础信息显示**：`client/gui/tooltip/gun/GunBaseInfoPart.java` 的 `build` 为空、`measureHeight` 恒返回 `0`、`renderText` / `renderImage` 仅有“mixin注入点”注释（类注释说明留给扩展模组定义格式）；`GunDetailInfoPart` 只显示枪械分类 / 枪包 / 资源位置，`GunStateInfoPart` 只显示弹药信息，`GunDescriptionPart` 只显示描述，`GunEnchantmentInfoPart` / `GunGuideTipPart` 同样为空实现。已核对发布依赖 jar（`custom-gun-continued-1653554:10282578`）中的 `GunBaseInfoPart` 字节码，确认同样为空实现。
- **无属性面板 / 示意图**：`client/gui/screen/GunRefitScreen.java` 只有配件槽位与背包配件列表，没有 TaCZ 的 `GunPropertyDiagrams` / `DiagramsData` / `getPropertyDiagramsData` 对应结构；全仓库搜索 `diagram`、`property_diagrams`、`rpm` 均未找到展示代码或 `%drpm` / `%drps` / `gui.*rpm` 语言键（语言文件仅包含分类、按键等基础键）。
- **`RpmModifier` 仅参与数值修正**：`core/item/attachment/modifier/RpmModifier.java` 只实现 `getModifier` / `eval`，`IRpmModifier` 也没有 `getPropertyDiagramsData`；`GunData#getRpm()` 与修饰缓存值还直接用于 `LivingShooterShoot` 计算实际射击间隔，不能把游戏逻辑数值除以 60。
- **结论**：CGC 当前没有可替换的射速显示数值、速率条（原上限 1200）与提示文本，F27 无法按原语义迁入；为避免无生效点的死配置，不新增 `general.miscellaneous.rps` 配置项与代码。待 CGC 实现枪械基础信息 / 属性面板（或其扩展挂点约定后）再评估接入。
