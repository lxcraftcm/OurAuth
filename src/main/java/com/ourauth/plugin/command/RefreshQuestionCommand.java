package com.ourauth.plugin.command;

import com.ourauth.plugin.OurAuthPlugin;
import com.ourauth.plugin.manager.QuestionManager;
import com.ourauth.plugin.session.PlayerSession;
import com.ourauth.plugin.util.MessageUtil;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * 刷新题目命令
 * 玩家使用此命令重新显示题目
 */
public class RefreshQuestionCommand extends BaseCommand {

    /** 插件实例 */
    private final OurAuthPlugin plugin;

    /** 玩家会话管理器 */
    private final PlayerSession playerSession;

    /**
     * 构造函数
     * @param plugin 插件实例
     * @param playerSession 玩家会话管理器
     */
    public RefreshQuestionCommand(OurAuthPlugin plugin, PlayerSession playerSession) {
        this.plugin = plugin;
        this.playerSession = playerSession;
    }

    @Override
    public boolean execute(CommandSender sender, Command command, String label, String[] args) {
        // 检查是否为玩家
        if (!isPlayer(sender)) {
            MessageUtil.sendMessage(sender, plugin.getConfig().getString("messages.console-only"));
            return false;
        }

        Player player = asPlayer(sender);

        // 检查是否有活动的问题
        if (!playerSession.hasSession(player)) {
            MessageUtil.sendMessage(player, "&cYou don't have an active question!");
            return false;
        }

        // 检查是否已验证
        if (playerSession.isVerified(player)) {
            MessageUtil.sendMessage(player, "&aYou have already verified!");
            return true;
        }

        QuestionManager.Question question = playerSession.getQuestion(player);

        // 重新显示标题
        player.sendTitle(
            ChatColor.translateAlternateColorCodes('&', "&6&lVerification Required"),
            ChatColor.translateAlternateColorCodes('&', "&e" + question.getText()),
            10, 99999, 10
        );

        // 重新显示ActionBar
        String actionBar = ChatColor.translateAlternateColorCodes('&', "&eAnswer: &f" + question.getText() + " &7| &aUse /answer <answer>");
        player.spigot().sendMessage(net.md_5.bungee.api.ChatMessageType.ACTION_BAR, new net.md_5.bungee.api.chat.TextComponent(actionBar));

        MessageUtil.sendMessage(player, "&aQuestion displayed again!");
        return true;
    }

    @Override
    protected boolean isPlayerOnly() {
        return true;
    }
}
