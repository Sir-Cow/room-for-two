package sircow.roomfortwo.platform;

import net.minecraft.client.gui.screens.Screen;
import sircow.roomfortwo.config.ClothConfigGui;
import sircow.roomfortwo.platform.services.IClothConfigHelper;

public class NeoForgeClothConfigHelper implements IClothConfigHelper {
    @Override
    public Screen createConfigScreen(Screen parentScreen) {
        return ClothConfigGui.createConfigScreen(parentScreen);
    }
}
