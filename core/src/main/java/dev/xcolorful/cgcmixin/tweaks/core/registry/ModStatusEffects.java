package dev.xcolorful.cgcmixin.tweaks.core.registry;

import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.effect.FlagStatusEffect;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.init.registry.IRegistrar;
import dev.xcolorful.customgun.core.api.init.registry.IRegistryObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import org.jetbrains.annotations.Nullable;

/**
 * 本模组状态效果定义，复用 CGC 的 IRegistrarFactory 注册，平台层在模组构造阶段调用 {@link #EFFECTS} 的 registerAll
 */
@NeedHumanReview
@PureAiGenerated
public final class ModStatusEffects {
    public static final String DISARM_ID = "disarm";
    public static final String ENDLESS_AMMO_ID = "endless_ammo";

    public static final IRegistrar<MobEffect> EFFECTS =
            CustomGun.getRegistrarFactory().create(CgcmTweaks.MOD_ID, BuiltInRegistries.MOB_EFFECT);
    public static final IRegistryObject<FlagStatusEffect> DISARM = EFFECTS.register(DISARM_ID,
            () -> new FlagStatusEffect(MobEffectCategory.HARMFUL, 0x4C46BF));
    public static final IRegistryObject<FlagStatusEffect> ENDLESS_AMMO = EFFECTS.register(ENDLESS_AMMO_ID,
            () -> new FlagStatusEffect(MobEffectCategory.BENEFICIAL, 0xC11B1B));

    private ModStatusEffects() {
    }

    public static @Nullable MobEffect disarm() {
        return DISARM.get();
    }

    public static @Nullable MobEffect endlessAmmo() {
        return ENDLESS_AMMO.get();
    }
}
