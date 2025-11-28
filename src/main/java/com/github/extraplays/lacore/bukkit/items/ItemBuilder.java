package com.github.extraplays.lacore.bukkit.items;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ItemBuilder {

    private final ItemStack item;
    private final ItemMeta meta;
    private final MiniMessage mm = MiniMessage.miniMessage();

    private final List<Component> lore = new ArrayList<>();

    public static ItemBuilder of(Material material) {
        return new ItemBuilder(new ItemStack(material));
    }

    public static ItemBuilder of(ItemStack base) {
        return new ItemBuilder(base.clone());
    }

    private ItemBuilder(ItemStack base) {
        this.item = base;
        this.meta = item.getItemMeta();
    }

    // -------------------------
    // BASIC SETTINGS
    // -------------------------

    public ItemBuilder amount(int amount) {
        item.setAmount(amount);
        return this;
    }

    public ItemBuilder name(String miniMessage) {
        meta.displayName(mm.deserialize(miniMessage));
        return this;
    }

    public ItemBuilder name(Component component) {
        meta.displayName(component);
        return this;
    }

    public ItemBuilder addLore(String miniMessage) {
        lore.add(mm.deserialize(miniMessage));
        return this;
    }

    public ItemBuilder addLore(Component component) {
        lore.add(component);
        return this;
    }

    public ItemBuilder lore(List<Component> components) {
        lore.clear();
        lore.addAll(components);
        return this;
    }

    public ItemBuilder loreMini(List<String> lines) {
        lore.clear();
        for (String line : lines) {
            lore.add(mm.deserialize(line));
        }
        return this;
    }

    // -------------------------
    // FLAGS / ENCHANTS / MODELS
    // -------------------------

    public ItemBuilder flags(ItemFlag... flags) {
        meta.addItemFlags(flags);
        return this;
    }

    public ItemBuilder enchant(Enchantment ench, int level, boolean ignoreRestrictions) {
        meta.addEnchant(ench, level, ignoreRestrictions);
        return this;
    }

    public ItemBuilder model(int data) {
        meta.setCustomModelData(data);
        return this;
    }

    public <T, Z> ItemBuilder pdc(Plugin plugin,
                                  String key,
                                  PersistentDataType<T, Z> type,
                                  Z value) {

        NamespacedKey namespacedKey = new NamespacedKey(plugin, key);
        meta.getPersistentDataContainer().set(namespacedKey, type, value);
        return this;
    }

    // -------------------------
    // PLACEHOLDERS GLOBAIS
    // -------------------------

    public ItemBuilder replace(Map<String, String> placeholders) {
        Component name = meta.displayName();
        if (name != null) {
            String raw = Component.text().append(name).build().toString();
            for (var e : placeholders.entrySet()) {
                raw = raw.replace("{" + e.getKey() + "}", e.getValue());
            }
            meta.displayName(mm.deserialize(raw));
        }

        List<Component> newLore = new ArrayList<>();
        for (Component line : lore) {
            String raw = line.toString();
            for (var e : placeholders.entrySet()) {
                raw = raw.replace("{" + e.getKey() + "}", e.getValue());
            }
            newLore.add(mm.deserialize(raw));
        }
        lore.clear();
        lore.addAll(newLore);

        return this;
    }

    public ItemStack build() {
        if (!lore.isEmpty())
            meta.lore(lore);

        item.setItemMeta(meta);
        return item;
    }
}