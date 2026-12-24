package dev.xcolorful.cgcmixin.tweaks.client.input;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.keyactions.UnloadManager;
import dev.xcolorful.cgcmixin.tweaks.core.network.message.C2SMessageShooterUnload;
import dev.xcolorful.customgun.client.api.entity.ILocalShooter;
import dev.xcolorful.customgun.client.api.entity.LocalShooterProperty;
import dev.xcolorful.customgun.client.api.entity.shooter.ILocalShooterGetter;
import dev.xcolorful.customgun.core.util.SendUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * 卸弹按键：按下时向服务端请求卸下主手枪械弹药
 */
@NeedHumanReview
@PureAiGenerated
public final class UnloadKey extends TweaksKey {
    private static final class Holder {
        private static final UnloadKey INSTANCE = new UnloadKey();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static UnloadKey get() {
        return Holder.INSTANCE;
    }

    private UnloadKey() {
        super(TweaksInputKey.UNLOAD);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    protected boolean isToggleMode() {
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    protected void onPress() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        if (!UnloadManager.canUnload(player, player.getMainHandItem())) return;

        ILocalShooter localShooter = ILocalShooterGetter.fromLocalPlayer(player);
        LocalShooterProperty property = localShooter.cgc$getLocalShooterProperty();
        if (property.clientStateLock() || property.isBolting || property.isCharging
                || property.clientIsAiming || property.clientAimingProgress > 0F
                || localShooter.cgc$getShootCooldown() > 0) {
            return;
        }
        SendUtils.sendMessageToServer(new C2SMessageShooterUnload());
    }
}
