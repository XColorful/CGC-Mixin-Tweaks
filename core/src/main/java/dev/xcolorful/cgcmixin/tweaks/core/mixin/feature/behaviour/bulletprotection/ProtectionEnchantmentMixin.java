package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.behaviour.bulletprotection;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.core.init.registry.ModDamageTypes;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.enchantment.ProtectionEnchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 让弹射物保护附魔同时减免 CGC 枪弹伤害标签（BULLET_DAMAGE）的伤害
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(ProtectionEnchantment.class)
public abstract class ProtectionEnchantmentMixin {
    @Redirect(method = "getDamageProtection", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/damagesource/DamageSource;is(Lnet/minecraft/tags/TagKey;)Z", ordinal = 4))
    private boolean cgcmtweaks$getDamageProtection$bulletProtection(DamageSource source, TagKey<DamageType> tag) {
        boolean result = source.is(tag);
        if (!TweaksConfig.bulletProtection()) return result;
        return result || source.is(ModDamageTypes.BULLET_DAMAGE);
    }
}
