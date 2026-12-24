package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.handling.movingprone;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.handling.movingprone.MovingProneStateHolder;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * 在服务端玩家实体上保存由客户端同步的趴下移动状态
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMovingProneStateMixin implements MovingProneStateHolder {
    @Unique
    private boolean cgcmtweaks$movingProne;

    @Override
    public boolean cgcmtweaks$isMovingProne() {
        return this.cgcmtweaks$movingProne;
    }

    @Override
    public void cgcmtweaks$setMovingProne(boolean movingProne) {
        this.cgcmtweaks$movingProne = movingProne;
    }
}
