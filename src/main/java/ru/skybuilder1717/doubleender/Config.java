package ru.skybuilder1717.doubleender;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class Config {
    public static boolean enableDouble = true;
    public static boolean shareWithVanilla = false;
    public static int doubleSize = 54;

    // TODO: add translations for configuration 
    public static void load() {
        try {
            Path configPath = getConfigPath();
            Properties p = new Properties();
            if (Files.exists(configPath)) {
                try (InputStream in = Files.newInputStream(configPath)) {
                    p.load(in);
                }
            } else {
                save();
                return;
            }

            enableDouble = Boolean.parseBoolean(p.getProperty("enableDouble", "true"));
            shareWithVanilla = Boolean.parseBoolean(p.getProperty("shareWithVanilla", "false"));
            try {
                doubleSize = Integer.parseInt(p.getProperty("doubleSize", Integer.toString(doubleSize)));
            } catch (NumberFormatException ignored) {}
        } catch (IOException e) {
            DoubleEnderChest.LOGGER.warn("Could not load Double Ender Chest config", e);
        }
    }

    public static void save() {
        try {
            Path configPath = getConfigPath();
            Properties p = new Properties();
            p.setProperty("enableDouble", Boolean.toString(enableDouble));
            p.setProperty("shareWithVanilla", Boolean.toString(shareWithVanilla));
            p.setProperty("doubleSize", Integer.toString(doubleSize));

            try (OutputStream out = Files.newOutputStream(configPath)) {
                p.store(out, "Double Ender Chest config");
            }
        } catch (IOException e) {
            DoubleEnderChest.LOGGER.warn("Could not save Double Ender Chest config", e);
        }
    }

    private static Path getConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("double-ender-chest.properties");
    }
}