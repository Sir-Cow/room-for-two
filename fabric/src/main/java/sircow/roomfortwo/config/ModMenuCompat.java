package sircow.roomfortwo.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.NonNull;

public class ModMenuCompat implements ModMenuApi {
    @Override
    public @NonNull ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            Screen screen = ConfigGui.createScreen(parent);

            return screen != null ? screen : parent;
        };
    }
}
