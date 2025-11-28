package com.github.extraplays.lacore.bukkit.inventory;

import org.bukkit.inventory.Inventory;

public record GuiInstance(Gui gui, Inventory inventory, GuiContext context) { }
