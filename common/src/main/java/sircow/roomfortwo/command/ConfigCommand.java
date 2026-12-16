package sircow.roomfortwo.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import sircow.roomfortwo.config.ConfigGui;

public class ConfigCommand {
    private ConfigCommand() {}

    public static <S> void register(CommandDispatcher<S> dispatcher) {
        for (String name : new String[]{ "roomfortwo", "rft" }) {
            dispatcher.register(LiteralArgumentBuilder.<S>literal(name).executes(context -> {
                ConfigGui.open();
                return 1;
            }));
        }
    }
}
