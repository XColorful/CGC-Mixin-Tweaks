# 遗留：爬行冷却修复（Crawl Cooldown Fix）

- **分类**：General / Fixes（上游历史功能）
- **配置项**：无（`3.0.0-alpha.12` 已无对应配置与代码）
- **迁移状态**：不适用
- **CGC 接入结论**：V3 已移除

## 功能说明

TaCZ Tweaks 早期版本（V2 及以前的爬行相关配置）提供“修复 TaCZ 爬行冷却”的开关。当前 `v3` 分支（`3.0.0-alpha.12`）配置类 `Config.kt` 已不再包含此项，代码中也没有对应 mixin。

仓库内仅残留图示资源：`TaCZ Tweaks/src/main/resources/assets/tacztweaks/textures/gui/config/general/fixes/crawl_cooldown_fix.webp`；语言文件中亦无对应配置文案。

## TaCZ Tweaks 源码位置

- 当前没有实现源码。
- 残留资源：`assets/tacztweaks/textures/gui/config/general/fixes/crawl_cooldown_fix.webp`

## 接入 CGC 评估

- 上游 `3.0.0-alpha.12` 已移除该功能，不存在可迁移实现。
- CGC 也没有 TaCZ 的 Crawl 系统（只有 Prone：`core/entity/shooter/LivingShooterProne.java`）。
- 结论：V3 已移除，不列入迁移。
