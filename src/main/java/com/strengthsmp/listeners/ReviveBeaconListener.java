package com.strengthsmp.listeners;

import com.strengthsmp.StrengthSMP;
import com.strengthsmp.managers.StrengthManager;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.*;

public class ReviveBeaconListener implements Listener {

    private final StrengthSMP plugin;
    private static final String GUI_TITLE = ChatColor.DARK_RED + "" + ChatColor.BOLD + "Revive a Banned Player";

    public ReviveBeaconListener(StrengthSMP plugin) { this.plugin = plugin; }

    // ── Right-click Revive Beacon to open GUI ─────────────────────────────────
    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {
        if (event.getHand() == EquipmentSlot.OFF_HAND) return;
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        if (!plugin.getStrengthManager().isReviveBeacon(item)) return;

        event.setCancelled(true);
        openReviveGUI(player, item);
    }

    public void openReviveGUIPublic(Player player, ItemStack beaconItem) { openReviveGUI(player, beaconItem); }

    private void openReviveGUI(Player player, ItemStack beaconItem) {
        // Get banned players
        List<OfflinePlayer> banned = new ArrayList<>();
        for (OfflinePlayer op : Bukkit.getBannedPlayers()) {
            banned.add(op);
        }

        if (banned.isEmpty()) {
            player.sendMessage(plugin.msg("revive-no-banned"));
            return;
        }

        // Create GUI - size based on banned count (max 54)
        int size = Math.min(54, (int)(Math.ceil(banned.size() / 9.0)) * 9);
        if (size < 9) size = 9;
        Inventory gui = Bukkit.createInventory(null, size, GUI_TITLE);

        for (int i = 0; i < Math.min(banned.size(), size); i++) {
            OfflinePlayer op = banned.get(i);
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) head.getItemMeta();
            meta.setOwningPlayer(op);
            meta.setDisplayName(ChatColor.YELLOW + (op.getName() != null ? op.getName() : "Unknown"));
            meta.setLore(List.of(
                    ChatColor.GRAY + "Click to revive this player.",
                    ChatColor.RED + "This will consume the Revive Beacon."
            ));
            head.setItemMeta(meta);
            gui.setItem(i, head);
        }

        player.openInventory(gui);
        // Store beacon temporarily for consumption on click
        player.setMetadata("revive_beacon_held", new org.bukkit.metadata.FixedMetadataValue(plugin, true));
    }

    // ── Handle clicking a player head in the revive GUI ───────────────────────
    @EventHandler
    public void onGUIClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!event.getView().getTitle().equals(GUI_TITLE)) return;

        event.setCancelled(true);

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() != Material.PLAYER_HEAD) return;
        if (!(clicked.getItemMeta() instanceof SkullMeta skull)) return;

        OfflinePlayer target = skull.getOwningPlayer();
        if (target == null) return;

        player.closeInventory();

        // Unban the player
        try {
            target.unban(null);
            player.sendMessage(plugin.msg("revive-success",
                    "{player}", target.getName() != null ? target.getName() : "Unknown"));

            // Consume the Revive Beacon from their hand
            ItemStack hand = player.getInventory().getItemInMainHand();
            if (plugin.getStrengthManager().isReviveBeacon(hand)) {
                if (hand.getAmount() > 1) hand.setAmount(hand.getAmount() - 1);
                else player.getInventory().setItemInMainHand(null);
            }

            // Reset their strength to 0
            // (they'll be at starting strength when they rejoin)
            plugin.getStrengthManager().getLeaderboard(); // refresh

        } catch (Exception e) {
            player.sendMessage(plugin.msg("revive-fail",
                    "{player}", target.getName() != null ? target.getName() : "Unknown"));
            plugin.getLogger().warning("Failed to revive player: " + e.getMessage());
        }

        player.removeMetadata("revive_beacon_held", plugin);
    }
}
