package dev.xcolorful.cgcmixin.tweaks.client.input;

import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.client.api.minecraft.input.ICustomInputKey;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * 本模组按键标识，遵循 CGC {@code CustomInputKey} 的命名方式
 */
@NeedHumanReview
@PureAiGenerated
public enum TweaksInputKey implements ICustomInputKey {
    UNLOAD("unload"),
    REDUCE_SENSITIVITY("reduce_sensitivity"),
    TILT_GUN("tilt_gun");

    private static final String PREFIX = "key." + CgcmTweaks.MOD_ID + ".";

    public final String tagName;
    public final String categoryName;
    public final String registryName;
    public final ResourceLocation registryLocation;
    public final Component categoryLang;

    TweaksInputKey(String name) {
        this.tagName = name;
        this.categoryName = name;
        this.registryLocation = CustomGun.getMcRegistry().createResourceLocation(PREFIX + name);
        this.registryName = this.registryLocation.toString();
        this.categoryLang = Component.translatable(this.registryLocation.getPath());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getTagName() {
        return this.tagName;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getCategoryName() {
        return this.categoryName;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getRegistryName() {
        return this.registryName;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public ResourceLocation getRegistryLocation() {
        return this.registryLocation;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public Component getCategoryLang() {
        return this.categoryLang;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ICustomInputKey fromString(String name) {
        if (name == null) return null;
        for (TweaksInputKey key : values()) {
            if (key.tagName.equals(name) || key.registryName.equals(name)) return key;
        }
        return null;
    }
}
