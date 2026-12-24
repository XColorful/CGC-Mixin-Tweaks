package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.behaviour.tiltrework;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.behaviour.tiltrework.TiltStateHolder;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * 在服务端玩家实体上保存由客户端倾斜按键同步的倾斜状态
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerTiltStateMixin implements TiltStateHolder {
    @Unique
    private boolean cgcmtweaks$tilting;

    @Override
    public boolean cgcmtweaks$isTilting() {
        return this.cgcmtweaks$tilting;
    }

    @Override
    public void cgcmtweaks$setTilting(boolean tilting) {
        this.cgcmtweaks$tilting = tilting;
    }
}
