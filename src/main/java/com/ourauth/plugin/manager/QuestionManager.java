package com.ourauth.plugin.manager;

import com.ourauth.plugin.OurAuthPlugin;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 问题管理器
 * 负责管理所有验证问题，提供增删改查功能
 */
public class QuestionManager {

    /** 验证模式：每次登录都需要验证 */
    public static final String MODE_ALWAYS = "ALWAYS";

    /** 验证模式：只验证一次 */
    public static final String MODE_ONCE = "ONCE";

    /** 插件实例 */
    private final OurAuthPlugin plugin;

    /** 随机数生成器，用于随机抽取问题 */
    private final Random random;

    /** 问题存储，Key为问题ID */
    private final Map<String, Question> questions;

    /** 已验证玩家的UUID集合 */
    private final Set<String> verifiedPlayers;

    /**
     * 构造函数
     * @param plugin 插件实例
     */
    public QuestionManager(OurAuthPlugin plugin) {
        this.plugin = plugin;
        this.random = new Random();
        this.questions = new HashMap<>();
        this.verifiedPlayers = new HashSet<>();
    }

    /**
     * 检查是否有配置的问题
     * @return 如果有问题返回true，否则返回false
     */
    public boolean hasQuestions() {
        return !questions.isEmpty();
    }

    /**
     * 随机获取一个问题
     * @return 随机的问题，如果没有问题则返回null
     */
    public Question getRandomQuestion() {
        if (questions.isEmpty()) {
            return null;
        }

        List<Question> questionList = new ArrayList<>(questions.values());
        return questionList.get(random.nextInt(questionList.size()));
    }

    /**
     * 检查答案是否正确
     * @param questionId 问题ID
     * @param playerAnswer 玩家答案
     * @return 答案正确返回true，否则返回false
     */
    public boolean checkAnswer(String questionId, String playerAnswer) {
        Question question = questions.get(questionId);
        return question != null && question.getAnswer().equalsIgnoreCase(playerAnswer);
    }

    /**
     * 检查玩家是否已验证过
     * @param playerUuid 玩家UUID
     * @return 已验证返回true，否则返回false
     */
    public boolean isPlayerVerified(String playerUuid) {
        return verifiedPlayers.contains(playerUuid);
    }

    /**
     * 检查玩家是否已验证过
     * @param player 玩家
     * @return 已验证返回true，否则返回false
     */
    public boolean isPlayerVerified(org.bukkit.entity.Player player) {
        return isPlayerVerified(player.getUniqueId().toString());
    }

    /**
     * 添加玩家到已验证列表
     * @param playerUuid 玩家UUID
     */
    public void addVerifiedPlayer(String playerUuid) {
        verifiedPlayers.add(playerUuid);
    }

    /**
     * 添加玩家到已验证列表
     * @param player 玩家
     */
    public void addVerifiedPlayer(org.bukkit.entity.Player player) {
        addVerifiedPlayer(player.getUniqueId().toString());
    }

    /**
     * 从已验证列表移除玩家
     * @param playerUuid 玩家UUID
     */
    public void removeVerifiedPlayer(String playerUuid) {
        verifiedPlayers.remove(playerUuid);
    }

    /**
     * 从已验证列表移除玩家
     * @param player 玩家
     */
    public void removeVerifiedPlayer(org.bukkit.entity.Player player) {
        removeVerifiedPlayer(player.getUniqueId().toString());
    }

    /**
     * 清空所有已验证玩家
     */
    public void clearVerifiedPlayers() {
        verifiedPlayers.clear();
    }

    /**
     * 获取已验证玩家数量
     * @return 已验证玩家数量
     */
    public int getVerifiedPlayerCount() {
        return verifiedPlayers.size();
    }

    /**
     * 获取当前验证模式
     * @return 验证模式 (MODE_ALWAYS 或 MODE_ONCE)
     */
    public String getVerificationMode() {
        String mode = plugin.getConfig().getString("settings.verification-mode", MODE_ALWAYS);
        return mode.toUpperCase();
    }

    /**
     * 检查是否为每次登录都需要验证的模式
     * @return 如果是 ALWAYS 模式返回 true
     */
    public boolean isAlwaysVerifyMode() {
        return MODE_ALWAYS.equals(getVerificationMode());
    }

    /**
     * 检查是否为只验证一次的模式
     * @return 如果是 ONCE 模式返回 true
     */
    public boolean isOnceVerifyMode() {
        return MODE_ONCE.equals(getVerificationMode());
    }

    /**
     * 设置验证模式
     * @param mode 验证模式 (MODE_ALWAYS 或 MODE_ONCE)
     * @return 设置成功返回 true
     */
    public boolean setVerificationMode(String mode) {
        mode = mode.toUpperCase();
        if (!MODE_ALWAYS.equals(mode) && !MODE_ONCE.equals(mode)) {
            return false;
        }

        plugin.getConfig().set("settings.verification-mode", mode);
        plugin.saveConfig();
        return true;
    }

    /**
     * 添加问题
     * @param id 问题ID
     * @param questionText 问题内容
     * @param answer 答案
     * @return 添加成功返回true，ID已存在返回false
     */
    public boolean addQuestion(String id, String questionText, String answer) {
        if (questions.containsKey(id)) {
            return false;
        }
        questions.put(id, new Question(id, questionText, answer));
        return true;
    }

    /**
     * 删除问题
     * @param id 问题ID
     * @return 删除成功返回true，问题不存在返回false
     */
    public boolean removeQuestion(String id) {
        return questions.remove(id) != null;
    }

    /**
     * 获取指定问题
     * @param id 问题ID
     * @return 问题对象，不存在返回null
     */
    public Question getQuestion(String id) {
        return questions.get(id);
    }

    /**
     * 获取所有问题
     * @return 问题集合
     */
    public Collection<Question> getAllQuestions() {
        return questions.values();
    }

    /**
     * 获取问题数量
     * @return 问题总数
     */
    public int getQuestionCount() {
        return questions.size();
    }

    /**
     * 清空所有问题
     */
    public void clearQuestions() {
        questions.clear();
    }

    /**
     * 从配置文件加载问题和已验证玩家
     */
    public void loadFromConfig() {
        questions.clear();
        verifiedPlayers.clear();

        FileConfiguration config = plugin.getConfig();

        // 加载问题
        ConfigurationSection configQuestions = config.getConfigurationSection("questions");
        if (configQuestions != null) {
            for (String key : configQuestions.getKeys(false)) {
                String questionText = configQuestions.getString(key + ".question");
                String answer = configQuestions.getString(key + ".answer");
                if (questionText != null && answer != null) {
                    questions.put(key, new Question(key, questionText, answer));
                }
            }
        }

        // 加载已验证玩家列表
        List<String> verifiedList = config.getStringList("verified-players");
        if (verifiedList != null) {
            verifiedPlayers.addAll(verifiedList);
        }
    }

    /**
     * 异步保存问题到配置文件
     * @return CompletableFuture
     */
    public CompletableFuture<Void> saveToConfigAsync() {
        return CompletableFuture.runAsync(() -> {
            FileConfiguration config = plugin.getConfig();

            // 清除现有问题
            config.set("questions", null);

            // 添加所有问题
            for (Question question : questions.values()) {
                String path = "questions." + question.getId();
                config.set(path + ".question", question.getText());
                config.set(path + ".answer", question.getAnswer());
            }

            // 保存已验证玩家列表
            config.set("verified-players", new ArrayList<>(verifiedPlayers));

            plugin.saveConfig();
        });
    }

    /**
     * 保存问题到配置文件(同步)
     */
    public void saveToConfig() {
        FileConfiguration config = plugin.getConfig();

        // 清除现有问题
        config.set("questions", null);

        // 添加所有问题
        for (Question question : questions.values()) {
            String path = "questions." + question.getId();
            config.set(path + ".question", question.getText());
            config.set(path + ".answer", question.getAnswer());
        }

        // 保存已验证玩家列表
        config.set("verified-players", new ArrayList<>(verifiedPlayers));

        plugin.saveConfig();
    }

    /**
     * 问题类
     * 表示单个验证问题
     */
    public static class Question {
        /** 问题ID */
        private final String id;

        /** 问题内容 */
        private final String text;

        /** 答案 */
        private final String answer;

        /**
         * 构造函数
         * @param id 问题ID
         * @param text 问题内容
         * @param answer 答案
         */
        public Question(String id, String text, String answer) {
            this.id = id;
            this.text = text;
            this.answer = answer;
        }

        public String getId() {
            return id;
        }

        public String getText() {
            return text;
        }

        public String getAnswer() {
            return answer;
        }
    }
}
