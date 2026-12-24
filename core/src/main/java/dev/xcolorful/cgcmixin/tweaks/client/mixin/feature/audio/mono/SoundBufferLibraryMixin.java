package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.audio.mono;

import com.mojang.blaze3d.audio.OggAudioStream;
import com.mojang.blaze3d.audio.SoundBuffer;
import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.client.audio.GunSoundMonoMixer;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import net.minecraft.Util;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.sound.sampled.AudioFormat;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

@NeedHumanReview
@PureAiGenerated
@Mixin(SoundBufferLibrary.class)
public abstract class SoundBufferLibraryMixin {
    @Shadow
    @Final
    private ResourceProvider resourceManager;

    @Shadow
    @Final
    private Map<ResourceLocation, CompletableFuture<SoundBuffer>> cache;

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "getCompleteBuffer", at = @At("HEAD"), cancellable = true)
    private void cgcmtweaks$getCompleteBuffer$mixToMono(ResourceLocation id,
                                                        CallbackInfoReturnable<CompletableFuture<SoundBuffer>> cir) {
        if (!TweaksConfig.mixToMono()) return;
        if (!GunSoundMonoMixer.shouldConvertPath(id)) return;

        cir.setReturnValue(this.cache.computeIfAbsent(id, key -> CompletableFuture.supplyAsync(() -> {
            try (InputStream inputStream = this.resourceManager.open(key);
                 OggAudioStream oggAudioStream = new OggAudioStream(inputStream)) {
                AudioFormat format = oggAudioStream.getFormat();
                ByteBuffer data = oggAudioStream.readAll();
                if (GunSoundMonoMixer.shouldMixToMono(format)) {
                    ByteBuffer monoData = GunSoundMonoMixer.mixToMono(data, format);
                    CgcmTweaks.LOGGER.debug("[cgcmtweaks-debug] Mixed gun sound {} to mono", key);
                    return new SoundBuffer(monoData, GunSoundMonoMixer.monoFormat(format));
                }
                return new SoundBuffer(data, format);
            } catch (IOException ioexception) {
                throw new CompletionException(ioexception);
            }
        }, Util.backgroundExecutor())));
    }
}
