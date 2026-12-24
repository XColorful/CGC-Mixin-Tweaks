package dev.xcolorful.cgcmixin.tweaks.core.mixin.accessor;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.INetworkAdapter;
import dev.xcolorful.customgun.core.network.NetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = NetworkHandler.class, remap = false)
public interface NetworkHandlerAccessor {
    @NeedHumanReview
    @PureAiGenerated
    @Accessor("adapter")
    INetworkAdapter cgcmtweaks$getAdapter();
}
