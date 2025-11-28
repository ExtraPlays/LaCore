package com.github.extraplays.lacore.bukkit.inventory.slot;

public record SlotPos(int row, int column) {

    public int toIndex(int columnsPerRow) {
        return row * columnsPerRow + column;
    }

    public static SlotPos of(int row, int column) {
        return new SlotPos(row, column);
    }

}
