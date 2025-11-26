package com.github.extraplays.lacore.lang;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;

public class LanguageManager {

    private final Plugin plugin;
    private final String defaultLang;
    private final Map<String, FileConfiguration> langs = new HashMap<>();

    public LanguageManager(Plugin plugin, String defaultLang, Collection<String> supportedLangs) {
        this.plugin = plugin;
        this.defaultLang = normalize(defaultLang);
        loadLanguages(supportedLangs);
    }

    private String normalize(String code) {
        return code.toLowerCase(Locale.ROOT);
    }

    private void loadLanguages(Collection<String> baseLangs) {
        File dir = new File(plugin.getDataFolder(), "langs");
        if (!dir.exists() && !dir.mkdirs()) {
            plugin.getLogger().warning("Could not create langs directory: " + dir.getPath());
        }

        // 1) Garante que os básicos existem (pt-br, en-us, etc.)
        for (String langCode : baseLangs) {
            String normalized = normalize(langCode);
            String fileName = normalized + ".yml";
            File file = new File(dir, fileName);

            if (!file.exists()) {
                try (InputStream in = plugin.getResource("langs/" + fileName)) {
                    if (in != null) {
                        Files.copy(in, file.toPath());
                    } else {
                        if (!file.createNewFile()) {
                            plugin.getLogger().warning("Could not create lang file " + fileName);
                        }
                    }
                } catch (IOException e) {
                    plugin.getLogger().warning("Failed to create lang file " + fileName + ": " + e.getMessage());
                }
            }
        }

        File[] files = dir.listFiles((d, name) -> name.toLowerCase(Locale.ROOT).endsWith(".yml"));
        if (files == null) return;

        for (File file : files) {
            String name = file.getName();            // ex: it-it.yml
            String code = name.substring(0, name.length() - 4); // "it-it"
            String normalized = normalize(code);

            FileConfiguration cfg = YamlConfiguration.loadConfiguration(file);
            langs.put(normalized, cfg);
        }

        plugin.getLogger().info("Loaded languages: " + String.join(", ", langs.keySet()));
    }

    public Set<String> getAvailableLanguages() {
        return Collections.unmodifiableSet(langs.keySet());
    }

    public String getDefaultLang() {
        return defaultLang;
    }

    public String getRaw(String lang, String key) {
        FileConfiguration cfg = langs.get(normalize(lang));
        if (cfg == null) return null;
        return cfg.getString(key);
    }

    public String getRawOrDefault(String lang, String key) {
        String value = getRaw(lang, key);
        if (value != null) return value;

        if (!normalize(lang).equals(defaultLang)) {
            value = getRaw(defaultLang, key);
            if (value != null) return value;
        }

        return "<missing:" + key + ">";
    }
}
