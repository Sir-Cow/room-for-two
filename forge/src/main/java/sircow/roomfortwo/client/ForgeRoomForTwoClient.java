package sircow.roomfortwo.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import sircow.roomfortwo.Constants;
import sircow.roomfortwo.command.ConfigCommand;
import sircow.roomfortwo.config.ConfigSync;
import sircow.roomfortwo.config.ForgeConfig;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ForgeRoomForTwoClient {
    private ForgeRoomForTwoClient() {}

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ForgeConfig.loadClient();
            ClientPlayerNetworkEvent.LoggingIn.BUS.addListener(logged -> ConfigSync.sendSleepPosition());
            RegisterClientCommandsEvent.BUS.addListener(cmd -> ConfigCommand.register(cmd.getDispatcher()));
        });
    }
}
