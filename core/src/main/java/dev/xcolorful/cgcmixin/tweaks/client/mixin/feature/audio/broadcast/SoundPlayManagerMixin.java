package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.audio.broadcast;

import dev.xcolorful.cgcmixin.tweaks.client.audio.SoundBroadcastGuard;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.cgcmixin.tweaks.core.network.message.C2SMessageBroadcastSound;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.api.sound.gun.GunSoundType;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import dev.xcolorful.customgun.client.sound.ResourceSoundInstance;
import dev.xcolorful.customgun.client.sound.SoundPlayManager;
import dev.xcolorful.customgun.core.util.SendUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = SoundPlayManager.class, remap = false)
public abstract class SoundPlayManagerMixin {
    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "playClientSound", at = @At("RETURN"))
    private void cgcmtweaks$playClientSound$broadcastFirstPersonGunSound(
            ResourceLocation soundLocation, float volume, float pitch,
            Entity entity, boolean relative, float soundDistance,
            boolean trackEntity, int concurrencyLimit, boolean isMainTrackSound,
            CallbackInfoReturnable<ResourceSoundInstance> cir) {
        if (cir.getReturnValue() == null) return;
        if (!TweaksConfig.broadcastFirstPersonGunSounds()) return;
        if (SoundBroadcastGuard.isSuppressed()) return;
        if (soundLocation == null) return;

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || entity != minecraft.player) return;
        cgcmtweaks$broadcast(soundLocation, volume, pitch, soundDistance);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "playShootSound", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/client/sound/SoundPlayManager;playClientSound(Lnet/minecraft/resources/ResourceLocation;FFLnet/minecraft/world/entity/Entity;ZFZIZ)Ldev/xcolorful/customgun/client/sound/ResourceSoundInstance;"))
    private ResourceSoundInstance cgcmtweaks$playShootSound$broadcastDryFire(
            SoundPlayManager manager, ResourceLocation soundLocation, float volume, float pitch,
            Entity entity, boolean relative, float soundDistance,
            boolean trackEntity, int concurrencyLimit, boolean isMainTrackSound) {
        ResourceSoundInstance instance;
        SoundBroadcastGuard.enter();
        try {
            instance = manager.playClientSound(soundLocation, volume, pitch, entity, relative,
                    soundDistance, trackEntity, concurrencyLimit, isMainTrackSound);
        } finally {
            SoundBroadcastGuard.exit();
        }

        if (instance == null || soundLocation == null || !TweaksConfig.broadcastFirstPersonGunSounds()) return instance;
        if (!(entity instanceof LivingEntity livingEntity)) return instance;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || livingEntity != minecraft.player) return instance;

        GunDisplayInstance gunDisplayInstance = ClientResourceApi.getGunDisplayInstance(livingEntity.getMainHandItem());
        if (gunDisplayInstance == null) return instance;
        if (!soundLocation.equals(gunDisplayInstance.getGunSound(GunSoundType.DRY_FIRE_SOUND))) return instance;
        cgcmtweaks$broadcast(soundLocation, volume, pitch, soundDistance);
        return instance;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void cgcmtweaks$broadcast(ResourceLocation soundLocation, float volume, float pitch, float soundDistance) {
        int distance = (int) soundDistance;
        if (distance <= 0) return;
        if (!Float.isFinite(volume) || !Float.isFinite(pitch)) return;
        SendUtils.sendMessageToServer(new C2SMessageBroadcastSound(soundLocation, volume, pitch, distance));
    }
}
