package ru.skybuilder1717.doubleender.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.network.chat.Component;
import ru.skybuilder1717.doubleender.Config;

public class ModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory getModConfigScreenFactory() {
        return parent -> {
            ConfigBuilder builder = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(Component.literal("Double Ender Chest Config"));

            builder.setSavingRunnable(Config::save);

            ConfigCategory general = builder.getOrCreateCategory(Component.literal("General"));
            ConfigEntryBuilder entryBuilder = builder.entryBuilder();

            general.addEntry(entryBuilder.startBooleanToggle(
                            Component.literal("Enable Double Chest"), Config.enableDouble)
                    .setDefaultValue(true)
                    .setTooltip(Component.literal("Enables double ender chest functionality"))
                    .setSaveConsumer(newValue -> Config.enableDouble = newValue)
                    .build());

            general.addEntry(entryBuilder.startBooleanToggle(
                            Component.literal("Share with Vanilla"), Config.shareWithVanilla)
                    .setDefaultValue(false)
                    .setTooltip(Component.literal("Share inventory with standard vanilla Ender Chest"))
                    .setSaveConsumer(newValue -> Config.shareWithVanilla = newValue)
                    .build());

            general.addEntry(entryBuilder.startIntField(
                            Component.literal("Double Chest Size"), Config.doubleSize)
                    .setDefaultValue(54)
                    .setMin(9)
                    .setMax(54)
                    .setTooltip(Component.literal("Number of slots in double ender chest (e.g. 54)"))
                    .setSaveConsumer(newValue -> Config.doubleSize = newValue)
                    .build());

            return builder.build();
        };
    }
}