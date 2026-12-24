package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.keyactions.reducesensitivity;

import dev.xcolorful.cgcmixin.tweaks.client.feature.keyactions.ReduceSensitivityManager;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 在 CGC MouseHandlerMixin 缩放后的 {@link LocalPlayer#turn} 调用上叠加降低灵敏度倍率
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(Entity.class)
public abstract class EntityTurnSensitivityMixin {
    @NeedHumanReview
    @PureAiGenerated
    @ModifyVariable(method = "turn", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private double cgcmtweaks$turn$yawReducedSensitivity(double yaw) {
        if (!((Object) this instanceof LocalPlayer player)) return yaw;
        return yaw * ReduceSensitivityManager.getSensitivityMultiplier(player);
    }

    @NeedHumanReview
    @PureAiGenerated
    @ModifyVariable(method = "turn", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private double cgcmtweaks$turn$pitchReducedSensitivity(double pitch) {
        if (!((Object) this instanceof LocalPlayer player)) return pitch;
        return pitch * ReduceSensitivityManager.getSensitivityMultiplier(player);
    }
}
