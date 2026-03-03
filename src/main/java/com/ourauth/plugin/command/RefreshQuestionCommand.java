package com.ourauth.plugin.command;

import com.ourauth.plugin.OurAuthPlugin;
import com.ourauth.plugin.manager.QuestionManager;
import com.ourauth.plugin.session.PlayerSession;
import com.ourauth.plugin.util.I18n;
import com.ourauth.plugin.util.MessageUtil;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

/**
 * 刷新题目命令
 * 玩家使用此命令重新显示题目
 */
public class RefreshQuestionCommand extends BaseCommand {

    /** 插件实例 */
    private final OurAuthPlugin plugin;

    /** 玩家会话管理器 */
    private final PlayerSession playerSession;

    /** 问题管理器 */
    private final QuestionManager questionManager;

    /**
     * 构造函数
     * @param plugin 插件实例
     * @param playerSession 玩家会话管理器
     * @param questionManager 问题管理器
     */
    public RefreshQuestionCommand(OurAuthPlugin plugin, PlayerSession playerSession, QuestionManager questionManager) {
        this.plugin = plugin;
        this.playerSession = playerSession;
        this.questionManager = questionManager;
    }

    @Override
    public boolean execute(CommandSender sender, Command command, String label, String[] args) {
        // 检查是否为玩家
        if (!isPlayer(sender)) {
            I18n.sendMessage(sender, "en", "console-only");
            return false;
        }

        Player player = asPlayer(sender);
        String lang = playerSession.hasSession(player) ? playerSession.getPlayerLanguage(player) : "en";

        // 检查是否有活动的问题
        if (!playerSession.hasSession(player)) {
            I18n.sendMessage(player, lang, "no-active-question");
            return false;
        }

        // 检查是否已验证
        if (playerSession.isVerified(player)) {
            I18n.sendMessage(player, lang, "already-verified");
            return true;
        }

        // 重新随机选择一道题目
        QuestionManager.Question newQuestion = questionManager.getRandomQuestion();
        if (newQuestion == null) {
            I18n.sendMessage(player, lang, "no-questions-available");
            return false;
        }

        // 更新会话中的题目
        playerSession.removeSession(player);
        playerSession.createSession(player, newQuestion, lang);

        // 显示新题目
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("question", newQuestion.getText());

        String mainTitle = MessageUtil.color(I18n.get(lang, "title-main"));
        String subTitle = MessageUtil.color(I18n.get(lang, "title-subtitle", placeholders));
        player.sendTitle(mainTitle, subTitle, 10, 99999, 10);

        // 显示ActionBar
        String actionBar = MessageUtil.color(I18n.get(lang, "actionbar-format", placeholders));
        player.spigot().sendMessage(net.md_5.bungee.api.ChatMessageType.ACTION_BAR, new net.md_5.bungee.api.chat.TextComponent(actionBar));

        I18n.sendMessage(player, lang, "question-refreshed");
        return true;
    }

    @Override
    protected boolean isPlayerOnly() {
        return true;
    }
}
