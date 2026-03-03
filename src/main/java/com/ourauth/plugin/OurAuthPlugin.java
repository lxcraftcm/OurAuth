package com.ourauth.plugin;

import com.ourauth.plugin.command.AnswerCommand;
import com.ourauth.plugin.command.QuestionAdminCommand;
import com.ourauth.plugin.command.RefreshQuestionCommand;
import com.ourauth.plugin.listener.JoinListener;
import com.ourauth.plugin.manager.LanguageManager;
import com.ourauth.plugin.manager.QuestionManager;
import com.ourauth.plugin.session.PlayerSession;
import com.ourauth.plugin.util.I18n;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * OurAuth 插件主类
 * 基于 Bukkit 的问答验证插件
 */
public class OurAuthPlugin extends JavaPlugin {

    /**
     * 插件单例实例
     */
    private static OurAuthPlugin instance;

    /**
     * 问题管理器
     */
    private QuestionManager questionManager;

    /**
     * 玩家会话管理器
     */
    private PlayerSession playerSession;

    /**
     * 语言管理器
     */
    private LanguageManager languageManager;

    @Override
    public void onEnable() {
        instance = this;

        // 加载配置文件
        saveDefaultConfig();

        // 初始化语言管理器
        this.languageManager = new LanguageManager(this);

        // 初始化其他管理器
        this.questionManager = new QuestionManager(this);
        this.playerSession = new PlayerSession();

        // 初始化I18n
        I18n.init(this, playerSession);

        // 从配置文件加载问题(如果存在)
        questionManager.loadFromConfig();

        // 注册命令
        registerCommands();

        // 注册事件监听器
        registerListeners();

        getLogger().info(getName() + " has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info(getName() + " has been disabled!");
    }

    /**
     * 注册所有命令
     */
    private void registerCommands() {
        // 创建问题管理命令
        QuestionAdminCommand questionAdminCommand = new QuestionAdminCommand(this, questionManager);

        // 注册答题命令
        getCommand("answer").setExecutor(new AnswerCommand(this, questionManager, playerSession));

        // 注册刷新题目命令
        getCommand("refresh").setExecutor(new RefreshQuestionCommand(this, playerSession, questionManager));

        // 注册问题管理命令(同时设置Tab补全)
        PluginCommand questionCommand = getCommand("question");
        if (questionCommand != null) {
            questionCommand.setExecutor(questionAdminCommand);
            questionCommand.setTabCompleter(questionAdminCommand);
        }
    }

    /**
     * 注册所有事件监听器
     */
    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new JoinListener(this, playerSession, questionManager), this);
    }

    /**
     * 获取插件单例实例
     *
     * @return 插件实例
     */
    public static OurAuthPlugin getInstance() {
        return instance;
    }

    /**
     * 获取问题管理器
     *
     * @return 问题管理器实例
     */
    public QuestionManager getQuestionManager() {
        return questionManager;
    }

    /**
     * 获取玩家会话管理器
     *
     * @return 玩家会话管理器实例
     */
    public PlayerSession getPlayerSession() {
        return playerSession;
    }

    /**
     * 获取语言管理器
     *
     * @return 语言管理器实例
     */
    public LanguageManager getLanguageManager() {
        return languageManager;
    }
}
