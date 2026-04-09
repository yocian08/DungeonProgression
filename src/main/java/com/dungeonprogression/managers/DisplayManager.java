package com.dungeonprogression.managers;

import com.dungeonprogression.DungeonProgression;
import java.util.List;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;

public final class DisplayManager {

    private final DungeonProgression plugin;

    private BukkitTask displayTask;
    private BukkitTask broadcastTask;

    private int scoreboardFrame;
    private int tabFrame;
    private int broadcastIndex;

    public DisplayManager(final DungeonProgression plugin) {
        this.plugin = plugin;
    }

    public void start() {
        final int updateTicks = Math.max(5, plugin.getConfig().getInt("display.update-ticks", 20));
        displayTask = Bukkit.getScheduler().runTaskTimer(plugin, this::updateAllDisplays, 20L, updateTicks);

        final int intervalSeconds = Math.max(10, plugin.getConfig().getInt("broadcast.interval-seconds", 90));
        broadcastTask = Bukkit.getScheduler().runTaskTimer(
                plugin,
                this::broadcastNextMessage,
                Math.max(40L, intervalSeconds * 20L),
                intervalSeconds * 20L);
    }

    public void stop() {
        if (displayTask != null) {
            displayTask.cancel();
            displayTask = null;
        }
        if (broadcastTask != null) {
            broadcastTask.cancel();
            broadcastTask = null;
        }
    }

    public void refreshPlayerDisplay(final Player player) {
        updateScoreboard(player);
        updateTab(player);
    }

    private void updateAllDisplays() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            updateScoreboard(player);
            updateTab(player);
        }
    }

    private void updateScoreboard(final Player player) {
        if (!plugin.getConfig().getBoolean("display.scoreboard.enabled", true)) {
            return;
        }

        final List<String> titleFrames = plugin.getConfig().getStringList("display.scoreboard.title-frames");
        final List<String> rawLines = plugin.getConfig().getStringList("display.scoreboard.lines");
        if (titleFrames.isEmpty() || rawLines.isEmpty()) {
            return;
        }

        final String titleRaw = titleFrames.get(scoreboardFrame % titleFrames.size());
        scoreboardFrame++;

        final ScoreboardManager manager = Bukkit.getScoreboardManager();
        if (manager == null) {
            return;
        }

        final Scoreboard scoreboard = manager.getNewScoreboard();
        final String title = cut(plugin.getHookManager().applyPlaceholders(player, titleRaw), 32);
        final Objective objective = scoreboard.registerNewObjective("dp", "dummy", title);
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        int score = rawLines.size();
        for (int i = 0; i < rawLines.size(); i++) {
            final String parsed = plugin.getHookManager().applyPlaceholders(player, rawLines.get(i));
            objective.getScore(uniqueLine(cut(parsed, 40), i)).setScore(score--);
        }

        player.setScoreboard(scoreboard);
    }

    private void updateTab(final Player player) {
        if (!plugin.getConfig().getBoolean("display.tab.enabled", true)) {
            return;
        }

        final List<String> headerFrames = plugin.getConfig().getStringList("display.tab.header-frames");
        final List<String> footerFrames = plugin.getConfig().getStringList("display.tab.footer-frames");
        if (headerFrames.isEmpty() || footerFrames.isEmpty()) {
            return;
        }

        final String header = plugin.getHookManager()
                .applyPlaceholders(player, headerFrames.get(tabFrame % headerFrames.size()));
        final String footer = plugin.getHookManager()
                .applyPlaceholders(player, footerFrames.get(tabFrame % footerFrames.size()));
        tabFrame++;

        player.sendPlayerListHeaderAndFooter(Component.text(header), Component.text(footer));
    }

    private void broadcastNextMessage() {
        if (!plugin.getConfig().getBoolean("broadcast.enabled", true)) {
            return;
        }

        final List<String> messages = plugin.getConfig().getStringList("broadcast.messages");
        if (messages.isEmpty()) {
            return;
        }

        final String raw = messages.get(broadcastIndex % messages.size());
        broadcastIndex++;

        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendMessage(plugin.getHookManager().applyPlaceholders(player, raw));
        }
    }

    private String uniqueLine(final String line, final int index) {
        final String suffix = ChatColor.values()[index % ChatColor.values().length].toString();
        return cut(line + suffix, 40);
    }

    private String cut(final String text, final int max) {
        if (text.length() <= max) {
            return text;
        }
        return text.substring(0, max);
    }
}
