package com.ourauth.plugin.session;

import com.ourauth.plugin.manager.QuestionManager;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 玩家会话管理器
 * 负责跟踪玩家的验证状态和当前问题
 */
public class PlayerSession {

    /** 玩家会话存储，Key为玩家UUID */
    private final Map<UUID, SessionData> sessions;

    public PlayerSession() {
        this.sessions = new HashMap<>();
    }

    /**
     * 创建玩家会话
     * @param player 玩家
     * @param question 分配的问题
     * @param language 玩家语言代码
     */
    public void createSession(Player player, QuestionManager.Question question, String language) {
        sessions.put(player.getUniqueId(), new SessionData(question, false, language));
    }

    /**
     * 创建玩家会话（使用默认语言）
     * @param player 玩家
     * @param question 分配的问题
     */
    public void createSession(Player player, QuestionManager.Question question) {
        createSession(player, question, "en");
    }

    /**
     * 检查玩家是否有会话
     * @param player 玩家
     * @return 有会话返回true，否则返回false
     */
    public boolean hasSession(Player player) {
        return sessions.containsKey(player.getUniqueId());
    }

    /**
     * 检查玩家是否已验证
     * @param player 玩家
     * @return 已验证返回true，否则返回false
     */
    public boolean isVerified(Player player) {
        SessionData data = sessions.get(player.getUniqueId());
        return data != null && data.verified;
    }

    /**
     * 设置玩家验证状态
     * @param player 玩家
     * @param verified 验证状态
     */
    public void setVerified(Player player, boolean verified) {
        SessionData data = sessions.get(player.getUniqueId());
        if (data != null) {
            data.verified = verified;
        }
    }

    /**
     * 获取玩家当前的问题
     * @param player 玩家
     * @return 问题对象，无会话返回null
     */
    public QuestionManager.Question getQuestion(Player player) {
        SessionData data = sessions.get(player.getUniqueId());
        return data != null ? data.question : null;
    }

    /**
     * 移除玩家会话
     * @param player 玩家
     */
    public void removeSession(Player player) {
        sessions.remove(player.getUniqueId());
    }

    /**
     * 获取玩家的语言代码
     * @param player 玩家
     * @return 语言代码
     */
    public String getPlayerLanguage(Player player) {
        SessionData data = sessions.get(player.getUniqueId());
        return data != null ? data.language : "en";
    }

    /**
     * 会话数据类
     * 存储玩家的问题和验证状态
     */
    private static class SessionData {
        /** 当前问题 */
        final QuestionManager.Question question;

        /** 是否已验证 */
        boolean verified;

        /** 玩家语言代码 */
        final String language;

        /**
         * 构造函数
         * @param question 问题
         * @param verified 验证状态
         * @param language 语言代码
         */
        SessionData(QuestionManager.Question question, boolean verified, String language) {
            this.question = question;
            this.verified = verified;
            this.language = language;
        }
    }
}
