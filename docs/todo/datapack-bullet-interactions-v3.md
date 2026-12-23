# 数据包（V3 新版）：Bullet Interaction 注册表

- **分类**：Datapack（上游半成品）
- **配置项**：无
- **迁移状态**：未开始（上游未启用）
- **CGC 接入结论**：不可直接接入（上游半成品）

## 功能说明

TaCZ Tweaks V3 计划重做数据驱动子弹交互系统，新增数据包注册表 `tacztweaks:bullet_interactions`：

- `BulletInteraction` 密封类：`block`、`entity` 两种（`shield` 仅剩占位类、未启用）
- 通用字段：`conditions`（LootItemCondition 列表）、`pierce`（`never`/`always`/`default`/`count`/`damage`，含条件、`conditional`、`render_bullet_hole`）、`priority`
- `block`：`block_break`（`never`/`instant`/`percentage`/`fixed_damage`/`dynamic_damage`，含条件、掉落、累积、护甲穿透参数）
- `entity`：`damage`（`modifier`/`multiplier`）
- 注册方式：`ModRegistries.REGISTRIES` + 平台侧 `DataPackRegistryEvent.NewRegistry`

注意：在当前 `v3` 分支（`3.0.0-alpha.12`）中，除注册与模型定义外**没有任何运行时调用点**，只有旧版 `feature/datapack/legacy/**` 管理器在实际处理子弹交互。该新系统属于尚未接线的半成品。

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/datapack/BulletInteraction.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/datapack/core/NumberRange.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/registry/ModRegistries.kt`
- 平台注册：`src/main/kotlin-forge/me/muksc/tacztweaks/forge/ForgePlatform.kt`、`kotlin-neoforge/.../NeoForgePlatform.kt`、`kotlin-fabric/.../FabricPlatform.kt`
- 相关接口：`mixininterface/feature/datapack/TaCZTweaksBullet.java`、`.../bullet_interactions/DestroySpeedModifiableBlock.java`

## 不可直接接入说明

- 上游自身尚未接线，无法作为可迁移行为基线；即使接线也建立在 TaCZ 的 `EntityKineticBullet`、`TacHitResult`、`ModernKineticGunItem`、TaCZ 配件数据与 TaCZ Tweaks 自建射线追踪器之上。
- CGC 没有与原数据包注册表或子弹交互运行时等价的系统；CGC 枪射物走 `core/projectile/**` 的 manager 体系与事件（`ProjectileHitBlockEvent`/`ProjectileHitEntityEvent` 等），数据包注册与管理方式为 `core/resource/data/**` + `ResourceApi`。
- 结论：不可直接接入，且上游当前只是半成品；按要求只记录现状，暂不研究适配方式。
