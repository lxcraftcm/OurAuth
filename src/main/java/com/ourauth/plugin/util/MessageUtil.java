package com.ourauth.plugin.util;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

/**
 * 消息工具类
 * 提供消息颜色转换和发送功能
 */
public final class MessageUtil {

    /**
     * 私有构造函数，防止实例化
     */
    private MessageUtil() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * 转换颜色代码
     * 将 & 符号转换为 Minecraft 颜色代码
     * @param message 消息
     * @return 转换后的消息
     */
    public static String color(String message) {
        return ChatColor.translateAlternateColorCodes('&', message);
    }

    /**
     * 发送消息给命令发送者
     * @param sender 命令发送者
     * @param message 消息
     */
    public static void sendMessage(CommandSender sender, String message) {
        sender.sendMessage(color(message));
    }

    /**
     * 发送带前缀的消息给命令发送者
     * @param sender 命令发送者
     * @param prefix 前缀
     * @param message 消息
     */
    public static void sendMessage(CommandSender sender, String prefix, String message) {
        sender.sendMessage(color(prefix + " &r" + message));
    }
}
