# 配置系统（YACL / JSON / 服务端同步 / 迁移）

- **分类**：基础设施
- **配置项**：全部配置（`general`、`keyActions`、`gameplay`、`audioAndVisuals`、`balancing`）
- **迁移状态**：已迁移（部分；JSON 持久化、V2 旧键名迁移、同步框架、权限校验、登录同步与断线重置已实现；因不引入 YACL 依赖，图形配置界面未实现，改用客户端指令 `/cgcmtweaks config get|set`）
- **CGC 接入结论**：可接入（自包含，不依赖 CGC 内部类型）

## 功能说明

TaCZ Tweaks 使用 YACL v3 构建游戏内配置界面，配置持久化到 `config/tacztweaks.json`，支持：

- 配置项分组、图标、多语言与选项控制器
- 可同步项（`registerSyncable`）由服务端下发/客户端提交，客户端权限等级 2 可修改服务端配置
- 配置文件版本迁移（`version=1`，兼容 V2 旧键名）
- 登录时同步配置，断线时重置为本地配置

## TaCZ Tweaks 源码位置

- `src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`：全部配置结构与 YACL 界面生成
- `src/main/kotlin/me/muksc/tacztweaks/config/ConfigManager.kt`：保存、单机/联机同步、权限判断
- `src/main/kotlin/me/muksc/tacztweaks/config/sync/*.kt`：同步项封装
- `src/main/kotlin/me/muksc/tacztweaks/config/migration/Migration.kt`、`V1.kt`：旧配置迁移
- `src/main/java/me/muksc/tacztweaks/mixin/accessor/CodecConfigAccessor.java`、`JsonFileCodecConfigAccessor.java`
- `src/main/resources/assets/tacztweaks/lang/en_us.json`：配置文案

## 接入 CGC 评估

- CGC 使用自己的 Forge 配置封装：`core/src/main/java/dev/xcolorful/customgun/core/api/config/IModConfigSpec.java`、`IModConfigSpecBuilder.java`，实现在 `core/config/*.java` 与 `client/config/*.java`；服务端同步配置也有登录同步机制。
- 配置系统属于本仓库自包含能力，不依赖 TaCZ 类型，可直接接入，但需要自行决定新配置载体（继续 YACL 需引入依赖，或使用 ForgeConfigSpec/自带命令界面）。
- 服务端同步通道可自行实现网络消息，也可复用 CGC 的 `IMessage`/`SendUtils`（见 [network-messages.md](network-messages.md)）。
- 注意：TaCZ Tweaks 的大量功能默认值、配置键名与 CGC 现有配置有重叠（如 `ENABLE_SPRINT_WHILE_SHOOTING`、`ENABLE_SPRINT_WHILE_RELOADING`），迁移时需决定以哪边为准。

## 核对结果与实现（CGC `core1.20.1`）

- **配置载体**：不引入 YACL 或其它外部依赖，不注册 Forge `ModConfig`；`TweaksConfig` 仍然使用 CGC 的 `IModConfigSpec` / `IModConfigSpecBuilder` 接口定义与读取全部现有配置项，但改由本仓库的 `TweaksConfigBuilder` / `TweaksConfigStore` 注册到 JSON 载体（由 `CgcmTweaks.MOD_ID + ".json"` 拼接文件名，即当前 `config/cgcmtweaks.json`，写入 `version: 1`）。原有全部配置路径与默认值保持不变，F07–F09、F14、F22、F26、F34–F46、F48–F59 的读取逻辑无需修改。
- **JSON 持久化与迁移**：
  - `TweaksConfigStore` 启动时读取 `config/<modid>.json`（当前为 `config/cgcmtweaks.json`，目录由 Forge `FMLPaths.CONFIGDIR` 传入），使用 CGC `JsonUtils`（`JsonReader` / `JsonWriter` 流式读写，与 `ResourcePojo` 风格一致），把嵌套分组对象展开为点分配置路径；支持直接点分键名；首次启动或成功加载后写回完整文件。
  - `TweaksConfigMigration` 处理 `version < 1` 的 TaCZ Tweaks V2 旧键名：如 `gun.disableUnderwater` → `gameplay.handling.disableUnderwater`、`gun.reloadDiscardsMagazine` → `gameplay.behaviour.magazineStyleReloading`、`tweaks.audibleFirstPersonGunSounds` → `audioAndVisuals.audio.broadcastFirstPersonGunSounds`、`modifiers.<key>.<field>` → `balancing.<key>.<field>`；`gun.manualBolting` 布尔值转换为 `DISABLED` / `ENABLED`。无法对应的旧键（CGC 已内置或阻塞功能）忽略，不阻塞启动。
  - 非法 JSON 或非对象根节点：记录错误并使用默认值，不回写覆盖原文件；版本高于当前支持版本时只读取已知键且不回写。
  - 旧的 `config/cgcmtweaks-server.toml` 不再读取；升级配置从 JSON（含 V2 旧键名迁移）恢复，不迁移 TOML。
- **同步框架**：
  - 服务端配置为权威值。客户端保留本地配置与「服务端覆盖值」两套值：同步后 `get()` 优先返回覆盖值，断线时清除覆盖值即恢复本地配置（`ClientConfigSync#onLoggingOut`，由 Forge `ClientPlayerNetworkEvent.LoggingOut` 触发）。
  - 登录同步：`ForgeConfigSyncEvents` 监听 `PlayerEvent.PlayerLoggedInEvent`，通过普通 CGC 通道发送 `S2CMessageSyncConfig`（ID 70）；客户端 `ClientConfigSync` 在非单人游戏时应用覆盖值。CGC 的握手通道只允许注册一条登录阶段消息且已被 `S2CMessageSyncedEntityDataMapping` 占用，因此没有注册第二条登录阶段消息，而是在登录后立即走普通通道下发（功能上等价于登录同步，存在极短的首包前窗口）。
  - 权限 2 修改：`C2SMessageSyncConfig`（ID 69）携带客户端当前配置快照；服务端在 `ServerPlayer#hasPermissions(2)` 校验通过后写入服务端本地值、保存 JSON，并广播 `S2CMessageSyncConfig` 给所有玩家；权限不足时记录日志并拒绝。客户端 `TweaksConfigCommand` 在同步状态下修改覆盖值并提交。
  - 全部配置项均作为可同步项（原 Forge SERVER 配置本身对客户端可见）；未实现按项区分本地/同步标记。
- **可用编辑入口**：未实现 YACL 图形界面（无分组图标、多语言、控制器与独立配置界面）；客户端提供 `/cgcmtweaks config get <path>` 与 `/cgcmtweaks config set <path> <value>` 作为临时配置界面：未连接服务端时修改本地 JSON；已同步且权限等级 2 时提交服务端。路径使用点分完整路径（如 `gameplay.handling.disableUnderwater`），枚举按名称、列表按逗号分隔解析。
- **限制**：服务端直接修改 JSON 文件不会热重载，需要重启或由权限 2 客户端用指令提交；无 YACL 图形界面、无选项控制器与多语言文案界面；`TweaksConfigStore` 中所有配置项共用同一 JSON 文件与同一同步快照；未做游戏内运行时验证。
