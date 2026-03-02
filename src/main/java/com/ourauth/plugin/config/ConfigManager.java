package com.ourauth.plugin.config;

import com.ourauth.plugin.OurAuthPlugin;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;

/**
 * 配置文件管理器
 * 用于管理自定义的 YAML 配置文件
 */
public class ConfigManager {

    /** 插件实例 */
    private final OurAuthPlugin plugin;

    /** 配置文件对象 */
    private FileConfiguration config;

    /** 配置文件 */
    private File configFile;

    /**
     * 构造函数
     * @param plugin 插件实例
     * @param fileName 配置文件名
     */
    public ConfigManager(OurAuthPlugin plugin, String fileName) {
        this.plugin = plugin;
        this.configFile = new File(plugin.getDataFolder(), fileName);

        // 如果配置文件不存在，从插件资源中复制
        if (!configFile.exists()) {
            plugin.saveResource(fileName, false);
        }

        // 加载配置文件
        this.config = YamlConfiguration.loadConfiguration(configFile);
    }

    /**
     * 获取配置文件对象
     * @return 配置文件对象
     */
    public FileConfiguration getConfig() {
        return config;
    }

    /**
     * 保存配置文件
     */
    public void saveConfig() {
        try {
            config.save(configFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 重新加载配置文件
     */
    public void reloadConfig() {
        config = YamlConfiguration.loadConfiguration(configFile);
    }
}
