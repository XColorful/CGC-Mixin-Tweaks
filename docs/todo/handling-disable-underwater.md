# 操作：水下禁用枪械（Disable Underwater）

- **分类**：Gameplay / Handling
- **配置项**：`gameplay.handling.disableUnderwater`（默认 `false`）
- **迁移状态**：已迁移（配置 `gameplay.handling.disableUnderwater`，默认 `false`；混入 `LivingShooterShoot#isIllegalShootState` 覆盖双端射击入口）
- **CGC 接入结论**：可接入

## 功能说明

玩家在水下时禁止射击。开关注入到服务端与客户端射击入口的条件判断中。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Gameplay.Handling.disableUnderwater`）
- Mixin：
  - `mixin/feature/gameplay/handling/disable_underwater/LivingEntityShootMixin.java`
  - `mixin/feature/gameplay/handling/disable_underwater/LocalPlayerShootMixin.java`

## 接入 CGC 评估

- CGC 的双端射击入口：`core/entity/shooter/LivingShooterShoot.java#shoot`（状态检查 `_shouldForceDisableShoot`）与 `client/entity/shooter/LocalShooterShoot.java#shoot`（`_shouldForceDisableShoot`）。
- 原 mixin 目标 `LivingEntityShoot`/`LocalPlayerShoot` 在 CGC 中分别对应上述类；可在 CGC 的禁射条件里加入 `livingShooter.isUnderWater()` 判断。
- 结论：可接入；需要双端同步修改，保证客户端动画/发包与服务端一致。
