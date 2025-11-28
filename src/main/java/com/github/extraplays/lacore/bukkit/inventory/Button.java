package com.github.extraplays.lacore.bukkit.inventory;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.function.Consumer;

public class Button {

    private final ItemStack item;
    private final Consumer<ClickContext> action;

    public Button(ItemStack item, Consumer<ClickContext> action) {
        this.item = item;
        this.action = action;
    }

    public static Button of(ItemStack item, Consumer<ClickContext> action) {
        return new Button(item, action);
    }

    public static Button empty() {
        return new Button(new ItemStack(Material.AIR), ctx -> {});
    }

    public static Button closeButton() {
        ItemStack item = new ItemStack(Material.BARRIER);
        return new Button(item, ctx -> {
            Player p = ctx.player();
            p.closeInventory();
        });
    }

    public ItemStack item() {
        return item;
    }

    public void click(ClickContext ctx) {
        if (action != null) action.accept(ctx);
    }
}
