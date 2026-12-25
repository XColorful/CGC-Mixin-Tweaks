package dev.xcolorful.cgcmixin.tweaks.core.registry;

import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.init.registry.IRegistrar;
import dev.xcolorful.customgun.core.api.init.registry.IRegistryObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

/**
 * 本模组自定义属性定义，复用 CGC 的 IRegistrarFactory 注册，平台层在模组构造阶段调用 {@link #ATTRIBUTES} 的 registerAll
 */
@NeedHumanReview
@PureAiGenerated
public final class ModAttributes {
    public static final String STATS_DAMAGE_ID = "stats.damage";
    public static final String CAPABILITY_ENABLED_ID = "capability.enabled";
    public static final String CAPABILITY_SHOOTING_ID = "capability.shooting";
    public static final String CAPABILITY_RELOADING_ID = "capability.reloading";
    public static final String CAPABILITY_REFITTING_ID = "capability.refitting";
    public static final String HANDLING_SHOOT_WHILE_SPRINTING_ID = "handling.shoot_while_sprinting";
    public static final String HANDLING_SPRINT_WHILE_RELOADING_ID = "handling.sprint_while_reloading";
    private static final String ATTRIBUTE_NAME_PREFIX = "attribute.name." + CgcmTweaks.MOD_ID + ".";

    public static final IRegistrar<Attribute> ATTRIBUTES =
            CustomGun.getRegistrarFactory().create(CgcmTweaks.MOD_ID, BuiltInRegistries.ATTRIBUTE);

    public static final IRegistryObject<Attribute> STATS_DAMAGE = register(STATS_DAMAGE_ID,
            ATTRIBUTE_NAME_PREFIX + "stats.damage", 1.0D, 0.0D, 100000.0D);
    public static final IRegistryObject<Attribute> CAPABILITY_ENABLED = register(CAPABILITY_ENABLED_ID,
            ATTRIBUTE_NAME_PREFIX + "capability.enabled", 1.0D, 0.0D, 1.0D);
    public static final IRegistryObject<Attribute> CAPABILITY_SHOOTING = register(CAPABILITY_SHOOTING_ID,
            ATTRIBUTE_NAME_PREFIX + "capability.shooting", 1.0D, 0.0D, 1.0D);
    public static final IRegistryObject<Attribute> CAPABILITY_RELOADING = register(CAPABILITY_RELOADING_ID,
            ATTRIBUTE_NAME_PREFIX + "capability.reloading", 1.0D, 0.0D, 1.0D);
    public static final IRegistryObject<Attribute> CAPABILITY_REFITTING = register(CAPABILITY_REFITTING_ID,
            ATTRIBUTE_NAME_PREFIX + "capability.refitting", 1.0D, 0.0D, 1.0D);
    public static final IRegistryObject<Attribute> HANDLING_SHOOT_WHILE_SPRINTING = ATTRIBUTES.register(
            HANDLING_SHOOT_WHILE_SPRINTING_ID,
            () -> createRangedAttribute(ATTRIBUTE_NAME_PREFIX + "handling.shoot_while_sprinting",
                    TweaksConfig.shootWhileSprinting() ? 1.0D : 0.0D, 0.0D, 1.0D));
    public static final IRegistryObject<Attribute> HANDLING_SPRINT_WHILE_RELOADING = ATTRIBUTES.register(
            HANDLING_SPRINT_WHILE_RELOADING_ID,
            () -> createRangedAttribute(ATTRIBUTE_NAME_PREFIX + "handling.sprint_while_reloading",
                    TweaksConfig.reloadWhileSprinting() ? 1.0D : 0.0D, 0.0D, 1.0D));

    private ModAttributes() {
    }

    private static IRegistryObject<Attribute> register(String id, String descriptionId,
                                                       double defaultValue, double minValue, double maxValue) {
        return ATTRIBUTES.register(id, () -> createRangedAttribute(descriptionId, defaultValue, minValue, maxValue));
    }

    private static Attribute createRangedAttribute(String descriptionId,
                                                   double defaultValue, double minValue, double maxValue) {
        return new RangedAttribute(descriptionId, defaultValue, minValue, maxValue).setSyncable(true);
    }
}
