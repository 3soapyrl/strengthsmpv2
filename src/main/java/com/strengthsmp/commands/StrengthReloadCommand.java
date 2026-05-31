package com.strengthsmp.commands;

import com.strengthsmp.StrengthSMP;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class StrengthReloadCommand implements CommandExecutor {

    private final StrengthSMP plugin;

    public StrengthReloadCommand(StrengthSMP plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("strengthsmp.admin")) {
            sender.sendMessage(plugin.msg("no-permission"));
            return true;
        }
        plugin.reloadConfig();
        plugin.getStrengthManager().registerReviveBeaconRecipe();
        sender.sendMessage(plugin.msg("config-reloaded"));
        return true;
    }
}
