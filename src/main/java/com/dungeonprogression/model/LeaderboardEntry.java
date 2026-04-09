package com.dungeonprogression.model;

import java.util.UUID;

public final class LeaderboardEntry {

    private final UUID playerId;
    private final String playerName;
    private final long completionTimeMs;
    private final long timestamp;

    public LeaderboardEntry(
            final UUID playerId,
            final String playerName,
            final long completionTimeMs,
            final long timestamp) {
        this.playerId = playerId;
        this.playerName = playerName;
        this.completionTimeMs = completionTimeMs;
        this.timestamp = timestamp;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public long getCompletionTimeMs() {
        return completionTimeMs;
    }

    public long getTimestamp() {
        return timestamp;
    }
}
