package dev.xcolorful.cgcmixin.tweaks.core.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.registry.ModStatusEffects;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import org.jetbrains.annotations.Nullable;

    @NeedHumanReview
    @PureAiGenerated
public final class TweaksDebugCommand {

    private TweaksDebugCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("debug")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("status")
                        .executes(TweaksDebugCommand::status))
                .then(Commands.literal("disarm")
                        .then(Commands.argument("seconds", IntegerArgumentType.integer(1, 3600))
                                .executes(context -> applyEffect(context,
                                        ModStatusEffects.disarm(), "disarm",
                                        IntegerArgumentType.getInteger(context, "seconds")))))
                .then(Commands.literal("endless_ammo")
                        .then(Commands.argument("seconds", IntegerArgumentType.integer(1, 3600))
                                .executes(context -> applyEffect(context,
                                        ModStatusEffects.endlessAmmo(), "endless_ammo",
                                        IntegerArgumentType.getInteger(context, "seconds")))))
                .then(Commands.literal("clear")
                        .executes(TweaksDebugCommand::clearEffects));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int status(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        MobEffect disarm = ModStatusEffects.disarm();
        MobEffect endlessAmmo = ModStatusEffects.endlessAmmo();
        String message = "cgcmtweaks status"
                + " registered{disarm=" + (disarm != null) + ", endlessAmmo=" + (endlessAmmo != null) + "}"
                + " effects{disarm=" + (disarm != null && player.hasEffect(disarm))
                + ", endlessAmmo=" + (endlessAmmo != null && player.hasEffect(endlessAmmo)) + "}"
                + " player{" + player.getGameProfile().getName() + "}";
        CgcmTweaks.LOGGER.info("[cgcmtweaks-debug] {}", message);
        source.sendSuccess(() -> Component.literal(message), false);
        return 1;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int applyEffect(CommandContext<CommandSourceStack> context,
                                   @Nullable MobEffect effect, String name, int seconds)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        if (effect == null) {
            source.sendFailure(Component.literal("cgcmtweaks effect not registered: " + name));
            return 0;
        }
        player.addEffect(new MobEffectInstance(effect, seconds * 20, 0, false, true, true));
        String message = "cgcmtweaks applied " + name + " to " + player.getGameProfile().getName()
                + " for " + seconds + "s";
        CgcmTweaks.LOGGER.info("[cgcmtweaks-debug] {}", message);
        source.sendSuccess(() -> Component.literal(message), false);
        return 1;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int clearEffects(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        MobEffect disarm = ModStatusEffects.disarm();
        MobEffect endlessAmmo = ModStatusEffects.endlessAmmo();
        if (disarm != null) player.removeEffect(disarm);
        if (endlessAmmo != null) player.removeEffect(endlessAmmo);
        String message = "cgcmtweaks cleared disarm/endless_ammo from " + player.getGameProfile().getName();
        CgcmTweaks.LOGGER.info("[cgcmtweaks-debug] {}", message);
        source.sendSuccess(() -> Component.literal(message), false);
        return 1;
    }
}
