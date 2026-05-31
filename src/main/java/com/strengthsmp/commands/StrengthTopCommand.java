package com.strengthsmp.commands;

import com.strengthsmp.StrengthSMP;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class StrengthTopCommand implements CommandExecutor {

    private final StrengthSMP plugin;

    public StrengthTopCommand(StrengthSMP plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("strengthsmp.use")) {
            sender.sendMessage(plugin.msg("no-permission"));
            return true;
        }
        List<Map.Entry<UUID, Integer>> lb = plugin.getStrengthManager().getLeaderboard();
        sender.sendMessage(StrengthSMP.color(plugin.getConfig().getString("messages.top-header")));
        if (lb.isEmpty()) {
            sender.sendMessage(StrengthSMP.color("&7No data yet."));
        } else {
            int limit = Math.min(10, lb.size());
            for (int i = 0; i < limit; i++) {
                Map.Entry<UUID, Integer> entry = lb.get(i);
                @SuppressWarnings("deprecation")
                String name = Bukkit.getOfflinePlayer(entry.getKey()).getName();
                if (name == null) name = entry.getKey().toString().substring(0, 8);
                sender.sendMessage(StrengthSMP.color(
                        plugin.getConfig().getString("messages.top-entry", " {rank}. {player} — {strength}")
                                .replace("{rank}", String.valueOf(i + 1))
                                .replace("{player}", name)
                                .replace("{strength}", String.valueOf(entry.getValue()))));
            }
        }
        sender.sendMessage(StrengthSMP.color(plugin.getConfig().getString("messages.top-footer")));
        return true;
    }
}
