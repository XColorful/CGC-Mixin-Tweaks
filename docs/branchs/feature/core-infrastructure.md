# 分支记录：feature/core-infrastructure

> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本分支测试项位于 `## 当前测试`，早期分支遗留项位于 `## 堆积测试`。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Tweaks.wiki/`（CC-BY-SA-4.0，本地 Wiki 提交 `1e2af88`，仅本地提交未推送）。

- **基线分支**：`core1.20.1`（基线提交 `39d8ae7`）
- **当前分支**：`feature/core-infrastructure`
- **开发状态**：已完成 F01 配置系统（JSON 持久化、V2 旧键名迁移、同步框架、权限校验、登录下发与断线恢复、客户端配置指令；无 YACL 图形界面）与 F02 网络消息与同步框架评估（配置同步已实现，声音广播由 F49 覆盖，滑铲 / airspace / 声音物理提示阻塞）；代码与文档已构建，待游戏内手动测试
- **PR / 推送进度**：已推送 origin/feature/core-infrastructure、PR https://github.com/XColorful/CGC-Mixin-Tweaks/pull/8

## 处理记录

本分支处理 TODO「基础设施」F01、F02，代码与文档分 commit：

| Commit | 功能 | 新增内容 |
|:--|:--|:--|
| `d28cc9d feat: add JSON config sync framework and config sync messages (F01, F02)` | F01、F02 | `ConfigValueCodec`/`ConfigValueCodecs`、`TweaksConfigEntry`、`TweaksConfigBuilder`、`TweaksConfigStore`、`TweaksConfigMigration`、`C2SMessageSyncConfig`/`S2CMessageSyncConfig`（ID 69/70）、`ClientConfigSync`、`TweaksConfigCommand`、`ForgeConfigSyncEvents`、`ForgeClientConfigEvents`；修改 `TweaksConfig`（改用 JSON 构建器并向 Forge 传入配置目录）、`TweaksNetwork`（注册配置同步消息）、`CgcmTweaksForge`（设置配置目录） |
| `docs: record core infrastructure branch (F01, F02)` | F01、F02 | 更新 TODO、两份 `docs/todo/` 文档、`docs/todo/key-reduce-sensitivity.md`、`TESTING.md`、本分支记录与 Wiki（`0.0.0`.18 / 调试指令 `0.0.0`.2，同步本地 `.wiki` 仓库 `1e2af88`） |

### F01 配置系统（JSON / 同步 / 迁移）

- **配置载体**：不引入 YACL 或其它依赖、离线可编译；不再注册 Forge `ModConfig`（旧 `config/cgcmtweaks-server.toml` 不再读取）。`TweaksConfig` 仍通过 CGC `IModConfigSpec` / `IModConfigSpecBuilder` 接口定义全部现有配置项与默认值，由 `TweaksConfigBuilder` 注册到 `TweaksConfigStore`，持久化为 `config/<modid>.json`（文件名由 `CgcmTweaks.MOD_ID + ".json"` 拼接，当前为 `config/cgcmtweaks.json`；`version: 1`，JSON 读写复用 CGC `JsonUtils` 流式 `JsonReader` / `JsonWriter`，与 `ResourcePojo` 风格一致）；全部既有路径与 getter 不变，F07–F09、F14、F22、F26、F34–F46、F48–F59 读取逻辑无需修改。
- **JSON 持久化与 V2 迁移**：
  - `TweaksConfigStore` 通过 CGC `JsonUtils`（`JsonReader` / `JsonWriter`）按点分路径读写嵌套 JSON 对象（也兼容平铺点分键名）；支持布尔、整数/范围、浮点/范围、字符串、枚举、字符串列表 6 类值；越界数值夹取、类型非法/枚举未知时保留默认并输出告警日志；非法 JSON/非对象根节点不覆盖原文件；高于当前版本的配置只读不回写。
  - `TweaksConfigMigration` 在 `version < 1` 时尝试读取 TaCZ Tweaks V2 旧键名：`gun.*`、`tweaks.*`、`crawl.*`、`modifiers.<key>.*` 映射到当前 `gameplay.*`、`audioAndVisuals.*`、`keyActions.*`、`general.*`、`balancing.*`；`gun.manualBolting` 布尔值转换为 `DISABLED` / `ENABLED`；无对应项的旧键忽略，不阻塞启动；加载后写回 `version: 1`。
- **同步框架**：
  - `TweaksConfigEntry` 区分本地值与服务端覆盖值，`get()` 在存在覆盖值时返回覆盖值；`TweaksConfigStore` 维护 `syncedWithServer`。
  - 登录同步：`ForgeConfigSyncEvents` 监听 `PlayerEvent.PlayerLoggedInEvent`，发送 `S2CMessageSyncConfig`（ID 70，普通 CGC 通道）；`ClientConfigSync` 在非单人游戏时写入覆盖值并记录 `[cgcmtweaks-debug] Synced config from server (N entries)`。
  - CGC 的 `INetworkAdapter#registerHandshakeMessage` 只允许注册一条登录阶段消息且已被 CGC 的 `S2CMessageSyncedEntityDataMapping` 占用，因此未注册 `LoginIndexedMessage` 握手消息，改为登录事件后立即发送普通通道消息；存在登录后极短窗口期仍使用本地配置。
  - 断线恢复：`ForgeClientConfigEvents` 监听 `ClientPlayerNetworkEvent.LoggingOut` 调用 `ClientConfigSync#onLoggingOut`，清除覆盖值、恢复本地配置并记录 `[cgcmtweaks-debug] Reset config to local values after disconnect`。
  - 权限 2 修改：`C2SMessageSyncConfig`（ID 69）提交配置快照；服务端 `ServerPlayer#hasPermissions(2)` 校验后写入服务端本地值、保存 JSON、记录 `[cgcmtweaks-debug] Applied config sync from <player>`，并向所有玩家广播 `S2CMessageSyncConfig`；权限不足记录 `Rejected config sync from ...: permission level 2 required` 并拒绝。
- **配置入口**：`TweaksConfigCommand` 注册为 Forge 客户端指令 `/cgcmtweaks config get <path>`、`/cgcmtweaks config set <path> <value>`；未连接服务端（含单人游戏）时修改本地值并写回 JSON；已同步且权限 2 时修改覆盖值并提交 C2S；权限不足拒绝。枚举按名称、列表按逗号分隔解析。
- **配置目录**：`CgcmTweaksForge` 构造时通过 `FMLPaths.CONFIGDIR` 调用 `TweaksConfig#setConfigDirectory`；core 未引入平台 import。
- **限制 / 未完成**：
  - 未实现 YACL 图形配置界面（分组图标、多语言文案、选项控制器、独立配置界面），也未保留 Forge 配置界面；以 JSON 文件与临时客户端指令替代。
  - 所有配置项共用可同步快照，未实现上游按项 `register` / `registerSyncable` 区分；服务端直接编辑 JSON 不热重载，需重启或由权限 2 客户端指令提交；未迁移旧 TOML 配置。
  - 未做游戏内运行时验证。

### F02 网络消息与同步框架

- 未另建 `SimpleChannel` / 独立网络层，沿用 CGC `NetworkHandler` 与 `INetworkAdapter`，在已占用 ID 64–68 之后分配 ID 69/70，不修改既有消息 ID。
- 五类上游消息逐项结果：

| 上游消息类别 | 状态 | 处理 |
|:--|:--|:--|
| 配置同步 `ClientMessageSyncConfig` / `ServerMessageSyncConfig` | 已实现 | `C2SMessageSyncConfig`（ID 69）/ `S2CMessageSyncConfig`（ID 70），见 F01；登录同步改为普通通道 + `PlayerLoggedInEvent` |
| 第一人称枪声广播 `ClientMessageBroadcastSound` / `ServerMessageBroadcastSound` | 已由 F49 覆盖 | 既有 `C2SMessageBroadcastSound`（ID 64）/ `S2CMessageBroadcastSound`（ID 65），未重复实现 |
| 滑铲状态 `ClientMessagePlayerShouldSlide` | 阻塞 | F47 阻塞：CGC 只有 Prone，无 TaCZ 动画状态机 `shouldSlide` 语义与消费方 |
| airspace 音效 `ServerMessageAirspaceSounds` | 阻塞 | F63 数据包音效阻塞 + F68 SoundPhysics 暂缓，CGC 无触发源与消费方 |
| 声音物理缺失提示 `ServerMessageSoundPhysicsRequired` | 阻塞 | 同 airspace，阻塞于 F63 / F68，无发送方 |

- 已知限制：配置同步未使用登录阶段握手消息（CGC 握手通道单消息限制）；阻塞项未新增占位消息或死代码；未做游戏内运行时验证。

## 配置新增

无新增配置项；原有配置项路径与默认值保持不变，配置载体由 `config/cgcmtweaks-server.toml` 改为 `config/cgcmtweaks.json`（`version: 1`），并支持读取 TaCZ Tweaks V2 旧键名 JSON 迁移。

## 待测试项与测试状态

### 已完成的验证

- [x] `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline` 编译与重混淆通过（`BUILD SUCCESSFUL`，退出码 0）
- [x] core 无平台 `net.minecraftforge.*` / `net.neoforged.*` import
- [x] 未新增 Mixin、未新增美术/音频资源、未新增第三方依赖或 `implementation` / `runtimeOnly`
- [x] `@NeedHumanReview(todo` 计数为 0

### 待游戏内测试

- F01、F02 详细条目见根目录 [TESTING.md](../../../TESTING.md) `## 当前测试`。
- 全部功能未做游戏内运行时验证，需按 `TESTING.md` 手动测试；
- 新增平台 API 用法：`FMLPaths.CONFIGDIR`、`PlayerEvent.PlayerLoggedInEvent`、`ClientPlayerNetworkEvent.LoggingOut`、`RegisterClientCommandsEvent`（均位于 forge/forgeclient 适配层，1.20.1 Forge 仅本分支，未封装兼容层）。

## AI 标注统计

- 新增类型 12 个，均标注 `@NeedHumanReview` + `@PureAiGenerated`：
  - core 配置：`ConfigValueCodec`、`ConfigValueCodecs`、`TweaksConfigEntry`、`TweaksConfigBuilder`、`TweaksConfigStore`、`TweaksConfigMigration`（6 个）
  - core 网络：`C2SMessageSyncConfig`、`S2CMessageSyncConfig`（2 个）
  - core 客户端：`ClientConfigSync`、`TweaksConfigCommand`（2 个）
  - forge 适配：`ForgeConfigSyncEvents`、`ForgeClientConfigEvents`（2 个）
- 修改已有类 `TweaksConfig`、`TweaksNetwork`（类上已有两标记）与 `CgcmTweaksForge`（原无标记，仅既有构造函数内修补），按规则不重复为方法添加标记。
- 本次新增 `PureAiGenerated` 12 个、`NeedHumanReview` 12 个。

## 已知限制 / 未完成项

- **F01**：未实现 YACL 图形配置界面（不引入外部依赖），以 JSON 与 `/cgcmtweaks config` 客户端指令替代；所有配置项统一同步，未区分本地/同步项；服务端 JSON 不热重载；不迁移旧 TOML；未做运行时验证。
- **F02**：CGC 握手通道仅支持一条登录阶段消息，配置登录同步改走登录事件 + 普通通道消息；滑铲状态、airspace 音效与声音物理缺失提示阻塞于 F47 / F63 / F68，未实现代码与测试项。
- 全部已实现功能未做游戏内运行时验证，需按 `TESTING.md` 手动测试。

## 后续更新要求

测试结果、新增待测试项、bug 修复与 PR/推送进度请持续更新本文件。

## 变更日志

- 2026-12-25：初始化分支；实现 F01 JSON 配置载体（`config/cgcmtweaks.json`，`version=1`，V2 旧键名迁移）、配置同步框架（登录下发、权限 2 客户端提交、断线恢复本地）与客户端配置指令；完成 F02 五类网络消息评估（配置同步实现 ID 69/70，声音广播由 F49 覆盖，滑铲/airspace/声音物理提示阻塞）；更新文档、测试清单与 Wiki（`0.0.0`.18，本地 Wiki 提交 `1e2af88`）；编译与重混淆通过，待游戏内测试。
- 2026-12-25：按审查意见（`NeedHumanReview#todo`）将配置文件名改为 `config/cgcmtweaks.json`，JSON 读写改用 CGC `JsonUtils` 流式 `JsonReader` / `JsonWriter`（与 `ResourcePojo` 一致）；已在专用服务端验证首次生成、V2 旧键名迁移、非法值回退与非法 JSON 不覆盖原文件，Wiki 更新至 `0.0.0`.20 / 调试指令 `0.0.0`.3。
- 2026-12-25：配置文件名及模组命名空间相关字符串（配置指令根名、翻译键前缀、按键管理器名、属性与工具提示翻译键、配置注释等）改为基于 `CgcmTweaks.MOD_ID` 拼接，不再重复硬编码 modid；调试日志与 `cgcmtweaks-debug` 前缀按反馈保持原样。
