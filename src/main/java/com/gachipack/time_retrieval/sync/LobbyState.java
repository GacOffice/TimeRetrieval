package com.gachipack.time_retrieval.sync;

/**
 * Written exclusively by the LOBBY server (or locally in SINGLE_SERVER mode).
 * Read by the GAME server.
 */
public class LobbyState {
    public double initialBudgetMinutes = 60;
    public double shiftMinutes = 10;
    public int voteSeconds = 180;
    public int vaultSlots = 1;
    public VaultScope vaultScope = VaultScope.PER_PLAYER;
    public boolean settingsUnlocked = false;
    public long restartRequestId = 0L;
    public boolean restartForce = false;
    public long configRevision = 0L;
    public long updatedAtEpochMs = 0L;

    public LobbyState copy() {
        LobbyState c = new LobbyState();
        c.initialBudgetMinutes = this.initialBudgetMinutes;
        c.shiftMinutes = this.shiftMinutes;
        c.voteSeconds = this.voteSeconds;
        c.vaultSlots = this.vaultSlots;
        c.vaultScope = this.vaultScope != null ? this.vaultScope : VaultScope.PER_PLAYER;
        c.settingsUnlocked = this.settingsUnlocked;
        c.restartRequestId = this.restartRequestId;
        c.restartForce = this.restartForce;
        c.configRevision = this.configRevision;
        c.updatedAtEpochMs = this.updatedAtEpochMs;
        return c;
    }

    public void sanitize(int maxVaultSlots) {
        if (initialBudgetMinutes < 0.001) initialBudgetMinutes = 60;
        if (shiftMinutes < 0.001) shiftMinutes = 10;
        if (voteSeconds < 10) voteSeconds = 180;
        if (vaultSlots < 1) vaultSlots = 1;
        if (vaultSlots > maxVaultSlots) vaultSlots = maxVaultSlots;
        if (vaultScope == null) vaultScope = VaultScope.PER_PLAYER;
    }
}
