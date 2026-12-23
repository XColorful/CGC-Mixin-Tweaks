# 修复：配件兼容性检查（Attachment Compatibility Check Fix）

- **分类**：General / Fixes
- **配置项**：`general.fixes.attachmentCompatibilityCheckFix`（默认 `true`）
- **迁移状态**：未开始
- **CGC 接入结论**：部分可接入

## 功能说明

修正部分 UI 中配件兼容性判断不准确的问题。TaCZ 的 `IGun.allowAttachment(gun, attachment)` 只看配件 ID 匹配，未校验槽位类型；本功能在判断结果上再叠加 `allowAttachmentType(gun, attachment.getType())`，覆盖：

- 配件物品提示框中的“可用枪械”列表
- 枪械工作台（Gun Smith Table）的“按手持物品过滤”
- JEI 的配件查询条目

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`General.Fixes.attachmentCompatibilityCheckFix`）
- Mixin：
  - `mixin/feature/general/fixes/attachment_compatibility_check_fix/AttachmentQueryEntryMixin.java`
  - `mixin/feature/general/fixes/attachment_compatibility_check_fix/ClientAttachmentItemTooltipMixin.java`
  - `mixin/feature/general/fixes/attachment_compatibility_check_fix/GunSmithTableScreenMixin.java`

## 接入 CGC 评估

- CGC 有对应的界面与匹配逻辑：`client/gui/tooltip/attachment/ClientAttachmentTooltip.java`、`client/gui/screen/GunSmithTableScreen.java`、`core/util/AllowAttachmentTagMatcher.java`，以及 `IGun` 的配件兼容 API。
- 但 CGC 的实现结构与 TaCZ 不同（JEI 条目、Tooltip、工作台过滤均非同一类/方法），上述三个 mixin 不能直接套用；是否需要该修复也取决于 CGC 当前是否仍存在“只看 ID 不看槽位类型”的问题。
- 结论：部分可接入；需先核对 CGC 对应逻辑是否已正确判断槽位，再决定是否重写同样的包装逻辑。
