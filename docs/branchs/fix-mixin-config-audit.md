# 分支处理记录：fix/mixin-config-audit

> 本文件保存 `fix/mixin-config-audit` 分支的 Mixin 放置与 Mixin 配置审计结论、修改内容与验证结果。
> 测试主清单仍见根目录 [TESTING.md](../../../TESTING.md)；本分支未新增游戏内测试项。

## 基本信息

- 分支：`fix/mixin-config-audit`（基于 `core1.20.1` 最新 `d1512a1c8235db1feb7f6e4ddeaf82f617899023`，并 cherry-pick 规范修订提交 `4d1d1a5`）
- 基线：`d1512a1`（`core1.20.1`）
- CGC 参考：`D:\Github\Custom-Gun-Continued` 的 `core1.20.1`（`f0991ebbb`）
- 范围：审计本仓库全部 Mixin 的模块归属、包名与 mixin 配置登记，按 CGC 的 core / forge 双侧结构修复；`feature/visual-handling` 上未合并的 F53/F54/F57 提交不在本分支范围
- 运行时验证：**未执行**（仅编译、reobfJar 与 jar 内容校验）
- 新增 AI 标记：0（仅新增配置与配置属性，未改动 Mixin 源码）

## 审计发现

对照 CGC：通用 Mixin 放 `core/.../core.mixin`、客户端 Mixin 放 `core/.../client.mixin`，登记在 `core/src/main/resources/*.mixins.json`（`mixin_config_file`）；引用 Forge API 的 Mixin 放 `forge-compat/.../forge.mixin` 或 `forgeclient.mixin`，登记在 `forge-compat/src/main/resources/*forge*.mixins.json`（`mixin_config_file_forge`）；`forge-compat/build.gradle` 的 manifest `MixinConfigs` 拼接两组配置。

审计前状态与发现：

1. **Mixin 放置与 core 侧登记均正常，无需迁移。**
   - `core/src/main/java/dev/xcolorful/cgcmixin/tweaks/core/mixin/` 下 14 个通用 Mixin，与 `core/src/main/resources/cgcmtweaks.mixins.json` 的 14 条 `mixins` 一一对应；
   - `core/src/main/java/dev/xcolorful/cgcmixin/tweaks/client/mixin/` 下 12 个客户端 Mixin，与 `core/src/main/resources/cgcmtweaksclient.mixins.json` 的 12 条 `client` 一一对应；
   - 全量检查 26 个 Mixin 的 import 与引用：无任何 `net.minecraftforge.*`、`net.neoforged.*`、Forge 事件、`IForge*` 扩展接口、`MinecraftForge`/`ForgeHooks`/`ForgeRegistries`/`FML*` 等引用；目标全部为 CGC 类或 Minecraft 原版类；通用 Mixin 未引用客户端类，客户端 Mixin 仅引用客户端类与共享的 `DisarmManager`/`TweaksConfig` 等 core 类；
   - 各 Mixin 的 package 声明与源码目录、模块一致；两份配置的 `minVersion: 0.8`、`compatibilityLevel: JAVA_17`、`refmap: cgcmtweaks.refmap.json`、`injectors.defaultRequire: 1` 齐全，无遗漏、无重复、无未登记类。
2. **forge 侧 mixin 配置缺失。**
   - `forge-compat/src/main/resources/` 目录不存在，没有 `cgcmtweaksforge.mixins.json` / `cgcmtweaksforgeclient.mixins.json`；
   - `gradle.properties` 缺少 `mixin_config_file_forge`；
   - `forge-compat/build.gradle` 的 manifest `MixinConfigs` 只写 `mixin_config_file`，未拼接 forge 侧配置；
   - 当前 forge 侧没有 Mixin 类（`forge` / `forgeclient` 包下仅有适配与入口类），因此未出现「forge 侧 Mixin 类未登记」的情况，但缺少与 CGC 一致的配置入口。
3. **其余项核对正常。**
   - `core/build.gradle` 不配置 Mixin 注解处理器；`forge-compat/build.gradle` 已启用 Mixin Gradle 插件、`add sourceSets.main, "cgcmtweaks.refmap.json"`、`implementation project(":core")`、合并 core 资源（`ProcessResources`）与输出（`jar`，`duplicatesStrategy = EXCLUDE`），与 CGC 一致；
   - 其它源码无对 Mixin 包的直接类型引用（仅 import 同包/accessor）。

## 修改内容

- 新增 `forge-compat/src/main/resources/cgcmtweaksforge.mixins.json`（`package: dev.xcolorful.cgcmixin.tweaks.forge.mixin`，`mixins: []`，作为后续 Forge 通用 Mixin 的配置入口）。
- 新增 `forge-compat/src/main/resources/cgcmtweaksforgeclient.mixins.json`（`package: dev.xcolorful.cgcmixin.tweaks.forgeclient.mixin`，`client: []`，作为后续 Forge 客户端 Mixin 的配置入口）。
- `gradle.properties`：新增 `mixin_config_file_forge=cgcmtweaksforge.mixins.json,cgcmtweaksforgeclient.mixins.json`。
- `forge-compat/build.gradle`：jar manifest `MixinConfigs` 改为 `mixin_config_file + "," + mixin_config_file_forge`，与 CGC 对齐。
- 未迁移任何 Mixin 类，未改动 Mixin 实现与 `@PureAiGenerated` / `@NeedHumanReview` 注解；无新增依赖、无新增资产。

## 验证结果

- `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :core:clean :forge-compat:clean --offline`：退出码 0，`BUILD SUCCESSFUL in 9s`，2 个任务执行。
- `JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8 JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`：退出码 0，`BUILD SUCCESSFUL in 17s`，12 actionable tasks（10 executed，2 up-to-date）；`:core:compileJava`、`:core:jar`、`:forge-compat:compileJava`、`:forge-compat:reobfJar` 均成功。仅有 1 条既有告警（`FMLJavaModLoadingContext.get()` 弃用）。
- 检查 `forge-compat/build/libs/cgcmtweaks-0.0.0-forge-1.20.1.jar`：
  - `META-INF/MANIFEST.MF` 的 `MixinConfigs` 包含四个配置：`cgcmtweaks.mixins.json,cgcmtweaksclient.mixins.json,cgcmtweaksforge.mixins.json,cgcmtweaksforgeclient.mixins.json`（manifest 按规范折行）；
  - 根目录包含四份 mixins json 与 `cgcmtweaks.refmap.json`；四份配置均可解析，`cgcmtweaks.mixins.json`（14 条 `mixins`）与 `cgcmtweaksclient.mixins.json`（12 条 `client`）指向 core 包，两份 forge 配置为空数组占位；
  - 26 个 Mixin 类位于预期包：`core/mixin` 14 个、`client/mixin` 12 个；`forge/mixin` 与 `forgeclient/mixin` 无残留 class；jar 内共 91 条条目，无重复条目；
  - refmap 存在且为 `{"mappings":{},"data":{}}`（全部 Mixin 均为 `@Mixin(remap = false)`，基线即如此）。
- 检查 `core/build/libs/cgcmtweaks-0.0.0-core.jar`：包含两份 core mixin 配置与迁移前一致的 14 + 12 个 Mixin class，无 forge 配置（forge 配置仅属于 forge-compat）。

## 未验证项与后续注意

- 未启动游戏/专用服务端验证 Mixin 在 Forge 运行时实际应用与 disarm/endless ammo/handling 等行为；`TESTING.md` 中手动测试项仍未执行。
- 迁移后需在实机启动日志确认无 `Mixin apply failed` / `ClassNotFoundException`，重点留意 jar manifest 新增的两份 forge 配置被正常加载且不产生告警。
- `cgcmtweaksforge.mixins.json` / `cgcmtweaksforgeclient.mixins.json` 当前为空数组占位；后续新增引用 Forge 的 Mixin 时必须放入 `forge-compat/.../forge.mixin` 或 `forgeclient.mixin`，并登记到对应 forge 配置，不要放回 core。
- `feature/visual-handling` 分支上未合并的 F53/F54/F57 提交不在本次审计范围；合并后需按其 Mixin 实际归属补登对应配置。
