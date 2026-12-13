package sircow.roomfortwo.config;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.DoubleSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import sircow.roomfortwo.util.SleepPosition;

public final class YaclConfigGui {
    private YaclConfigGui() {}

    public static Screen createConfigScreen(Screen parentScreen) {
        ClientModConfig config = ConfigManager.getClient();

        return YetAnotherConfigLib.createBuilder()
                .title(Component.translatable("text.roomfortwo.config.title"))
                .category(ConfigCategory.createBuilder()
                        .name(Component.translatable("text.roomfortwo.config.general"))
                        .option(Option.<Integer>createBuilder()
                                .name(Component.translatable("text.roomfortwo.config.max_rendered_occupants"))
                                .description(OptionDescription.of(Component.translatable("text.roomfortwo.config.max_rendered_occupants.desc")))
                                .binding(64, () -> config.maxRenderedOccupants, value -> config.maxRenderedOccupants = value)
                                .controller(option -> IntegerSliderControllerBuilder.create(option).range(2, 256).step(1))
                                .build())
                        .option(Option.<Double>createBuilder()
                                .name(Component.translatable("text.roomfortwo.config.render_distance"))
                                .description(OptionDescription.of(Component.translatable("text.roomfortwo.config.render_distance.desc")))
                                .binding(32.0D, () -> config.renderDistance, value -> config.renderDistance = value)
                                .controller(option -> DoubleSliderControllerBuilder.create(option).range(4.0D, 128.0D).step(1.0D))
                                .build())
                        .option(Option.<SleepPosition>createBuilder()
                                .name(Component.translatable("text.roomfortwo.config.sleep_position"))
                                .description(OptionDescription.of(Component.translatable("text.roomfortwo.config.sleep_position.desc")))
                                .binding(SleepPosition.BACK, () -> config.sleepPosition, value -> config.sleepPosition = value)
                                .controller(option -> EnumControllerBuilder.create(option)
                                        .enumClass(SleepPosition.class)
                                        .valueFormatter(value -> Component.translatable("text.roomfortwo.config.sleep_position." + value.getName())))
                                .build())
                        .build())
                .save(() -> {
                    NeoForgeConfig.saveClient();
                    ConfigSync.sendSleepPosition();
                })
                .build()
                .generateScreen(parentScreen);
    }
}
