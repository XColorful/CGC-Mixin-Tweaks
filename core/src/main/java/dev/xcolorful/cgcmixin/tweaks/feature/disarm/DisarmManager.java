package dev.xcolorful.cgcmixin.tweaks.feature.disarm;

import dev.xcolorful.cgcmixin.tweaks.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.registry.ModStatusEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;

@NeedHumanReview
@PureAiGenerated
public final class DisarmManager {
    @NeedHumanReview
    @PureAiGenerated
    public static DisarmStatus getStatus(LivingEntity entity) {
        MobEffect disarm = ModStatusEffects.disarm();
        if (disarm != null && entity.hasEffect(disarm)) return new DisarmStatus(true, true);
        return new DisarmStatus(false, true);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldDisarm(LivingEntity entity) {
        return getStatus(entity).disarmed();
    }

    public record DisarmStatus(boolean disarmed, boolean render) {
    }
}
