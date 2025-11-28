package com.github.extraplays.lacore.bukkit.inventory;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public class ClickContext {

    private final InventoryClickEvent event;

    public ClickContext(InventoryClickEvent event) {
        this.event = event;
    }

    public Player player() {
        return (Player) event.getWhoClicked();
    }

    public ClickType clickType() {
        return event.getClick();
    }

    public ItemStack currentItem() {
        return event.getCurrentItem();
    }

    public void cancel() {
        event.setCancelled(true);
    }
}
