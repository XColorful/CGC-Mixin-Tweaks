package dev.xcolorful.cgcmixin.tweaks.client.feature.attribute;

import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.cgcmixin.tweaks.core.feature.attribute.AttributeManager;
import dev.xcolorful.cgcmixin.tweaks.core.feature.attribute.BooleanAttribute;
import dev.xcolorful.cgcmixin.tweaks.core.registry.ModAttributes;
import dev.xcolorful.customgun.client.gui.tooltip.gun.ClientGunTooltip;
import dev.xcolorful.customgun.core.api.init.registry.IRegistryObject;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;

/**
 * 枪械基础信息提示框的自定义属性行：伤害属性始终展示，布尔属性在玩家属性被修改时以专用格式展示
 */
@NeedHumanReview
@PureAiGenerated
public final class GunAttributeTooltip {
    private GunAttributeTooltip() {
    }

    public static List<Component> buildLines(ClientGunTooltip.Context context) {
        List<Component> lines = new ArrayList<>();
        LocalPlayer player = Minecraft.getInstance().player;

        double damage = resolveDamage(context, player);
        if (!Double.isNaN(damage)) {
            Component damageText = Component.literal(String.format(Locale.ROOT, "%.1f", damage))
                    .withStyle(ChatFormatting.GOLD);
            lines.add(Component.translatable("tooltip." + CgcmTweaks.MOD_ID + ".gun.damage", damageText));
        }

        if (player != null) {
            addBooleanLine(lines, player, ModAttributes.CAPABILITY_ENABLED, () -> true);
            addBooleanLine(lines, player, ModAttributes.CAPABILITY_SHOOTING, () -> true);
            addBooleanLine(lines, player, ModAttributes.CAPABILITY_RELOADING, () -> true);
            addBooleanLine(lines, player, ModAttributes.CAPABILITY_REFITTING, () -> true);
            addBooleanLine(lines, player, ModAttributes.HANDLING_SHOOT_WHILE_SPRINTING, TweaksConfig::shootWhileSprinting);
            addBooleanLine(lines, player, ModAttributes.HANDLING_SPRINT_WHILE_RELOADING, TweaksConfig::reloadWhileSprinting);
        }
        return lines;
    }

    private static void addBooleanLine(List<Component> lines, LocalPlayer player,
                                       IRegistryObject<? extends Attribute> attributeRef,
                                       BooleanSupplier defaultValue) {
        if (!BooleanAttribute.isModified(player, attributeRef)) return;
        Attribute attribute = attributeRef.get();
        if (attribute == null) return;
        boolean value = BooleanAttribute.get(player, attributeRef, defaultValue);
        lines.add(Component.translatable("tooltip." + CgcmTweaks.MOD_ID + ".attribute.line",
                Component.translatable(attribute.getDescriptionId()),
                BooleanAttribute.formatTooltip(value)));
    }

    private static double resolveDamage(ClientGunTooltip.Context context, @Nullable LocalPlayer player) {
        ItemStack gunItem = context.gunTooltip.gunItem();
        if (player != null && ItemStack.isSameItemSameTags(player.getMainHandItem(), gunItem)) {
            Attribute attribute = ModAttributes.STATS_DAMAGE.get();
            if (attribute != null) {
                AttributeInstance instance = player.getAttribute(attribute);
                if (instance != null && instance.getBaseValue() > 0.0D) {
                    return instance.getValue();
                }
            }
        }
        @Nullable GunIndexInstance gunIndexInstance = context.gunIndexInstance;
        if (gunIndexInstance != null) {
            return AttributeManager.getGunDataDamage(gunIndexInstance.getGunData());
        }
        return Double.NaN;
    }
}
