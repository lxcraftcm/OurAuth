package com.ourauth.plugin;

import org.bukkit.plugin.java.JavaPlugin;

public class OurAuthPlugin extends JavaPlugin {

    private static OurAuthPlugin instance;

    @Override
    public void onEnable() {
        instance = this;

        // Load configuration
        saveDefaultConfig();

        // Register commands
        registerCommands();

        // Register event listeners
        registerListeners();

        getLogger().info(getName() + " has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info(getName() + " has been disabled!");
    }

    private void registerCommands() {
    }

    private void registerListeners() {
    }

    public static OurAuthPlugin getInstance() {
        return instance;
    }
}
