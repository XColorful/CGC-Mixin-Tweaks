package dev.xcolorful.cgcmixin.tweaks.core.feature.attribute;

import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.init.registry.IRegistryObject;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;

import java.util.function.BooleanSupplier;

/**
 * 0/1 布尔属性的读取与工具提示格式化
 */
@NeedHumanReview
@PureAiGenerated
public final class BooleanAttribute {
    private BooleanAttribute() {
    }

    /**
     * 未挂载属性或属性未被外部修改（base 未变更且无 modifier）时回退到配置默认值，使配置作为实时默认来源
     */
    public static boolean get(LivingEntity entity, IRegistryObject<? extends Attribute> attributeRef,
                              BooleanSupplier defaultValue) {
        Attribute attribute = attributeRef.get();
        if (attribute == null) return defaultValue.getAsBoolean();
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null) return defaultValue.getAsBoolean();
        if (instance.getModifiers().isEmpty() && instance.getBaseValue() == attribute.getDefaultValue()) {
            return defaultValue.getAsBoolean();
        }
        return instance.getValue() > 0.0D;
    }

    public static boolean isModified(LivingEntity entity, IRegistryObject<? extends Attribute> attributeRef) {
        Attribute attribute = attributeRef.get();
        if (attribute == null) return false;
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null) return false;
        return !instance.getModifiers().isEmpty() || instance.getBaseValue() != attribute.getDefaultValue();
    }

    public static Component formatTooltip(boolean value) {
        return Component.translatable(value
                        ? "tooltip." + CgcmTweaks.MOD_ID + ".attribute.enabled"
                        : "tooltip." + CgcmTweaks.MOD_ID + ".attribute.disabled")
                .withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED);
    }
}
