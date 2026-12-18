package sircow.roomfortwo.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import sircow.roomfortwo.util.BedOccupancyTracker;
import sircow.roomfortwo.util.SleepPosition;

public class SleepPosCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("sleeppos")
            .then(Commands.argument("position", StringArgument.word())
                .suggests(SuggestionProviders.serverOnly((server, context, builder) -> SuggestionContext.suggest(
                    new String[]{"left", "right", "front", "back", "none"}, builder)))
                .executes(context -> {
                    String posName = StringArgument.getString(context, "position");
                    SleepPosition position = SleepPosition.fromString(posName);

                    if (position == null) {
                        context.getSource().sendFailure(Component.translatable("commands.roomfortwo.sleeppos.invalid", posName));
                        return 0;
                    }

                    ServerPlayer player = context.getSource().getPlayerOrException();

                    BedOccupancyTracker.applyClientSleepPosition(player, position);
                    context.getSource().sendSuccess(() -> Component.translatable("commands.roomfortwo.sleeppos.set", position.getName()), false);
                    return 1;
                }))
            .executes(context -> {
                ServerPlayer player = context.getSource().getPlayerOrException();
                SleepPosition current = BedOccupancyTracker.getServerSleepPos(player.getId());

                context.getSource().sendSuccess(() -> Component.translatable("commands.roomfortwo.sleeppos.query", current.getName()), false);
                return 1;
            })
        );
    }
}
