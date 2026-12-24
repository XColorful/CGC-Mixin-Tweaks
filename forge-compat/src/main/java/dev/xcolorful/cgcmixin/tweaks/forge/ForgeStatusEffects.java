package dev.xcolorful.cgcmixin.tweaks.forge;

import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.effect.FlagStatusEffect;
import dev.xcolorful.cgcmixin.tweaks.core.registry.ModStatusEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@NeedHumanReview(todo = "类位置不对，不跟主类在同一层")
@PureAiGenerated
public final class ForgeStatusEffects {
    private static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, CgcmTweaks.MOD_ID);

    private static final RegistryObject<MobEffect> DISARM = MOB_EFFECTS.register(ModStatusEffects.DISARM_ID,
            () -> new FlagStatusEffect(MobEffectCategory.HARMFUL, 0x4C46BF));
    private static final RegistryObject<MobEffect> ENDLESS_AMMO = MOB_EFFECTS.register(ModStatusEffects.ENDLESS_AMMO_ID,
            () -> new FlagStatusEffect(MobEffectCategory.BENEFICIAL, 0xC11B1B));

    @NeedHumanReview
    @PureAiGenerated
    public static void register(IEventBus modEventBus) {
        MOB_EFFECTS.register(modEventBus);
        ModStatusEffects.bind(DISARM, ENDLESS_AMMO);
    }
}
