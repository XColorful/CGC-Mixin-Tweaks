# 杂项：动态配件槽（Dynamic Attachment Slots）

- **分类**：General / Miscellaneous
- **配置项**：`general.miscellaneous.dynamicAttachmentSlots`（默认 `false`）
- **迁移状态**：未开始
- **CGC 接入结论**：可接入

## 功能说明

改装界面（Gun Refit Screen）只显示当前枪械允许的配件槽位，隐藏不兼容槽位。TaCZ Tweaks 在生成配件类型按钮时过滤 `AttachmentType.values()`，仅保留 `iGun.allowAttachmentType(gun, type)` 为真的类型。

## TaCZ Tweaks 源码位置

- 配置：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`General.Miscellaneous.dynamicAttachmentSlots`）
- Mixin：`mixin/feature/general/misc/dynamic_attachment_slots/GunRefitScreenMixin.java`

## 接入 CGC 评估

- CGC 有对应的改装界面与槽位模型：`Custom-Gun-Continued/client/src/main/java/dev/xcolorful/customgun/client/gui/screen/GunRefitScreen.java`（`_addAttachmentCategoryButtons`、`AttachmentCategorySlot`）、`core/api/item/attachment/AttachmentCategory.java`，以及枪械的配件类型允许查询 API（`IGun`/`AllowAttachmentTagMatcher`）。
- 原 mixin 目标 `com.tacz.guns.client.gui.GunRefitScreen` 与 `AttachmentType` 枚举在 CGC 改为 `AttachmentCategory`，不能原样套用，但逻辑可直接移植：在 CGC 创建类别按钮列表时按 `IGun` 允许的类别过滤。
- 结论：可接入；属于客户端界面 mixin 的小型迁移。
