package com.strengthsmp.listeners;

import com.strengthsmp.StrengthSMP;
import com.strengthsmp.managers.StrengthManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.inventory.*;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;

import java.util.Arrays;
import java.util.Set;

public class RestrictionListener implements Listener {

    private final StrengthSMP plugin;

    // Container types where tokens cannot be stored
    private static final Set<InventoryType> BLOCKED_CONTAINERS = Set.of(
            InventoryType.CHEST,
            InventoryType.BARREL,
            InventoryType.ENDER_CHEST,
            InventoryType.DROPPER,
            InventoryType.DISPENSER,
            InventoryType.SHULKER_BOX,
            InventoryType.HOPPER
    );

    public RestrictionListener(StrengthSMP plugin) { this.plugin = plugin; }

    // ── Block placing End Crystals ────────────────────────────────────────────
    @EventHandler(priority = EventPriority.HIGH)
    public void onPlaceCrystal(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        ItemStack item = event.getItem();
        if (item == null) return;
        if (item.getType() == Material.END_CRYSTAL) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(plugin.msg("crystal-blocked"));
        }
        // Block Respawn Anchor placement
        if (item.getType() == Material.RESPAWN_ANCHOR) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(plugin.msg("anchor-blocked"));
        }
    }

    // ── Block End Crystal explosions (combat use) ─────────────────────────────
    @EventHandler(priority = EventPriority.HIGH)
    public void onCrystalExplode(EntityExplodeEvent event) {
        if (event.getEntity() instanceof EnderCrystal) {
            event.setCancelled(true);
        }
    }

    // ── Block End Crystal damage ──────────────────────────────────────────────
    @EventHandler(priority = EventPriority.HIGH)
    public void onCrystalDamage(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof EnderCrystal) {
            event.setCancelled(true);
        }
    }

    // ── Block crafting Strength II potions ────────────────────────────────────
    @EventHandler(priority = EventPriority.HIGH)
    public void onCraft(CraftItemEvent event) {
        ItemStack result = event.getRecipe().getResult();
        if (isStrength2Potion(result)) {
            event.setCancelled(true);
            if (event.getWhoClicked() instanceof Player player) {
                player.sendMessage(plugin.msg("strength2-blocked"));
            }
        }
    }

    // ── Block consuming Strength II potions ──────────────────────────────────
    @EventHandler(priority = EventPriority.HIGH)
    public void onConsume(PlayerItemConsumeEvent event) {
        if (isStrength2Potion(event.getItem())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(plugin.msg("strength2-blocked"));
        }
    }

    // ── Block storing tokens in containers ───────────────────────────────────
    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        StrengthManager sm = plugin.getStrengthManager();

        ItemStack cursor = event.getCursor();
        ItemStack current = event.getCurrentItem();

        InventoryType topType = event.getView().getTopInventory().getType();

        // If the top inventory is a blocked container type
        if (BLOCKED_CONTAINERS.contains(topType)) {
            // Block placing token INTO the container
            if (sm.isToken(cursor) && event.getClickedInventory() == event.getView().getTopInventory()) {
                event.setCancelled(true);
                player.sendMessage(plugin.msg("token-blocked"));
                return;
            }
            // Block shift-clicking a token from player inventory into container
            if (sm.isToken(current) && event.isShiftClick()
                    && event.getClickedInventory() == event.getView().getBottomInventory()) {
                event.setCancelled(true);
                player.sendMessage(plugin.msg("token-blocked"));
                return;
            }
        }

        // ── Totem limit: block picking up a 4th totem ──────────────────────
        if (current != null && current.getType() == Material.TOTEM_OF_UNDYING) return; // removing is fine
        if (cursor != null && cursor.getType() == Material.TOTEM_OF_UNDYING) {
            // Count totems already in player inventory (not ender chest)
            int count = countTotems(player);
            if (count >= plugin.getConfig().getInt("totem-limit", 3)) {
                event.setCancelled(true);
                player.sendMessage(plugin.msg("totem-limit"));
            }
        }
    }

    // ── Totem limit: block picking up totems from ground ─────────────────────
    @EventHandler(priority = EventPriority.HIGH)
    public void onPickup(org.bukkit.event.entity.EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (event.getItem().getItemStack().getType() != Material.TOTEM_OF_UNDYING) return;
        int count = countTotems(player);
        if (count >= plugin.getConfig().getInt("totem-limit", 3)) {
            event.setCancelled(true);
            player.sendMessage(plugin.msg("totem-limit"));
        }
    }

    // ── Helper: count totems in player's main inventory + hotbar + offhand ───
    private int countTotems(Player player) {
        int count = 0;
        PlayerInventory inv = player.getInventory();
        // Main inventory + hotbar
        for (ItemStack item : inv.getContents()) {
            if (item != null && item.getType() == Material.TOTEM_OF_UNDYING) {
                count += item.getAmount();
            }
        }
        // Offhand
        if (inv.getItemInOffHand().getType() == Material.TOTEM_OF_UNDYING) {
            count += inv.getItemInOffHand().getAmount();
        }
        return count;
    }

    // ── Helper: check if a potion is Strength II ──────────────────────────────
    private boolean isStrength2Potion(ItemStack item) {
        if (item == null) return false;
        if (item.getType() != Material.POTION
                && item.getType() != Material.SPLASH_POTION
                && item.getType() != Material.LINGERING_POTION) return false;
        if (!(item.getItemMeta() instanceof org.bukkit.inventory.meta.PotionMeta meta)) return false;
        // Check base potion type
        PotionType base = meta.getBasePotionType();
        if (base != null && (base.name().contains("STRONG_STRENGTH") || base.name().contains("STRENGTH"))) {
            // Check for level 2 via effects
            for (PotionEffect effect : meta.getCustomEffects()) {
                if (effect.getType().equals(PotionEffectType.STRENGTH) && effect.getAmplifier() >= 1) {
                    return true;
                }
            }
            // Check base type name for strength 2
            if (base.name().contains("STRONG")) return true;
        }
        return false;
    }
}
