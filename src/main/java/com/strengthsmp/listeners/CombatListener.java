package com.strengthsmp.listeners;

import com.strengthsmp.StrengthSMP;
import com.strengthsmp.managers.StrengthManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;

public class CombatListener implements Listener {

    private final StrengthSMP plugin;

    public CombatListener(StrengthSMP plugin) { this.plugin = plugin; }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        StrengthManager sm = plugin.getStrengthManager();
        int lostPerDeath = plugin.getConfig().getInt("strength-lost-on-pvp-death", 1);

        if (killer != null && !killer.equals(victim)) {
            // ── PvP death ────────────────────────────────────────────────────

            // Victim loses strength first
            int victimOld = sm.getStrength(victim);
            sm.modifyStrength(victim, -lostPerDeath);
            int victimNew = sm.getStrength(victim);
            victim.sendMessage(plugin.msg("death-pvp",
                    "{killer}", killer.getName(),
                    "{old}", String.valueOf(victimOld),
                    "{new}", String.valueOf(victimNew)));

            // Anti-farm check
            if (sm.isOnCooldown(killer.getUniqueId(), victim.getUniqueId())
                    && !killer.hasPermission("strengthsmp.bypass.antifarm")) {
                killer.sendMessage(plugin.msg("anti-farm", "{victim}", victim.getName()));
                plugin.getBoardManager().update(victim);
                plugin.getBoardManager().update(killer);
                return;
            }

            int gainPerKill = plugin.getConfig().getInt("strength-per-kill", 1);
            int killerStrength = sm.getStrength(killer);

            if (killerStrength >= sm.maxStrength()) {
                // Killer is already at max — drop a token at victim's death location
                if (plugin.getConfig().getBoolean("overflow-drop", true)) {
                    ItemStack token = sm.createToken(gainPerKill);
                    victim.getWorld().dropItemNaturally(victim.getLocation(), token);
                    killer.sendMessage(plugin.msg("kill-overflow", "{victim}", victim.getName()));
                }
            } else {
                int killerOld = killerStrength;
                sm.modifyStrength(killer, gainPerKill);
                int killerNew = sm.getStrength(killer);
                killer.sendMessage(plugin.msg("kill",
                        "{victim}", victim.getName(),
                        "{old}", String.valueOf(killerOld),
                        "{new}", String.valueOf(killerNew)));
            }

            sm.recordKill(killer.getUniqueId(), victim.getUniqueId());

        } else {
            // ── Environmental death ───────────────────────────────────────────
            if (!plugin.getConfig().getBoolean("env-death.enabled", true)) return;

            int toDrop = plugin.getConfig().getInt("env-death.strength-dropped", 1);
            int victimStrength = sm.getStrength(victim);

            if (victimStrength <= sm.minStrength() || toDrop <= 0) {
                victim.sendMessage(plugin.msg("death-env-none"));
                return;
            }

            int maxCanDrop = victimStrength - sm.minStrength();
            int actualDrop = Math.min(toDrop, maxCanDrop);
            if (actualDrop <= 0) { victim.sendMessage(plugin.msg("death-env-none")); return; }

            sm.modifyStrength(victim, -actualDrop);
            ItemStack tokenDrop = sm.createToken(actualDrop);
            victim.getWorld().dropItemNaturally(victim.getLocation(), tokenDrop);
            victim.sendMessage(plugin.msg("death-env", "{dropped}", String.valueOf(actualDrop)));
        }

        plugin.getBoardManager().update(victim);
        if (killer != null) plugin.getBoardManager().update(killer);
    }
}
