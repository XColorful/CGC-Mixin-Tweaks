package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.behaviour.suppressors;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.behaviour.suppressors.SilencedGunProjectile;
import dev.xcolorful.customgun.core.entity.projectile.GunProjectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunProjectile.class, remap = false)
public abstract class GunProjectileSilencedMixin implements SilencedGunProjectile {
    @Unique
    private boolean cgcmtweaks$silenced;

    @Override
    public boolean cgcmtweaks$isSilenced() {
        return this.cgcmtweaks$silenced;
    }

    @Override
    public void cgcmtweaks$setSilenced(boolean silenced) {
        this.cgcmtweaks$silenced = silenced;
    }
}
