package com.strengthsmp.commands;

import com.strengthsmp.StrengthSMP;
import com.strengthsmp.listeners.ReviveBeaconListener;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ReviveCommand implements CommandExecutor {

    private final StrengthSMP plugin;

    public ReviveCommand(StrengthSMP plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(StrengthSMP.color("&cOnly players can use /revive."));
            return true;
        }
        if (!player.hasPermission("strengthsmp.use")) {
            player.sendMessage(plugin.msg("no-permission"));
            return true;
        }
        // Must be holding a Revive Beacon
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (!plugin.getStrengthManager().isReviveBeacon(hand)) {
            player.sendMessage(StrengthSMP.color("&cYou must be holding a &bRevive Beacon&c to use this command!"));
            return true;
        }
        // Simulate right-click by firing the GUI open through the listener
        // The ReviveBeaconListener handles GUI open on right-click;
        // for the /revive command we directly open the GUI here.
        player.performCommand(""); // no-op
        // Delegate to ReviveBeaconListener logic by firing interact event is complex,
        // so we open the GUI directly:
        new ReviveBeaconListener(plugin).openReviveGUIPublic(player, hand);
        return true;
    }
}
