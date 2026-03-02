package com.ourauth.plugin.command;

import com.ourauth.plugin.OurAuthPlugin;
import com.ourauth.plugin.manager.QuestionManager;
import com.ourauth.plugin.util.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 问题管理命令
 * 管理员使用此命令来添加、删除、查看和清空验证问题
 * 支持游戏内管理员和服务器控制台调用
 */
public class QuestionAdminCommand extends BaseCommand implements TabCompleter {

    /** 插件实例 */
    private final OurAuthPlugin plugin;

    /** 问题管理器 */
    private final QuestionManager questionManager;

    /**
     * 构造函数
     * @param plugin 插件实例
     * @param questionManager 问题管理器
     */
    public QuestionAdminCommand(OurAuthPlugin plugin, QuestionManager questionManager) {
        this.plugin = plugin;
        this.questionManager = questionManager;
    }

    @Override
    public boolean execute(CommandSender sender, Command command, String label, String[] args) {
        // 检查权限(控制台自动拥有权限)
        if (!(sender instanceof ConsoleCommandSender) && !sender.hasPermission("ourauth.admin")) {
            MessageUtil.sendMessage(sender, plugin.getConfig().getString("messages.no-permission"));
            return false;
        }

        // 没有参数则显示帮助
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        // 根据子命令执行相应操作
        switch (subCommand) {
            case "add":
                return handleAdd(sender, args);
            case "remove":
            case "delete":
                return handleRemove(sender, args);
            case "list":
                return handleList(sender);
            case "clear":
                return handleClear(sender);
            case "reload":
                return handleReload(sender);
            case "mode":
                return handleMode(sender, args);
            default:
                sendHelp(sender);
                return true;
        }
    }

    /**
     * 处理添加问题命令
     */
    private boolean handleAdd(CommandSender sender, String[] args) {
        if (args.length < 4) {
            MessageUtil.sendMessage(sender, "&cUsage: /question add <id> <question> <answer>");
            return false;
        }

        String id = args[1];
        String questionText = String.join(" ", Arrays.copyOfRange(args, 2, args.length - 1));
        String answer = args[args.length - 1];

        if (questionManager.addQuestion(id, questionText, answer)) {
            MessageUtil.sendMessage(sender, "&aQuestion added successfully! Saving...");
            plugin.getLogger().info("Question added: " + id + " by " + sender.getName());

            // 异步保存到配置文件
            questionManager.saveToConfigAsync().thenRun(() -> {
                MessageUtil.sendMessage(sender, "&aQuestions saved to config!");
            }).exceptionally(e -> {
                plugin.getLogger().severe("Failed to save questions: " + e.getMessage());
                MessageUtil.sendMessage(sender, "&cFailed to save questions!");
                return null;
            });
        } else {
            MessageUtil.sendMessage(sender, "&cA question with that ID already exists!");
        }

        return true;
    }

    /**
     * 处理删除问题命令
     */
    private boolean handleRemove(CommandSender sender, String[] args) {
        if (args.length != 2) {
            MessageUtil.sendMessage(sender, "&cUsage: /question remove <id>");
            return false;
        }

        String id = args[1];

        if (questionManager.removeQuestion(id)) {
            MessageUtil.sendMessage(sender, "&aQuestion removed successfully! Saving...");
            plugin.getLogger().info("Question removed: " + id + " by " + sender.getName());

            // 异步保存到配置文件
            questionManager.saveToConfigAsync().thenRun(() -> {
                MessageUtil.sendMessage(sender, "&aQuestions saved to config!");
            }).exceptionally(e -> {
                plugin.getLogger().severe("Failed to save questions: " + e.getMessage());
                MessageUtil.sendMessage(sender, "&cFailed to save questions!");
                return null;
            });
        } else {
            MessageUtil.sendMessage(sender, "&cQuestion not found!");
        }

        return true;
    }

    /**
     * 处理列出问题命令
     */
    private boolean handleList(CommandSender sender) {
        int count = questionManager.getQuestionCount();

        if (count == 0) {
            MessageUtil.sendMessage(sender, "&eNo questions configured.");
            return true;
        }

        MessageUtil.sendMessage(sender, "&6&l===== Questions (" + count + ") =====");

        for (QuestionManager.Question question : questionManager.getAllQuestions()) {
            MessageUtil.sendMessage(sender, "&e" + question.getId() + ": &f" + question.getText());
            MessageUtil.sendMessage(sender, "  &7Answer: &a" + question.getAnswer());
        }

        return true;
    }

    /**
     * 处理清空问题命令
     */
    private boolean handleClear(CommandSender sender) {
        int count = questionManager.getQuestionCount();
        questionManager.clearQuestions();

        MessageUtil.sendMessage(sender, "&aCleared " + count + " question(s)! Saving...");
        plugin.getLogger().info("Questions cleared by " + sender.getName());

        // 异步保存到配置文件
        questionManager.saveToConfigAsync().thenRun(() -> {
            MessageUtil.sendMessage(sender, "&aQuestions saved to config!");
        }).exceptionally(e -> {
            plugin.getLogger().severe("Failed to save questions: " + e.getMessage());
            MessageUtil.sendMessage(sender, "&cFailed to save questions!");
            return null;
        });

        return true;
    }

    /**
     * 处理重新加载命令
     */
    private boolean handleReload(CommandSender sender) {
        questionManager.loadFromConfig();
        MessageUtil.sendMessage(sender, "&aQuestions reloaded from config!");
        plugin.getLogger().info("Questions reloaded by " + sender.getName());
        return true;
    }

    /**
     * 处理验证模式切换命令
     */
    private boolean handleMode(CommandSender sender, String[] args) {
        if (args.length != 2) {
            MessageUtil.sendMessage(sender, "&cUsage: /question mode <ALWAYS|ONCE>");
            MessageUtil.sendMessage(sender, "&7ALWAYS - 每次登录都需要验证");
            MessageUtil.sendMessage(sender, "&7ONCE - 只在首次加入时验证");
            return false;
        }

        String mode = args[1].toUpperCase();

        if (questionManager.setVerificationMode(mode)) {
            String modeName = QuestionManager.MODE_ALWAYS.equals(mode) ? "每次登录" : "仅首次";
            MessageUtil.sendMessage(sender, "&a验证模式已更改为: &e" + modeName);
            plugin.getLogger().info("Verification mode changed to: " + mode + " by " + sender.getName());
        } else {
            MessageUtil.sendMessage(sender, "&c无效的模式! 请使用 ALWAYS 或 ONCE");
            return false;
        }

        return true;
    }

    /**
     * 发送帮助信息
     */
    private void sendHelp(CommandSender sender) {
        MessageUtil.sendMessage(sender, "&6&l===== Question Admin Commands =====");
        MessageUtil.sendMessage(sender, "&e/question add <id> <question> <answer> &7- Add a question");
        MessageUtil.sendMessage(sender, "&e/question remove <id> &7- Remove a question");
        MessageUtil.sendMessage(sender, "&e/question list &7- List all questions");
        MessageUtil.sendMessage(sender, "&e/question clear &7- Clear all questions");
        MessageUtil.sendMessage(sender, "&e/question mode <ALWAYS|ONCE> &7- Set verification mode");
        MessageUtil.sendMessage(sender, "&e/question reload &7- Reload questions from config");
        MessageUtil.sendMessage(sender, "");
        MessageUtil.sendMessage(sender, "&7Note: Questions are automatically saved after changes.");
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
