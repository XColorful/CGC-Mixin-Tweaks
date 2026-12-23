package dev.xcolorful.cgcmixin.tweaks.core.command;

import com.mojang.brigadier.CommandDispatcher;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;

@NeedHumanReview
@PureAiGenerated
public final class RefillAmmoCommand {
    @NeedHumanReview
    @PureAiGenerated
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("cgcmtweaks")
                .then(Commands.literal("refill_ammo")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> execute(List.of(context.getSource().getPlayerOrException()), context.getSource()))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(context -> execute(EntityArgument.getPlayers(context, "targets"), context.getSource()))))
                .then(TweaksDebugCommand.build()));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int execute(Collection<ServerPlayer> players, CommandSourceStack source) {
        for (ServerPlayer player : players) {
            for (ItemStack stack : player.getInventory().items) {
                @Nullable IGun gun = IGunGetter.fromItemStack(stack);
                if (gun == null) continue;

                gun.setBarrelAmmoCount(stack, 1);
                if (ResourceApi.getGunIndexInstance(gun.getGunLocation(stack)) != null) {
                    gun.setMagAmmoCount(stack, gun.getMagAmmoLimit(stack));
                }
            }
        }

        if (players.size() == 1) {
            source.sendSuccess(() -> Component.translatable("cgcmtweaks.commands.refill_ammo.success.single",
                    players.iterator().next().getDisplayName()), true);
        } else {
            source.sendSuccess(() -> Component.translatable("cgcmtweaks.commands.refill_ammo.success.multiple",
                    players.size()), true);
        }
        return players.size();
    }
}
