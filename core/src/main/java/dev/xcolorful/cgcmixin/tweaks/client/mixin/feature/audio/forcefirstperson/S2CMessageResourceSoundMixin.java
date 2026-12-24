package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.audio.forcefirstperson;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.client.api.sound.gun.GunSoundType;
import dev.xcolorful.customgun.client.network.message.resource._S2CMessageResourceSound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = _S2CMessageResourceSound.class, remap = false)
public abstract class S2CMessageResourceSoundMixin {
    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "playSound", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/client/api/sound/gun/GunSoundType;fromString(Ljava/lang/String;)Ldev/xcolorful/customgun/client/api/sound/gun/GunSoundType;"))
    private static GunSoundType cgcmtweaks$playSound$forceFirstPersonShootingSound(String soundName) {
        GunSoundType soundType = GunSoundType.fromString(soundName);
        if (!TweaksConfig.forceFirstPersonShootingSound()) return soundType;
        if (soundType == GunSoundType.SHOOT_3P_SOUND) return GunSoundType.SHOOT_SOUND;
        if (soundType == GunSoundType.SILENCE_3P_SOUND) return GunSoundType.SILENCE_SOUND;
        return soundType;
    }
}
