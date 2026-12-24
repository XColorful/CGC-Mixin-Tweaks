package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.crawl.dynamicpitchlimit;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.crawl.pitchlimit.DynamicPitchLimitManager;
import dev.xcolorful.customgun.core.config.SyncConfig;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 在 CGC MouseHandlerMixin 完成趴姿俯仰夹取后，对 LocalPlayer 的俯仰增量再施加动态仰角上限
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(Entity.class)
public abstract class EntityTurnPitchLimitMixin {
    private static final float CGCMTWEAKS_DEGREES_PER_TURN_UNIT = 0.15F;

    @ModifyVariable(method = "turn", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private double cgcmtweaks$turn$dynamicPitchLimit(double pitch) {
        if (!((Object) this instanceof LocalPlayer player)) return pitch;
        if (!DynamicPitchLimitManager.isDynamicLimitActive(player)) return pitch;

        double maxUpPitch = DynamicPitchLimitManager.getMaxUpPitch(player, SyncConfig.getMaxPronePitch());
        float upPitch = -player.getXRot();
        double newUpPitch = upPitch + (-pitch * CGCMTWEAKS_DEGREES_PER_TURN_UNIT);
        if (newUpPitch > maxUpPitch) {
            return -(maxUpPitch - upPitch) / CGCMTWEAKS_DEGREES_PER_TURN_UNIT;
        }
        return pitch;
    }
}
