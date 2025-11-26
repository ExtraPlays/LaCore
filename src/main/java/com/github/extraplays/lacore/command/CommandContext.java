package com.github.extraplays.lacore.command;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public record CommandContext(CommandSender sender, String label, String[] args) {

    public boolean isPlayer() {
        return sender instanceof Player;
    }

    public Player player() {
        return (Player) sender;
    }

}
