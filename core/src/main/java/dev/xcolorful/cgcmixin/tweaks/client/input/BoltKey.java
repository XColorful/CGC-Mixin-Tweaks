package dev.xcolorful.cgcmixin.tweaks.client.input;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.client.api.entity.shooter.ILocalShooterGetter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * 拉栓按键：手动拉栓启用时按 CGC 显式拉栓流程请求拉栓
 */
@NeedHumanReview
@PureAiGenerated
public final class BoltKey extends TweaksKey {
    private static final class Holder {
        private static final BoltKey INSTANCE = new BoltKey();
    }

    public static BoltKey get() {
        return Holder.INSTANCE;
    }

    private BoltKey() {
        super(TweaksInputKey.BOLT);
    }

    @Override
    protected boolean isToggleMode() {
        return false;
    }

    @Override
    protected void onPress() {
        if (!TweaksConfig.manualBolting().isEnabled()) return;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        ILocalShooterGetter.fromLocalPlayer(player).cgc$bolt();
    }
}
