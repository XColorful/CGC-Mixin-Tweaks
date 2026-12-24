package dev.xcolorful.cgcmixin.tweaks.client.mixin.accessor;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.entity.LocalShooterProperty;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import javax.annotation.Nullable;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterProperty.class, remap = false)
public interface LocalShooterPropertyAccessor {
    @NeedHumanReview
    @PureAiGenerated
    @Accessor("clientMainState")
    @Nullable String cgcmtweaks$getClientMainState();
}
