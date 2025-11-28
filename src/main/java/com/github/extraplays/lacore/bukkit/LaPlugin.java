package com.github.extraplays.lacore.bukkit;

import com.github.extraplays.lacore.bukkit.inventory.InventoryManager;
import com.github.extraplays.lacore.bukkit.scheduler.BukkitSchedulerAdapter;
import com.github.extraplays.lacore.lang.LangMiniMessage;
import com.github.extraplays.lacore.lang.LanguageManager;
import com.github.extraplays.lacore.lang.LanguageResolver;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collection;
import java.util.List;
import java.util.Locale;

public abstract class LaPlugin extends JavaPlugin {

    private LanguageManager languageManager;
    private LangMiniMessage langMiniMessage;
    private BukkitSchedulerAdapter scheduler;
    private InventoryManager inventoryManager;

    @Override
    public final void onEnable() {

        this.inventoryManager = new InventoryManager(this);

        onPluginEnable();
    }

    @Override
    public final void onDisable() {
        onPluginDisable();
    }

    @Override
    public final void onLoad() {

        this.scheduler = new BukkitSchedulerAdapter(this);

        this.languageManager = new LanguageManager(
            this,
            defaultLanguageCode(),
            supportedLanguages()
        );

        this.langMiniMessage = new LangMiniMessage(languageManager, createLanguageResolver());
        onPluginLoad();
    }

    protected void onPluginLoad() {}
    protected abstract void onPluginEnable();
    protected void onPluginDisable() {}

    protected String defaultLanguageCode() {
        return "pt-br";
    }

    protected Collection<String> supportedLanguages() {
        return List.of("pt-br", "en-us");
    }

    protected LanguageResolver createLanguageResolver() {
        return sender -> {
            if (sender instanceof Player player) {
                String tag = player.locale().toLanguageTag().toLowerCase(Locale.ROOT);
                String normalized = tag.replace('_', '-');

                if (languages().getAvailableLanguages().contains(normalized)) {
                    return normalized;
                }
            }
            return languages().getDefaultLang();
        };
    }

    protected LanguageManager languages() {
        return languageManager;
    }

    protected LangMiniMessage i18n() {
        return langMiniMessage;
    }

    protected BukkitSchedulerAdapter scheduler() {
        return scheduler;
    }

    protected InventoryManager inventories() {
        return inventoryManager;
    }
}
