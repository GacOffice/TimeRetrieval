package com.gachipack.time_retrieval.sync;

/**
 * Written exclusively by the LOBBY server (or locally in SINGLE_SERVER mode).
 * Read by the GAME server.
 */
public class LobbyState {
    public double initialBudgetMinutes = LoopLimits.DEFAULT_INITIAL_MINUTES;
    public double shiftMinutes = LoopLimits.DEFAULT_SHIFT_MINUTES;
    public int voteSeconds = LoopLimits.DEFAULT_VOTE_SECONDS;
    public int vaultSlots = LoopLimits.DEFAULT_VAULT_SLOTS;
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
        initialBudgetMinutes = LoopLimits.clampMinutes(initialBudgetMinutes, LoopLimits.DEFAULT_INITIAL_MINUTES);
        shiftMinutes = LoopLimits.clampMinutes(shiftMinutes, LoopLimits.DEFAULT_SHIFT_MINUTES);
        voteSeconds = LoopLimits.clampVoteSeconds(voteSeconds);
        vaultSlots = LoopLimits.clampVaultSlots(vaultSlots, maxVaultSlots);
        if (vaultScope == null) vaultScope = VaultScope.PER_PLAYER;
    }
}
