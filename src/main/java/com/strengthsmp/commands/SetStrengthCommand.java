package com.strengthsmp.commands;

import com.strengthsmp.StrengthSMP;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SetStrengthCommand implements CommandExecutor {

    private final StrengthSMP plugin;

    public SetStrengthCommand(StrengthSMP plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("strengthsmp.admin")) {
            sender.sendMessage(plugin.msg("no-permission"));
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(StrengthSMP.color("&cUsage: /setstrength <player> <amount>"));
            return true;
        }
        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) { sender.sendMessage(plugin.msg("player-not-found")); return true; }
        int amount;
        try { amount = Integer.parseInt(args[1]); }
        catch (NumberFormatException e) { sender.sendMessage(StrengthSMP.color("&cInvalid number.")); return true; }
        plugin.getStrengthManager().setStrength(target, amount);
        sender.sendMessage(plugin.msg("strength-set", "{player}", target.getName(), "{amount}", String.valueOf(amount)));
        return true;
    }
}
