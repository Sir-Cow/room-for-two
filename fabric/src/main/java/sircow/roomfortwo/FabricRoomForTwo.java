package sircow.roomfortwo;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import sircow.roomfortwo.gamerule.ModGameRules;
import sircow.roomfortwo.trigger.FabricModTriggers;
import sircow.roomfortwo.util.BedOccupancyTracker;

public class FabricRoomForTwo implements ModInitializer {
    @Override
    public void onInitialize() {
        CommonClass.init();
        ModGameRules.getRules().forEach((id, rule) -> Registry.register(BuiltInRegistries.GAME_RULE, id, rule));
        FabricModTriggers.registerFabricModTriggers();

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> BedOccupancyTracker.syncToPlayer(handler.player));
    }
}
