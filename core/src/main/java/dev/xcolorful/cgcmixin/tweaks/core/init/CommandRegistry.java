package dev.xcolorful.cgcmixin.tweaks.core.init;

import com.mojang.brigadier.CommandDispatcher;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.command.RefillAmmoCommand;
import net.minecraft.commands.CommandSourceStack;

@NeedHumanReview
@PureAiGenerated
public class CommandRegistry {

    private static final CommandRegistry INSTANCE = new CommandRegistry();

    public static CommandRegistry get() {
        return INSTANCE;
    }

    private CommandRegistry() {
    }

    public void registerServerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        RefillAmmoCommand.register(dispatcher);
    }
}
