package dev.xcolorful.cgcmixin.tweaks.client.network.message;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.network.message.S2CMessageBroadcastSound;
import dev.xcolorful.customgun.client.config.SoundConfig;
import dev.xcolorful.customgun.client.sound.SoundPlayManager;
import dev.xcolorful.customgun.client.util.ClientWorldUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;

@NeedHumanReview
@PureAiGenerated
public class _S2CMessageBroadcastSound {
    @NeedHumanReview
    @PureAiGenerated
    public static void playSound(S2CMessageBroadcastSound message) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        LivingEntity livingEntity = ClientWorldUtils.getLivingEntityById(level, message.entityId());
        if (livingEntity == null) return;

        SoundPlayManager.get().playClientSound(message.soundLocation(),
                message.volume(), message.pitch(),
                livingEntity, false,
                message.distance(),
                true, SoundConfig.HIGH_FREQUENCY_SOUND_CONCURRENCY_LIMIT.get(),
                false);
    }
}
