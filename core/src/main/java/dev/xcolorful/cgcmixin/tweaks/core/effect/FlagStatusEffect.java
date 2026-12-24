package dev.xcolorful.cgcmixin.tweaks.core.effect;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.List;

/**
 * 仅作为状态标记使用的状态效果，不提供 tick 逻辑，也不可被常规方式（如牛奶）清除
 */
@NeedHumanReview
@PureAiGenerated
public class FlagStatusEffect extends MobEffect {
    public FlagStatusEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void applyEffectTick(LivingEntity livingEntity, int amplifier) {
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return false;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public List<ItemStack> getCurativeItems() {
        return Collections.emptyList();
    }
}
