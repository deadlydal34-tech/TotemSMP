package me.totemsmp;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class TotemSMP extends JavaPlugin {

    private TotemManager manager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        manager = new TotemManager(this);
        getServer().getPluginManager().registerEvents(new TotemListener(this, manager), this);
        getCommand("totem").setExecutor(new TotemCommand(manager));

        // Har second check: jiska totem hai uske paas hi rahe
        Bukkit.getScheduler().runTaskTimer(this,
                () -> Bukkit.getOnlinePlayers().forEach(manager::sync), 20L, 20L);
    }

    @Override
    public void onDisable() {
        if (manager != null) manager.save();
    }
}
