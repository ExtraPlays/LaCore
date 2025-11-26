package com.github.extraplays.lacore.lang;

import org.bukkit.command.CommandSender;

@FunctionalInterface
public interface LanguageResolver {
    /**
     *  Retorna o cod da linguagem (ex: "pt-br") para o sender
     * */
    String resolve(CommandSender sender);
}
