package dev.xcolorful.cgcmixin.tweaks.core.feature.balancing;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.shooter.modifier.ShooterGunModifierCache;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterGunModifierCacheEvent;
import dev.xcolorful.customgun.core.api.item.attachment.modifier.AttachmentModifierType;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IAdsModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IAimInaccuracyModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IBulletSpeedModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IOtherInaccuracyModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IProneInaccuracyModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IRpmModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.ISneakInaccuracyModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IWeightModifier;
import org.jetbrains.annotations.Nullable;

/**
 * 在 CGC 计算完枪械修饰缓存后叠加全局属性修正器（缓存侧可映射项）
 */
@NeedHumanReview
@PureAiGenerated
public final class BalancingCacheEventHandler implements ICustomEventHandler {
    private static final BalancingCacheEventHandler INSTANCE = new BalancingCacheEventHandler();

    private BalancingCacheEventHandler() {
    }

    public static void register() {
        CustomGun.getEventRegister().register(INSTANCE, ShooterGunModifierCacheEvent.class);
    }

    @Override
    public String getEventHandlerName() {
        return this.getClass().getName();
    }

    @Override
    public void handleEvent(CustomEventType eventType, ICustomEvent event) {
        if (!(event instanceof ShooterGunModifierCacheEvent cacheEvent)) {
            onReceiveWrongEvent(eventType);
            return;
        }
        apply(cacheEvent.getCache());
    }

    private static void apply(@Nullable ShooterGunModifierCache cache) {
        if (cache == null) return;

        if (BalancingModifiers.isActive(BalancingModifiers.AIM_TIME)) {
            @Nullable Float value = IAdsModifier.getValue(cache, AttachmentModifierType.ADS);
            if (value != null) {
                IAdsModifier.setValue(cache, AttachmentModifierType.ADS,
                        BalancingModifiers.evalFloat(BalancingModifiers.AIM_TIME, value));
            }
        }

        if (BalancingModifiers.isActive(BalancingModifiers.RPM)) {
            @Nullable Integer value = IRpmModifier.getValue(cache, AttachmentModifierType.RPM);
            if (value != null) {
                IRpmModifier.setValue(cache, AttachmentModifierType.RPM,
                        BalancingModifiers.evalInt(BalancingModifiers.RPM, value));
            }
        }

        if (BalancingModifiers.isActive(BalancingModifiers.WEIGHT)) {
            @Nullable Float value = IWeightModifier.getValue(cache, AttachmentModifierType.WEIGHT);
            if (value != null) {
                IWeightModifier.setValue(cache, AttachmentModifierType.WEIGHT,
                        BalancingModifiers.evalFloat(BalancingModifiers.WEIGHT, value));
            }
        }

        if (BalancingModifiers.isActive(BalancingModifiers.SPEED)) {
            @Nullable Float value = IBulletSpeedModifier.getValue(cache, AttachmentModifierType.BULLET_SPEED);
            if (value != null) {
                IBulletSpeedModifier.setValue(cache, AttachmentModifierType.BULLET_SPEED,
                        BalancingModifiers.evalFloat(BalancingModifiers.SPEED, value));
            }
        }

        if (BalancingModifiers.isActive(BalancingModifiers.INACCURACY)
                || BalancingModifiers.isActive(BalancingModifiers.STAND_INACCURACY)) {
            @Nullable Float value = IOtherInaccuracyModifier.getValue(cache, AttachmentModifierType.OTHER_INACCURACY);
            if (value != null) {
                IOtherInaccuracyModifier.setValue(cache, AttachmentModifierType.OTHER_INACCURACY,
                        evalInaccuracy(BalancingModifiers.STAND_INACCURACY, value));
            }
        }

        if (BalancingModifiers.isActive(BalancingModifiers.INACCURACY)
                || BalancingModifiers.isActive(BalancingModifiers.AIM_INACCURACY)) {
            @Nullable Float value = IAimInaccuracyModifier.getValue(cache, AttachmentModifierType.AIM_INACCURACY);
            if (value != null) {
                IAimInaccuracyModifier.setValue(cache, AttachmentModifierType.AIM_INACCURACY,
                        evalInaccuracy(BalancingModifiers.AIM_INACCURACY, value));
            }
        }

        if (BalancingModifiers.isActive(BalancingModifiers.INACCURACY)
                || BalancingModifiers.isActive(BalancingModifiers.SNEAK_INACCURACY)) {
            @Nullable Float value = ISneakInaccuracyModifier.getValue(cache, AttachmentModifierType.SNEAK_INACCURACY);
            if (value != null) {
                ISneakInaccuracyModifier.setValue(cache, AttachmentModifierType.SNEAK_INACCURACY,
                        evalInaccuracy(BalancingModifiers.SNEAK_INACCURACY, value));
            }
        }

        if (BalancingModifiers.isActive(BalancingModifiers.INACCURACY)
                || BalancingModifiers.isActive(BalancingModifiers.CRAWL_INACCURACY)) {
            @Nullable Float value = IProneInaccuracyModifier.getValue(cache, AttachmentModifierType.PRONE_INACCURACY);
            if (value != null) {
                IProneInaccuracyModifier.setValue(cache, AttachmentModifierType.PRONE_INACCURACY,
                        evalInaccuracy(BalancingModifiers.CRAWL_INACCURACY, value));
            }
        }
    }

    private static float evalInaccuracy(String stateKey, float value) {
        value = BalancingModifiers.evalFloat(BalancingModifiers.INACCURACY, value);
        return BalancingModifiers.evalFloat(stateKey, value);
    }
}
