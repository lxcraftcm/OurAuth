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

/**
 * 答题命令
 * 玩家使用此命令来回答验证问题
 */
public class AnswerCommand extends BaseCommand {

    /** 插件实例 */
    private final OurAuthPlugin plugin;

    /** 问题管理器 */
    private final QuestionManager questionManager;

    /** 玩家会话管理器 */
    private final PlayerSession playerSession;

    /**
     * 构造函数
     * @param plugin 插件实例
     * @param questionManager 问题管理器
     * @param playerSession 玩家会话管理器
     */
    public AnswerCommand(OurAuthPlugin plugin, QuestionManager questionManager, PlayerSession playerSession) {
        this.plugin = plugin;
        this.questionManager = questionManager;
        this.playerSession = playerSession;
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

        // 检查参数
        if (args.length == 0) {
            I18n.sendMessage(player, lang, "error-invalid-arguments", "usage", "/answer <answer>");
            return false;
        }

        // 获取答案
        String answer = String.join(" ", args);
        QuestionManager.Question question = playerSession.getQuestion(player);

        // 验证答案
        if (questionManager.checkAnswer(question.getId(), answer)) {
            // 答案正确
            playerSession.setVerified(player, true);
            playerSession.removeSession(player);

            // 如果是 ONCE 模式，添加到已验证列表并保存
            if (questionManager.isOnceVerifyMode()) {
                questionManager.addVerifiedPlayer(player);
                questionManager.saveToConfigAsync();
            }

            // 清除标题并显示成功消息
            player.resetTitle();

            // 显示成功标题
            String mainTitle = MessageUtil.color(I18n.get(lang, "title-success-main"));
            String subTitle = MessageUtil.color(I18n.get(lang, "title-success-subtitle"));
            player.sendTitle(mainTitle, subTitle, 10, 70, 20);

            I18n.sendMessage(player, lang, "answer-correct");
            plugin.getLogger().info(player.getName() + " has verified successfully.");
        } else {
            // 答案错误
            I18n.sendMessage(player, lang, "answer-wrong");
        }

        return true;
    }

    @Override
    protected boolean isPlayerOnly() {
        return true;
    }
}
