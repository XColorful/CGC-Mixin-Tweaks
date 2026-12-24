package dev.xcolorful.cgcmixin.tweaks.core.feature.disarm;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.cgcmixin.tweaks.core.feature.attribute.AttributeManager;
import dev.xcolorful.cgcmixin.tweaks.core.feature.compat.CuffedManager;
import dev.xcolorful.cgcmixin.tweaks.core.registry.ModStatusEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;

@NeedHumanReview
@PureAiGenerated
public final class DisarmManager {
    public static DisarmStatus getStatus(LivingEntity entity) {
        if (!AttributeManager.capabilityEnabled(entity)) return new DisarmStatus(true, false);
        if (isCuffedRestrained(entity)) return new DisarmStatus(true, false);
        MobEffect disarm = ModStatusEffects.disarm();
        if (disarm != null && entity.hasEffect(disarm)) return new DisarmStatus(true, true);
        if (isDisableWhileRowing(entity)) return new DisarmStatus(true, false);
        return new DisarmStatus(false, true);
    }

    private static boolean isCuffedRestrained(LivingEntity entity) {
        if (!TweaksConfig.cuffedCompat()) return false;
        if (!(entity instanceof Player player)) return false;
        return CuffedManager.isItemUseDisabled(player);
    }

    public static boolean shouldDisarm(LivingEntity entity) {
        return getStatus(entity).disarmed();
    }

    private static boolean isDisableWhileRowing(LivingEntity entity) {
        if (!TweaksConfig.disableWhileRowing()) return false;
        Entity controlledVehicle = entity.getControlledVehicle();
        if (!(controlledVehicle instanceof Boat boat)) return false;
        if (boat.getPaddleState(Boat.PADDLE_LEFT) || boat.getPaddleState(Boat.PADDLE_RIGHT)) return true;
        // 原版 controlBoat 只在前进/转向时设置 paddleState，后退输入不会反映在桨状态中
        return entity.zza < 0.0F;
    }

    public record DisarmStatus(boolean disarmed, boolean render) {
    }
}
