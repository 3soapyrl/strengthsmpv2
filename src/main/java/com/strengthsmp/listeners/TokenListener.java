package com.strengthsmp.listeners;

import com.strengthsmp.StrengthSMP;
import com.strengthsmp.managers.StrengthManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class TokenListener implements Listener {

    private final StrengthSMP plugin;

    public TokenListener(StrengthSMP plugin) { this.plugin = plugin; }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {
        if (event.getHand() == EquipmentSlot.OFF_HAND) return;

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        StrengthManager sm = plugin.getStrengthManager();

        // Handle Revive Beacon right-click separately (handled in ReviveBeaconListener)
        if (sm.isReviveBeacon(item)) return;
        if (!sm.isToken(item)) return;

        event.setCancelled(true);

        int current = sm.getStrength(player);
        if (current >= sm.maxStrength()) {
            player.sendMessage(plugin.msg("token-at-max"));
            return;
        }

        if (item.getAmount() > 1) item.setAmount(item.getAmount() - 1);
        else player.getInventory().setItemInMainHand(null);

        int old = current;
        sm.modifyStrength(player, plugin.getConfig().getInt("strength-token.strength-per-token", 1));
        int newStr = sm.getStrength(player);

        player.sendMessage(plugin.msg("token-used",
                "{old}", String.valueOf(old),
                "{new}", String.valueOf(newStr)));
        plugin.getBoardManager().update(player);
    }
}
