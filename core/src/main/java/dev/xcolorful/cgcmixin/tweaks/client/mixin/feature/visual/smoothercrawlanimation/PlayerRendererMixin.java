package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.visual.smoothercrawlanimation;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@NeedHumanReview
@PureAiGenerated
@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {
    @Unique
    private float cgcmtweaks$swimAmount;

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;isVisuallySwimming()Z"))
    private boolean cgcmtweaks$setupRotations$alwaysSwimTranslate(AbstractClientPlayer player) {
        if (!TweaksConfig.smootherCrawlAnimation()) return player.isVisuallySwimming();
        // 过渡期间（f > 0）始终应用位移，避免姿态切换瞬间开启/关闭位移导致跳变
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;lerp(FFF)F"))
    private float cgcmtweaks$setupRotations$captureSwimAmount(float delta, float start, float end) {
        // 该分支里 Mth.lerp 只用于按 swimAmount 插值旋转；顺带记录 swimAmount 供位移插值使用
        this.cgcmtweaks$swimAmount = delta;
        return Mth.lerp(delta, start, end);
    }

    @NeedHumanReview
    @PureAiGenerated
    @ModifyArgs(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFF)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"))
    private void cgcmtweaks$setupRotations$smoothSwimTranslate(Args args) {
        if (!TweaksConfig.smootherCrawlAnimation()) return;
        float f = this.cgcmtweaks$swimAmount;
        float y = args.get(1);
        float z = args.get(2);
        // 与原版相同，仅处理 Y/Z；Y 额外扣除 -0.4 抵消趴伏时模型高度偏移
        args.set(1, Mth.lerp(f, 0.0F, y - 0.4F));
        args.set(2, Mth.lerp(f, 0.0F, z));
    }
}
