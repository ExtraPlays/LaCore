package com.github.extraplays.lacore.command;

import com.github.extraplays.lacore.command.annotation.Command;
import com.github.extraplays.lacore.command.annotation.Permission;
import com.github.extraplays.lacore.command.annotation.PlayerOnly;
import com.github.extraplays.lacore.command.annotation.Subcommand;
import com.github.extraplays.lacore.lang.LangMiniMessage;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AnnotationCommandExecutor implements CommandExecutor {

    private final Map<String, Object> roots = new HashMap<>();
    private final LangMiniMessage i18n;

    public AnnotationCommandExecutor(LangMiniMessage i18n) {
        this.i18n = i18n;
    }

    public void register(Plugin plugin, Object commandInstance) {
        Class<?> clazz = commandInstance.getClass();
        Command cmdAnn = clazz.getAnnotation(Command.class);
        if (cmdAnn == null) {
            throw new IllegalArgumentException("Missing @Command on " + clazz.getName());
        }

        String rootName= cmdAnn.name().toLowerCase(Locale.ROOT);
        roots.put(rootName, commandInstance);

        PluginCommand pluginCommand = plugin.getServer().getPluginCommand(rootName);
        if (pluginCommand == null) {
            throw new IllegalStateException("Command '" + rootName + "' not defined in plugin.yml");
        }

        pluginCommand.setExecutor(this);

        for (String alias : cmdAnn.aliases()) {
            roots.put(alias.toLowerCase(Locale.ROOT), commandInstance);
        }
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull org.bukkit.command.Command command, @NotNull String label, @NotNull String[] args) {

        Object root = roots.get(command.getName().toLowerCase(Locale.ROOT));
        if (root == null) return false;

        CommandContext ctx = new CommandContext(sender, label, args);

        Permission classPerm = root.getClass().getAnnotation(Permission.class);
        if (classPerm != null && !sender.hasPermission(classPerm.value())) {
            sender.sendMessage(i18n.message(sender, "commands.no-permission"));
            return true;
        }

        String sub = (args.length > 0) ? args[0].toLowerCase(Locale.ROOT) : "";

        Method fallback = null;

        for (Method method : root.getClass().getDeclaredMethods()) {
            Subcommand subAnn = method.getAnnotation(Subcommand.class);
            if (subAnn == null) continue;
            if (subAnn.value().isEmpty()) {
                fallback = method;
                continue;
            }

            if (!subAnn.value().equalsIgnoreCase(sub)) continue;

            return invokeMethod(root, method, ctx);
        }

        if (fallback != null) {
            return invokeMethod(root, fallback, ctx);
        }

        sender.sendMessage(i18n.message(sender, "commands.invalid-sub"));
        return true;
    }

    private boolean invokeMethod(Object root, Method method, CommandContext ctx) {
        Permission perm = method.getAnnotation(Permission.class);
        if (perm != null && !ctx.sender().hasPermission(perm.value())) {
            ctx.sender().sendMessage(i18n.message(ctx.sender(), "commands.no-permission"));
            return true;
        }

        PlayerOnly playerOnly = method.getAnnotation(PlayerOnly.class);
        if (playerOnly != null && !ctx.isPlayer()) {
            ctx.sender().sendMessage(i18n.message(ctx.sender(), "commands.player-only"));
            return true;
        }

        try {
            method.setAccessible(true);
            // assinatura esperada: boolean m(CommandContext ctx) ou void m(CommandContext ctx)
            Class<?>[] params = method.getParameterTypes();
            if (params.length == 1 && params[0] == CommandContext.class) {
                Object result = method.invoke(root, ctx);
                return !(result instanceof Boolean b) || b;
            }
            throw new IllegalStateException("Método " + method.getName()
                + " deve ter apenas um parâmetro CommandContext");
        } catch (IllegalAccessException | InvocationTargetException e) {
            e.printStackTrace();
            ctx.sender().sendMessage("§cOcorreu um erro ao executar o comando.");
            return true;
        }
    }
}
