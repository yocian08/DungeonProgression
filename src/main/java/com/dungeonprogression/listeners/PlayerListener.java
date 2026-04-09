package com.dungeonprogression.listeners;

import com.dungeonprogression.DungeonProgression;
import com.dungeonprogression.model.DungeonDefinition;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class PlayerListener implements Listener {

    private final DungeonProgression plugin;

    public PlayerListener(final DungeonProgression plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(final PlayerJoinEvent event) {
        final Player player = event.getPlayer();
        plugin.getProgressionManager().getPlayerData(player.getUniqueId());
        plugin.getProgressionManager().applyPlayerStats(player);
        plugin.getPlayerProfileManager().applyTag(player);
        plugin.getDungeonManager().syncIsolationForJoiningPlayer(player);
        plugin.getDisplayManager().refreshPlayerDisplay(player);

        final int level = plugin.getProgressionManager().getPlayerLevel(player.getUniqueId());
        final DungeonDefinition bestUnlocked = plugin.getDungeonManager().getBestUnlockedDungeon(level);
        final DungeonDefinition nextLocked = plugin.getDungeonManager().getNextLockedDungeon(level);

        if (plugin.getConfig().getBoolean("messages.join-welcome", true)) {
            player.sendMessage(ChatColor.AQUA + "========== WELCOME ==========");
            player.sendMessage(ChatColor.GREEN + "Solo visual dungeon mode is active.");
            if (bestUnlocked != null) {
                player.sendMessage(ChatColor.YELLOW + "Best unlocked: " + ChatColor.GOLD + bestUnlocked.getName()
                        + ChatColor.GRAY + " (Tier " + bestUnlocked.getTier() + ")");
            }
            if (nextLocked != null) {
                player.sendMessage(ChatColor.YELLOW + "Next unlock: " + ChatColor.GOLD + nextLocked.getName()
                        + ChatColor.GRAY + " at level " + nextLocked.getMinimumLevel());
            }
            player.sendMessage(ChatColor.LIGHT_PURPLE + "Use /dungeon for GUI, /shop for upgrades, /battlepass for missions.");
            player.sendMessage(ChatColor.AQUA + "=============================");
        }
    }

    @EventHandler
    public void onPlayerQuit(final PlayerQuitEvent event) {
        final Player player = event.getPlayer();
        plugin.getDungeonManager().endDungeon(player.getUniqueId(), false);
        plugin.getProgressionManager().saveAllPlayerData();
    }
}
