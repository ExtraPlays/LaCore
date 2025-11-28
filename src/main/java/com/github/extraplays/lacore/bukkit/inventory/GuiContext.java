package com.github.extraplays.lacore.bukkit.inventory;

import com.github.extraplays.lacore.bukkit.inventory.slot.SlotPos;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.HashMap;
import java.util.Map;

public class GuiContext {

    private final Player player;
    private final Inventory inventory;
    private final int rows;
    private final int cols;

    // slotIndex -> Button
    private final Map<Integer, Button> buttons = new HashMap<>();

    public GuiContext(Player player, Inventory inventory, int rows, int cols) {
        this.player = player;
        this.inventory = inventory;
        this.rows = rows;
        this.cols = cols;
    }

    public Player player() {
        return player;
    }

    public Inventory inventory() {
        return inventory;
    }

    public int rows() {
        return rows;
    }

    public int cols() {
        return cols;
    }

    private int toIndex(int row, int col) {
        return row * cols + col; // padrão Bukkit: 9 colunas por linha (ou cols custom)
    }

    public void set(int row, int col, Button button) {
        int index = toIndex(row, col);
        buttons.put(index, button);
        inventory.setItem(index, button != null ? button.item() : null);
    }

    public void set(SlotPos pos, Button button) {
        set(pos.row(), pos.column(), button);
    }

    public Button getButton(int slotIndex) {
        return buttons.get(slotIndex);
    }
}