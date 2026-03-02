package com.ourauth.plugin.listener;

import org.bukkit.event.Listener;
import com.ourauth.plugin.OurAuthPlugin;

public abstract class BaseListener implements Listener {

    protected final OurAuthPlugin plugin;

    public BaseListener(OurAuthPlugin plugin) {
        this.plugin = plugin;
    }

    public OurAuthPlugin getPlugin() {
        return plugin;
    }
}
