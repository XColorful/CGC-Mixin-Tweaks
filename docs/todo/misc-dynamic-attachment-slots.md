# 杂项：动态配件槽（Dynamic Attachment Slots）

- **分类**：General / Miscellaneous
- **配置项**：`general.miscellaneous.dynamicAttachmentSlots`（默认 `false`）
- **迁移状态**：已迁移（配置 `general.miscellaneous.dynamicAttachmentSlots`，默认 `false`；客户端 Mixin `GunRefitScreenMixin` 在 `_addAttachmentCategoryButtons` 返回后移除 `isCategoryEnabled=false` 的 `AttachmentCategorySlot` 按钮，保留原有槽位坐标占位以对齐背包配件列表）
- **CGC 接入结论**：可接入

## 功能说明

改装界面（Gun Refit Screen）只显示当前枪械允许的配件槽位，隐藏不兼容槽位。TaCZ Tweaks 在生成配件类型按钮时过滤 `AttachmentType.values()`，仅保留 `iGun.allowAttachmentType(gun, type)` 为真的类型。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`General.Miscellaneous.dynamicAttachmentSlots`）
- Mixin：`mixin/feature/general/misc/dynamic_attachment_slots/GunRefitScreenMixin.java`

## 接入 CGC 评估

- CGC 有对应的改装界面与槽位模型：`client/src/main/java/dev/xcolorful/customgun/client/gui/screen/GunRefitScreen.java`（`_addAttachmentCategoryButtons`、`AttachmentCategorySlot`）、`core/api/item/attachment/AttachmentCategory.java`，以及枪械的配件类型允许查询 API（`IGun`/`AllowAttachmentTagMatcher`）。
- 原 mixin 目标 `com.tacz.guns.client.gui.GunRefitScreen` 与 `AttachmentType` 枚举在 CGC 改为 `AttachmentCategory`，不能原样套用，但逻辑可直接移植：在 CGC 创建类别按钮列表时按 `IGun` 允许的类别过滤。
- 结论：可接入；属于客户端界面 mixin 的小型迁移。

## 核对结果与实现（CGC `core1.20.1`）

- **CGC 现状**：`client/gui/screen/GunRefitScreen.java` 的 `_addAttachmentCategoryButtons`（L112-161）遍历 `ATTACHMENT_CATEGORIES`（跳过 `NONE`），对每个类别都用 `iGun.isAttachmentEnabled(gunItem, category)` 计算 `isCategoryEnabled`，但无论是否允许都会创建并添加 `AttachmentCategorySlot`（不允许的槽位仍绘制空外框、悬停显示类别名，点击返回概览）。`_addInventoryAttachmentButtons`（L225-309）以 `startX + CustomTexture.SLOT.getWidth() * currentCategory.ordinal()` 对齐到类别槽位，即槽位坐标与 `AttachmentCategory.ordinal()` 绑定。
- **实现**：
  - 配置：`TweaksConfig` 新增 `general.miscellaneous.dynamicAttachmentSlots`（默认 `false`）。
  - 客户端 Mixin：`client/mixin/feature/misc/dynamicattachmentslots/GunRefitScreenMixin`，在 `_addAttachmentCategoryButtons` 的 `RETURN` 注入；配置开启时遍历 `children()`，对 `AttachmentCategorySlot` 且 `!isCategoryEnabled()` 的按钮调用 `Screen#removeWidget` 移除（同时移出 `renderables` / `children` / `narratables`）。保留循环布局与原槽位坐标占位，使剩余按钮与背包配件列表对齐不变。
  - 已在 `cgcmtweaksclient.mixins.json` 登记。禁用类别的 `isSelected` 本来就是 false，因此不会存在对应的拆卸按钮。
  - 关闭配置后完全保留 CGC 原行为（所有类别槽位按钮显示）。
