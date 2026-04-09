package com.dungeonprogression.managers;

import com.dungeonprogression.DungeonProgression;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public final class PlayerProfileManager {

    private final DungeonProgression plugin;

    public PlayerProfileManager(final DungeonProgression plugin) {
        this.plugin = plugin;
    }

    public void applyTag(final Player player) {
        final String tag = plugin.getProgressionManager().getActiveTagDisplay(player.getUniqueId());
        if (tag == null || tag.isBlank()) {
            player.setDisplayName(player.getName());
            player.setPlayerListName(player.getName());
            return;
        }

        final String displayName = tag + ChatColor.RESET + " " + player.getName();
        player.setDisplayName(displayName);
        player.setPlayerListName(cut(displayName, 64));
    }

    private String cut(final String input, final int max) {
        if (input.length() <= max) {
            return input;
        }
        return input.substring(0, max);
    }
}
