package com.ourauth.plugin.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public abstract class BaseCommand implements CommandExecutor {

    public abstract boolean execute(CommandSender sender, Command command, String label, String[] args);

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!isPlayerOnly() || sender instanceof Player) {
            return execute(sender, command, label, args);
        }
        sender.sendMessage("This command can only be used by players.");
        return false;
    }

    protected boolean isPlayerOnly() {
        return false;
    }

    protected boolean isPlayer(CommandSender sender) {
        return sender instanceof Player;
    }

    protected Player asPlayer(CommandSender sender) {
        return (Player) sender;
    }
}
