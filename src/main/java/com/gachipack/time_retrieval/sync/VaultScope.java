package com.gachipack.time_retrieval.sync;

public enum VaultScope {
    PER_PLAYER,
    SHARED;

    public static VaultScope fromName(String name) {
        if (name == null || name.isBlank()) {
            return PER_PLAYER;
        }
        try {
            return valueOf(name.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return PER_PLAYER;
        }
    }
}
