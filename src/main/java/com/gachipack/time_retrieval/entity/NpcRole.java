package com.gachipack.time_retrieval.entity;

public enum NpcRole {
    RETURN_TO_LOBBY("entity.time_retrieval.npc.return_lobby"),
    RESTART_VOTE("entity.time_retrieval.npc.restart_vote"),
    LOBBY_SETTINGS("entity.time_retrieval.npc.lobby_settings"),
    START_GAME("entity.time_retrieval.npc.start_game");

    private final String translationKey;

    NpcRole(String translationKey) {
        this.translationKey = translationKey;
    }

    public String translationKey() {
        return this.translationKey;
    }

    public static NpcRole fromName(String name) {
        if (name == null || name.isBlank()) {
            return RETURN_TO_LOBBY;
        }
        try {
            return valueOf(name.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return RETURN_TO_LOBBY;
        }
    }
}
