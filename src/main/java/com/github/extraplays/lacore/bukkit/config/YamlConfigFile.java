package com.github.extraplays.lacore.bukkit.config;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.*;

public class YamlConfigFile extends YamlConfiguration {

    private final File file;
    private final Plugin plugin;

    public YamlConfigFile(Plugin plugin, String name) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), name);

        createIfMissing(name);
        reload();
    }

    private void createIfMissing(String name) {
        if (!file.exists()) {
            try {
                plugin.getDataFolder().mkdirs();

                InputStream in = plugin.getResource(name);
                if (in != null) {
                    try (OutputStream out = new FileOutputStream(file)) {
                        in.transferTo(out);
                    }
                } else {
                    file.createNewFile();
                }
            } catch (IOException e) {
                throw new RuntimeException("Failed to create config file: " + file.getPath(), e);
            }
        }
    }

    public void reload() {
        try {
            super.load(file);
        } catch (IOException | InvalidConfigurationException e) {
            throw new RuntimeException("Could not load config file: " + file.getPath(), e);
        }
    }

    public void saveFile() {
        try {
            super.save(file);
        } catch (IOException e) {
            throw new RuntimeException("Could not save config file: " + file.getPath(), e);
        }
    }

    public File getFile() {
        return file;
    }
}
