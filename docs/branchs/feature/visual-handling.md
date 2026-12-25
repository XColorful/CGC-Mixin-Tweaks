# 分支记录：feature/visual-handling

> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本分支测试项位于 `## 当前测试`，早期分支遗留项位于 `## 堆积测试`。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Tweaks.wiki/`（CC-BY-SA-4.0）。

- **基线分支**：`core1.20.1`
- **当前分支**：`feature/visual-handling`
- **开发状态**：已实现 F53（换弹时停止瞄准）、F54（拉栓时停止瞄准）、F57（取消检视，修复待重测）；已处理修复类 F21（CGC 已内置，无需迁移）、F22（禁用子弹剔除，已验证通过并归档）、F23（不适用）；已实现音频类 F48–F52（混为单声道、广播第一人称枪声、强制第一人称射击音、强制默认命中/击杀音效、抑制命中/爆头/击杀音效，均待游戏内测试）；已实现杂项 F26（动态配件槽）与视觉 F56（更平滑的爬行动画，均待游戏内测试）；F27（RPS 显示）核对为阻塞（CGC `core1.20.1` 无枪械基础信息 / 属性面板与 RPM 显示文本，不新增配置与代码）；已实现按键动作 F07（卸弹）、F08（降低灵敏度）、F09（倾斜枪械）与兼容 F14（Cuffed 可选兼容，已并入 Disarm 门控），均待游戏内测试；F58（隐藏命中标记）按文档说明未调研、未实现；已处理 review 提交 `38db899` 的平台目录结构与注册方式问题（详见下文）
- **PR / 推送进度**：已推送 `origin/feature/visual-handling`、PR https://github.com/XColorful/CGC-Mixin-Tweaks/pull/3（已合并）

## 处理记录

本分支实现 TODO「Audio and Visuals」中 F53、F54、F57，每个功能一个 commit：

| Commit | 功能 | 新增内容 |
|:--|:--|:--|
| `eb32d00 feat: stop aiming while reloading (F53)` | F53 换弹时停止瞄准 | 在 `TweaksConfig` 的 `audioAndVisuals.visuals.*` 命名空间新增 `stopAimingWhileReloading`（默认 `false`）；新增客户端 `LocalShooterAimMixin`，通过 `@ModifyVariable` 阻止 `aim` / `_aimProgressCalculate` 的瞄准请求，并在 `tickAimingProgress` 中调用 `aim(false)` 退出瞄准；`LocalShooterAspectAccessor` 增加 `localShooterProperty` 访问器 |
| `1e476d8 feat: stop aiming while bolting (F54)` | F54 拉栓时停止瞄准 | 新增 `audioAndVisuals.visuals.stopAimingWhileBolting`（默认 `false`）；同一 `LocalShooterAimMixin` 合并本地 `isBolting` 与同步 `cgc$getSynIsBolting()` 判定 |
| `e8a67a5 feat: cancel inspection on second inspect key press (F57)` | F57 取消检视 | 新增 `audioAndVisuals.visuals.cancelInspection`（默认 `true`）；新增客户端 `LocalShooterInspectMixin`，注入 `LocalShooterInspect#_doInspect`，记录上次检视的 `level().getGameTime()`，3 秒（60 tick）内再次检视时停止主音轨声音、触发状态机 `inspect_retreat` 并取消本次检视 |
| `7f79cc2 fix: stop inspect animation directly when cancelling inspection (F57)` | F57 修复 | 根因：部分脚本（如 `cbrg` 默认脚本）的 `inspect.exit` 不停止主动画，只在动画自然播完时由 `inspect.update` 触发 `inspect_retreat`，外部触发退出后主动画继续播放，导致首次再按看似无反应、下一次按键重播。修复：取消时除触发 `inspect_retreat` 外，新增 `AnimControllerAccessor`（读取 `AnimController#currentRunners`）主动移除仍在播放/过渡到 `inspect*` 动画的轨道并清除准星隐藏标记；仅在窗口内且检视动画仍在播放时按取消处理，动画自然结束或超出窗口时按开始新检视处理 |
| `9fdbe4b feat: disable bullet frustum culling (F22)` | F22 禁用子弹剔除 | 核对 CGC `GunProjectileRenderer#shouldRender`（L73-85）已跳过渲染距离限制但仍执行 `frustum.isVisible`（L84）；在 `TweaksConfig` 新增 `general.fixes.disableBulletCulling`（默认 `true`），新增客户端 `GunProjectileRendererMixin` 在 `shouldRender` 的 `HEAD` 注入，开启时直接返回 `true`；Mixin 登记到 `cgcmtweaksclient.mixins.json` |
| `de10211 feat: implement audio handling tweaks (F48-F52)` | F48–F52 音频处理 | F48：`audioAndVisuals.system.mixToMono` + `GunSoundMonoMixer` + `SoundBufferLibraryMixin`；F49：`audioAndVisuals.audio.broadcastFirstPersonGunSounds` + `TweaksNetwork`/`C2SMessageBroadcastSound`/`S2CMessageBroadcastSound`/`_S2CMessageBroadcastSound` + `SoundPlayManagerMixin`/`SoundBroadcastGuard`；F50：`audioAndVisuals.audio.forceFirstPersonShootingSound` + `S2CMessageResourceSoundMixin`；F51/F52：`audioAndVisuals.audio.forceDefaultHitAndKillSounds` 与 `suppressHeadshotSounds`/`suppressHitSounds`/`suppressKillSounds` + `LocalHitHandlerMixin`；新增 `NetworkHandlerAccessor` 并登记 Mixin 配置 |
| 本轮文档提交 | F48–F52 文档、测试清单与 Wiki | 更新 `TODO.md`、五份 `docs/todo/audio-*.md`、`TESTING.md`（归档已通过项并新增 F48–F52 测试项）、本分支记录与 Wiki |
| 本轮文档提交 | F21 / F22 / F23 文档与状态核对 | F21 核对结论为 CGC 已内置（`GunDataAccessor#canInstallAttachment` 已校验槽位类型；提示框可用枪械列表/工作台筛选/JEI 在 CGC 无实现），不新增代码与配置；F23 核对结论为不适用（`GunSmithTableScreen` 与 `GunSmithTableMenu` 均为空占位，工作台已拆到单独模组，无 `selectedRecipeList`/`mouseScrolled`）；更新 `TODO.md`、`docs/todo/fix-*.md`、`TESTING.md`、Wiki |
| `696cac2 feat: dynamic attachment slots and smoother crawl animation (F26, F56)` | F26 动态配件槽、F56 更平滑的爬行动画 | F26：`TweaksConfig` 新增 `general.miscellaneous.dynamicAttachmentSlots`（默认 `false`），新增客户端 `GunRefitScreenMixin` 在 `_addAttachmentCategoryButtons` 返回后移除 `isCategoryEnabled=false` 的 `AttachmentCategorySlot` 按钮并登记 Mixin 配置，保留原有槽位坐标占位；F56：新增 `audioAndVisuals.visuals.smootherCrawlAnimation`（默认 `true`），新增客户端 `PlayerRendererMixin` 复用原版 `setupRotations` 平滑逻辑（`isVisuallySwimming` 恒真 + `swimAmount` 插值 Y/Z 位移）并登记 Mixin 配置 |
| 本轮文档提交 | F26 / F27 / F56 文档、测试清单与 Wiki | 更新 `TODO.md`、`docs/todo/misc-dynamic-attachment-slots.md`、`docs/todo/misc-rps.md`、`docs/todo/visual-smoother-crawl-animation.md`、`TESTING.md`（新增 F26 / F56 测试项并注明 F27 无运行时可见行为）、本分支记录与 Wiki |
| `56d0273 feat: key actions and Cuffed compatibility (F07, F08, F09, F14)` | F07 卸弹、F08 降低灵敏度、F09 倾斜枪械、F14 Cuffed 兼容 | F07：`TweaksConfig` 新增 `keyActions.unload.enabled` / `unloadRoundInChamber`（默认 `true`），新增 `TweaksInputKey` / `TweaksKey` / `TweaksKeyRegistry` 与 `UnloadKey`，`TweaksNetwork` 新增 C2S 消息 ID 66（`C2SMessageShooterUnload`），服务端 `UnloadManager` 复用 `IGun#unloadAmmo` 并处理膛内弹；F08：`keyActions.reduceSensitivity.type` / `sensitivityMultiplier` / `disableWhileAiming`，新增 `ReduceSensitivityKey`、`ReduceSensitivityManager` 与 `EntityTurnSensitivityMixin` 在 `Entity#turn` 叠加倍率并读取同步瞄准进度；F09：`keyActions.tiltGun.type` / `cancelSprint` / `reduceSensitivity`，新增 `TiltGunKey`、`GunAnimStateContextMixin`（覆盖 `shouldTilting()`，`shouldSlide()` 自动委托）与 `LocalPlayerTiltGunMixin`；F14：`general.compatibility.cuffedCompat`，新增反射可选 `CuffedManager` 并接入 `DisarmManager.getStatus`；按键经 `ForgeClientKeyMappingRegistry` 在 Forge `RegisterKeyMappingsEvent` 注册，默认不绑定；新增客户端 Mixin 已登记 refmap；未新增第三方依赖/美术/音频资源 |

## F21 / F22 / F23 核对与处理记录

- **F21 配件兼容性检查修复**：CGC `core/api/item/gun/GunDataAccessor.java` 的 `canInstallAttachment`（L475-489）先按 `GunData#getAllowAttachmentTypes` 校验槽位类型（`isAttachmentEnabled` L464-473），再查 `ResourceApi.hasAttachmentInstallability`（L488）；实际 UI 调用方 `GunRefitScreen.java`（L139、L263）已使用完整校验。TaCZ Tweaks 修复覆盖的提示框“可用枪械”列表（`ClientAttachmentTooltip.View#installableGunItems` 未使用，`AttachmentGuideTipPart` L17-44 全为空实现）、工作台“按手持物品过滤”（`GunSmithTableScreen` 为空占位）与 JEI 查询条目（CGC 无 JEI 集成）均不存在。结论：`✅ CGC 已内置`，不新增代码与 `general.fixes.attachmentCompatibilityCheckFix` 配置项，无需游戏内测试。
- **F22 禁用子弹剔除**：实现见上表 commit `9fdbe4b`；配置 `general.fixes.disableBulletCulling`（默认 `true`），关闭后保持 CGC 原视锥剔除行为。待游戏内测试（见 `TESTING.md`）。
- **F23 枪械工作台界面崩溃修复**：CGC `client/gui/screen/GunSmithTableScreen.java`（L1-8）与 `core/gui/GunSmithTableMenu.java`（L1-8）均为 `@Deprecated(forRemoval = true)` 空类，注释说明“Block相关内容拆到单独的模组”；全仓库无 `selectedRecipeList` / `mouseScrolled`，不存在 NPE 崩溃路径。结论：`❌ 不适用`，不新增 Mixin 与配置项，无需游戏内测试。

## F48–F52 核对与处理记录

均已完成核对并实现（CGC `core1.20.1` 未内置等价开关；五份 `docs/todo/audio-*.md` 已记录核对结论与实现细节，共用一个代码提交 `de10211`）：

- **F48 声音混为单声道**：配置 `audioAndVisuals.system.mixToMono`（默认 `true`）。CGC 无单声道转换，资源声音经 `ResourceSound#getPath` 交给原版 `SoundBufferLibrary#getCompleteBuffer` 解码缓存；新增客户端 `SoundBufferLibraryMixin`（`HEAD` 接管）与 `GunSoundMonoMixer`，对 `cgc_sounds/`、`tacz_sounds/` 路径的 8/16-bit 立体声 PCM 左右声道求平均为单声道，转换结果写回原版按路径缓存。未实现上游 `.cache/tacztweaks` 磁盘缓存与内存 LRU；作用于全部 CGC 枪包资源声音而非仅广播声音。
- **F49 广播第一人称枪声**：配置 `audioAndVisuals.audio.broadcastFirstPersonGunSounds`（默认 `false`）。CGC 仅服务端广播远程射击音（`S2CMessageResourceSound`），动作/动画/配件/空击音仅本地播放。通过 `NetworkHandlerAccessor` 复用 CGC 既有 `SimpleChannel` 注册 C2S/S2C 消息（ID 64/65，避开 CGC 当前 0..32），未新建独立通道；客户端在 `SoundPlayManager#playClientSound` 返回处广播本地玩家成功播放的资源声音，`playShootSound` 重定向排除射击音并单独广播空击音，`SoundBroadcastGuard` 阻止命中/击杀反馈音广播。服务端按声音距离筛选附近玩家（排除发送者）转发，接收端 `_S2CMessageBroadcastSound` 走 `playClientSound` 播放。
- **F50 强制第一人称射击音**：配置 `audioAndVisuals.audio.forceFirstPersonShootingSound`（默认 `false`）。客户端 `S2CMessageResourceSoundMixin` 重定向 `_S2CMessageResourceSound#playSound` 的 `GunSoundType.fromString`，将 `SHOOT_3P_SOUND`/`SILENCE_3P_SOUND` 映射为 `SHOOT_SOUND`/`SILENCE_SOUND`；服务端消息格式不变。枪械显示未配置 1P 音效时不播放。
- **F51 强制默认命中与击杀音效**：配置 `audioAndVisuals.audio.forceDefaultHitAndKillSounds`（默认 `false`）。`LocalHitHandlerMixin` 在 `_LocalHitHandler` 的命中/击杀处理中重定向 `GunDisplayInstance#getGunSound`，配置开启时返回默认位置 `tacz:head_hit` / `tacz:flesh_hit` / `tacz:kill`（经 `CustomGun.getMcRegistry().createResourceLocation` 构造，对应旧 TaCZ 默认枪包音效资源）；即使枪械显示未配置反馈音也强制返回默认位置，资源缺失时不播放。
- **F52 抑制命中/爆头/击杀音效**：配置 `audioAndVisuals.audio.suppressHeadshotSounds`、`suppressHitSounds`、`suppressKillSounds`（默认均 `false`）。同一 `LocalHitHandlerMixin` 在对应开关开启时让 `getGunSound` 返回 `null`，并重定向 `SoundPlayManager#playGunSound` 跳过空位置调用；命中/击杀标记 overlay 不受影响；抑制优先于 F51。
- **未做运行时验证**：以上功能仅完成编译/重混淆与静态检查（core 无平台 import、未新增美术/音频资源、Mixin 配置已登记），未启动游戏实测；待测项见 `TESTING.md`。

## F26 / F27 / F56 核对与处理记录

- **F26 动态配件槽**：实现见上表 commit `696cac2`。CGC `GunRefitScreen#_addAttachmentCategoryButtons` 无论类别是否允许都会创建槽位按钮；`GunRefitScreenMixin` 在方法返回后移除不允许类别的 `AttachmentCategorySlot`，保留坐标占位以维持与 `_addInventoryAttachmentButtons` 的 `ordinal` 对齐。配置 `general.miscellaneous.dynamicAttachmentSlots`（默认 `false`）。待游戏内测试（见 `TESTING.md`）。
- **F27 RPS 显示**：核对结论为阻塞，不新增代码与配置。CGC `core1.20.1` 的枪械提示框基础信息组件 `GunBaseInfoPart` 为空实现（扩展挂点），其余提示框组件不含枪械属性面板，改装界面也无 TaCZ 的 `GunPropertyDiagrams` / `getPropertyDiagramsData`；全仓库无 RPM 显示数值、速率条与 `%rpm` 语言键，`RpmModifier` 仅参与射击数值修正。因此无可替换的射速显示目标，不新增无生效点的 `general.miscellaneous.rps` 配置；待 CGC 实现基础信息 / 属性面板后再评估。
- **F56 更平滑的爬行动画**：实现见上表 commit `696cac2`。复用原版 `PlayerRenderer#setupRotations` 的平滑逻辑（强制过渡分支内 `isVisuallySwimming` 为真，按 `swimAmount` 插值 Y/Z 位移并扣除 Y 的 -0.4 偏移），配置 `audioAndVisuals.visuals.smootherCrawlAnimation`（默认 `true`）。CGC Prone 使用 `Pose.SWIMMING`，原版游泳同姿态，因此该功能同时平滑 CGC Prone 与原版游泳（含非枪械游泳），未按枪械限定（与上游一致，且退出趴下时姿态已切换、远程玩家无法区分 Prone 与游泳）；关闭配置恢复原版。待游戏内测试（见 `TESTING.md`）。

## F07 / F08 / F09 / F14 核对与处理记录

均已完成核对并实现，代码提交 `56d0273`；四份 `docs/todo/` 文档已记录结论与限制：

- **F07 卸弹（Unload）**：CGC `IGun#unloadAmmo` 仅通过 `_DefaultGunInventory.retrieveAmmoFromGun` 退弹匣（背包优先、放不下掉落世界），不处理枪管子弹；没有 TaCZ 的 `LocalPlayerUnload` / `LivingEntityUnload` 按键动作与动画/音效流程。实现配置 `keyActions.unload.enabled` / `unloadRoundInChamber`（默认 `true`），新增卸弹键（默认未绑定）、C2S 请求消息（复用 `TweaksNetwork` 的 CGC 通道，ID 66）与服务端 `UnloadManager`：校验配置、主手持枪、Disarm 门控、冲刺与射手/同步冷却状态，调用 `unloadAmmo` 退弹匣；`unloadRoundInChamber=true` 时清零枪管，若供弹可返还且非虚拟备弹则将膛内弹并入弹匣再次走 `unloadAmmo` 返还，否则不返还；`false` 时保留膛内弹。限制：无卸弹动画/音效；虚拟备弹按 CGC 语义不退还且弹匣不自动清零。待游戏内测试。
- **F08 降低灵敏度（Reduce Sensitivity）**：CGC 的 `MouseHandlerMixin#cgc$adjustSensitivity` 使用 MixinExtras `@WrapOperation` 包 `LocalPlayer.turn`，本项目不新增 MixinExtras 编译依赖，改在 vanilla `Entity#turn` 上以标准 `@ModifyVariable` 对 `LocalPlayer` 的 yaw/pitch 叠加倍率，保留 CGC 原有缩放/趴姿夹取逻辑。配置 `keyActions.reduceSensitivity.type`（`HOLD`/`TOGGLE`，默认 `HOLD`）、`sensitivityMultiplier`（0.0–1.0，默认 0.5）、`disableWhileAiming`（默认 `false`）；`ReduceSensitivityManager` 按同步瞄准进度线性恢复倍率，且 `keyActions.tiltGun.reduceSensitivity` 开启时复用 `TiltGunKey.isActive`；仅在主手持枪时生效。待游戏内测试。
- **F09 倾斜枪械（Tilt Gun）**：CGC 无独立 `shouldSlide` 状态机与 `SyncedSlide`，倾斜由工作上下文接口 `IClientGunScriptBackCompat#shouldTilting()` 判定（`shouldSlide()` 弃用别名委托之）。通过 `GunAnimStateContextMixin` 向 `GunAnimStateContext` 添加 public `shouldTilting()`：蹲伏倾斜遵循 CGC `DisableGunTilting`，倾斜键作为独立主动触发来源且仍要求 `GunData.enableTilting`；`cancelSprint=false` 且冲刺时按键不触倾斜（对齐上游）。`LocalPlayerTiltGunMixin` + 客户端 tick 实现取消/阻止冲刺；F08 联动降低灵敏度。配置 `keyActions.tiltGun.type` / `cancelSprint` / `reduceSensitivity`，按键默认未绑定。限制：CGC 无服务端倾斜/滑铲状态语义，不同步服务端（F47 阻塞）；自定义脚本不读取谓词则无效果。待游戏内测试。
- **F14 Cuffed 兼容**：不引入 Cuffed 编译期/运行期依赖，`CuffedManager` 通过 `isModLoaded("cuffed")` 检测并用反射调用 `com.lazrproductions.cuffed.api.CuffedAPI$Capabilities#getRestrainableCapability(Player)`（静态方法或 Kotlin `INSTANCE` 字段）与能力对象 `restraintsDisabledItemUse()`；首次失败记录一次 `[cgcmtweaks-debug] Cuffed compatibility disabled: ...` 并熔断降级。`DisarmManager.getStatus` 最前在配置 `general.compatibility.cuffedCompat`（默认 `true`）开启且实体为 `Player` 时检查，返回 `DisarmStatus(true, false)`，因此既有全部 Disarm 门控与 F07 卸弹均实际包含该禁用判断。限制：依赖 Cuffed API 结构名，版本不符按熔断降级；未安装 Cuffed 时无运行时可见行为。待安装 Cuffed 时游戏内测试。

## Review 提交 38db899 处理记录

处理提交 `38db899 review: Inspect simple directory structure issue` 的三处 `@NeedHumanReview(todo = ...)`，并对照 CGC `core1.20.1`、CGC Tactical Addon 与 CGC Mixin Addon 的 `fix/review-infrastructure` 分支全面自查同类问题：

- **`ForgeStatusEffects` 类位置（todo 已处理，注解保留）**：移除 `forge/ForgeStatusEffects` 平台包装类；状态效果定义迁入 core `ModStatusEffects`，复用 CGC `CustomGun.getRegistrarFactory().create(CgcmTweaks.MOD_ID, BuiltInRegistries.MOB_EFFECT)` 与 `IRegistrar`/`IRegistryObject`（对齐 Tactical `core/init/registry/ModEffects`），由 `CgcmTweaksForge` 构造阶段调用 `ModStatusEffects.EFFECTS.registerAll(modEventBus)`。core 不含平台 import，效果注册 ID、类别与行为不变。
- **`ForgeTweaksConfig` 类位置（todo 已处理，注解保留）**：移除 `forge/ForgeTweaksConfig`；`TweaksConfig.init()` 改为无参，内部通过 `CustomGun.getModConfigSpecBuilder()` 创建构建器并在末尾 `buildAndRegister(ModConfigType.SERVER)`，由 core `CgcmTweaks.init()` 在模组构造阶段调用（对齐 CGC/Tactical/Addon 的 core init 配置注册）。配置项路径、默认值与文件名不变。
- **`ForgeClientKeyMappings` 类位置与按键注册方式（todo 已处理，注解保留）**：迁移为 `forgeclient/init/ForgeClientKeyMappingRegistry`，改为 `@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = CgcmTweaks.MOD_ID, bus = Bus.MOD)` + `@SubscribeEvent` 的 `RegisterKeyMappingsEvent` 静态处理器（对齐 `ForgeClientKeyMappingRegistry` 演示），移除 `CgcmTweaksForgeClient` 中的手动 `init()` 与 `FMLJavaModLoadingContext.getModEventBus().addListener(...)` 调用。
- **指令注册同类整理**：移除 `CgcmTweaksForge` 中手动 `MinecraftForge.EVENT_BUS.addListener` 与 `onRegisterCommands`；新增 core `core/init/CommandRegistry` 与 `forge/init/ForgeCommandRegistry`（`@Mod.EventBusSubscriber(modid = ..., bus = Bus.FORGE)` + `@SubscribeEvent RegisterCommandsEvent`），对齐 CGC/Addon 结构。
- **网络注册同类整理**：`TweaksNetwork.register()` 从 core `CgcmTweaks.init()` 移至 core `core/init/CommonSetup#onCommonSetup()`，由 `forge/init/ForgeCommonSetup`（`@Mod.EventBusSubscriber(bus = Bus.MOD)` + `FMLCommonSetupEvent#enqueueWork`）触发，与 CGC/Tactical/Addon 一致；无重复注册。
- **平台目录结构复查**：`forge`/`forgeclient` 根包仅保留模组主类 `CgcmTweaksForge` 与 `CgcmTweaksForgeClient`；初始化/注册类均位于 `forge/init`、`forgeclient/init` 子包。
- **AI 注解规则清理**：按已更新的 `ai-generation-convention` 规则（类上已有 `@PureAiGenerated` 时方法不再重复标注），清理全仓库 60 个类、326 行冗余方法级 `@NeedHumanReview` / `@PureAiGenerated`（`TweaksConfig` 随结构整理提交一并清理，其余 59 个类见独立 style 提交）；类上无 `@PureAiGenerated` 的 `LocalShooterAspectAccessor` 保留方法注解。
- **验证**：`JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline` 退出码 `0`，`BUILD SUCCESSFUL`；`@NeedHumanReview(todo` 为 0；core 无平台 import；未新增资源/依赖；未做游戏内运行时验证（注册路径与配置加载仍待游戏内回归）。
- **提交**：代码与结构整理 `f7ba2f8 fix: align platform package layout and decorated registrations`；冗余 AI 方法注解清理 `f36b25f style: drop redundant method AI annotations under annotated classes`。

## 配置接入

复用 CGC `IModConfigSpecBuilder`（`core/config/TweaksConfig` 在 core `CgcmTweaks.init()` 中通过 `CustomGun.getModConfigSpecBuilder()` 注册 SERVER 配置；原 `forge/ForgeTweaksConfig` 已在 review 修复中移除）。验证 `ForgeModConfigSpecBuilder` 的 `startBuild` / `finishBuild` 对应 `ForgeConfigSpec.Builder#push` / `pop`，可正常注册嵌套路径：

- `audioAndVisuals.visuals.stopAimingWhileReloading`（默认 `false`）
- `audioAndVisuals.visuals.stopAimingWhileBolting`（默认 `false`）
- `audioAndVisuals.visuals.cancelInspection`（默认 `true`）
- `audioAndVisuals.visuals.smootherCrawlAnimation`（默认 `true`，F56）
- `general.fixes.disableBulletCulling`（默认 `true`，F22）
- `general.miscellaneous.dynamicAttachmentSlots`（默认 `false`，F26）
- `audioAndVisuals.system.mixToMono`（默认 `true`，F48）
- `audioAndVisuals.audio.broadcastFirstPersonGunSounds`（默认 `false`，F49）
- `audioAndVisuals.audio.forceFirstPersonShootingSound`（默认 `false`，F50）
- `audioAndVisuals.audio.forceDefaultHitAndKillSounds`（默认 `false`，F51）
- `audioAndVisuals.audio.suppressHeadshotSounds`（默认 `false`，F52）
- `audioAndVisuals.audio.suppressHitSounds`（默认 `false`，F52）
- `audioAndVisuals.audio.suppressKillSounds`（默认 `false`，F52）
- `keyActions.unload.enabled`（默认 `true`，F07）
- `keyActions.unload.unloadRoundInChamber`（默认 `true`，F07）
- `keyActions.reduceSensitivity.type`（`HOLD`/`TOGGLE`，默认 `HOLD`，F08）
- `keyActions.reduceSensitivity.sensitivityMultiplier`（0.0–1.0，默认 `0.5`，F08）
- `keyActions.reduceSensitivity.disableWhileAiming`（默认 `false`，F08）
- `keyActions.tiltGun.type`（`HOLD`/`TOGGLE`，默认 `HOLD`，F09）
- `keyActions.tiltGun.cancelSprint`（默认 `true`，F09）
- `keyActions.tiltGun.reduceSensitivity`（默认 `true`，F09）
- `general.compatibility.cuffedCompat`（默认 `true`，F14）

## 待测试项与测试状态

### 已完成的验证

- [x] `./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline` 编译与重混淆通过（JDK 17，`7f79cc2`）
- [x] 用户游戏内首轮测试：F53、F54 已通过（见根目录 `TESTING.md` 勾选）
- [x] F57 首轮测试失败（3 秒内再按一次无反应，按第二次会重新检视）；已按上述根因修复，未做运行时验证
- [ ] F57 修复后待游戏内重测（未做运行时验证）
- [x] `./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline` 编译与重混淆通过（JDK 17，F22 `9fdbe4b`）
- [x] F22 禁用子弹剔除游戏内测试通过（已归档）
- [x] `./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline` 编译与重混淆通过（JDK 17，F48–F52 `de10211`；core 无平台 import，未新增美术/音频资源）
- [x] `./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline` 编译与重混淆通过（JDK 17，F26/F56 `696cac2`；core 无平台 import，未新增美术/音频资源，新增 Mixin 已登记且 refmap 已生成原版方法映射）
- [x] `./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline` 编译与重混淆通过（JDK 17，F07/F08/F09/F14 `56d0273`；core 无平台 import，未新增美术/音频资源/第三方依赖，新增 Mixin 已登记且 refmap 已生成 `Entity#turn` 与 `LocalPlayer#canStartSprinting` 原版映射）
- [ ] F48–F52 待游戏内测试（未做运行时验证）
- [ ] F26、F56 待游戏内测试（未做运行时验证）
- [ ] F07、F08、F09、F14 待游戏内测试（未做运行时验证；F14 未安装 Cuffed 时无运行时可见行为）

### 已通过归档（来自根 `TESTING.md`）

- F53 换弹时停止瞄准：3 项已通过（用户勾选）
- F54 拉栓时停止瞄准：2 项已通过（用户勾选）
- F57 取消检视：第 1、2 项已通过（用户勾选）；剩余第 3 项待测
- F22 禁用子弹剔除：2 项已通过（用户勾选）
- F21（CGC 已内置）、F23（不适用）、F27（阻塞）：无运行时可见行为，无测试项

### 待游戏内测试

待测试项已写入根目录 [TESTING.md](../../../TESTING.md) 的 `## 当前测试`：F57 第三项待测，F48–F52 待测项（F49、F50 需至少 2 名玩家且双方均安装本模组；F48 修改配置后需重启或 F3+T 重载音频），F26、F56 待测项（F27 无运行时可见行为，无测试项），以及本轮新增 F07–F09 与 F14 待测项（F07/F08/F09 按键默认未绑定，需先在控制设置的 CGC 射手分类中绑定；F14 未安装 Cuffed 时无运行时可见行为，安装 Cuffed 后验证束缚禁枪与熔断降级）。

## 已知限制 / 未完成项

- **配置系统**：目前仍仅通过 `TweaksConfig` 提供本分支所需开关；完整配置系统（YACL / JSON / 迁移）仍属 F01 待办。
- **F53 与 CGC 差异**：CGC `GunData` 没有 TaCZ 的 `isForceAimExitOnReload` / `isForceAimExitOnBolt` 字段，因此不存在“覆盖枪械数据默认行为”的步骤；功能完全由本模组配置控制。
- **F53 提前恢复**：使用同步 `ReloadState#getCountDown()` 在剩余时间 `<= 500ms` 时允许重新瞄准；客户端换弹状态锁在服务端同步到达前也可阻止瞄准。若枪械脚本返回的倒计时为负值则整个换弹期间保持阻止。
- **F53/F54 仅客户端判定**：阻塞与退出瞄准逻辑在客户端 `LocalShooterAim`，退出时走 CGC 原有 `aim(false)` 路径（触发 `ShooterSwitchAimEvent` 并发送 `C2SMessageShooterAim(false)`），保持服务端瞄准状态一致；服务端未额外增加强制退瞄校验。
- **F57 兼容性**：取消检视先触发枪械 Lua 状态机识别 `inspect_retreat`（默认 TaCZ 与 CBR 默认脚本均处理该输入），随后由 `LocalShooterInspectMixin` 直接移除仍在运行/过渡到 `inspect*` 动画的轨道并清除准星隐藏标记，因此即使脚本的 `inspect.exit` 不调用 `stopAnimation`（如 `cbrg` 默认脚本）也会立即回到闲置姿态；CGC 的 `LuaGunAnimationLib` 未导出该常量（由脚本自行定义）。自定义 Lua 脚本若不处理 `inspect_retreat`，动画与准星仍会取消，但脚本状态机可能未退出检视态，属于已知限制。
- **F57 时间窗口**：与上游一致使用 3 秒（60 tick）窗口；若检视动画已自然结束或超过 3 秒按下，则按开始新检视处理，重新计时；取消成功后重新计时。
- **F58 隐藏命中标记**：`docs/todo/visual-hide-hit-markers.md` 明确尚未调研，本分支未实现。
- **F22 性能代价**：与上游一致，开启后所有子弹实体不再做视锥剔除，同屏/离屏大量子弹时可能有额外渲染开销；可通过 `general.fixes.disableBulletCulling=false` 关闭。
- **F21 / F23**：未新增配置项与代码；F21 依赖 CGC 已内置的 `canInstallAttachment` 槽位校验，F23 因 CGC 工作台界面已拆出而不适用。若后续 CGC 或其拆分出的工作台模组重新提供可用枪械列表 / 工作台过滤 / JEI 条目，需重新评估 F21。
- **F48 范围与缓存**：混为单声道作用于 `cgc_sounds/` 与 `tacz_sounds/` 下全部 CGC 枪包资源声音（含本地第一人称与其他玩家广播声音），不仅是远程广播；未实现上游 `.cache/tacztweaks` 磁盘缓存与内存 LRU，依赖原版 `SoundBufferLibrary` 按路径缓存并在资源重载时清空。配置变更后需重启或 F3+T 重载音频。仅处理 8/16-bit 双声道 PCM，其他格式保持原样。
- **F49 前提与范围**：仅广播本地玩家成功播放的 CGC 资源声音；服务端 CGC 已广播的射击枪声不重复广播（空击音由本模组单独广播），命中/击杀反馈音不广播。依赖本模组客户端与服务端同时安装（使用 CGC 既有 `SimpleChannel` 的消息 ID 64/65，若 CGC 后续新增消息占用同 ID 需同步调整）；未做服务端配置同步之外的自定义权限/速率限制。
- **F50 前提**：仅客户端改写远程射击音类型，需要枪械显示资源存在第一人称射击音（`SHOOT_SOUND`/`SILENCE_SOUND`），否则该远程射击不发声；仅本模组客户端安装即可生效。
- **F51 默认资源依赖**：强制返回 `tacz:head_hit` / `tacz:flesh_hit` / `tacz:kill`，需要已安装提供这些默认音效资源的枪包（如旧 TaCZ 默认枪包）；若资源不存在则 `SoundPlayManager` 不播放。与上游“仅替换非空自定义音效”不同，本实现配置开启即强制返回默认位置。
- **F52 优先级与作用域**：抑制仅影响本地射手命中/爆头/击杀反馈音，不影响命中/击杀标记 overlay 与其他音效；同时开启 F51 时抑制优先；服务端事件与标记逻辑不变。
- **F26 布局与范围**：只在改装界面隐藏不允许类别的槽位按钮，原有槽位坐标占位保留（隐藏处留空），以保持与 `_addInventoryAttachmentButtons` 的 `ordinal` 对齐；未重排按钮、未修改背包配件列表与配件兼容判定。`AttachmentCategory.NONE` 仍由 CGC 自身跳过；若枪械全部类别均不允许，则不会显示任何类别槽位按钮。
- **F27 阻塞**：CGC `core1.20.1` 未实现枪械基础信息 / 属性面板与 RPM 显示数值、速率条、`%rpm` 提示文本，未新增 `general.miscellaneous.rps` 配置与代码；若后续 CGC 实现 `GunBaseInfoPart` / 属性面板，需要按展示层结构和单位换算再迁移。
- **F56 作用范围**：作用于所有 `PlayerRenderer#setupRotations` 的游泳 / 趴下姿态过渡（CGC Prone 与原版游泳均受影响，含非枪械游泳），不是仅限持枪或 Prone；关闭 `audioAndVisuals.visuals.smootherCrawlAnimation` 后恢复原版。仅平滑位移植，不改变旋转、瞄准姿态与判定逻辑。
- **F07 限制**：CGC 无卸弹按键动作类与卸弹动画/音效，本实现按下后立即请求并退弹，无动画与音效；虚拟备弹按 CGC `retrieveAmmoFromGun` 语义不退还且弹匣不自动清零；燃料/背包直读供弹不返还子弹；需要客户端与服务端均安装本模组；按键默认未绑定。
- **F08 限制**：通过 `Entity#turn` 的 `@ModifyVariable` 叠加在 CGC `MouseHandlerMixin` 之后（不改写 CGC MixinExtras 代码）；仅在主手持枪时生效；按键默认未绑定；配置位于服务端配置，修改后需重启/重进世界。
- **F09 限制**：CGC 无服务端倾斜/滑铲状态语义与同步消息，倾斜按键仅影响客户端 Lua 上下文与动画视觉（不参与服务端判定）；`DisableGunTilting=true` 仅禁用蹲伏倾斜，倾斜键仍可主动触发（仍受 `GunData.enableTilting` 限制）；`cancelSprint=false` 且冲刺时按键不触倾斜（对齐上游）；自定义脚本不读取 `shouldTilting()`/`shouldSlide()` 则无倾斜动画；按键默认未绑定。
- **F14 限制**：Cuffed 兼容通过反射访问 `com.lazrproductions.cuffed.api.CuffedAPI$Capabilities#getRestrainableCapability` 与 `restraintsDisabledItemUse()`，不新增编译依赖；Cuffed 未安装时无运行时可见行为；类/方法不符或调用异常时首次记录 `[cgcmtweaks-debug] Cuffed compatibility disabled: ...` 并永久熔断降级，不会重试或崩溃。

## 后续更新要求

测试结果、新增待测试项、bug 修复与 PR/推送进度请持续更新本文件。

## 变更日志

- 2026-12-24：初始化分支；实现 F53、F54、F57（客户端 `LocalShooterAimMixin` 与 `LocalShooterInspectMixin`，配置位于 `audioAndVisuals.visuals.*`）；更新 TODO、测试清单、功能文档与 Wiki。
- 2026-12-24：F57 首轮测试失败修复（`7f79cc2`）：取消时主动停止检视动画并恢复准星，兼容 `inspect.exit` 不停止主动画的脚本；更新 TESTING、分支记录、TODO 与 Wiki。
- 2026-12-24：处理修复类 F21/F22/F23：F22 实现（`9fdbe4b`，`general.fixes.disableBulletCulling` + `GunProjectileRendererMixin`）；F21 核对为 CGC 已内置、F23 核对为不适用，均不新增代码；更新 TODO、todo 文档、TESTING、分支记录与 Wiki。
- 2026-12-24：实现音频类 F48–F52（`de10211`）：F48 单声道混音、F49 第一人称声音广播（复用 CGC 网络通道，消息 ID 64/65）、F50 强制 1P 射击音、F51 强制默认命中/击杀音、F52 抑制反馈音；归档用户已通过的 F53/F54/F57 前两项/F22 测试项到本记录，新增 F48–F52 待测项；更新 TODO、五份 `docs/todo/audio-*.md`、分支记录与 Wiki（`0.0.0`.11）。未做运行时验证。
- 2026-12-24：实现 F26 动态配件槽与 F56 更平滑的爬行动画（`696cac2`）：F26 新增 `general.miscellaneous.dynamicAttachmentSlots` 与 `GunRefitScreenMixin`（移除不允许类别的 `AttachmentCategorySlot` 并保留槽位占位）；F56 新增 `audioAndVisuals.visuals.smootherCrawlAnimation` 与 `PlayerRendererMixin`（复用原版 `setupRotations` 按 `swimAmount` 平滑游泳 / 趴下位移植，作用于所有玩家）；F27 核对为阻塞（CGC 无枪械基础信息 / 属性面板与 RPM 显示文本，不新增配置与代码）；更新 TODO、三份 `docs/todo/misc-*.md` / `visual-smoother-crawl-animation.md`、`TESTING.md`（新增 F26 / F56 待测项，注明 F27 无运行时可见行为）、分支记录与 Wiki（`0.0.0`.12）。未做运行时验证。
- 2026-12-24：实现按键动作 F07–F09 与 Cuffed 兼容 F14（`56d0273`）：F07 新增 `keyActions.unload.*`、卸弹键、C2S 消息 ID 66 与服务端 `UnloadManager`（复用 `unloadAmmo` 并处理膛内弹，无动画/音效）；F08 新增 `keyActions.reduceSensitivity.*`、`ReduceSensitivityKey`、`ReduceSensitivityManager` 与 `EntityTurnSensitivityMixin`（`Entity#turn` 叠加倍率，读取同步瞄准进度）；F09 新增 `keyActions.tiltGun.*`、`TiltGunKey`、`GunAnimStateContextMixin` 与 `LocalPlayerTiltGunMixin`（映射 `shouldTilting()` / `shouldSlide()`，取消冲刺与降低灵敏度）；F14 新增 `general.compatibility.cuffedCompat`、反射 `CuffedManager` 并接入 `DisarmManager.getStatus`；按键经 Forge `RegisterKeyMappingsEvent` 注册且默认未绑定；更新 TODO、四份 `docs/todo/key-*.md` / `compat-cuffed.md`、`effect-disarm.md`、`TESTING.md`（新增 F07–F09/F14 待测项并注明 F14 未安装 Cuffed 无运行时可见行为）、分支记录与 Wiki（`0.0.0`.13）。未做运行时验证。
- 2026-12-24：处理 review 提交 `38db899`（`f7ba2f8`、`f36b25f`）：移除 `ForgeStatusEffects`/`ForgeTweaksConfig`/`ForgeClientKeyMappings`，状态效果改由 core `ModStatusEffects` 复用 CGC `IRegistrarFactory`，配置改由 core `TweaksConfig` 通过 `CustomGun.getModConfigSpecBuilder()` 注册，按键与指令改用 `forge/init`/`forgeclient/init` 装饰器监听，网络消息改由 `core/init/CommonSetup` + `forge/init/ForgeCommonSetup` 在 `FMLCommonSetupEvent` 注册；同步清理全仓 60 个类 326 行冗余方法 AI 注解；更新分支记录与文档引用（Wiki 无公开行为变化未更新）。构建与静态检查通过，未做运行时验证。
- 2026-12-25：修复联机进服崩溃（F56 `PlayerRendererMixin`）：`@ModifyArgs` 依赖 Mixin 运行时生成的合成类 `org.spongepowered.asm.synthetic.args.Args$1`，在 Forge 1.20.1 的 ModLauncher 模块类加载器下无法解析（`NoClassDefFoundError: org/spongepowered/asm/synthetic/args/Args$1`，资源重载中 `EntityRenderers`/PlayerRenderer 注册失败，后续 `EntityRenderDispatcher` NPE）；改为 `@Redirect` `PoseStack#translate(FFF)V`，行为不变，更新 `docs/todo/visual-smoother-crawl-animation.md`。构建与 jar 字节码/refmap 静态检查通过，未做运行时验证。
