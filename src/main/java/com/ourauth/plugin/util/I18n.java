package com.ourauth.plugin.util;

import com.ourauth.plugin.OurAuthPlugin;
import com.ourauth.plugin.session.PlayerSession;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

/**
 * 国际化消息工具类
 * 根据玩家语言发送多语言消息
 */
public final class I18n {

    /** 插件实例 */
    private static OurAuthPlugin plugin;

    /** 玩家会话管理器 */
    private static PlayerSession playerSession;

    /**
     * 初始化 I18n
     * @param plugin 插件实例
     * @param playerSession 玩家会话管理器
     */
    public static void init(OurAuthPlugin plugin, PlayerSession playerSession) {
        I18n.plugin = plugin;
        I18n.playerSession = playerSession;
    }

    /**
     * 获取指定语言的消息
     * @param lang 语言代码
     * @param key 消息键
     * @return 消息内容
     */
    public static String get(String lang, String key) {
        if (plugin == null) {
            return key;
        }
        return plugin.getLanguageManager().getMessage(lang, key);
    }

    /**
     * 获取指定语言的消息，并替换占位符
     * @param lang 语言代码
     * @param key 消息键
     * @param placeholders 占位符对
     * @return 替换后的消息
     */
    public static String get(String lang, String key, Map<String, String> placeholders) {
        if (plugin == null) {
            return key;
        }
        return plugin.getLanguageManager().getMessage(lang, key, placeholders);
    }

    /**
     * 获取指定语言的消息，并替换单个占位符
     * @param lang 语言代码
     * @param key 消息键
     * @param placeholderKey 占位符键
     * @param placeholderValue 占位符值
     * @return 替换后的消息
     */
    public static String get(String lang, String key, String placeholderKey, String placeholderValue) {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put(placeholderKey, placeholderValue);
        return get(lang, key, placeholders);
    }

    /**
     * 获取玩家的消息
     * @param player 玩家
     * @param key 消息键
     * @return 消息内容
     */
    public static String get(Player player, String key) {
        String lang = getLanguage(player);
        return get(lang, key);
    }

    /**
     * 获取玩家的消息，并替换占位符
     * @param player 玩家
     * @param key 消息键
     * @param placeholders 占位符对
     * @return 替换后的消息
     */
    public static String get(Player player, String key, Map<String, String> placeholders) {
        String lang = getLanguage(player);
        return get(lang, key, placeholders);
    }

    /**
     * 获取玩家的语言代码
     * @param player 玩家
     * @return 语言代码
     */
    private static String getLanguage(Player player) {
        // 首先尝试从会话中获取
        if (playerSession != null && playerSession.hasSession(player)) {
            return playerSession.getPlayerLanguage(player);
        }

        // 否则从客户端语言获取
        String locale = player.getLocale();
        if (plugin != null) {
            return plugin.getLanguageManager().getPluginLanguage(locale);
        }

        return "en";
    }

    /**
     * 发送消息给命令发送者（使用默认语言）
     * @param sender 命令发送者
     * @param key 消息键
     */
    public static void sendMessage(CommandSender sender, String key) {
        String lang = sender instanceof Player ? getLanguage((Player) sender) : "en";
        String message = get(lang, key);
        sender.sendMessage(MessageUtil.color(message));
    }

    /**
     * 发送消息给命令发送者，并替换占位符
     * @param sender 命令发送者
     * @param key 消息键
     * @param placeholders 占位符对
     */
    public static void sendMessage(CommandSender sender, String key, Map<String, String> placeholders) {
        String lang = sender instanceof Player ? getLanguage((Player) sender) : "en";
        String message = get(lang, key, placeholders);
        sender.sendMessage(MessageUtil.color(message));
    }

    /**
     * 发送消息给命令发送者，并替换单个占位符
     * @param sender 命令发送者
     * @param key 消息键
     * @param placeholderKey 占位符键
     * @param placeholderValue 占位符值
     */
    public static void sendMessage(CommandSender sender, String key, String placeholderKey, String placeholderValue) {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put(placeholderKey, placeholderValue);
        sendMessage(sender, key, placeholders);
    }

    /**
     * 发送消息给命令发送者（使用指定语言）
     * @param sender 命令发送者
     * @param lang 语言代码
     * @param key 消息键
     */
    public static void sendMessage(CommandSender sender, String lang, String key) {
        String message = get(lang, key);
        sender.sendMessage(MessageUtil.color(message));
    }

    /**
     * 发送消息给命令发送者（使用指定语言），并替换占位符
     * @param sender 命令发送者
     * @param lang 语言代码
     * @param key 消息键
     * @param placeholders 占位符对
     */
    public static void sendMessage(CommandSender sender, String lang, String key, Map<String, String> placeholders) {
        String message = get(lang, key, placeholders);
        sender.sendMessage(MessageUtil.color(message));
    }

    /**
     * 发送消息给命令发送者（使用指定语言），并替换单个占位符
     * @param sender 命令发送者
     * @param lang 语言代码
     * @param key 消息键
     * @param placeholderKey 占位符键
     * @param placeholderValue 占位符值
     */
    public static void sendMessage(CommandSender sender, String lang, String key, String placeholderKey, String placeholderValue) {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put(placeholderKey, placeholderValue);
        sendMessage(sender, lang, key, placeholders);
    }
}
