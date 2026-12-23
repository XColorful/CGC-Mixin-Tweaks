# 遗留：始终按手持物品过滤（Always Filter by Item in Hand）

- **分类**：General / Miscellaneous（上游历史功能）
- **配置项**：当前 `3.0.0-alpha.12` 已无 `general.miscellaneous.alwaysFilterByItemInHand`
- **迁移状态**：不适用
- **CGC 接入结论**：V3 已移除（CGC 已有相近配置）

## 功能说明

TaCZ Tweaks V2 中该选项让枪械工作台始终启用“按手持物品过滤”。V3 配置类 `Config.kt` 已移除该选项，只保留配置迁移代码（`V1.kt` 读取旧键 `alwaysFilterByItemInHand`）与语言文件残留文案。

## TaCZ Tweaks 源码位置

- 配置迁移残留：`TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/migration/V1.kt`
- 语言残留：`TaCZ Tweaks/src/main/resources/assets/tacztweaks/lang/en_us.json`、`ja_jp.json`
- 当前无对应逻辑 mixin

## 接入 CGC 评估

- 上游 `3.0.0-alpha.12` 已移除该项，不存在迁移对象。
- CGC 自带相近配置：`Custom-Gun-Continued/core/src/main/java/dev/xcolorful/customgun/client/config/RenderConfig.java` 中的 `AUTO_SELECT_GUN_SMITH_TABLE_FILTER`（默认 `true`，标签 `autoSelectGunSmithTableFilter_path`），用于工作台过滤行为。
- 结论：V3 已移除；CGC 已有类似开关，不需要迁移本项。
