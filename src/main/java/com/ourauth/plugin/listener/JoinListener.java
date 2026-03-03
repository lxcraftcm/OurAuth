package com.ourauth.plugin.listener;

import com.ourauth.plugin.OurAuthPlugin;
import com.ourauth.plugin.manager.LanguageManager;
import com.ourauth.plugin.manager.QuestionManager;
import com.ourauth.plugin.session.PlayerSession;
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

/**
 * 玩家加入监听器
 * 处理玩家加入事件和验证前的限制
 */
public class JoinListener extends BaseListener implements Listener {

    /** 玩家会话管理器 */
    private final PlayerSession playerSession;

    /** 问题管理器 */
    private final QuestionManager questionManager;

    /** 语言管理器 */
    private final LanguageManager languageManager;

    /**
     * 构造函数
     * @param plugin 插件实例
     * @param playerSession 玩家会话管理器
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
            MessageUtil.sendMessage(player, "&cNo questions available. Please contact an admin.");
            player.kickPlayer("Server configuration error");
            return;
        }

        // 创建玩家会话
        playerSession.createSession(player, question, language);

        // 发送聊天框提示
        sendWelcomeMessages(player, question);

        // 显示Title和ActionBar
        showQuestionTitle(player, question);
        showQuestionActionBar(player, question);
    }

    /**
     * 发送欢迎消息和答题提示
     */
    private void sendWelcomeMessages(Player player, QuestionManager.Question question) {
        MessageUtil.sendMessage(player, "");
        MessageUtil.sendMessage(player, "&6&l========== 验证提示 ==========");
        MessageUtil.sendMessage(player, "&e欢迎来到服务器！");
        MessageUtil.sendMessage(player, "&c你需要回答以下问题才能进入游戏：");
        MessageUtil.sendMessage(player, "");
        MessageUtil.sendMessage(player, "&f&l问题: &e" + question.getText());
        MessageUtil.sendMessage(player, "");
        MessageUtil.sendMessage(player, "&a请使用聊天框输入以下命令回答：");
        MessageUtil.sendMessage(player, "&e/answer <你的答案>");
        MessageUtil.sendMessage(player, "");
        MessageUtil.sendMessage(player, "&7例如：如果答案是 \"4\"，请输入: &f/answer 4");
        MessageUtil.sendMessage(player, "&7如果题目消失，使用: &f/refresh");
        MessageUtil.sendMessage(player, "&6&l==============================");
        MessageUtil.sendMessage(player, "");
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
            showQuestionActionBar(player, playerSession.getQuestion(player));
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
            MessageUtil.sendMessage(player, "&cYou must answer the question before chatting!");
            showQuestionActionBar(player, playerSession.getQuestion(player));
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
            MessageUtil.sendMessage(player, "&cYou must answer the question before using commands!");
            showQuestionActionBar(player, playerSession.getQuestion(player));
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
     * @param player 玩家
     * @param question 问题
     */
    private void showQuestionTitle(Player player, QuestionManager.Question question) {
        player.sendTitle(
            ChatColor.translateAlternateColorCodes('&', "&6&lVerification Required"),
            ChatColor.translateAlternateColorCodes('&', "&e" + question.getText()),
            10, 99999, 10
        );
    }

    /**
     * 显示题目 ActionBar
     * @param player 玩家
     * @param question 问题
     */
    private void showQuestionActionBar(Player player, QuestionManager.Question question) {
        if (question == null) return;

        String actionBar = ChatColor.translateAlternateColorCodes('&', "&eAnswer: &f" + question.getText() + " &7| &aUse /answer <answer>");
        player.spigot().sendMessage(net.md_5.bungee.api.ChatMessageType.ACTION_BAR, new net.md_5.bungee.api.chat.TextComponent(actionBar));
    }
}
