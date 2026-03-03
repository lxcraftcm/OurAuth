package com.ourauth.plugin.manager;

import com.ourauth.plugin.OurAuthPlugin;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * 语言管理器
 * 负责加载和管理多语言文件
 */
public class LanguageManager {

    /** 插件实例 */
    private final OurAuthPlugin plugin;

    /** 语言文件存储，Key为语言代码 */
    private final Map<String, FileConfiguration> languages;

    /** 默认语言 */
    private static final String DEFAULT_LANGUAGE = "en";

    /** 支持的语言列表 */
    private static final String[] SUPPORTED_LANGUAGES = {"en", "zh"};

    /**
     * 构造函数
     * @param plugin 插件实例
     */
    public LanguageManager(OurAuthPlugin plugin) {
        this.plugin = plugin;
        this.languages = new HashMap<>();
        loadAllLanguages();
    }

    /**
     * 加载所有语言文件
     */
    private void loadAllLanguages() {
        // 保存默认语言文件
        for (String lang : SUPPORTED_LANGUAGES) {
            saveLanguageFile(lang);
        }

        // 加载所有语言文件
        for (String lang : SUPPORTED_LANGUAGES) {
            loadLanguage(lang);
        }

        plugin.getLogger().info("Loaded " + languages.size() + " language file(s).");
    }

    /**
     * 保存语言文件到插件目录
     * @param lang 语言代码
     */
    private void saveLanguageFile(String lang) {
        String fileName = "messages_" + lang + ".yml";
        File langFile = new File(plugin.getDataFolder(), fileName);

        if (!langFile.exists()) {
            plugin.saveResource(fileName, false);
            plugin.getLogger().info("Created default language file: " + fileName);
        }
    }

    /**
     * 加载指定语言文件
     * @param lang 语言代码
     */
    private void loadLanguage(String lang) {
        String fileName = "messages_" + lang + ".yml";
        File langFile = new File(plugin.getDataFolder(), fileName);

        if (langFile.exists()) {
            FileConfiguration config = YamlConfiguration.loadConfiguration(langFile);
            languages.put(lang, config);
        }
    }

    /**
     * 重新加载所有语言文件
     */
    public void reload() {
        languages.clear();
        loadAllLanguages();
    }

    /**
     * 重新加载指定语言文件
     * @param lang 语言代码
     */
    public void reloadLanguage(String lang) {
        loadLanguage(lang);
    }

    /**
     * 获取指定语言的消息
     * @param lang 语言代码
     * @param key 消息键
     * @return 消息内容，如果不存在则返回键名
     */
    public String getMessage(String lang, String key) {
        FileConfiguration config = languages.get(lang);

        if (config == null) {
            // 如果语言不存在，使用默认语言
            config = languages.get(DEFAULT_LANGUAGE);
        }

        if (config == null) {
            return key;
        }

        String message = config.getString(key);
        return message != null ? message : key;
    }

    /**
     * 获取指定语言的消息，并替换占位符
     * @param lang 语言代码
     * @param key 消息键
     * @param placeholders 占位符对
     * @return 替换后的消息
     */
    public String getMessage(String lang, String key, Map<String, String> placeholders) {
        String message = getMessage(lang, key);

        if (placeholders != null) {
            for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                message = message.replace("{" + entry.getKey() + "}", entry.getValue());
            }
        }

        return message;
    }

    /**
     * 根据客户端语言代码获取插件语言代码
     * @param locale 客户端语言代码 (如 zh_CN, en_US)
     * @return 插件语言代码
     */
    public String getPluginLanguage(String locale) {
        if (locale == null || locale.isEmpty()) {
            return DEFAULT_LANGUAGE;
        }

        // 提取语言前缀 (如 zh_CN -> zh)
        String langPrefix = locale.split("_")[0].toLowerCase();

        // 检查是否支持该语言
        for (String supportedLang : SUPPORTED_LANGUAGES) {
            if (supportedLang.equals(langPrefix)) {
                return supportedLang;
            }
        }

        // 默认返回英文
        return DEFAULT_LANGUAGE;
    }

    /**
     * 检查是否支持指定语言
     * @param lang 语言代码
     * @return 支持返回true
     */
    public boolean isLanguageSupported(String lang) {
        return languages.containsKey(lang);
    }

    /**
     * 获取默认语言代码
     * @return 默认语言代码
     */
    public static String getDefaultLanguage() {
        return DEFAULT_LANGUAGE;
    }

    /**
     * 获取支持的语言列表
     * @return 支持的语言代码数组
     */
    public static String[] getSupportedLanguages() {
        return SUPPORTED_LANGUAGES.clone();
    }
}
