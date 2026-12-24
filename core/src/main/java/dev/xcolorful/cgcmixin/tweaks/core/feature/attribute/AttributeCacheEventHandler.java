package dev.xcolorful.cgcmixin.tweaks.core.feature.attribute;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterGunModifierCacheEvent;
import net.minecraft.world.entity.LivingEntity;

/**
 * 在 CGC 计算完枪械修饰缓存后同步宿主 stats.damage 属性基础值
 */
@NeedHumanReview
@PureAiGenerated
public final class AttributeCacheEventHandler implements ICustomEventHandler {
    private static final AttributeCacheEventHandler INSTANCE = new AttributeCacheEventHandler();

    private AttributeCacheEventHandler() {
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
        LivingEntity livingShooter = cacheEvent.getLivingShooter();
        if (livingShooter == null) return;
        AttributeManager.updateGunDamage(livingShooter, cacheEvent.getCache());
    }
}
