package dev.xcolorful.cgcmixin.tweaks.client.config;

import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfigStore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.util.Map;

/**
 * 客户端配置同步状态：应用服务端下发的覆盖值，断线后恢复本地配置
 */
@NeedHumanReview
@PureAiGenerated
public final class ClientConfigSync {

    private ClientConfigSync() {
    }

    public static void applyServerConfig(Map<String, Object> values) {
        if (Minecraft.getInstance().isSingleplayer()) return;
        TweaksConfigStore.get().applyPayloadToOverrides(values);
        CgcmTweaks.LOGGER.info("[cgcmtweaks-debug] Synced config from server ({} entries)", values.size());
    }

    public static void onLoggingOut() {
        TweaksConfigStore store = TweaksConfigStore.get();
        if (!store.isSyncedWithServer()) return;
        store.resetClientOverrides();
        CgcmTweaks.LOGGER.info("[cgcmtweaks-debug] Reset config to local values after disconnect");
    }

    public static boolean canEditSyncedConfig() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.hasPermissions(2);
    }
}
