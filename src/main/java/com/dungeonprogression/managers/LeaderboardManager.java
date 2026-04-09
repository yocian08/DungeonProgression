package com.dungeonprogression.managers;

import com.dungeonprogression.DungeonProgression;
import com.dungeonprogression.model.LeaderboardEntry;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;

public final class LeaderboardManager {

    private static final int MAX_ENTRIES = 10;

    private final DungeonProgression plugin;
    private final File leaderboardFile;
    private final Map<String, List<LeaderboardEntry>> leaderboards = new HashMap<>();

    public LeaderboardManager(final DungeonProgression plugin) {
        this.plugin = plugin;
        if (!plugin.getDataFolder().exists()) {
            //noinspection ResultOfMethodCallIgnored
            plugin.getDataFolder().mkdirs();
        }
        this.leaderboardFile = new File(plugin.getDataFolder(), "leaderboard.yml");
        loadLeaderboard();
    }

    public void recordDungeonCompletion(
            final UUID playerId,
            final String playerName,
            final String dungeonId,
            final long completionTimeMs) {
        final List<LeaderboardEntry> entries = leaderboards.computeIfAbsent(dungeonId, key -> new ArrayList<>());

        // Keep the player's best time only.
        entries.removeIf(entry -> entry.getPlayerId().equals(playerId));
        entries.add(new LeaderboardEntry(playerId, playerName, completionTimeMs, System.currentTimeMillis()));
        entries.sort(Comparator.comparingLong(LeaderboardEntry::getCompletionTimeMs));

        if (entries.size() > MAX_ENTRIES) {
            entries.subList(MAX_ENTRIES, entries.size()).clear();
        }

        saveLeaderboard();
    }

    public List<LeaderboardEntry> getLeaderboard(final String dungeonId) {
        return new ArrayList<>(leaderboards.getOrDefault(dungeonId, List.of()));
    }

    public String getLeaderboardDisplay(final String dungeonId, final String dungeonName) {
        final List<LeaderboardEntry> entries = getLeaderboard(dungeonId);
        if (entries.isEmpty()) {
            return ChatColor.RED + "No completions recorded yet for " + dungeonName + ".";
        }

        final StringBuilder builder = new StringBuilder();
        builder.append(ChatColor.AQUA).append("========== LEADERBOARD ==========\n");
        builder.append(ChatColor.YELLOW).append("Dungeon: ")
                .append(ChatColor.GOLD).append(dungeonName)
                .append(ChatColor.GRAY).append(" (").append(dungeonId).append(")\n");

        for (int index = 0; index < entries.size(); index++) {
            final LeaderboardEntry entry = entries.get(index);
            final double seconds = entry.getCompletionTimeMs() / 1000.0;
            builder.append(formatRankPrefix(index))
                    .append(ChatColor.YELLOW).append("#").append(index + 1).append(" ")
                    .append(ChatColor.GREEN).append(entry.getPlayerName())
                    .append(ChatColor.GRAY).append(" - ")
                    .append(ChatColor.GOLD).append(String.format("%.2f", seconds)).append("s\n");
        }
        builder.append(ChatColor.AQUA).append("=================================");
        return builder.toString();
    }

    public void saveLeaderboard() {
        final YamlConfiguration config = new YamlConfiguration();
        for (Map.Entry<String, List<LeaderboardEntry>> entry : leaderboards.entrySet()) {
            final List<Map<String, Object>> serializedEntries = new ArrayList<>();
            for (LeaderboardEntry leaderboardEntry : entry.getValue()) {
                final Map<String, Object> raw = new HashMap<>();
                raw.put("uuid", leaderboardEntry.getPlayerId().toString());
                raw.put("name", leaderboardEntry.getPlayerName());
                raw.put("timeMs", leaderboardEntry.getCompletionTimeMs());
                raw.put("timestamp", leaderboardEntry.getTimestamp());
                serializedEntries.add(raw);
            }
            config.set(entry.getKey(), serializedEntries);
        }

        try {
            config.save(leaderboardFile);
        } catch (IOException exception) {
            plugin.getLogger().severe("Failed to save leaderboard: " + exception.getMessage());
        }
    }

    private void loadLeaderboard() {
        if (!leaderboardFile.exists()) {
            return;
        }

        final YamlConfiguration config = YamlConfiguration.loadConfiguration(leaderboardFile);
        for (String dungeonId : config.getKeys(false)) {
            final List<?> rawList = config.getList(dungeonId);
            if (rawList == null) {
                continue;
            }

            final List<LeaderboardEntry> entries = new ArrayList<>();
            for (Object object : rawList) {
                if (!(object instanceof Map<?, ?> rawMap)) {
                    continue;
                }
                try {
                    final UUID playerId = UUID.fromString(String.valueOf(rawMap.get("uuid")));
                    final String name = String.valueOf(rawMap.get("name"));
                    final long timeMs = Long.parseLong(String.valueOf(rawMap.get("timeMs")));
                    final long timestamp = Long.parseLong(String.valueOf(rawMap.get("timestamp")));
                    entries.add(new LeaderboardEntry(playerId, name, timeMs, timestamp));
                } catch (Exception ignored) {
                    // Ignore invalid records to keep loading resilient.
                }
            }

            entries.sort(Comparator.comparingLong(LeaderboardEntry::getCompletionTimeMs));
            if (entries.size() > MAX_ENTRIES) {
                entries.subList(MAX_ENTRIES, entries.size()).clear();
            }
            leaderboards.put(dungeonId, entries);
        }
    }

    private String formatRankPrefix(final int index) {
        return switch (index) {
            case 0 -> ChatColor.GOLD + "[1] ";
            case 1 -> ChatColor.GRAY + "[2] ";
            case 2 -> ChatColor.RED + "[3] ";
            default -> ChatColor.DARK_GRAY + "[ ] ";
        };
    }
}
