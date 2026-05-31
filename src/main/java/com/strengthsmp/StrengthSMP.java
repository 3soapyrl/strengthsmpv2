package com.strengthsmp;

import com.strengthsmp.commands.*;
import com.strengthsmp.listeners.*;
import com.strengthsmp.managers.ScoreboardManager;
import com.strengthsmp.managers.StrengthManager;
import org.bukkit.ChatColor;
import org.bukkit.plugin.java.JavaPlugin;

public final class StrengthSMP extends JavaPlugin {

    private static StrengthSMP instance;
    private StrengthManager strengthManager;
    private ScoreboardManager scoreboardManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        this.strengthManager = new StrengthManager(this);
        this.scoreboardManager = new ScoreboardManager(this);

        // Listeners
        getServer().getPluginManager().registerEvents(new CombatListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(this), this);
        getServer().getPluginManager().registerEvents(new TokenListener(this), this);
        getServer().getPluginManager().registerEvents(new RestrictionListener(this), this);
        getServer().getPluginManager().registerEvents(new ReviveBeaconListener(this), this);

        // Commands
        getCommand("strength").setExecutor(new StrengthCommand(this));
        getCommand("setstrength").setExecutor(new SetStrengthCommand(this));
        getCommand("strengthreload").setExecutor(new StrengthReloadCommand(this));
        getCommand("strengthtop").setExecutor(new StrengthTopCommand(this));
        getCommand("withdraw").setExecutor(new WithdrawCommand(this));
        getCommand("revive").setExecutor(new ReviveCommand(this));

        // Register revive beacon recipe
        strengthManager.registerReviveBeaconRecipe();

        // Scoreboard ticker
        if (getConfig().getBoolean("scoreboard.enabled", true)) {
            int ticks = getConfig().getInt("scoreboard.update-ticks", 20);
            getServer().getScheduler().runTaskTimer(this, scoreboardManager::updateAll, ticks, ticks);
        }

        getLogger().info("StrengthSMP v2 enabled for Paper 26.1.2!");
    }

    @Override
    public void onDisable() {
        if (strengthManager != null) strengthManager.saveAll();
        getLogger().info("StrengthSMP disabled. Data saved.");
    }

    public static StrengthSMP getInstance() { return instance; }
    public StrengthManager getStrengthManager() { return strengthManager; }
    public ScoreboardManager getBoardManager() { return scoreboardManager; }

    @SuppressWarnings("deprecation")
    public static String color(String s) {
        return ChatColor.translateAlternateColorCodes('&', s);
    }

    public String msg(String key, String... replacements) {
        String prefix = color(getConfig().getString("messages.prefix", "&8[&cStrengthSMP&8] &r"));
        String raw = getConfig().getString("messages." + key, "&cMissing: " + key);
        String text = color(raw);
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            text = text.replace(replacements[i], replacements[i + 1]);
        }
        return prefix + text;
    }
}
