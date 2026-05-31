package com.strengthsmp.managers;

import com.strengthsmp.StrengthSMP;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@SuppressWarnings("deprecation")
public class ScoreboardManager {

    private final StrengthSMP plugin;
    private final Map<UUID, Scoreboard> boards = new HashMap<>();

    public ScoreboardManager(StrengthSMP plugin) { this.plugin = plugin; }

    public void updateAll() {
        for (Player p : Bukkit.getOnlinePlayers()) update(p);
    }

    public void update(Player player) {
        Scoreboard board = boards.computeIfAbsent(player.getUniqueId(),
                k -> Bukkit.getScoreboardManager().getNewScoreboard());

        String title = StrengthSMP.color(plugin.getConfig().getString("scoreboard.title", "&c&lStrength SMP"));
        Objective obj = board.getObjective("strengthsmp");
        if (obj == null) {
            obj = board.registerNewObjective("strengthsmp", Criteria.DUMMY, title);
            obj.setDisplaySlot(DisplaySlot.SIDEBAR);
        }
        obj.setDisplayName(title);

        for (String entry : board.getEntries()) board.resetScores(entry);

        StrengthManager sm = plugin.getStrengthManager();
        int strength = sm.getStrength(player);
        String strColor = strength > 0 ? ChatColor.GREEN.toString()
                : strength < 0 ? ChatColor.RED.toString() : ChatColor.YELLOW.toString();

        set(obj, ChatColor.WHITE + "─────────────", 10);
        set(obj, ChatColor.GRAY + "Strength: " + strColor + strength, 9);
        set(obj, ChatColor.GRAY + "Max: " + ChatColor.GOLD + sm.maxStrength()
                + "  Min: " + ChatColor.RED + sm.minStrength(), 8);
        set(obj, ChatColor.WHITE + "─────────────", 7);

        var lb = sm.getLeaderboard();
        int rank = 1;
        for (var entry : lb) {
            if (rank > 3) break;
            String name = Bukkit.getOfflinePlayer(entry.getKey()).getName();
            if (name == null) name = "Unknown";
            String color = rank == 1 ? ChatColor.GOLD.toString()
                    : rank == 2 ? ChatColor.GRAY.toString() : ChatColor.DARK_RED.toString();
            set(obj, color + rank + ". " + ChatColor.WHITE + name + " " + ChatColor.RED + entry.getValue(), 6 - rank);
            rank++;
        }
        player.setScoreboard(board);
    }

    private void set(Objective obj, String entry, int score) {
        obj.getScore(entry).setScore(score);
    }

    public void remove(Player player) { boards.remove(player.getUniqueId()); }
}
