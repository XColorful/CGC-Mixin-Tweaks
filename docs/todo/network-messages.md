# 网络消息与同步框架

- **分类**：基础设施
- **配置项**：无独立配置，被配置同步、声音广播、滑铲同步、数据包提示等功能使用
- **迁移状态**：已迁移（部分；配置同步已实现，第一人称枪声广播由 F49 覆盖；滑铲状态、airspace 音效与声音物理提示阻塞于 F47 / F63 / F68）
- **CGC 接入结论**：可接入

## 功能说明

TaCZ Tweaks 自建了一套网络层，承担：

- 配置同步：`ClientMessageSyncConfig` / `ServerMessageSyncConfig`（含登录阶段消息）
- 第一人称枪声广播：`ClientMessageBroadcastSound` / `ServerMessageBroadcastSound`
- 同步滑铲状态：`ClientMessagePlayerShouldSlide`
- 子弹空气声（airspace）：`ServerMessageAirspaceSounds`
- 声音物理模组缺失提示：`ServerMessageSoundPhysicsRequired`

消息带登录序号（`LoginIndexedMessage`），由 `NetworkManager` 统一注册与收发。

## TaCZ Tweaks 源码位置

- `src/main/kotlin/me/muksc/tacztweaks/network/NetworkManager.kt`
- `src/main/kotlin/me/muksc/tacztweaks/network/LoginIndexedMessage.kt`
- `src/main/kotlin/me/muksc/tacztweaks/network/message/*.kt`
- `src/main/kotlin/me/muksc/tacztweaks/core/network/CustomPacketPayload.kt`
- 各平台实现：`src/main/kotlin-forge/...`、`src/main/kotlin-fabric/...`、`src/main/kotlin-neoforge/...`

## 接入 CGC 评估

- CGC 有完整网络基础设施：`core/api/network/message/IMessage.java`、`core/api/network/INetworkAdapter.java`、`core/network/NetworkHandler.java`、`core/util/SendUtils.java`。
- 也可以由本仓库用 Forge 网络通道自行注册消息；`forge-compat` 已有平台模块可用。
- 结论为可接入，具体随各业务功能迁移时一并实现；注意 CGC 的 `IMessage` 跨版本签名保持稳定，不要为消息适配修改 CGC core 接口。

## 核对结果与实现（CGC `core1.20.1`）

本仓库没有另建 `SimpleChannel` / 独立网络层，沿用 CGC `NetworkHandler` 与 `INetworkAdapter`（经 `NetworkHandlerAccessor` 获取），消息 ID 在既有 64–68 之后继续分配，不修改已注册消息的 ID：

| 上游消息类别 | 当前状态 | 说明 |
|:--|:--|:--|
| 配置同步 `ClientMessageSyncConfig` / `ServerMessageSyncConfig` | ✅ 已实现 | `C2SMessageSyncConfig`（ID 69）与 `S2CMessageSyncConfig`（ID 70），配合 `TweaksConfigStore` 完成登录下发、权限 2 提交与保存、广播和断线恢复；详情见 [config-system.md](config-system.md)。CGC 握手通道只支持一条登录阶段消息且已被 CGC 自用，登录同步改在 `PlayerLoggedInEvent` 后立即经普通通道发送，未新增 `LoginIndexedMessage` 握手消息。 |
| 第一人称枪声广播 `ClientMessageBroadcastSound` / `ServerMessageBroadcastSound` | ✅ 已由 F49 覆盖 | 见 `C2SMessageBroadcastSound`（ID 64）/ `S2CMessageBroadcastSound`（ID 65）与 [audio-broadcast-first-person-gun-sounds.md](audio-broadcast-first-person-gun-sounds.md)。 |
| 滑铲状态 `ClientMessagePlayerShouldSlide` | ❌ 阻塞 | F47 已标为阻塞：CGC 只有 Prone 体系，没有 TaCZ 动画状态机的 `shouldSlide` 语义与消费方，不伪造同步状态。 |
| airspace 音效 `ServerMessageAirspaceSounds` | ❌ 阻塞 | 触发源是旧版 `bullet_sounds` 数据包的 `airspace` 规则（F63 阻塞）且依赖 SoundPhysics 评估链路（F68 暂缓），CGC 没有数据包音效系统与对应消费方。 |
| 声音物理缺失提示 `ServerMessageSoundPhysicsRequired` | ❌ 阻塞 | 与 airspace 相同，依赖 F63 数据包音效触发链路与 F68 SoundPhysics 兼容，当前没有可触发的发送方。 |

- 本次新增 `PureAiGenerated` / `NeedHumanReview` 类型：`C2SMessageSyncConfig`、`S2CMessageSyncConfig`。
- 未实现通用登录序号基类；后续若 CGC 放开多条握手消息或提供通用登录同步消息机制，可将配置同步迁移到登录阶段。
