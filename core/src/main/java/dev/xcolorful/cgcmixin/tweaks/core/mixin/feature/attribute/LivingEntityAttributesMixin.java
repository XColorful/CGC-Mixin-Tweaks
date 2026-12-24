package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.attribute;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.attribute.AttributeManager;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 将自定义属性加入全部生物（含玩家）的默认属性表
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(LivingEntity.class)
public abstract class LivingEntityAttributesMixin {
    @Inject(method = "createLivingAttributes", at = @At("RETURN"), cancellable = true)
    private static void cgcmtweaks$createLivingAttributes$attributes(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        cir.setReturnValue(AttributeManager.addAttributes(cir.getReturnValue()));
    }
}
