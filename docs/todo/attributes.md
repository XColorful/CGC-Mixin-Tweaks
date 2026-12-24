# 属性系统（自定义属性与布尔能力属性）

- **分类**：Gameplay / 属性
- **配置项**：`gameplay.handling.shootWhileSprinting`、`gameplay.handling.reloadWhileSprinting` 作为部分布尔属性默认值来源
- **迁移状态**：已迁移（注册 7 个自定义属性；能力/操作属性门控、伤害属性与工具提示已接入；未做游戏内运行时验证）
- **CGC 接入结论**：可接入（需按 CGC 射手与 UI 类重写挂点，工作量较大）

## 功能说明

TaCZ Tweaks 注册了一组自定义属性，供数据包、KubeJS 或其他模组修改：

- `tacztweaks:stats.damage`：枪械伤害数值属性（随配件缓存更新）
- 布尔能力属性：`capability.enabled`、`capability.shooting`、`capability.reloading`、`capability.refitting`
- 操作属性：`handling.shoot_while_sprinting`、`handling.sprint_while_reloading`

布尔属性使用 0/1 数值并带专门提示格式；能力属性为 false 时分别阻止持枪、射击、换弹、改装；操作属性控制冲刺射击/冲刺换弹的个体开关。伤害属性参与子弹伤害计算，并在工具提示中展示。

## TaCZ Tweaks 源码位置

- `src/main/kotlin/me/muksc/tacztweaks/registry/ModAttributes.kt`
- `src/main/kotlin/me/muksc/tacztweaks/core/attribute/BooleanAttribute.kt`
- `src/main/kotlin/me/muksc/tacztweaks/feature/attribute/AttributeManager.kt`
- `src/main/kotlin/me/muksc/tacztweaks/core/extension/DeferredHolderExt.kt`、`core/extension/TaCZExt.kt`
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

## 本仓库实现

- **命名空间**：注册名使用本模组命名空间 `cgcmtweaks:`（`cgcmtweaks:stats.damage`、`cgcmtweaks:capability.*`、`cgcmtweaks:handling.*`），由 Forge `DeferredRegister` 通过 CGC `IRegistrarFactory` 注册到 `BuiltInRegistries.ATTRIBUTE`，并在 `LivingEntity#createLivingAttributes` 混入加入全部生物的默认属性表；属性均为同步属性。
- **布尔属性**：0/1 数值（范围 0–1），未挂载或未被外部修改（base 未变更且无 modifier）时回退到配置/默认值（`BooleanAttribute`）；`gameplay.handling.shootWhileSprinting` 与 `reloadWhileSprinting` 默认均为 `true`，并补充 V2 旧键迁移 `gun.shootWhileSprinting`、`gun.sprintWhileReloading`。
- **能力属性**：
  - `capability.enabled` 并入 `DisarmManager`，为 false 时与缴械效果一样禁止全部枪械操作（含键位/改装消息）。
  - `capability.shooting` 挂在 `LivingShooterShoot.isIllegalShootState`（双端共用），为 false 时禁止射击。
  - `capability.reloading` 挂在 `LivingShooterReload.reload` 与 `LocalShooterReload.reload`，为 false 时禁止开始换弹。
  - `capability.refitting` 挂在 `LivingShooterRefit.isIllegalRefitState`，为 false 时禁止打开改装界面与配件装卸消息。
- **操作属性**：`handling.shoot_while_sprinting` 替换 CGC `SyncConfig.ENABLE_SPRINT_WHILE_SHOOTING` 在射击冲刺判定与客户端冲刺判定中的结果；`handling.sprint_while_reloading` 控制 `LivingShooterSprint` 的冲刺与停止冲刺判定，并禁用 CGC 客户端尝试冲刺时直接取消换弹的行为（`SyncConfig#getEnableSprintWhileReloading` 在客户端返回 true，由属性在冲刺判定中限制）。
- **伤害属性**：`stats.damage` 表示当前枪械的最大单发伤害标量；`ShooterGunModifierCacheEvent` 触发时把 `IDamageCalculationModifier` 缓存中的最大伤害写入宿主属性基础值（随切枪/改装/切换开火模式刷新），`GunProjectile.constructInitData` 结束时按 `当前属性值 / 基础值` 缩放距离伤害表，因此外部 addend/multiplier 属性 modifier 生效且不会与 CGC 配件伤害重复叠加。
- **工具提示**：混入 CGC 预留的 `GunBaseInfoPart` 注入点，`BASE_INFO` 掩码开启时显示伤害数值；玩家属性存在修改时追加布尔属性行，使用 `Enabled` / `Disabled`（启用 / 禁用）专用格式与绿/红样式。
- **配置默认来源**：CGC 原生 `SyncConfig.ENABLE_SPRINT_WHILE_SHOOTING` / `ENABLE_SPRINT_WHILE_RELOADING` 在对应判定中被属性替换；默认行为跟随本模组配置（两者默认 `true`，与 CGC 换弹默认 `false` 不同）。
- **已知限制**：未做游戏内运行时验证；伤害基础值只在枪械修饰缓存事件触发时同步（切枪/改装/切换开火模式），直接生成的枪射物或未触发缓存的生物按属性相对默认值缩放；上游 v3 源码本地仅存 v2 分支，实现依据本文档规格。
