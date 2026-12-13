package sircow.roomfortwo.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;
import sircow.roomfortwo.Constants;
import sircow.roomfortwo.command.ConfigCommand;
import sircow.roomfortwo.config.ConfigSync;
import sircow.roomfortwo.config.NeoForgeConfig;

@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public final class NeoForgeRoomForTwoClient {
    private NeoForgeRoomForTwoClient() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        NeoForgeConfig.loadClient();
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingIn.class, logged -> ConfigSync.sendSleepPosition());
        NeoForge.EVENT_BUS.addListener(RegisterClientCommandsEvent.class, cmd -> ConfigCommand.register(cmd.getDispatcher()));
    }
}
