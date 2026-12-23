# 配置系统（YACL / JSON / 服务端同步 / 迁移）

- **分类**：基础设施
- **配置项**：全部配置（`general`、`keyActions`、`gameplay`、`audioAndVisuals`、`balancing`）
- **迁移状态**：未开始
- **CGC 接入结论**：可接入（自包含，不依赖 CGC 内部类型）

## 功能说明

TaCZ Tweaks 使用 YACL v3 构建游戏内配置界面，配置持久化到 `config/tacztweaks.json`，支持：

- 配置项分组、图标、多语言与选项控制器
- 可同步项（`registerSyncable`）由服务端下发/客户端提交，客户端权限等级 2 可修改服务端配置
- 配置文件版本迁移（`version=1`，兼容 V2 旧键名）
- 登录时同步配置，断线时重置为本地配置

## TaCZ Tweaks 源码位置

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/Config.kt`：全部配置结构与 YACL 界面生成
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/ConfigManager.kt`：保存、单机/联机同步、权限判断
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/sync/*.kt`：同步项封装
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/config/migration/Migration.kt`、`V1.kt`：旧配置迁移
- `TaCZ Tweaks/src/main/java/me/muksc/tacztweaks/mixin/accessor/CodecConfigAccessor.java`、`JsonFileCodecConfigAccessor.java`
- `TaCZ Tweaks/src/main/resources/assets/tacztweaks/lang/en_us.json`：配置文案

## 接入 CGC 评估

- CGC 使用自己的 Forge 配置封装：`Custom-Gun-Continued/core/src/main/java/dev/xcolorful/customgun/core/api/config/IModConfigSpec.java`、`IModConfigSpecBuilder.java`，实现在 `core/config/*.java` 与 `client/config/*.java`；服务端同步配置也有登录同步机制。
- 配置系统属于本仓库自包含能力，不依赖 TaCZ 类型，可直接接入，但需要自行决定新配置载体（继续 YACL 需引入依赖，或使用 ForgeConfigSpec/自带命令界面）。
- 服务端同步通道可自行实现网络消息，也可复用 CGC 的 `IMessage`/`SendUtils`（见 [network-messages.md](network-messages.md)）。
- 注意：TaCZ Tweaks 的大量功能默认值、配置键名与 CGC 现有配置有重叠（如 `ENABLE_SPRINT_WHILE_SHOOTING`、`ENABLE_SPRINT_WHILE_RELOADING`），迁移时需决定以哪边为准。
