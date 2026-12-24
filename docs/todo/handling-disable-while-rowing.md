# 操作：划船时禁用枪械（Disable While Rowing）

- **分类**：Gameplay / Handling
- **配置项**：`gameplay.handling.disableWhileRowing`（默认 `false`）
- **迁移状态**：已迁移（配置 `gameplay.handling.disableWhileRowing`，默认 `false`；`DisarmManager` 合并乘船拨桨判定，沿用既有双端枪械操作门控；额外补充后退划桨判定）
- **CGC 接入结论**：可接入

## 功能说明

玩家正在划船（乘坐 Boat 且正在拨桨）时禁止使用枪械。实现上检测 `controlledVehicle as? Boat` 的 `getPaddleState(0/1)`，并额外在乘坐 Boat 时通过 `LivingEntity#zza < 0` 判定后退划桨输入（原版 `Boat#controlBoat` 只在前进/转向时设置 `paddleState`，后退不会反映在桨状态中），结果由 `DisarmManager` 合并进禁枪状态，统一拦截射击、换弹、瞄准、拉栓、近战、检视、改装等操作。

## TaCZ Tweaks 源码位置

- 配置：`src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`（`Gameplay.Handling.disableWhileRowing`）
- `src/main/kotlin/me/muksc/tacztweaks/feature/gameplay/behaviour/BoatRowing.kt`
- `src/main/kotlin/me/muksc/tacztweaks/feature/disarm/DisarmManager.kt`
- 使用入口：`mixin/feature/disarm/**`

## 接入 CGC 评估

- 划船判定是纯原版 `Boat`/`Entity` 逻辑，与 TaCZ 无关。
- CGC 没有 DisarmManager，但拥有对应的双端射手操作入口：`core/entity/shooter/LivingShooter*.java`、`client/entity/shooter/LocalShooter*.java`、改装消息与 `client/input/player/RefitKey.java`。
- 结论：可接入；需在本仓库实现一个统一的禁枪状态判断（参见 [effect-disarm.md](effect-disarm.md)）并挂到 CGC 各操作入口。
