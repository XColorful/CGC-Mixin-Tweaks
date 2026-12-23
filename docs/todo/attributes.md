# 属性系统（自定义属性与布尔能力属性）

- **分类**：Gameplay / 属性
- **配置项**：`gameplay.handling.shootWhileSprinting`、`gameplay.handling.reloadWhileSprinting` 作为部分布尔属性默认值来源
- **迁移状态**：未开始
- **CGC 接入结论**：可接入（需按 CGC 射手与 UI 类重写挂点，工作量较大）

## 功能说明

TaCZ Tweaks 注册了一组自定义属性，供数据包、KubeJS 或其他模组修改：

- `tacztweaks:stats.damage`：枪械伤害数值属性（随配件缓存更新）
- 布尔能力属性：`capability.enabled`、`capability.shooting`、`capability.reloading`、`capability.refitting`
- 操作属性：`handling.shoot_while_sprinting`、`handling.sprint_while_reloading`

布尔属性使用 0/1 数值并带专门提示格式；能力属性为 false 时分别阻止持枪、射击、换弹、改装；操作属性控制冲刺射击/冲刺换弹的个体开关。伤害属性参与子弹伤害计算，并在工具提示中展示。

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/registry/ModAttributes.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/core/attribute/BooleanAttribute.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/feature/attribute/AttributeManager.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/core/extension/DeferredHolderExt.kt`、`core/extension/TaCZExt.kt`
- Mixin：
  - `attribute/AttachmentPropertyManagerMixin.java`、`attribute/LivingEntityMixin.java`
  - `attribute/capability/shooting/*`、`capability/reloading/*`、`capability/refitting/*`
  - `attribute/handling/shoot_while_sprinting/*`、`handling/sprint_while_reloading/*`
  - `attribute/stats/damage/EntityKineticBulletMixin.java`、`ClientGunTooltipMixin.java`
  - `core/attribute/ItemStackMixin.java`、`core/attribute/LivingEntityMixin.java`

## 接入 CGC 评估

- CGC 没有自定义属性体系，只有原版属性封装（`core/entity/shooter/LivingShooterAttribute.java`）与枪械修饰缓存。
- 属性注册本身由本仓库用 Forge `DeferredRegister` 完成，与原模组无关；难点在于把属性检查挂到 CGC 对应位置：
  - 射击/换弹/拉栓/瞄准/冲刺/近战/切火模式：`core/entity/shooter/LivingShooter*.java` 与 `client/entity/shooter/LocalShooter*.java`
  - 改装消息与按键：`core/network/message/shooter/C2SMessageShooterRefit_install.java`、`C2SMessageShooterRefit_unload.java`、`client/input/player/RefitKey.java`
  - 伤害同步：可挂 `ShooterGunModifierCacheEvent` 或 `core/gun/attack/_DefaultGunFire.java`、`_ProjectileHit.java`
  - 工具提示：`client/gui/tooltip/gun/*`
- 结论：可接入，但属于多点 mixin 的较大迁移项；伤害属性可优先借助 CGC 的修饰缓存事件实现。
