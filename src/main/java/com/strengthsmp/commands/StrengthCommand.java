package com.strengthsmp.commands;

import com.strengthsmp.StrengthSMP;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class StrengthCommand implements CommandExecutor {

    private final StrengthSMP plugin;

    public StrengthCommand(StrengthSMP plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("strengthsmp.use")) {
            sender.sendMessage(plugin.msg("no-permission"));
            return true;
        }
        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(StrengthSMP.color("&cConsole must specify a player."));
                return true;
            }
            int strength = plugin.getStrengthManager().getStrength(player);
            sender.sendMessage(StrengthSMP.color("&7Your strength: &c" + strength
                    + " &8(max: &a" + plugin.getStrengthManager().maxStrength()
                    + "&8, min: &c" + plugin.getStrengthManager().minStrength() + "&8)"));
        } else {
            @SuppressWarnings("deprecation")
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
            if (target.getName() == null) { sender.sendMessage(plugin.msg("player-not-found")); return true; }
            int strength = plugin.getStrengthManager().getStrength(target.getUniqueId());
            sender.sendMessage(StrengthSMP.color("&e" + target.getName() + "&7's strength: &c" + strength));
        }
        return true;
    }
}
