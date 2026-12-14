package sircow.roomfortwo.platform;

import net.minecraft.client.gui.screens.Screen;
import sircow.roomfortwo.config.YaclConfigGui;
import sircow.roomfortwo.platform.services.IYaclConfigHelper;

public class ForgeYaclConfigHelper implements IYaclConfigHelper {
    @Override
    public Screen createConfigScreen(Screen parentScreen) {
        return YaclConfigGui.createConfigScreen(parentScreen);
    }
}
