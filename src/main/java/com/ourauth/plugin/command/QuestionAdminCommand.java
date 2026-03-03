package com.ourauth.plugin.command;

import com.ourauth.plugin.OurAuthPlugin;
import com.ourauth.plugin.manager.QuestionManager;
import com.ourauth.plugin.util.I18n;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 问题管理命令
 * 管理员使用此命令来添加、删除、查看和清空验证问题
 * 支持游戏内管理员和服务器控制台调用
 */
public class QuestionAdminCommand extends BaseCommand implements TabCompleter {

    /**
     * 插件实例
     */
    private final OurAuthPlugin plugin;

    /**
     * 问题管理器
     */
    private final QuestionManager questionManager;

    /**
     * 构造函数
     *
     * @param plugin          插件实例
     * @param questionManager 问题管理器
     */
    public QuestionAdminCommand(OurAuthPlugin plugin, QuestionManager questionManager) {
        this.plugin = plugin;
        this.questionManager = questionManager;
    }

    /**
     * 获取发送者的语言代码
     *
     * @param sender 命令发送者
     * @return 语言代码
     */
    private String getSenderLanguage(CommandSender sender) {
        if (sender instanceof Player) {
            Player player = (Player) sender;
            String locale = player.getLocale();
            return plugin.getLanguageManager().getPluginLanguage(locale);
        }
        // 控制台默认使用英文
        return "en";
    }

    @Override
    public boolean execute(CommandSender sender, Command command, String label, String[] args) {
        String lang = getSenderLanguage(sender);

        // 检查权限(控制台自动拥有权限)
        if (!(sender instanceof ConsoleCommandSender) && !sender.hasPermission("ourauth.admin")) {
            I18n.sendMessage(sender, lang, "no-permission");
            return false;
        }

        // 没有参数则显示帮助
        if (args.length == 0) {
            sendHelp(sender, lang);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        // 根据子命令执行相应操作
        switch (subCommand) {
            case "add":
                return handleAdd(sender, args, lang);
            case "remove":
            case "delete":
                return handleRemove(sender, args, lang);
            case "list":
                return handleList(sender, lang);
            case "clear":
                return handleClear(sender, lang);
            case "reload":
                return handleReload(sender, lang);
            case "mode":
                return handleMode(sender, args, lang);
            default:
                sendHelp(sender, lang);
                return true;
        }
    }

    /**
     * 处理添加问题命令
     */
    private boolean handleAdd(CommandSender sender, String[] args, String lang) {
        if (args.length < 4) {
            I18n.sendMessage(sender, lang, "error-invalid-arguments", "usage", "/question add <id> <question> <answer>");
            return false;
        }

        String id = args[1];
        String questionText = String.join(" ", Arrays.copyOfRange(args, 2, args.length - 1));
        String answer = args[args.length - 1];

        if (questionManager.addQuestion(id, questionText, answer)) {
            I18n.sendMessage(sender, lang, "question-added");
            plugin.getLogger().info("Question added: " + id + " by " + sender.getName());

            // 异步保存到配置文件
            questionManager.saveToConfigAsync().thenRun(() -> {
                I18n.sendMessage(sender, lang, "questions-saved");
            }).exceptionally(e -> {
                plugin.getLogger().severe("Failed to save questions: " + e.getMessage());
                I18n.sendMessage(sender, lang, "questions-save-failed");
                return null;
            });
        } else {
            I18n.sendMessage(sender, lang, "question-exists");
        }

        return true;
    }

    /**
     * 处理删除问题命令
     */
    private boolean handleRemove(CommandSender sender, String[] args, String lang) {
        if (args.length != 2) {
            I18n.sendMessage(sender, lang, "error-invalid-arguments", "usage", "/question remove <id>");
            return false;
        }

        String id = args[1];

        if (questionManager.removeQuestion(id)) {
            I18n.sendMessage(sender, lang, "question-removed");
            plugin.getLogger().info("Question removed: " + id + " by " + sender.getName());

            // 异步保存到配置文件
            questionManager.saveToConfigAsync().thenRun(() -> {
                I18n.sendMessage(sender, lang, "questions-saved");
            }).exceptionally(e -> {
                plugin.getLogger().severe("Failed to save questions: " + e.getMessage());
                I18n.sendMessage(sender, lang, "questions-save-failed");
                return null;
            });
        } else {
            I18n.sendMessage(sender, lang, "question-not-found");
        }

        return true;
    }

    /**
     * 处理列出问题命令
     */
    private boolean handleList(CommandSender sender, String lang) {
        int count = questionManager.getQuestionCount();

        if (count == 0) {
            I18n.sendMessage(sender, lang, "no-questions");
            return true;
        }

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("count", String.valueOf(count));
        I18n.sendMessage(sender, lang, "question-list-header", placeholders);

        for (QuestionManager.Question question : questionManager.getAllQuestions()) {
            Map<String, String> qPlaceholders = new HashMap<>();
            qPlaceholders.put("id", question.getId());
            qPlaceholders.put("question", question.getText());
            I18n.sendMessage(sender, lang, "question-list-format", qPlaceholders);

            Map<String, String> aPlaceholders = new HashMap<>();
            aPlaceholders.put("answer", question.getAnswer());
            I18n.sendMessage(sender, lang, "question-list-answer", aPlaceholders);
        }

        return true;
    }

    /**
     * 处理清空问题命令
     */
    private boolean handleClear(CommandSender sender, String lang) {
        int count = questionManager.getQuestionCount();
        questionManager.clearQuestions();

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("count", String.valueOf(count));
        I18n.sendMessage(sender, lang, "questions-cleared", placeholders);
        plugin.getLogger().info("Questions cleared by " + sender.getName());

        // 异步保存到配置文件
        questionManager.saveToConfigAsync().thenRun(() -> {
            I18n.sendMessage(sender, lang, "questions-saved");
        }).exceptionally(e -> {
            plugin.getLogger().severe("Failed to save questions: " + e.getMessage());
            I18n.sendMessage(sender, lang, "questions-save-failed");
            return null;
        });

        return true;
    }

    /**
     * 处理重新加载命令
     */
    private boolean handleReload(CommandSender sender, String lang) {
        questionManager.loadFromConfig();
        I18n.sendMessage(sender, lang, "questions-reloaded");
        plugin.getLogger().info("Questions reloaded by " + sender.getName());
        return true;
    }

    /**
     * 处理验证模式切换命令
     */
    private boolean handleMode(CommandSender sender, String[] args, String lang) {
        if (args.length != 2) {
            I18n.sendMessage(sender, lang, "mode-usage");
            I18n.sendMessage(sender, lang, "mode-description-always");
            I18n.sendMessage(sender, lang, "mode-description-once");
            return false;
        }

        String mode = args[1].toUpperCase();

        if (questionManager.setVerificationMode(mode)) {
            String modeKey = QuestionManager.MODE_ALWAYS.equals(mode) ? "mode-always" : "mode-once";
            String modeName = I18n.get(lang, modeKey);

            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("mode", modeName);
            I18n.sendMessage(sender, lang, "mode-changed", placeholders);
            plugin.getLogger().info("Verification mode changed to: " + mode + " by " + sender.getName());
        } else {
            I18n.sendMessage(sender, lang, "mode-invalid");
            return false;
        }

        return true;
    }

    /**
     * 发送帮助信息
     */
    private void sendHelp(CommandSender sender, String lang) {
        I18n.sendMessage(sender, lang, "help-question-header");
        I18n.sendMessage(sender, lang, "help-question-add");
        I18n.sendMessage(sender, lang, "help-question-remove");
        I18n.sendMessage(sender, lang, "help-question-list");
        I18n.sendMessage(sender, lang, "help-question-clear");
        I18n.sendMessage(sender, lang, "help-question-mode");
        I18n.sendMessage(sender, lang, "help-question-reload");
        sender.sendMessage("");
        I18n.sendMessage(sender, lang, "help-question-note");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            // 第一级参数补全：子命令
            completions.addAll(Arrays.asList("add", "remove", "list", "clear", "reload", "mode"));
        } else if (args.length == 2) {
            if (args[0].equalsIgnoreCase("remove") || args[0].equalsIgnoreCase("delete")) {
                // 删除命令的问题ID补全
                completions = questionManager.getAllQuestions().stream()
                        .map(QuestionManager.Question::getId)
                        .collect(Collectors.toList());
            } else if (args[0].equalsIgnoreCase("mode")) {
                // 模式命令的参数补全
                completions.addAll(Arrays.asList("ALWAYS", "ONCE"));
            }
        }

        return completions;
    }
}
