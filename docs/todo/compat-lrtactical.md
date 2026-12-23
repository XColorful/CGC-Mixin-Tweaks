# 兼容：LRTactical

- **分类**：General / Compatibility
- **配置项**：无独立配置（管理器始终按模组加载情况生效）
- **迁移状态**：未开始
- **CGC 接入结论**：不可直接接入

## 功能说明

与 LRTactical 联动，支持其近战武器 ID 与 TaCZ Tweaks 数据包交互系统：

- `LRTacticalManager.getWeaponId(stack)` 读取 `IMeleeWeapon.of(stack)?.getId(stack)`，供近战交互数据包（`melee_interactions`）匹配目标
- `MeleeItemMixin_0_3_0` / `MeleeItemMixin_0_4_0` 区分版本，调整 LRTactical 近战攻击的 `CombatData.MeleeAttackInfo#getFactor` 与 `performAttack` 结果
- Sable 兼容分支还包含 LRTactical `CustomExplosion` 与 `ThrowableItemEntity` 的子层级适配

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/general/compatibility/LRTacticalManager.kt`
- Mixin：
  - `mixin/feature/general/compatibility/lrtactical/MeleeItemMixin_0_3_0.java`
  - `mixin/feature/general/compatibility/lrtactical/MeleeItemMixin_0_4_0.java`
  - `mixin/feature/general/compatibility/sable/lrtactical/CustomExplosionMixin.java`
  - `mixin/feature/general/compatibility/sable/lrtactical/ThrowableItemEntityMixin.java`

## 不可直接接入说明

- 近战 mixin 直接绑定 LRTactical 0.3/0.4 的 `MeleeItem` 内部方法，并依赖 TaCZ Tweaks 的 `MeleeInteractionManager`/`BulletInteraction` 数据包系统；Sable 分支绑定 TaCZ `ProjectileExplosion` 与 Sable 类。
- CGC 没有上述数据包近战交互系统，也没有 LRTactical 兼容；TaCZ Tweaks 的原有 mixin 目标（LRTactical 旧版本内部 lambda 签名）与本仓库要适配的 CGC 场景不匹配，且强依赖已缺失的数据包管理器。
- 结论：不可直接接入；按要求暂不研究适配方式。
