package com.github.extraplays.lacore.lang;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;

import java.util.Map;

public class LangMiniMessage {

    private final LanguageManager manager;
    private final LanguageResolver resolver;
    private final MiniMessage mini = MiniMessage.miniMessage();

    public LangMiniMessage(LanguageManager manager, LanguageResolver resolver) {
        this.manager = manager;
        this.resolver = resolver;
    }

    public Component message(CommandSender sender, String key) {
        String lang = resolver.resolve(sender);
        String raw = manager.getRawOrDefault(lang, key);
        return mini.deserialize(raw);
    }

    public Component message(CommandSender sender, String key, Map<String, String> placeholders) {
        String lang = resolver.resolve(sender);
        String raw = manager.getRawOrDefault(lang, key);

        String formatted = raw;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            formatted = formatted.replace("{" + entry.getKey() + "}", entry.getValue());
        }

        return mini.deserialize(formatted);
    }
}
