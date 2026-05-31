package com.strengthsmp.listeners;

import com.strengthsmp.StrengthSMP;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerJoinListener implements Listener {

    private final StrengthSMP plugin;

    public PlayerJoinListener(StrengthSMP plugin) { this.plugin = plugin; }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        plugin.getStrengthManager().initPlayer(player);
        plugin.getServer().getScheduler().runTaskLater(plugin,
                () -> plugin.getBoardManager().update(player), 5L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getStrengthManager().saveAll();
        plugin.getBoardManager().remove(event.getPlayer());
    }
}
