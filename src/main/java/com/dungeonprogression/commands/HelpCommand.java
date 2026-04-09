package com.dungeonprogression.commands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class HelpCommand implements CommandExecutor {

    @Override
    public boolean onCommand(final CommandSender sender, final Command command, final String label, final String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        player.sendMessage(ChatColor.AQUA + "=========== DUNGEON HELP ===========");
        player.sendMessage(ChatColor.YELLOW + "/dungeon list" + ChatColor.GRAY + " - List dungeon tiers");
        player.sendMessage(ChatColor.YELLOW + "/dungeon info <id>" + ChatColor.GRAY + " - View details");
        player.sendMessage(ChatColor.YELLOW + "/dungeon start <id>" + ChatColor.GRAY + " - Start a run");
        player.sendMessage(ChatColor.YELLOW + "/dungeon tasks" + ChatColor.GRAY + " - Show run objective progress");
        player.sendMessage(ChatColor.YELLOW + "/dungeon autochain" + ChatColor.GRAY + " - Non-stop dungeon grinding");
        player.sendMessage(ChatColor.YELLOW + "/dungeon shop" + ChatColor.GRAY + " - Open the full shop");
        player.sendMessage(ChatColor.YELLOW + "/dungeon battlepass" + ChatColor.GRAY + " - Open battlepass");
        player.sendMessage(ChatColor.YELLOW + "/dungeon leave" + ChatColor.GRAY + " - Exit active run");
        player.sendMessage(ChatColor.YELLOW + "/progression" + ChatColor.GRAY + " - View level and stats");
        player.sendMessage(ChatColor.YELLOW + "/shop" + ChatColor.GRAY + " - Open shop menu");
        player.sendMessage(ChatColor.YELLOW + "/battlepass" + ChatColor.GRAY + " - Open battlepass menu");
        player.sendMessage(ChatColor.YELLOW + "/leaderboard <id>" + ChatColor.GRAY + " - Fastest clear times");
        player.sendMessage(ChatColor.AQUA + "====================================");
        return true;
    }
}
