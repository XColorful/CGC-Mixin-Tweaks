package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.behaviour.endermen;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.core.init.registry.ModDamageTypes;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.monster.EnderMan;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 让末影人把 CGC 枪弹伤害标签（BULLET_DAMAGE）视为弹射物伤害，从而触发原版瞬移躲避
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(EnderMan.class)
public abstract class EndermanEvadeBulletsMixin {
    @Redirect(method = "hurt", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/damagesource/DamageSource;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean cgcmtweaks$hurt$evadeBullets(DamageSource source, TagKey<DamageType> tag) {
        boolean result = source.is(tag);
        if (!TweaksConfig.endermenEvadeBullets()) return result;
        return result || source.is(ModDamageTypes.BULLET_DAMAGE);
    }
}
