package com.github.extraplays.lacore.bukkit.inventory;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.plugin.Plugin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InventoryManager implements Listener {

    private final Plugin plugin;
    private final Map<UUID, GuiInstance> openGuis = new ConcurrentHashMap<>();

    public InventoryManager(Plugin plugin) {
        this.plugin = plugin;
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    public void open(Player player, Gui gui) {
        GuiInstance instance = gui.createInstance(player);
        openGuis.put(player.getUniqueId(), instance);
        player.openInventory(instance.inventory());
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        GuiInstance instance = openGuis.get(player.getUniqueId());
        if (instance == null) return;
        if (event.getClickedInventory() == null) return;
        if (!event.getClickedInventory().equals(instance.inventory())) return;

        event.setCancelled(true);

        GuiContext ctx = instance.context();
        Button button = ctx.getButton(event.getSlot());
        if (button == null) return;

        ClickContext clickCtx = new ClickContext(event);
        button.click(clickCtx);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;

        GuiInstance instance = openGuis.get(player.getUniqueId());
        if (instance == null) return;

        if (event.getInventory().equals(instance.inventory())) {
            openGuis.remove(player.getUniqueId());
        }
    }
}
