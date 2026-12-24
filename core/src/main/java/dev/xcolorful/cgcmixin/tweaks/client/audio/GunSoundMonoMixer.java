package dev.xcolorful.cgcmixin.tweaks.client.audio;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.resource.assets.AssetsFolderName;
import net.minecraft.resources.ResourceLocation;

import javax.sound.sampled.AudioFormat;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * 把 CGC 枪包资源声音（cgc_sounds / tacz_sounds）的立体声 PCM 求平均混为单声道
 */
@NeedHumanReview
@PureAiGenerated
public final class GunSoundMonoMixer {
    private GunSoundMonoMixer() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldConvertPath(ResourceLocation soundPath) {
        if (soundPath == null) return false;
        String path = soundPath.getPath();
        return path.startsWith(AssetsFolderName.MOD_SOUNDS + "/")
                || path.startsWith(AssetsFolderName.MOD_SOUNDS_OLD1 + "/");
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldMixToMono(AudioFormat format) {
        if (format == null) return false;
        if (format.getChannels() != 2) return false;
        int sampleSizeInBits = format.getSampleSizeInBits();
        return sampleSizeInBits == 16 || sampleSizeInBits == 8;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static AudioFormat monoFormat(AudioFormat stereoFormat) {
        int channels = stereoFormat.getChannels();
        return new AudioFormat(
                stereoFormat.getEncoding(),
                stereoFormat.getSampleRate(),
                stereoFormat.getSampleSizeInBits(),
                1,
                stereoFormat.getFrameSize() / channels,
                stereoFormat.getFrameRate(),
                stereoFormat.isBigEndian(),
                stereoFormat.properties()
        );
    }

    /**
     * 左右声道求平均，不修改传入的源缓冲
     */
    @NeedHumanReview
    @PureAiGenerated
    public static ByteBuffer mixToMono(ByteBuffer stereoData, AudioFormat format) {
        ByteBuffer source = stereoData.duplicate();
        source.order(format.isBigEndian() ? ByteOrder.BIG_ENDIAN : ByteOrder.LITTLE_ENDIAN);

        int bytesPerSample = format.getSampleSizeInBits() / 8;
        int frames = source.remaining() / format.getFrameSize();
        ByteBuffer monoData = ByteBuffer.allocateDirect(frames * bytesPerSample);
        monoData.order(source.order());

        if (format.getSampleSizeInBits() == 16) {
            for (int frame = 0; frame < frames; frame++) {
                int left = source.getShort();
                int right = source.getShort();
                monoData.putShort((short) ((left + right) / 2));
            }
        } else {
            for (int frame = 0; frame < frames; frame++) {
                int left = source.get() & 0xFF;
                int right = source.get() & 0xFF;
                monoData.put((byte) ((left + right) / 2));
            }
        }

        monoData.flip();
        return monoData;
    }
}
