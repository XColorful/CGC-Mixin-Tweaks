package dev.xcolorful.cgcmixin.tweaks.client.mixin.accessor;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.entity.LocalShooterProperty;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterAspect;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = LocalShooterAspect.class, remap = false)
public interface LocalShooterAspectAccessor {
    @Accessor("localShooter")
    LocalPlayer cgcmtweaks$getLocalShooter();

    @NeedHumanReview
    @PureAiGenerated
    @Accessor("localShooterProperty")
    LocalShooterProperty cgcmtweaks$getLocalShooterProperty();
}
