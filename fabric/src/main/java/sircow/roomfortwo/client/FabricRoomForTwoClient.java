package sircow.roomfortwo.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import sircow.roomfortwo.command.ConfigCommand;
import sircow.roomfortwo.config.ConfigSync;
import sircow.roomfortwo.config.FabricConfig;

public class FabricRoomForTwoClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabricConfig.loadClient();
        ClientPlayConnectionEvents.JOIN.register((listener, sender, client) -> ConfigSync.sendSleepPosition());
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> ConfigCommand.register(dispatcher));
    }
}
