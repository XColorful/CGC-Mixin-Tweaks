# 修复：枪械工作台界面崩溃（GunSmithTableScreen Crash）

- **分类**：General / Fixes（无配置项，始终生效）
- **配置项**：无
- **迁移状态**：未开始
- **CGC 接入结论**：部分可接入（CGC 界面实现不同）

## 功能说明

修复 TaCZ 枪械工作台界面在 `selectedRecipeList` 为 null 时滚动鼠标触发 NPE 的崩溃：`mouseScrolled` 入口检测 `selectedRecipeList == null` 时直接交回父类处理。

## TaCZ Tweaks 源码位置

- Mixin：`TaCZ Tweaks/src/main/java/me/muksc/tacztweaks/mixin/feature/general/fixes/crashes/GunSmithTableScreenMixin.java`

## 接入 CGC 评估

- CGC 有同名界面 `Custom-Gun-Continued/client/src/main/java/dev/xcolorful/customgun/client/gui/screen/GunSmithTableScreen.java`，但实现是 CGC 自己的代码。
- 原 mixin 目标方法与字段（TaCZ `GunSmithTableScreen.mouseScrolled` + `selectedRecipeList`）在 CGC 类中不存在或结构不同，不能直接套用；CGC 是否还存在同类空指针需要核对。
- 结论：部分可接入；先核对 CGC 工作台界面滚动逻辑是否有空列表未初始化的问题，再决定是否需补同类防御。
