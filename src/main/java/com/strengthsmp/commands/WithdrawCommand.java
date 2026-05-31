package com.strengthsmp.commands;

import com.strengthsmp.StrengthSMP;
import com.strengthsmp.managers.StrengthManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public class WithdrawCommand implements CommandExecutor {

    private final StrengthSMP plugin;

    public WithdrawCommand(StrengthSMP plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Players only — no console, no targeting other players
        if (!(sender instanceof Player player)) {
            sender.sendMessage(StrengthSMP.color("&cOnly players can use /withdraw."));
            return true;
        }
        if (!player.hasPermission("strengthsmp.use")) {
            player.sendMessage(plugin.msg("no-permission"));
            return true;
        }
        if (args.length < 2 || !args[0].equalsIgnoreCase("strength")) {
            player.sendMessage(plugin.msg("withdraw-usage"));
            return true;
        }
        int amount;
        try { amount = Integer.parseInt(args[1]); }
        catch (NumberFormatException e) { player.sendMessage(plugin.msg("withdraw-usage")); return true; }

        if (amount < 1) { player.sendMessage(plugin.msg("withdraw-min")); return true; }

        StrengthManager sm = plugin.getStrengthManager();
        int current = sm.getStrength(player);
        int min = sm.minStrength();
        int maxWithdrawable = current - min;

        if (amount > maxWithdrawable) {
            player.sendMessage(plugin.msg("withdraw-too-much", "{amount}", String.valueOf(amount)));
            return true;
        }

        int old = current;
        sm.modifyStrength(player, -amount);
        int newStr = sm.getStrength(player);

        // Give tokens — if inventory full, drop at feet
        ItemStack tokens = sm.createToken(amount);
        Map<Integer, ItemStack> leftover = player.getInventory().addItem(tokens);
        for (ItemStack item : leftover.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), item);
        }

        player.sendMessage(plugin.msg("withdraw-done",
                "{amount}", String.valueOf(amount),
                "{old}", String.valueOf(old),
                "{new}", String.valueOf(newStr)));
        plugin.getBoardManager().update(player);
        return true;
    }
}
