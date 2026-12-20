package com.gachipack.time_retrieval.sync;

import java.util.ArrayList;
import java.util.List;

/**
 * Written exclusively by the GAME server (or locally in SINGLE_SERVER mode).
 * Read by the LOBBY server.
 */
public class GameState {
    public String phase = "IDLE";
    public List<String> activePlayers = new ArrayList<>();
    public int completedRuns = 0;
    public int restartsCompleted = 0;
    public long lastHandledRestartRequestId = 0L;
    public boolean victoryReached = false;
    public String lastError = "";
    public long updatedAtEpochMs = 0L;

    public GameState copy() {
        GameState c = new GameState();
        c.phase = this.phase != null ? this.phase : "IDLE";
        c.activePlayers = this.activePlayers != null ? new ArrayList<>(this.activePlayers) : new ArrayList<>();
        c.completedRuns = this.completedRuns;
        c.restartsCompleted = this.restartsCompleted;
        c.lastHandledRestartRequestId = this.lastHandledRestartRequestId;
        c.victoryReached = this.victoryReached;
        c.lastError = this.lastError != null ? this.lastError : "";
        c.updatedAtEpochMs = this.updatedAtEpochMs;
        return c;
    }
}
