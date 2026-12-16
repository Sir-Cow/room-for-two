package sircow.roomfortwo;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import sircow.roomfortwo.command.BedCheckCommand;
import sircow.roomfortwo.command.ConfigCommand;
import sircow.roomfortwo.command.SleepPosCommand;
import sircow.roomfortwo.config.ConfigGui;
import sircow.roomfortwo.util.BedOccupancyTracker;

@Mod(Constants.MOD_ID)
public class NeoForgeRoomForTwo {
    public NeoForgeRoomForTwo(IEventBus eventBus) {
        CommonClass.init();
        NeoForge.EVENT_BUS.addListener(this::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(this::onPlayerLoggedIn);
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        SleepPosCommand.register(event.getDispatcher());
        BedCheckCommand.register(event.getDispatcher());
    }

    private void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) BedOccupancyTracker.syncToPlayer(player);
    }

    @Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
    public static class Client {
        public Client(ModContainer container) {
            container.registerExtensionPoint(
                    IConfigScreenFactory.class,
                    (modContainer, modListScreen) -> {
                        Screen screen = ConfigGui.createScreen(modListScreen);

                        return screen != null ? screen : modListScreen;
                    }
            );

            NeoForge.EVENT_BUS.addListener(RegisterClientCommandsEvent.class, event -> ConfigCommand.register(event.getDispatcher()));
        }
    }
}
