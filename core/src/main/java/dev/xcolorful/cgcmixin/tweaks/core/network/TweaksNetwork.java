package dev.xcolorful.cgcmixin.tweaks.core.network;

import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.mixin.accessor.NetworkHandlerAccessor;
import dev.xcolorful.cgcmixin.tweaks.core.network.message.C2SMessageBroadcastSound;
import dev.xcolorful.cgcmixin.tweaks.core.network.message.C2SMessageMovingProneState;
import dev.xcolorful.cgcmixin.tweaks.core.network.message.C2SMessageShooterUnload;
import dev.xcolorful.cgcmixin.tweaks.core.network.message.C2SMessageSyncConfig;
import dev.xcolorful.cgcmixin.tweaks.core.network.message.C2SMessageTiltState;
import dev.xcolorful.cgcmixin.tweaks.core.network.message.S2CMessageBroadcastSound;
import dev.xcolorful.cgcmixin.tweaks.core.network.message.S2CMessageSyncConfig;
import dev.xcolorful.customgun.core.api.network.INetworkAdapter;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.network.NetworkHandler;

/**
 * 复用 CGC 既有的 SimpleChannel 与消息注册方式追加本模组的广播声音消息（不使用独立通道）
 * <p>
 * ID 分配：CGC 1.20.1 当前使用 {@code ID_COUNT} 从 0 递增到 32 左右，这里从 64 起分配避免冲突
 */
@NeedHumanReview
@PureAiGenerated
public final class TweaksNetwork {
    private static final int C2S_BROADCAST_SOUND_ID = 64;
    private static final int S2C_BROADCAST_SOUND_ID = 65;
    private static final int C2S_SHOOTER_UNLOAD_ID = 66;
    private static final int C2S_TILT_STATE_ID = 67;
    private static final int C2S_MOVING_PRONE_STATE_ID = 68;
    private static final int C2S_SYNC_CONFIG_ID = 69;
    private static final int S2C_SYNC_CONFIG_ID = 70;

    private TweaksNetwork() {
    }

    public static void register() {
        NetworkHandler networkHandler = NetworkHandler.get();
        if (networkHandler == null) {
            CgcmTweaks.LOGGER.error("[cgcmtweaks-debug] Failed to register messages: CGC NetworkHandler is not initialized");
            return;
        }
        INetworkAdapter adapter = ((NetworkHandlerAccessor) networkHandler).cgcmtweaks$getAdapter();
        adapter.registerMessage(C2S_BROADCAST_SOUND_ID, C2SMessageBroadcastSound.class,
                C2SMessageBroadcastSound::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(S2C_BROADCAST_SOUND_ID, S2CMessageBroadcastSound.class,
                S2CMessageBroadcastSound::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(C2S_SHOOTER_UNLOAD_ID, C2SMessageShooterUnload.class,
                C2SMessageShooterUnload::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(C2S_TILT_STATE_ID, C2SMessageTiltState.class,
                C2SMessageTiltState::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(C2S_MOVING_PRONE_STATE_ID, C2SMessageMovingProneState.class,
                C2SMessageMovingProneState::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(C2S_SYNC_CONFIG_ID, C2SMessageSyncConfig.class,
                C2SMessageSyncConfig::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(S2C_SYNC_CONFIG_ID, S2CMessageSyncConfig.class,
                S2CMessageSyncConfig::decode, MessageDirection.SERVER_TO_CLIENT);
    }
}
