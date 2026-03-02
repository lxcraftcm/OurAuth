package com.ourauth.plugin.listener;

import com.ourauth.plugin.OurAuthPlugin;
import org.bukkit.event.Listener;

/**
 * 监听器基类
 * 简化监听器开发的抽象类
 */
public abstract class BaseListener implements Listener {

    /** 插件实例 */
    protected final OurAuthPlugin plugin;

    /**
     * 构造函数
     * @param plugin 插件实例
     */
    public BaseListener(OurAuthPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * 获取插件实例
     * @return 插件实例
     */
    public OurAuthPlugin getPlugin() {
        return plugin;
    }
}
