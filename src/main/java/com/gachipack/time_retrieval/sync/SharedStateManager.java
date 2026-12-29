package com.gachipack.time_retrieval.sync;

import com.gachipack.time_retrieval.Config;
import com.gachipack.time_retrieval.sync.AtomicJsonStore.ReadResult;
import com.gachipack.time_retrieval.sync.AtomicJsonStore.ReadStatus;
import com.mojang.logging.LogUtils;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;
import org.slf4j.Logger;

/**
 * Coordinates the two single-writer state files:
 * - lobby_state.json: written ONLY by LOBBY (and locally in SINGLE_SERVER)
 * - game_state.json: written ONLY by GAME (and locally in SINGLE_SERVER)
 */
public final class SharedStateManager {
    private static final Logger LOGGER = LogUtils.getLogger();

    private LobbyState cachedLobby = new LobbyState();
    private GameState cachedGame = new GameState();
    private boolean lastGameReadFailed = false;
    private boolean lastLobbyReadFailed = false;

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
        Path raw = Path.of(Config.REGENERATE_FLAG_FILE.get());
        return raw.isAbsolute() ? raw : sharedDir().resolve(raw);
    }

    public boolean lastGameReadFailed() {
        return lastGameReadFailed;
    }

    public boolean lastLobbyReadFailed() {
        return lastLobbyReadFailed;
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
        ReadResult<LobbyState> res = AtomicJsonStore.read(lobbyFile(), LobbyState.class, this::defaultLobbyState);
        if (res.isError()) {
            this.lastLobbyReadFailed = true;
            LOGGER.warn(
                    "Keeping cached lobby state instead of resetting after read failure ({}): {}",
                    lobbyFile(),
                    res.error());
            return cachedLobby.copy();
        }
        this.lastLobbyReadFailed = false;
        LobbyState state = res.value();
        int localMax = Config.MAX_VAULT_SLOTS.get();
        if (state.vaultSlots > localMax) {
            LOGGER.warn(
                    "LOBBY requested vaultSlots={} but local maxVaultSlots={} in '{}'. Clamping locally — please sync configs!",
                    state.vaultSlots,
                    localMax,
                    lobbyFile());
        }
        state.sanitize(localMax);
        cachedLobby = state.copy();
        return state;
    }

    public GameState readGameState() {
        ReadResult<GameState> res = AtomicJsonStore.read(gameFile(), GameState.class, GameState::new);
        if (res.isError()) {
            this.lastGameReadFailed = true;
            LOGGER.warn(
                    "Keeping cached game state (restartsCompleted={}, completedRuns={}, lastHandledRestartRequestId={}) after read failure ({}): {}",
                    cachedGame.restartsCompleted,
                    cachedGame.completedRuns,
                    cachedGame.lastHandledRestartRequestId,
                    gameFile(),
                    res.error());
            return cachedGame.copy();
        }
        this.lastGameReadFailed = false;
        GameState state = res.value();
        if (state.activePlayers == null) {
            state.activePlayers = new ArrayList<>();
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
            LOGGER.warn("Blocked writeLobbyState() call on GAME server (single-writer contract).");
            return false;
        }
        int localMax = Config.MAX_VAULT_SLOTS.get();
        if (state.vaultSlots > localMax) {
            LOGGER.warn("Clamping vaultSlots {} -> {} to match local maxVaultSlots.", state.vaultSlots, localMax);
        }
        state.sanitize(localMax);
        state.updatedAtEpochMs = System.currentTimeMillis();
        boolean ok = AtomicJsonStore.writeAtomically(lobbyFile(), state);
        if (ok) {
            cachedLobby = state.copy();
        }
        return ok;
    }

    public boolean writeGameState(GameState state) {
        ServerRole role = Config.SERVER_ROLE.get();
        if (role == ServerRole.LOBBY) {
            LOGGER.warn("Blocked writeGameState() call on LOBBY server (single-writer contract).");
            return false;
        }
        state.updatedAtEpochMs = System.currentTimeMillis();
        boolean ok = AtomicJsonStore.writeAtomically(gameFile(), state);
        if (ok) {
            cachedGame = state.copy();
        }
        return ok;
    }

    public void initOnServerStart() {
        ServerRole role = Config.SERVER_ROLE.get();
        if (role == ServerRole.LOBBY || role == ServerRole.SINGLE_SERVER) {
            ReadResult<LobbyState> lobbyRes =
                    AtomicJsonStore.read(lobbyFile(), LobbyState.class, this::defaultLobbyState);
            LobbyState lobby = lobbyRes.isError() ? cachedLobby.copy() : lobbyRes.value();
            GameState game = readGameState();
            if (game.restartsCompleted >= 1 && !lobby.settingsUnlocked) {
                lobby.settingsUnlocked = true;
            }
            if (lobbyRes.status() != ReadStatus.ERROR) {
                if (!writeLobbyState(lobby)) {
                    LOGGER.error("Failed to initialize lobby_state.json at '{}'.", lobbyFile());
                }
            } else {
                LOGGER.error(
                        "Refusing to overwrite unreadable lobby_state.json at '{}' during startup: {}",
                        lobbyFile(),
                        lobbyRes.error());
            }
        }
        if (role == ServerRole.GAME || role == ServerRole.SINGLE_SERVER) {
            ReadResult<GameState> gameRes = AtomicJsonStore.read(gameFile(), GameState.class, GameState::new);
            if (gameRes.isError()) {
                LOGGER.error(
                        "Refusing to overwrite unreadable game_state.json at '{}' during startup (would reset restarts/completedRuns): {}",
                        gameFile(),
                        gameRes.error());
                this.lastGameReadFailed = true;
                readLobbyState();
                return;
            }
            GameState existing = gameRes.value();
            if (existing.activePlayers == null) {
                existing.activePlayers = new ArrayList<>();
            }
            existing.activePlayers.clear();
            existing.phase = "IDLE";
            existing.victoryReached = false;
            existing.lastError = "";
            if (!writeGameState(existing)) {
                LOGGER.error("Failed to initialize game_state.json at '{}'.", gameFile());
            }
            readLobbyState();
        }
    }

    public void syncLobbySettingsUnlock() {
        ServerRole role = Config.SERVER_ROLE.get();
        if (role == ServerRole.GAME) {
            return;
        }
        GameState game = readGameState();
        if (lastGameReadFailed) {
            return;
        }
        LobbyState lobby = readLobbyState();
        if (lastLobbyReadFailed) {
            return;
        }
        if (game.restartsCompleted >= 1 && !lobby.settingsUnlocked) {
            lobby.settingsUnlocked = true;
            lobby.configRevision++;
            if (!writeLobbyState(lobby)) {
                LOGGER.error("Failed to persist settingsUnlocked=true to '{}'.", lobbyFile());
            }
        }
    }

    public boolean updateGameSnapshot(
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
        return writeGameState(state);
    }
}
