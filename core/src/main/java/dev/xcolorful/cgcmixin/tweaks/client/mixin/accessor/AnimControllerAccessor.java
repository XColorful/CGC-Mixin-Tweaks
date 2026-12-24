package dev.xcolorful.cgcmixin.tweaks.client.mixin.accessor;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.animation.ObjectAnimationRunner;
import dev.xcolorful.customgun.client.animation.controller.AnimController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.ArrayList;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = AnimController.class, remap = false)
public interface AnimControllerAccessor {
    @NeedHumanReview
    @PureAiGenerated
    @Accessor("currentRunners")
    ArrayList<ObjectAnimationRunner> cgcmtweaks$getCurrentRunners();
}
