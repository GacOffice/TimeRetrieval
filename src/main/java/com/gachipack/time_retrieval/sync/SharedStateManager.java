package com.gachipack.time_retrieval.sync;

import com.gachipack.time_retrieval.Config;
import java.nio.file.Path;
import java.util.Collection;
import java.util.UUID;

/**
 * Coordinates the two single-writer state files:
 * - lobby_state.json: written ONLY by LOBBY (and locally in SINGLE_SERVER)
 * - game_state.json: written ONLY by GAME (and locally in SINGLE_SERVER)
 */
public final class SharedStateManager {
    private LobbyState cachedLobby = new LobbyState();
    private GameState cachedGame = new GameState();

    public Path sharedDir() {
        return Path.of(Config.SHARED_DIR.get());
    }

    public Path lobbyFile() {
        return sharedDir().resolve(Config.LOBBY_STATE_FILE.get());
    }

    public Path gameFile() {
        return sharedDir().resolve(Config.GAME_STATE_FILE.get());
    }

    public Path regenerateFlagFile() {
        return Path.of(Config.REGENERATE_FLAG_FILE.get());
    }

    public LobbyState defaultLobbyState() {
        LobbyState state = new LobbyState();
        state.initialBudgetMinutes = Config.DEFAULT_INITIAL_MINUTES.get();
        state.shiftMinutes = Config.DEFAULT_SHIFT_MINUTES.get();
        state.voteSeconds = Config.DEFAULT_VOTE_SECONDS.get();
        state.vaultSlots = Config.DEFAULT_VAULT_SLOTS.get();
        state.vaultScope = Config.DEFAULT_VAULT_SCOPE.get();
        state.settingsUnlocked = false;
        state.sanitize(Config.MAX_VAULT_SLOTS.get());
        return state;
    }

    public LobbyState readLobbyState() {
        LobbyState state = AtomicJsonStore.readOrDefault(lobbyFile(), LobbyState.class, this::defaultLobbyState);
        state.sanitize(Config.MAX_VAULT_SLOTS.get());
        cachedLobby = state.copy();
        return state;
    }

    public GameState readGameState() {
        GameState state = AtomicJsonStore.readOrDefault(gameFile(), GameState.class, GameState::new);
        if (state.activePlayers == null) {
            state.activePlayers = new java.util.ArrayList<>();
        }
        cachedGame = state.copy();
        return state;
    }

    public LobbyState cachedLobby() {
        return cachedLobby;
    }

    public GameState cachedGame() {
        return cachedGame;
    }

    public boolean writeLobbyState(LobbyState state) {
        ServerRole role = Config.SERVER_ROLE.get();
        if (role == ServerRole.GAME) {
            // Single-writer contract: GAME never writes lobby_state.json
            return false;
        }
        state.sanitize(Config.MAX_VAULT_SLOTS.get());
        state.updatedAtEpochMs = System.currentTimeMillis();
        cachedLobby = state.copy();
        return AtomicJsonStore.writeAtomically(lobbyFile(), state);
    }

    public boolean writeGameState(GameState state) {
        ServerRole role = Config.SERVER_ROLE.get();
        if (role == ServerRole.LOBBY) {
            // Single-writer contract: LOBBY never writes game_state.json
            return false;
        }
        state.updatedAtEpochMs = System.currentTimeMillis();
        cachedGame = state.copy();
        return AtomicJsonStore.writeAtomically(gameFile(), state);
    }

    public void initOnServerStart() {
        ServerRole role = Config.SERVER_ROLE.get();
        if (role == ServerRole.LOBBY || role == ServerRole.SINGLE_SERVER) {
            LobbyState lobby = readLobbyState();
            GameState game = readGameState();
            if (game.restartsCompleted >= 1 && !lobby.settingsUnlocked) {
                lobby.settingsUnlocked = true;
            }
            writeLobbyState(lobby);
        }
        if (role == ServerRole.GAME || role == ServerRole.SINGLE_SERVER) {
            // Preserve restartsCompleted and completedRuns across world regenerations!
            GameState existing = readGameState();
            existing.activePlayers.clear();
            existing.phase = "IDLE";
            existing.victoryReached = false;
            existing.lastError = "";
            writeGameState(existing);
            readLobbyState();
        }
    }

    public void syncLobbySettingsUnlock() {
        ServerRole role = Config.SERVER_ROLE.get();
        if (role == ServerRole.GAME) {
            return;
        }
        GameState game = readGameState();
        LobbyState lobby = readLobbyState();
        if (game.restartsCompleted >= 1 && !lobby.settingsUnlocked) {
            lobby.settingsUnlocked = true;
            lobby.configRevision++;
            writeLobbyState(lobby);
        }
    }

    public void updateGameSnapshot(
            String phase,
            Collection<UUID> activePlayers,
            boolean victoryReached,
            int restartsCompleted,
            int completedRuns,
            long lastHandledRestartRequestId,
            String lastError) {
        GameState state = new GameState();
        state.phase = phase;
        state.activePlayers = activePlayers.stream().map(UUID::toString).toList();
        state.victoryReached = victoryReached;
        state.restartsCompleted = restartsCompleted;
        state.completedRuns = completedRuns;
        state.lastHandledRestartRequestId = lastHandledRestartRequestId;
        state.lastError = lastError != null ? lastError : "";
        writeGameState(state);
    }
}
