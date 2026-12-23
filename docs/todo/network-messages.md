# 网络消息与同步框架

- **分类**：基础设施
- **配置项**：无独立配置，被配置同步、声音广播、滑铲同步、数据包提示等功能使用
- **迁移状态**：未开始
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

- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/network/NetworkManager.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/network/LoginIndexedMessage.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/network/message/*.kt`
- `TaCZ Tweaks/src/main/kotlin/me/muksc/tacztweaks/core/network/CustomPacketPayload.kt`
- 各平台实现：`src/main/kotlin-forge/...`、`src/main/kotlin-fabric/...`、`src/main/kotlin-neoforge/...`

## 接入 CGC 评估

- CGC 有完整网络基础设施：`core/api/network/message/IMessage.java`、`core/api/network/INetworkAdapter.java`、`core/network/NetworkHandler.java`、`core/util/SendUtils.java`。
- 也可以由本仓库用 Forge 网络通道自行注册消息；`forge-compat` 已有平台模块可用。
- 结论为可接入，具体随各业务功能迁移时一并实现；注意 CGC 的 `IMessage` 跨版本签名保持稳定，不要为消息适配修改 CGC core 接口。
