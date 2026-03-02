package com.ourauth.plugin.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * 命令基类
 * 简化命令开发的抽象类
 */
public abstract class BaseCommand implements CommandExecutor {

    /**
     * 执行命令
     * @param sender 命令发送者
     * @param command 命令对象
     * @param label 命令标签
     * @param args 命令参数
     * @return 执行成功返回true，否则返回false
     */
    public abstract boolean execute(CommandSender sender, Command command, String label, String[] args);

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // 如果不是仅玩家命令，或者是玩家，则执行命令
        if (!isPlayerOnly() || sender instanceof Player) {
            return execute(sender, command, label, args);
        }
        sender.sendMessage("This command can only be used by players.");
        return false;
    }

    /**
     * 检查命令是否仅限玩家使用
     * @return 仅限玩家返回true，否则返回false
     */
    protected boolean isPlayerOnly() {
        return false;
    }

    /**
     * 检查发送者是否为玩家
     * @param sender 命令发送者
     * @return 是玩家返回true，否则返回false
     */
    protected boolean isPlayer(CommandSender sender) {
        return sender instanceof Player;
    }

    /**
     * 将发送者转换为玩家
     * @param sender 命令发送者
     * @return 玩家对象
     */
    protected Player asPlayer(CommandSender sender) {
        return (Player) sender;
    }
}
