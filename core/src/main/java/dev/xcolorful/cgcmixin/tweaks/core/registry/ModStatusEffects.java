package dev.xcolorful.cgcmixin.tweaks.core.registry;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import net.minecraft.world.effect.MobEffect;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * 平台无关的状态效果访问入口，具体注册由各平台的 compat 模块通过 {@link #bind(Supplier, Supplier)} 完成
 */
@NeedHumanReview
@PureAiGenerated
public final class ModStatusEffects {
    public static final String DISARM_ID = "disarm";
    public static final String ENDLESS_AMMO_ID = "endless_ammo";

    private static Supplier<MobEffect> disarm;
    private static Supplier<MobEffect> endlessAmmo;

    @NeedHumanReview
    @PureAiGenerated
    public static void bind(Supplier<MobEffect> disarmEffect, Supplier<MobEffect> endlessAmmoEffect) {
        disarm = disarmEffect;
        endlessAmmo = endlessAmmoEffect;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable MobEffect disarm() {
        return disarm == null ? null : disarm.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable MobEffect endlessAmmo() {
        return endlessAmmo == null ? null : endlessAmmo.get();
    }
}
