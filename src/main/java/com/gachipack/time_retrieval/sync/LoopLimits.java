package com.gachipack.time_retrieval.sync;

public final class LoopLimits {
    public static final double MIN_MINUTES = 0.001;
    public static final double DEFAULT_INITIAL_MINUTES = 60.0;
    public static final double DEFAULT_SHIFT_MINUTES = 10.0;

    public static final int MIN_VOTE_SECONDS = 10;
    public static final int DEFAULT_VOTE_SECONDS = 180;

    public static final int MIN_VAULT_SLOTS = 1;
    public static final int DEFAULT_VAULT_SLOTS = 1;

    private LoopLimits() {}

    public static double clampMinutes(double value, double fallback) {
        if (!Double.isFinite(value) || value < MIN_MINUTES) {
            return fallback;
        }
        return value;
    }

    public static int clampVoteSeconds(int value) {
        return Math.max(MIN_VOTE_SECONDS, value);
    }

    public static int clampVaultSlots(int value, int maxVaultSlots) {
        return Math.max(MIN_VAULT_SLOTS, Math.min(maxVaultSlots, value));
    }
}
