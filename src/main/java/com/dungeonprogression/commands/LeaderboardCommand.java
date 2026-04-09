package com.dungeonprogression.commands;

import com.dungeonprogression.DungeonProgression;
import com.dungeonprogression.model.DungeonDefinition;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class LeaderboardCommand implements CommandExecutor {

    private final DungeonProgression plugin;

    public LeaderboardCommand(final DungeonProgression plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(final CommandSender sender, final Command command, final String label, final String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        if (args.length < 1) {
            player.sendMessage(ChatColor.RED + "Usage: /leaderboard <dungeon_id>");
            player.sendMessage(ChatColor.GRAY + "Try: /dungeon list");
            return true;
        }

        final String dungeonId = args[0].toLowerCase();
        final DungeonDefinition definition = plugin.getDungeonManager().getDungeon(dungeonId);
        if (definition == null) {
            player.sendMessage(ChatColor.RED + "Unknown dungeon id: " + dungeonId);
            return true;
        }

        final String output = plugin.getLeaderboardManager().getLeaderboardDisplay(dungeonId, definition.getName());
        for (String line : output.split("\n")) {
            player.sendMessage(line);
        }
        return true;
    }
}
