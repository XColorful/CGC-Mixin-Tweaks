# 分支记录：feature/status-effects-and-command

> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本文件的测试项为分支备份记录。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Tweaks.wiki/`（CC-BY-SA-4.0）。

- **基线分支**：`core1.20.1`
- **当前分支**：`feature/status-effects-and-command`
- **开发状态**：代码已完成；2026-12-24 与 2026-12-25 游戏内手动测试全部通过项已归档，无剩余待测项
- **PR / 推送进度**：已推送；PR：https://github.com/XColorful/CGC-Mixin-Tweaks/pull/1（待审查）

## 处理记录

本分支实现「状态效果与指令」一栏（F04–F06），每个功能一个 commit：

| Commit | 功能 | 新增内容 |
|:--|:--|:--|
| `6efb7b4` | F04 缴械效果（Disarm） | 注册 `cgcmtweaks:disarm` 状态效果（`FlagStatusEffect`，不可被常规方式清除）；`DisarmManager` 判断持有状态效果；混入 CGC 双端射手操作入口（瞄准/缩放、拉栓、趴下、近战、换弹、切换开火模式、射击、检视、改装与配件装卸）与 `shoot`/`prone`/`refit` 的禁用状态判定；状态效果注册当前定义在 core `ModStatusEffects` 中复用 CGC `IRegistrarFactory`（原 `forge-compat` 的 `ForgeStatusEffects` 已在 `feature/visual-handling` 的 `38db899` review 修复中移除） |
| `8e34743` | F05 无尽弹药效果（Endless Ammo） | 注册 `cgcmtweaks:endless_ammo` 状态效果；混入 `LivingShooterAmmoCheck` 的 `hasInfiniteAmmoFeed` 与 `bypassGunFireConsumption`，持有者射击不消耗弹药、换弹不消耗备弹 |
| `c301f8a` | F06 指令 `/cgcmtweaks refill_ammo` | 新增 `RefillAmmoCommand`，权限等级 2，支持 `[<targets>]`，补满背包内枪械弹匣（`getMagAmmoLimit`）与枪管子弹；在 `forge-compat` 监听 `RegisterCommandsEvent` 注册；补充中英文语言条目 |
| `9735abd` | 文档 | 更新 `docs/todo/README.md` 中的迁移状态说明 |

同时更新了 `TODO.md` 与 `docs/todo/` 下 F04–F06 对应文档的迁移状态。

新增 `PureAiGenerated` 标记 81 处、`NeedHumanReview` 标记 81 处。

## 待测试项与测试状态

### 已完成的验证

- [x] `./gradlew :forge-compat:compileJava` 编译通过（JDK 17）
- [x] `./gradlew :forge-compat:jar` 构建通过，jar 包含效果注册、指令与混入类及 mixin 配置（`cgcmtweaks.mixins.json`、`cgcmtweaksclient.mixins.json`）

### 已通过的游戏内手动测试（2026-12-24，已归档）

**F04 缴械**

- [x] 效果可正常注册，`/cgcmtweaks debug disarm 60`（或 `/effect give <player> cgcmtweaks:disarm`）生效
- [x] 持有期间服务端与客户端均禁止：瞄准/缩放、拉栓、趴下、近战、换弹、切换开火模式、射击、检视
- [x] 持有期间禁止改装与配件装卸（客户端按键与服务端消息校验都应拦截）
- [x] 效果结束后各项枪械操作恢复正常（可用 `/cgcmtweaks debug clear` 或等待持续时间结束）

**F05 无尽弹药**

- [x] `/cgcmtweaks debug endless_ammo 60` 生效
- [x] 持有期间射击不消耗背包弹药/弹匣/枪管子弹，且可连续射击
- [x] 持有期间换弹不消耗备弹并补满弹匣
- [x] 无该效果时行为与 CGC 原版一致（含创造模式绕过逻辑不变）

**F06 指令**

- [x] `/cgcmtweaks refill_ammo` 补满执行者背包内全部枪械的弹匣与枪管子弹
- [x] `/cgcmtweaks refill_ammo <targets>` 支持多目标与选择器
- [x] 配件扩容后的弹匣容量计算正确
- [x] 中英文成功提示文本显示正常

**调试指令**

- [x] `/cgcmtweaks debug status`、`disarm`、`endless_ammo`、`clear` 均可执行并显示预期提示

**构建/运行环境**

- [x] 游戏内手动测试已实际启动并验证混入目标与运行行为

### 已通过的游戏内手动测试（2026-12-25，已归档）

**F04 缴械**

- [x] 牛奶等常规方式不能清除该效果

**F06 指令**

- [x] 无权限（权限等级 < 2）执行被拒绝

### 待游戏内测试（剩余）

（无）

## 架构整理记录（2026-12-23）

- `core` 模块通用/服务端与共享包迁移至 `dev.xcolorful.cgcmixin.tweaks.core.*`（`api`、`command`、`effect`、`feature`、`mixin`、`registry`），客户端代码保留 `dev.xcolorful.cgcmixin.tweaks.client.*`（含 `client.mixin`），根包仅保留 `CgcmTweaks`
- `cgcmtweaks.mixins.json` 的 `package` 更新为 `core.mixin`；`cgcmtweaksclient.mixins.json` 保持 `client.mixin`
- AI 注解包名更新为 `dev.xcolorful.cgcmixin.tweaks.core.api.annotation.*`，skill 已同步
- 整理后 `:forge-compat:compileJava --offline` 为 `BUILD SUCCESSFUL`，尚未重新启动游戏验证

## 资产合规检查（2026-12-23）

- 检查 `core/src/main/resources` 与仓库其他非构建目录：无 `.ogg`、`.wav`、贴图、模型等原项目资产，仅有项目作者自制的 `logo.png`（非原项目美术资产），后续不引入新的美术或音效资产
- README 与 `ai-generation-convention` skill 补充不得包含原美术、音效等受 CC-BY-NC-ND-4.0 限制资产的说明

## 已知限制 / 未完成项

- F04 中依赖未迁移功能的配置未接入：`capability.enabled` 属性（依赖 F03）、`cuffedCompat`（依赖 F14）、`disableWhileRowing` 与 `render=false`（依赖 F36）。
- 状态效果未提供自定义图标贴图（`assets/cgcmtweaks/textures/mob_effect/*.png` 暂缺）。
- 指令根名称为 `/cgcmtweaks`（与 modid 一致），不沿用旧模组的 `/tacztweaks` 前缀。

## 后续更新要求

测试结果、新增待测试项、bug 修复与 PR/推送进度请持续更新本文件。

## 变更日志

- 2026-12-23：更新 ai-generation 规范（Wiki 维护与同步、游戏测试流程约定）；初始化 `docs/wiki/` 与本地 `.wiki` 仓库（CC-BY-SA-4.0）；新增 debug 指令（`/cgcmtweaks debug ...`）；新增根目录 `TESTING.md` 主测试清单。
- 2026-12-23：指令根前缀由旧模组的 `/tacztweaks` 改为 modid `/cgcmtweaks`（F06 refill_ammo 与 debug 指令统一）。
- 2026-12-23：完成 core/client 包结构整理；TESTING.md 重写为仅列手动测试项并使用三级标题；本轮未进行 Tweaks 运行时测试。
- 2026-12-23：完成资产合规检查并补充 README/skill 说明。
- 2026-12-24：完成首轮游戏内手动测试并归档通过项；根目录 `TESTING.md` 仅保留剩余 2 项（F04 牛奶清除、F06 无权限拒绝）。
- 2026-12-25：F04 牛奶清除、F06 无权限拒绝测试通过并归档，根目录 `TESTING.md` 堆积测试清空。
