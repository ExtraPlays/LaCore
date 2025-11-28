package com.github.extraplays.lacore.bukkit.inventory;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class Gui {

    private final int rows;
    private final int cols;
    private final Component title;
    private final GuiProvider provider;
    private final MiniMessage mm = MiniMessage.miniMessage();

    private Gui(int rows, int cols, Component title, GuiProvider provider) {
        this.rows = rows;
        this.cols = cols;
        this.title = title;
        this.provider = provider;
    }

    public static GuiBuilder builder() {
        return new GuiBuilder();
    }

    protected GuiInstance createInstance(Player player) {
        Inventory inv = Bukkit.createInventory(null, rows * cols, title);
        GuiContext ctx = new GuiContext(player, inv, rows, cols);
        provider.init(ctx);
        return new GuiInstance(this, inv, ctx);
    }

    public int rows() {
        return rows;
    }

    public int cols() {
        return cols;
    }

    public static class GuiBuilder {
        private int rows = 3;
        private int cols = 9;
        private Component title = Component.text("Inventory");
        private GuiProvider provider;
        private final MiniMessage mm = MiniMessage.miniMessage();

        public GuiBuilder rows(int rows) {
            this.rows = rows;
            return this;
        }

        public GuiBuilder cols(int cols) {
            this.cols = cols;
            return this;
        }

        public GuiBuilder title(String miniMessage) {
            this.title = mm.deserialize(miniMessage);
            return this;
        }

        public GuiBuilder provider(GuiProvider provider) {
            this.provider = provider;
            return this;
        }

        public Gui build() {
            if (provider == null) {
                throw new IllegalStateException("Gui provider cannot be null");
            }
            return new Gui(rows, cols, title, provider);
        }
    }
}
