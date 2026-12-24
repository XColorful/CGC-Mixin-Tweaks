package dev.xcolorful.cgcmixin.tweaks.client.feature.handling.movingprone;

import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.cgcmixin.tweaks.core.feature.handling.movingprone.MovingProneManager;
import dev.xcolorful.cgcmixin.tweaks.core.network.message.C2SMessageMovingProneState;
import dev.xcolorful.customgun.client.util.ClientInputUtils;
import dev.xcolorful.customgun.core.util.SendUtils;
import net.minecraft.client.player.LocalPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * 客户端趴下移动状态判定与到服务端的同步
 */
@NeedHumanReview
@PureAiGenerated
public final class MovingProneClientManager {
    private static @Nullable LocalPlayer lastPlayer;
    private static @Nullable Boolean lastSynced;

    private MovingProneClientManager() {
    }

    public static boolean isMovingProne(LocalPlayer player) {
        return TweaksConfig.disableWhileMovingProne()
                && MovingProneManager.isProne(player)
                && ClientInputUtils.Key.moving(player);
    }

    public static void tick(LocalPlayer player) {
        if (lastPlayer != player) {
            lastPlayer = player;
            lastSynced = null;
        }
        if (!TweaksConfig.disableWhileMovingProne() && !Boolean.TRUE.equals(lastSynced)) return;

        boolean active = isMovingProne(player);
        boolean changed = lastSynced == null || lastSynced != active;
        if (!changed && (!active || player.tickCount % 20 != 0)) return;

        SendUtils.sendMessageToServer(new C2SMessageMovingProneState(active));
        lastSynced = active;
        if (changed) {
            CgcmTweaks.LOGGER.info("[cgcmtweaks-debug] Synced moving-prone state: {}", active);
        }
    }
}
