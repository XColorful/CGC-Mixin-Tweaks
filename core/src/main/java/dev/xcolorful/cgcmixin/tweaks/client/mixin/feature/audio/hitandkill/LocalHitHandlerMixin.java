package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.audio.hitandkill;

import dev.xcolorful.cgcmixin.tweaks.client.audio.SoundBroadcastGuard;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.client.api.sound.gun.GunSoundType;
import dev.xcolorful.customgun.client.entity.shooter.player._LocalHitHandler;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import dev.xcolorful.customgun.client.sound.SoundPlayManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = _LocalHitHandler.class, remap = false)
public abstract class LocalHitHandlerMixin {
    @Unique
    private static final ResourceLocation CGC_MT_DEFAULT_HEADSHOT_SOUND =
            CustomGun.getMcRegistry().createResourceLocation("tacz:head_hit");
    @Unique
    private static final ResourceLocation CGC_MT_DEFAULT_HIT_SOUND =
            CustomGun.getMcRegistry().createResourceLocation("tacz:flesh_hit");
    @Unique
    private static final ResourceLocation CGC_MT_DEFAULT_KILL_SOUND =
            CustomGun.getMcRegistry().createResourceLocation("tacz:kill");

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "onProjectileHitEntityFinish", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/client/resource/instance/assets/GunDisplayInstance;getGunSound(Ldev/xcolorful/customgun/client/api/sound/gun/GunSoundType;)Lnet/minecraft/resources/ResourceLocation;"))
    private static ResourceLocation cgcmtweaks$hitSound$applyConfig(GunDisplayInstance gunDisplayInstance, GunSoundType gunSoundType) {
        boolean headshot = gunSoundType == GunSoundType.HEADSHOT_SOUND;
        if (headshot && TweaksConfig.suppressHeadshotSounds()) return null;
        if (!headshot && TweaksConfig.suppressHitSounds()) return null;
        if (TweaksConfig.forceDefaultHitAndKillSounds()) {
            return headshot ? CGC_MT_DEFAULT_HEADSHOT_SOUND : CGC_MT_DEFAULT_HIT_SOUND;
        }
        return gunDisplayInstance.getGunSound(gunSoundType);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "onProjectileKillEntity", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/client/resource/instance/assets/GunDisplayInstance;getGunSound(Ldev/xcolorful/customgun/client/api/sound/gun/GunSoundType;)Lnet/minecraft/resources/ResourceLocation;"))
    private static ResourceLocation cgcmtweaks$killSound$applyConfig(GunDisplayInstance gunDisplayInstance, GunSoundType gunSoundType) {
        if (TweaksConfig.suppressKillSounds()) return null;
        if (TweaksConfig.forceDefaultHitAndKillSounds()) return CGC_MT_DEFAULT_KILL_SOUND;
        return gunDisplayInstance.getGunSound(gunSoundType);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "onProjectileHitEntityFinish", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/client/sound/SoundPlayManager;playGunSound(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/world/entity/LivingEntity;)V"))
    private static void cgcmtweaks$hitSound$suppressBroadcast(SoundPlayManager soundPlayManager,
                                                              ResourceLocation soundLocation,
                                                              LivingEntity localPlayer) {
        if (soundLocation == null) return;
        SoundBroadcastGuard.runSuppressed(() -> soundPlayManager.playGunSound(soundLocation, localPlayer));
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "onProjectileKillEntity", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/client/sound/SoundPlayManager;playGunSound(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/world/entity/LivingEntity;)V"))
    private static void cgcmtweaks$killSound$suppressBroadcast(SoundPlayManager soundPlayManager,
                                                               ResourceLocation soundLocation,
                                                               LivingEntity localPlayer) {
        if (soundLocation == null) return;
        SoundBroadcastGuard.runSuppressed(() -> soundPlayManager.playGunSound(soundLocation, localPlayer));
    }
}
