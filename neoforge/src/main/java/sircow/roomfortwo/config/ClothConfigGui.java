package sircow.roomfortwo.config;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import sircow.roomfortwo.util.SleepPosition;

public final class ClothConfigGui {
    private ClothConfigGui() {}

    public static Screen createConfigScreen(Screen parentScreen) {
        ClientModConfig config = ConfigManager.getClient();

        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parentScreen)
                .setTitle(Component.translatable("text.roomfortwo.config.title"))
                .setSavingRunnable(() -> {
                    NeoForgeConfig.saveClient();
                    ConfigSync.sendSleepPosition();
                });

        ConfigCategory category = builder.getOrCreateCategory(Component.translatable("text.roomfortwo.config.general"));
        ConfigEntryBuilder entryBuilder = builder.entryBuilder();

        category.addEntry(entryBuilder
                .startIntSlider(Component.translatable("text.roomfortwo.config.max_rendered_occupants"), config.maxRenderedOccupants, 2, 256)
                .setDefaultValue(64)
                .setTooltip(Component.translatable("text.roomfortwo.config.max_rendered_occupants.desc"))
                .setSaveConsumer(value -> config.maxRenderedOccupants = value)
                .build());

        category.addEntry(entryBuilder
                .startDoubleField(Component.translatable("text.roomfortwo.config.render_distance"), config.renderDistance)
                .setDefaultValue(32.0D)
                .setMin(4.0D)
                .setMax(128.0D)
                .setTooltip(Component.translatable("text.roomfortwo.config.render_distance.desc"))
                .setSaveConsumer(value -> config.renderDistance = value)
                .build());

        category.addEntry(entryBuilder
                .startEnumSelector(Component.translatable("text.roomfortwo.config.sleep_position"), SleepPosition.class, config.sleepPosition)
                .setDefaultValue(SleepPosition.BACK)
                .setEnumNameProvider(value -> Component.translatable("text.roomfortwo.config.sleep_position." + ((SleepPosition) value).getName()))
                .setTooltip(Component.translatable("text.roomfortwo.config.sleep_position.desc"))
                .setSaveConsumer(value -> config.sleepPosition = value)
                .build());

        return builder.build();
    }
}
