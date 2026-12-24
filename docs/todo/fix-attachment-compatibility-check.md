# 修复：配件兼容性检查（Attachment Compatibility Check Fix）

- **分类**：General / Fixes
- **配置项**：`general.fixes.attachmentCompatibilityCheckFix`（默认 `true`）
- **迁移状态**：无需迁移（CGC 已内置兼容判定；受影响的界面结构不存在）
- **CGC 接入结论**：✅ CGC 已内置

## 功能说明

修正部分 UI 中配件兼容性判断不准确的问题。TaCZ 的 `IGun.allowAttachment(gun, attachment)` 只看配件 ID 匹配，未校验槽位类型；本功能在判断结果上再叠加 `allowAttachmentType(gun, attachment.getType())`，覆盖：

- 配件物品提示框中的“可用枪械”列表
- 枪械工作台（Gun Smith Table）的“按手持物品过滤”
- JEI 的配件查询条目

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`General.Fixes.attachmentCompatibilityCheckFix`）
- Mixin：
  - `mixin/feature/general/fixes/attachment_compatibility_check_fix/AttachmentQueryEntryMixin.java`
  - `mixin/feature/general/fixes/attachment_compatibility_check_fix/ClientAttachmentItemTooltipMixin.java`
  - `mixin/feature/general/fixes/attachment_compatibility_check_fix/GunSmithTableScreenMixin.java`

## 接入 CGC 评估

- CGC 有对应的界面与匹配逻辑：`client/gui/tooltip/attachment/ClientAttachmentTooltip.java`、`client/gui/screen/GunSmithTableScreen.java`、`core/util/AllowAttachmentTagMatcher.java`，以及 `IGun` 的配件兼容 API。
- 但 CGC 的实现结构与 TaCZ 不同（JEI 条目、Tooltip、工作台过滤均非同一类/方法），上述三个 mixin 不能直接套用；是否需要该修复也取决于 CGC 当前是否仍存在“只看 ID 不看槽位类型”的问题。
- 结论：部分可接入；需先核对 CGC 对应逻辑是否已正确判断槽位，再决定是否重写同样的包装逻辑。

## 核对结果（CGC `core1.20.1`）

- **兼容判定本身已正确**：`core/api/item/gun/GunDataAccessor.java` 的 `canInstallAttachment`（L475-489）先调用 `isAttachmentEnabled(gunItem, category)`（L464-473，按 `GunData#getAllowAttachmentTypes` 校验槽位类型），再调用 `ResourceApi.hasAttachmentInstallability(attachmentLocation, gunLocation)`（L488）。`_AttachmentInstallabilityCache.java`（L24-30）也注明只判断 Attachment→Gun 声明关系，实际 Gun→Attachment 必须经 `IGun` 再校验（如 `GunDataAccessor#canInstallAttachment`）。
- **实际调用方已走完整校验**：`client/gui/screen/GunRefitScreen.java` L139 使用 `isAttachmentEnabled`，L263 使用 `canInstallAttachment`。
- **配件提示框“可用枪械”列表不存在**：`ClientAttachmentTooltip.View#installableGunItems`（`client/gui/tooltip/attachment/ClientAttachmentTooltip.java` L76）只是未使用的字段；`AttachmentGuideTipPart.java` L17-44 的 `build` / `measureHeight` / `renderText` / `renderImage` 全为空实现（注释“预计放扩展模组里实现”“mixin注入点”），CGC 当前不渲染可用枪械列表，也没有过滤逻辑。
- **枪械工作台筛选不存在**：`client/gui/screen/GunSmithTableScreen.java` L1-8 为 `@Deprecated(forRemoval = true)` 空类（注释“Block相关内容拆到单独的模组”），`core/gui/GunSmithTableMenu.java` 同样是空类。
- **JEI 集成不存在**：CGC 仓库无 JEI 相关类或依赖。

结论：CGC 的配件兼容性判定已包含槽位类型校验，而该修复所覆盖的 UI 入口（提示框可用枪械列表、工作台按手持物品过滤、JEI 查询条目）在 CGC 中均未实现或已拆出，因此无需迁移，也不新增 `general.fixes.attachmentCompatibilityCheckFix` 配置项。
