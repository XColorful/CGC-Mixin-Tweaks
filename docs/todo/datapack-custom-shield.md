# 数据包：自定义盾牌交互（Custom Shield）

- **分类**：Datapack / Legacy（盾牌交互分支）
- **配置项**：无独立开关
- **迁移状态**：未开始
- **CGC 接入结论**：不可直接接入

## 功能说明

在子弹被盾牌格挡时按数据包规则自定义格挡结果：

- 仅处理伤害源为子弹标签且直接实体是 TaCZ 子弹的情况
- 根据持盾者、盾牌物品与 `BulletInteraction` 数据包的 `shield` 规则匹配
- 返回 `CustomShieldResult`：`Blocked(damage, knockback, durabilityDamage, disableDuration)` 或 `Bypass`
- 由原版盾牌格挡事件（`onShieldBlock`/`LivingEntity`/`Player` mixin）接入

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/datapack/shield/CustomShieldEvents.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/datapack/shield/CustomShieldResult.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/datapack/legacy/manager/BulletInteractionManager.kt`（`handleShieldInteraction`）
- Mixin：`mixin/feature/datapack/shield/LivingEntityMixin.java`、`PlayerMixin.java`、`mixin/feature/datapack/EntityKineticBulletMixin.java`
- 接口：`mixininterface/feature/datapack/shield/CustomShieldEntity.java`

## 不可直接接入说明

- `CustomShieldEvents.onDamageBlock` 直接强转 `source.directEntity as? EntityKineticBullet` 并检查 TaCZ `ModDamageTypes.BULLETS_TAG`，随后调用旧版 `BulletInteractionManager.handleShieldInteraction`。
- CGC 枪射物是 `GunProjectile`，没有 TaCZ 的 `EntityKineticBullet` 与对应盾牌事件注入点；CGC 也没有自定义盾牌结果接口或数据包 shield 交互模型。
- 结论：不可直接接入；需在 CGC 枪射物/受击与盾牌流程重新设计。按要求暂不研究适配方式。
