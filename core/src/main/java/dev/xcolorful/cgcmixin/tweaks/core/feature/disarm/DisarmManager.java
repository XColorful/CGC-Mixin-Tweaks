package dev.xcolorful.cgcmixin.tweaks.core.feature.disarm;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.cgcmixin.tweaks.core.registry.ModStatusEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.Boat;

@NeedHumanReview
@PureAiGenerated
public final class DisarmManager {
    @NeedHumanReview
    @PureAiGenerated
    public static DisarmStatus getStatus(LivingEntity entity) {
        MobEffect disarm = ModStatusEffects.disarm();
        if (disarm != null && entity.hasEffect(disarm)) return new DisarmStatus(true, true);
        if (isDisableWhileRowing(entity)) return new DisarmStatus(true, false);
        return new DisarmStatus(false, true);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldDisarm(LivingEntity entity) {
        return getStatus(entity).disarmed();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isDisableWhileRowing(LivingEntity entity) {
        if (!TweaksConfig.disableWhileRowing()) return false;
        Entity controlledVehicle = entity.getControlledVehicle();
        if (!(controlledVehicle instanceof Boat boat)) return false;
        return boat.getPaddleState(Boat.PADDLE_LEFT) || boat.getPaddleState(Boat.PADDLE_RIGHT);
    }

    public record DisarmStatus(boolean disarmed, boolean render) {
    }
}
