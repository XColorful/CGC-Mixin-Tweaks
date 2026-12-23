package dev.xcolorful.cgcmixin.tweaks.core.mixin.accessor;

import dev.xcolorful.customgun.core.entity.shooter.LivingShooterAspect;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = LivingShooterAspect.class, remap = false)
public interface LivingShooterAspectAccessor {
    @Accessor("livingShooter")
    LivingEntity cgcmtweaks$getLivingShooter();
}
