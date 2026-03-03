package com.ourauth.plugin.listener;

import com.ourauth.plugin.OurAuthPlugin;
import com.ourauth.plugin.manager.LanguageManager;
import com.ourauth.plugin.manager.QuestionManager;
import com.ourauth.plugin.session.PlayerSession;
import com.ourauth.plugin.util.I18n;
import com.ourauth.plugin.util.MessageUtil;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 玩家加入监听器
 * 处理玩家加入事件和验证前的限制
 */
public class JoinListener extends BaseListener implements Listener {

    /**
     * 玩家会话管理器
     */
    private final PlayerSession playerSession;

    /**
     * 问题管理器
     */
    private final QuestionManager questionManager;

    /**
     * 语言管理器
     */
    private final LanguageManager languageManager;

    /**
     * 构造函数
     *
     * @param plugin          插件实例
     * @param playerSession   玩家会话管理器
     * @param questionManager 问题管理器
     */
    public JoinListener(OurAuthPlugin plugin, PlayerSession playerSession, QuestionManager questionManager) {
        super(plugin);
        this.playerSession = playerSession;
        this.questionManager = questionManager;
        this.languageManager = plugin.getLanguageManager();
    }

    /**
     * 玩家加入事件处理
     */
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // 获取玩家客户端语言
        String locale = player.getLocale();
        String language = languageManager.getPluginLanguage(locale);

        // 检查是否配置了问题
        if (!questionManager.hasQuestions()) {
            // 没有配置问题，玩家正常加入
            return;
        }

        // 根据验证模式检查玩家是否需要验证
        if (questionManager.isOnceVerifyMode() && questionManager.isPlayerVerified(player)) {
            // ONCE 模式且已验证过，正常加入
            return;
        }

        // 获取随机问题
        QuestionManager.Question question = questionManager.getRandomQuestion();
        if (question == null) {
            I18n.sendMessage(player, language, "no-questions-available");
            player.kickPlayer(I18n.get(language, "error-kick-reason"));
            return;
        }

        // 创建玩家会话
        playerSession.createSession(player, question, language);

        // 发送聊天框提示
        sendWelcomeMessages(player, question, language);

        // 显示Title和ActionBar
        showQuestionTitle(player, question, language);
        showQuestionActionBar(player, question, language);
    }

    /**
     * 发送欢迎消息和答题提示
     */
    private void sendWelcomeMessages(Player player, QuestionManager.Question question, String language) {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("question", question.getText());

        // 延迟发送消息，确保在其他插件消息之后
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            player.sendMessage("");
            I18n.sendMessage(player, language, "join-verification-start");
            I18n.sendMessage(player, language, "join-welcome");
            I18n.sendMessage(player, language, "join-require-verification");
            player.sendMessage("");
            I18n.sendMessage(player, language, "question-display", placeholders);
            player.sendMessage("");
            I18n.sendMessage(player, language, "join-instruction");
            player.sendMessage(MessageUtil.color("&e/answer <" + I18n.get(language, "answer") + ">"));
            player.sendMessage("");
            I18n.sendMessage(player, language, "join-command-example");
            I18n.sendMessage(player, language, "join-refresh-tip");
            I18n.sendMessage(player, language, "join-footer");
            player.sendMessage("");
        }, 20L); // 延迟 1 秒（20 tick）
    }

    /**
     * 玩家移动事件处理
     * 验证前禁止移动
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        if (playerSession.hasSession(player) && !playerSession.isVerified(player)) {
            event.setCancelled(true);
            String lang = playerSession.getPlayerLanguage(player);
            showQuestionActionBar(player, playerSession.getQuestion(player), lang);
        }
    }

    /**
     * 玩家聊天事件处理
     * 验证前禁止聊天
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();

        if (playerSession.hasSession(player) && !playerSession.isVerified(player)) {
            event.setCancelled(true);
            String lang = playerSession.getPlayerLanguage(player);
            I18n.sendMessage(player, lang, "cannot-chat");
            showQuestionActionBar(player, playerSession.getQuestion(player), lang);
        }
    }

    /**
     * 玩家命令事件处理
     * 验证前只允许使用答题和刷新命令
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        String command = event.getMessage().toLowerCase();

        // 允许答题命令及其别名
        if (command.startsWith("/answer") || command.startsWith("/ans") || command.startsWith("/a ")) {
            return;
        }

        // 允许刷新命令及其别名
        if (command.startsWith("/refresh") || command.startsWith("/ref") || command.startsWith("/show")) {
            return;
        }

        if (playerSession.hasSession(player) && !playerSession.isVerified(player)) {
            event.setCancelled(true);
            String lang = playerSession.getPlayerLanguage(player);
            I18n.sendMessage(player, lang, "cannot-command");
            showQuestionActionBar(player, playerSession.getQuestion(player), lang);
        }
    }

    /**
     * 方块放置事件处理
     * 验证前禁止放置方块
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();

        if (playerSession.hasSession(player) && !playerSession.isVerified(player)) {
            event.setCancelled(true);
        }
    }

    /**
     * 方块破坏事件处理
     * 验证前禁止破坏方块
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();

        if (playerSession.hasSession(player) && !playerSession.isVerified(player)) {
            event.setCancelled(true);
        }
    }

    /**
     * 物品栏点击事件处理
     * 验证前禁止操作物品栏
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onInventoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();

        if (playerSession.hasSession(player) && !playerSession.isVerified(player)) {
            event.setCancelled(true);
            player.closeInventory();
        }
    }

    /**
     * 物品栏打开事件处理
     * 验证前禁止打开物品栏
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onInventoryOpen(InventoryOpenEvent event) {
        Player player = (Player) event.getPlayer();

        if (playerSession.hasSession(player) && !playerSession.isVerified(player)) {
            event.setCancelled(true);
        }
    }

    /**
     * 实体伤害事件处理
     * 验证前免疫伤害
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onEntityDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();

            if (playerSession.hasSession(player) && !playerSession.isVerified(player)) {
                event.setCancelled(true);
            }
        }
    }

    /**
     * 食物等级变化事件处理
     * 验证前禁止饥饿
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();

            if (playerSession.hasSession(player) && !playerSession.isVerified(player)) {
                event.setCancelled(true);
            }
        }
    }

    /**
     * 玩家丢弃物品事件处理
     * 验证前禁止丢弃物品
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        Player player = event.getPlayer();

        if (playerSession.hasSession(player) && !playerSession.isVerified(player)) {
            event.setCancelled(true);
        }
    }

    /**
     * 玩家拾取物品事件处理
     * 验证前禁止拾取物品
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerPickupItem(PlayerPickupItemEvent event) {
        Player player = event.getPlayer();

        if (playerSession.hasSession(player) && !playerSession.isVerified(player)) {
            event.setCancelled(true);
        }
    }

    /**
     * 显示题目标题
     *
     * @param player   玩家
     * @param question 问题
     * @param language 语言代码
     */
    private void showQuestionTitle(Player player, QuestionManager.Question question, String language) {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("question", question.getText());

        String mainTitle = MessageUtil.color(I18n.get(language, "title-main"));
        String subTitle = MessageUtil.color(I18n.get(language, "title-subtitle", placeholders));

        player.sendTitle(mainTitle, subTitle, 10, 99999, 10);
    }

    /**
     * 显示题目 ActionBar
     *
     * @param player   玩家
     * @param question 问题
     * @param language 语言代码
     */
    private void showQuestionActionBar(Player player, QuestionManager.Question question, String language) {
        if (question == null) return;

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("question", question.getText());

        String actionBar = MessageUtil.color(I18n.get(language, "actionbar-format", placeholders));
        player.spigot().sendMessage(net.md_5.bungee.api.ChatMessageType.ACTION_BAR, new net.md_5.bungee.api.chat.TextComponent(actionBar));
    }
}
