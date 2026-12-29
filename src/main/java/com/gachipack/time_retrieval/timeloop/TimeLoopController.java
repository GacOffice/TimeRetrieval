package com.gachipack.time_retrieval.timeloop;

import com.gachipack.time_retrieval.Config;
import com.gachipack.time_retrieval.block.DoorControllerBlock;
import com.gachipack.time_retrieval.dungeon.DungeonManager;
import com.gachipack.time_retrieval.entity.LoopNpcEntity;
import com.gachipack.time_retrieval.entity.NpcRole;
import com.gachipack.time_retrieval.network.ModNetwork;
import com.gachipack.time_retrieval.registry.ModEntities;
import com.gachipack.time_retrieval.sync.GameState;
import com.gachipack.time_retrieval.sync.LobbyState;
import com.gachipack.time_retrieval.sync.LoopLimits;
import com.gachipack.time_retrieval.sync.ServerRole;
import com.gachipack.time_retrieval.sync.SharedStateManager;
import com.gachipack.time_retrieval.sync.VaultScope;
import com.gachipack.time_retrieval.timeloop.TimeLoopBridge.CommandOutcome;
import com.gachipack.time_retrieval.world.ChristmasTreePlacer;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;

public final class TimeLoopController {
    private static final Logger LOGGER = LogUtils.getLogger();

    private final TimeLoopBridge bridge = new TimeLoopBridge();
    private final SharedStateManager sharedState = new SharedStateManager();
    private final ServerBossEvent bossBar = new ServerBossEvent(
            Component.literal("Time Loop"), BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.PROGRESS);

    private int tickCounter = 0;

    public TimeLoopController() {
        this.bossBar.setVisible(false);
    }

    public SharedStateManager sharedState() {
        return this.sharedState;
    }

    public TimeLoopBridge bridge() {
        return this.bridge;
    }

    public void onServerStarted(MinecraftServer server) {
        this.sharedState.initOnServerStart();
        TimeLoopWorldData data = TimeLoopWorldData.get(server);
        ServerRole role = Config.SERVER_ROLE.get();
        if (role == ServerRole.GAME) {
            // Fresh boot on GAME: ensure activePlayers starts clean in case world persisted without full wipe
            data.activePlayers.clear();
            if (data.phase == LoopPhase.TRANSFERRING_SHUTDOWN || data.phase == LoopPhase.GAME_OVER_WAIT) {
                data.resetRunState();
            }
            pushGameState(data);
        }
        if ((role == ServerRole.GAME || role == ServerRole.SINGLE_SERVER) && Config.AUTO_PLACE_DOOR_ON_START.get()) {
            DungeonManager.ensureDungeonTargets(server);
            if (data.doorOrigin == null) {
                autoPlaceStartingDoor(server);
            }
        }
        updateBossBar(server, data);
    }

    private void autoPlaceStartingDoor(MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        BlockPos spawn = overworld.getSharedSpawnPos();
        int targetX = spawn.getX();
        int targetZ = spawn.getZ() + 6;
        int surfaceY = overworld.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, targetX, targetZ);
        if (surfaceY <= overworld.getMinBuildHeight() + 2) {
            surfaceY = spawn.getY();
        }
        BlockPos origin = new BlockPos(targetX, surfaceY, targetZ);
        Direction facing = Direction.NORTH; // faces back toward spawn
        DoorControllerBlock.placeDoorStructure(overworld, origin, facing);
        ensureNpcNear(overworld, origin, facing, NpcRole.RETURN_TO_LOBBY, -3);
        LOGGER.info("Auto-placed 5x1x6 starting multiblock door at {}.", origin.toShortString());
    }

    public void onServerStopping() {
        this.bossBar.removeAllPlayers();
    }

    public void onPlayerLoggedIn(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        ServerRole role = Config.SERVER_ROLE.get();
        if (role == ServerRole.LOBBY) {
            this.sharedState.syncLobbySettingsUnlock();
            return;
        }

        this.bossBar.addPlayer(player);
        TimeLoopWorldData data = TimeLoopWorldData.get(server);
        boolean added = data.activePlayers.add(player.getUUID());
        if (added) {
            data.setDirty();
        }

        // Auto-start the loop when players first enter the GAME world while IDLE
        if (data.phase == LoopPhase.IDLE) {
            LobbyState lobby = this.sharedState.readLobbyState();
            startRun(
                    server,
                    lobby.initialBudgetMinutes,
                    lobby.shiftMinutes,
                    lobby.voteSeconds,
                    lobby.vaultSlots,
                    lobby.vaultScope);
        } else {
            pushGameState(data);
            updateBossBar(server, data);
        }
        DungeonManager.grantCompassIfMissing(player);
    }

    public void onPlayerRespawn(ServerPlayer player) {
        if (Config.SERVER_ROLE.get() == ServerRole.LOBBY) {
            return;
        }
        DungeonManager.grantCompassIfMissing(player);
    }

    public void onPlayerLoggedOut(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        this.bossBar.removePlayer(player);
        if (server == null) {
            return;
        }
        if (Config.SERVER_ROLE.get() == ServerRole.LOBBY) {
            return;
        }
        TimeLoopWorldData data = TimeLoopWorldData.get(server);
        // NOTE: Intentionally DO NOT remove from activePlayers on regular logout,
        // so lobby restart check sees offline players who are still in the run!
        if (data.voteActive) {
            data.votes.remove(player.getUUID());
            data.setDirty();
            checkVoteMajority(server, data);
        }
        updateBossBar(server, data);
    }

    public void onReturnToLobbyRequested(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        if (Config.SERVER_ROLE.get() == ServerRole.LOBBY) {
            player.sendSystemMessage(Component.translatable("message.time_retrieval.already_in_lobby"));
            return;
        }
        TimeLoopWorldData data = TimeLoopWorldData.get(server);
        data.activePlayers.remove(player.getUUID());
        data.votes.remove(player.getUUID());
        data.setDirty();
        pushGameState(data);
        TransferHelper.sendToLobby(player);
    }

    public boolean canEditLobbySettings(ServerPlayer player) {
        this.sharedState.syncLobbySettingsUnlock();
        LobbyState lobby = this.sharedState.readLobbyState();
        return lobby.settingsUnlocked || player.hasPermissions(2);
    }

    public void onStartGameNpcInteract(ServerPlayer player) {
        if (!canEditLobbySettings(player)) {
            player.sendSystemMessage(Component.translatable("message.time_retrieval.settings_locked_admin_only"));
            return;
        }
        ServerRole role = Config.SERVER_ROLE.get();
        if (role == ServerRole.GAME) {
            player.sendSystemMessage(Component.translatable("message.time_retrieval.already_in_game"));
            return;
        }
        if (role == ServerRole.SINGLE_SERVER) {
            MinecraftServer server = player.getServer();
            if (server != null) {
                TimeLoopWorldData data = TimeLoopWorldData.get(server);
                if (data.phase == LoopPhase.IDLE) {
                    LobbyState lobby = this.sharedState.readLobbyState();
                    startRun(
                            server,
                            lobby.initialBudgetMinutes,
                            lobby.shiftMinutes,
                            lobby.voteSeconds,
                            lobby.vaultSlots,
                            lobby.vaultScope);
                } else {
                    player.sendSystemMessage(
                            Component.translatable("message.time_retrieval.single_server_already_in_game"));
                }
            }
            return;
        }
        TransferHelper.sendToGame(player);
    }

    public boolean applyLobbySettings(
            ServerPlayer player,
            double initialBudgetMinutes,
            double shiftMinutes,
            int voteSeconds,
            int vaultSlots,
            VaultScope vaultScope) {
        if (!canEditLobbySettings(player)) {
            player.sendSystemMessage(Component.translatable("message.time_retrieval.settings_locked_admin_only"));
            return false;
        }
        LobbyState lobby = this.sharedState.readLobbyState();
        lobby.initialBudgetMinutes = LoopLimits.clampMinutes(initialBudgetMinutes, LoopLimits.DEFAULT_INITIAL_MINUTES);
        lobby.shiftMinutes = LoopLimits.clampMinutes(shiftMinutes, LoopLimits.DEFAULT_SHIFT_MINUTES);
        lobby.voteSeconds = LoopLimits.clampVoteSeconds(voteSeconds);
        lobby.vaultSlots = LoopLimits.clampVaultSlots(vaultSlots, Config.MAX_VAULT_SLOTS.get());
        lobby.vaultScope = vaultScope != null ? vaultScope : VaultScope.PER_PLAYER;
        lobby.configRevision++;
        if (!this.sharedState.writeLobbyState(lobby)) {
            player.sendSystemMessage(Component.translatable("message.time_retrieval.state_write_failed"));
            return false;
        }

        // In SINGLE_SERVER mode, apply immediately to world data if IDLE
        MinecraftServer server = player.getServer();
        if (server != null && Config.SERVER_ROLE.get() == ServerRole.SINGLE_SERVER) {
            TimeLoopWorldData data = TimeLoopWorldData.get(server);
            if (!data.settingsLockedForRun) {
                data.initialBudgetMinutes = lobby.initialBudgetMinutes;
                data.shiftMinutes = lobby.shiftMinutes;
                data.voteSeconds = lobby.voteSeconds;
                data.vaultSlots = lobby.vaultSlots;
                data.vaultScope = lobby.vaultScope;
                data.setDirty();
            }
        }

        player.sendSystemMessage(Component.translatable(
                "message.time_retrieval.settings_saved",
                lobby.initialBudgetMinutes,
                lobby.shiftMinutes,
                lobby.voteSeconds,
                lobby.vaultSlots,
                lobby.vaultScope.name()));
        return true;
    }

    /**
     * Handles restart requests from LOBBY, SINGLE_SERVER, or directly inside GAME (admin-only).
     */
    public boolean requestGameRestart(ServerPlayer player, boolean force) {
        ServerRole role = Config.SERVER_ROLE.get();
        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }
        if (role == ServerRole.SINGLE_SERVER) {
            TimeLoopWorldData data = TimeLoopWorldData.get(server);
            boolean hasActive = !data.activePlayers.isEmpty();
            if (hasActive && !(force && player.hasPermissions(2))) {
                player.sendSystemMessage(Component.translatable(
                        "message.time_retrieval.restart_blocked_players", data.activePlayers.size()));
                return false;
            }
            resetLocalRun(server);
            return true;
        }
        if (role == ServerRole.GAME) {
            if (!player.hasPermissions(2)) {
                player.sendSystemMessage(Component.translatable("message.time_retrieval.restart_game_admin_only"));
                return false;
            }
            TimeLoopWorldData data = TimeLoopWorldData.get(server);
            if (!data.activePlayers.isEmpty() && !force) {
                player.sendSystemMessage(Component.translatable(
                        "message.time_retrieval.restart_blocked_game_hint", data.activePlayers.size()));
                return false;
            }
            broadcastMessage(
                    server, Component.translatable("message.time_retrieval.game_admin_restart", player.getName()));
            initiateWorldRestart(server, data, true);
            return true;
        }

        // LOBBY server path
        GameState game = this.sharedState.readGameState();
        boolean hasPlayers = game.activePlayers != null && !game.activePlayers.isEmpty();
        if (hasPlayers) {
            if (!player.hasPermissions(2) || !force) {
                player.sendSystemMessage(Component.translatable(
                        "message.time_retrieval.restart_blocked_players", game.activePlayers.size()));
                return false;
            }
        }

        LobbyState lobby = this.sharedState.readLobbyState();
        lobby.restartRequestId++;
        lobby.restartForce = hasPlayers && player.hasPermissions(2);
        if (!this.sharedState.writeLobbyState(lobby)) {
            player.sendSystemMessage(Component.translatable("message.time_retrieval.state_write_failed"));
            return false;
        }
        broadcastMessage(server, Component.translatable("message.time_retrieval.restart_requested"));
        return true;
    }

    public boolean requestGameRestartFromLobby(ServerPlayer player, boolean force) {
        return requestGameRestart(player, force);
    }

    public boolean startRun(MinecraftServer server, double initialBudgetMinutes, double shiftMinutes) {
        LobbyState lobby = this.sharedState.readLobbyState();
        return startRun(
                server, initialBudgetMinutes, shiftMinutes, lobby.voteSeconds, lobby.vaultSlots, lobby.vaultScope);
    }

    public boolean startRun(
            MinecraftServer server,
            double initialBudgetMinutes,
            double shiftMinutes,
            int voteSeconds,
            int vaultSlots,
            VaultScope vaultScope) {
        if (Config.SERVER_ROLE.get() == ServerRole.LOBBY) {
            return false;
        }
        if (initialBudgetMinutes < 0.001 || shiftMinutes < 0.001) {
            return false;
        }
        TimeLoopWorldData data = TimeLoopWorldData.get(server);
        CommandOutcome save = this.bridge.save(server);
        if (!save.success()) {
            String error = "Initial '/timeloop save' failed: " + save.summary();
            notifyGracefulStop(server, data, error);
            return false;
        }

        data.phase = LoopPhase.RUNNING;
        data.paused = false;
        data.initialBudgetMinutes = initialBudgetMinutes;
        data.shiftMinutes = shiftMinutes;
        data.voteSeconds = voteSeconds;
        data.vaultSlots = vaultSlots;
        data.vaultScope = vaultScope != null ? vaultScope : VaultScope.PER_PLAYER;
        data.settingsLockedForRun = true;
        data.currentBudgetTicks = minutesToTicks(initialBudgetMinutes);
        data.remainingTicks = data.currentBudgetTicks;
        data.loopCount = 0;
        data.gameOverWaitTicks = 0;
        data.transferWaitTicks = 0;
        data.shutdownWillRegenerate = false;
        data.victoryReached = false;
        data.lastError = "";
        data.clearVote();
        data.setDirty();
        DungeonManager.ensureDungeonTargets(server);

        LOGGER.info(
                "Time loop started: N={}m, M={}m, vault={} ({}).",
                initialBudgetMinutes,
                shiftMinutes,
                data.vaultSlots,
                data.vaultScope.name());
        if (shiftMinutes >= initialBudgetMinutes) {
            broadcastMessage(server, Component.translatable("message.time_retrieval.warning_m_ge_n"));
        }

        pushGameState(data);
        updateBossBar(server, data);
        return true;
    }

    public void setPaused(MinecraftServer server, boolean paused) {
        TimeLoopWorldData data = TimeLoopWorldData.get(server);
        data.paused = paused;
        data.setDirty();
        updateBossBar(server, data);
        broadcastMessage(
                server,
                Component.translatable(
                        paused ? "message.time_retrieval.loop_paused" : "message.time_retrieval.loop_resumed"));
    }

    public void forceExpireSoon(MinecraftServer server) {
        TimeLoopWorldData data = TimeLoopWorldData.get(server);
        if (data.phase.isActiveCountdown()) {
            data.remainingTicks = 1L;
            data.setDirty();
        }
    }

    public void resetLocalRun(MinecraftServer server) {
        TimeLoopWorldData data = TimeLoopWorldData.get(server);
        CommandOutcome clear = this.bridge.clear(server);
        data.resetRunState();
        data.activePlayers.clear();
        data.setDirty();
        if (!clear.success()) {
            LOGGER.info("Reset local loop state ('/timeloop clear' reported: {})", clear.summary());
        }
        pushGameState(data);
        updateBossBar(server, data);
        broadcastMessage(server, Component.translatable("message.time_retrieval.loop_reset"));
    }

    public void triggerVictory(ServerLevel level, BlockPos doorOrigin, Direction doorFacing) {
        MinecraftServer server = level.getServer();
        TimeLoopWorldData data = TimeLoopWorldData.get(server);
        if (data.victoryReached || data.phase == LoopPhase.VICTORY) {
            return;
        }

        data.victoryReached = true;
        data.phase = LoopPhase.VICTORY;
        data.remainingTicks = 0L;
        data.currentBudgetTicks = 0L;
        data.doorOrigin = doorOrigin;
        data.doorDimension = level.dimension().location();
        data.doorFacing = doorFacing;
        data.setDirty();

        CommandOutcome clear = this.bridge.clear(server);
        if (!clear.success()) {
            LOGGER.warn("Victory reached, '/timeloop clear' reported: {}", clear.summary());
        }

        ChristmasTreePlacer.placeVictoryTree(level, doorOrigin, doorFacing);
        spawnNpcNear(level, doorOrigin, doorFacing, NpcRole.RESTART_VOTE, 3);
        ensureNpcNear(level, doorOrigin, doorFacing, NpcRole.RETURN_TO_LOBBY, -3);

        GameState gameState = this.sharedState.readGameState();
        this.sharedState.updateGameSnapshot(
                data.phase.name(),
                data.activePlayers,
                true,
                gameState.restartsCompleted,
                gameState.completedRuns + 1,
                gameState.lastHandledRestartRequestId,
                "");

        sendTitle(
                server,
                Component.translatable("title.time_retrieval.victory"),
                Component.translatable("subtitle.time_retrieval.victory"));
        broadcastMessage(server, Component.translatable("message.time_retrieval.victory_unlocked_vote"));
        updateBossBar(server, data);
    }

    public boolean castOrStartRestartVote(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }
        TimeLoopWorldData data = TimeLoopWorldData.get(server);
        if (!data.victoryReached && data.phase != LoopPhase.VICTORY) {
            player.sendSystemMessage(Component.translatable("message.time_retrieval.vote_not_unlocked"));
            return false;
        }
        if (data.phase == LoopPhase.TRANSFERRING_SHUTDOWN) {
            return false;
        }

        if (!data.voteActive) {
            data.voteActive = true;
            data.voteTicksRemaining = data.voteSeconds * 20;
            data.votes.clear();
            data.votes.add(player.getUUID());
            data.setDirty();
            broadcastMessage(
                    server,
                    Component.translatable("message.time_retrieval.vote_started", player.getName(), data.voteSeconds));
        } else if (data.votes.add(player.getUUID())) {
            data.setDirty();
            broadcastMessage(
                    server,
                    Component.translatable(
                            "message.time_retrieval.vote_cast",
                            player.getName(),
                            data.votes.size(),
                            requiredMajority(server)));
        } else {
            player.sendSystemMessage(Component.translatable("message.time_retrieval.vote_already_voted"));
        }

        checkVoteMajority(server, data);
        updateBossBar(server, data);
        return true;
    }

    private void checkVoteMajority(MinecraftServer server, TimeLoopWorldData data) {
        if (!data.voteActive) {
            return;
        }
        int online = server.getPlayerCount();
        if (online <= 0) {
            return;
        }
        int votes = 0;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (data.votes.contains(p.getUUID())) {
                votes++;
            }
        }
        // Strictly more than 50% of currently online players
        if (votes * 2 > online) {
            data.clearVote();
            broadcastMessage(server, Component.translatable("message.time_retrieval.vote_passed", votes, online));
            initiateWorldRestart(server, data, true);
        }
    }

    private int requiredMajority(MinecraftServer server) {
        int online = Math.max(1, server.getPlayerCount());
        return (online / 2) + 1;
    }

    public void onServerTick(MinecraftServer server) {
        this.tickCounter++;
        ServerRole role = Config.SERVER_ROLE.get();

        // Poll shared two-file state once per second
        if (this.tickCounter % 20 == 0) {
            if (role == ServerRole.LOBBY) {
                this.sharedState.syncLobbySettingsUnlock();
                return;
            }
            if (role == ServerRole.GAME) {
                pollLobbyRestartRequest(server);
            } else {
                this.sharedState.syncLobbySettingsUnlock();
            }
            DungeonManager.tickProximityChecks(server);
        }

        if (role == ServerRole.LOBBY) {
            return;
        }

        TimeLoopWorldData data = TimeLoopWorldData.get(server);

        if (data.phase == LoopPhase.TRANSFERRING_SHUTDOWN) {
            tickTransferShutdown(server, data);
            return;
        }

        if (data.phase == LoopPhase.GAME_OVER_WAIT) {
            if (data.gameOverWaitTicks > 0) {
                data.gameOverWaitTicks--;
                if (data.gameOverWaitTicks % 20 == 0) {
                    data.setDirty();
                    updateBossBar(server, data);
                }
            }
            if (data.gameOverWaitTicks <= 0) {
                initiateWorldRestart(server, data, true);
            }
            return;
        }

        // Victory vote countdown
        if (data.voteActive && server.getPlayerCount() > 0) {
            data.voteTicksRemaining--;
            if (data.voteTicksRemaining % 20 == 0) {
                data.setDirty();
                updateBossBar(server, data);
            }
            if (data.voteTicksRemaining <= 0) {
                data.clearVote();
                broadcastMessage(server, Component.translatable("message.time_retrieval.vote_expired"));
                updateBossBar(server, data);
            }
        }

        if (!data.phase.isActiveCountdown()) {
            return;
        }

        if (data.paused || server.getPlayerCount() == 0) {
            if (this.tickCounter % 20 == 0) {
                updateBossBar(server, data);
            }
            return;
        }

        if (data.remainingTicks > 0L) {
            data.remainingTicks--;
        }

        if (this.tickCounter % 20 == 0) {
            data.setDirty();
            updateBossBar(server, data);
        }

        if (data.remainingTicks <= 0L) {
            handleTimerExpired(server, data);
            updateBossBar(server, data);
        }
    }

    private void pollLobbyRestartRequest(MinecraftServer server) {
        TimeLoopWorldData data = TimeLoopWorldData.get(server);
        if (data.phase == LoopPhase.TRANSFERRING_SHUTDOWN) {
            return;
        }
        LobbyState lobby = this.sharedState.readLobbyState();
        GameState game = this.sharedState.readGameState();
        if (lobby.restartRequestId > game.lastHandledRestartRequestId) {
            boolean allowed = lobby.restartForce || data.activePlayers.isEmpty();
            if (allowed) {
                LOGGER.info(
                        "Accepted lobby restart request #{} (force={}).", lobby.restartRequestId, lobby.restartForce);
                this.sharedState.updateGameSnapshot(
                        data.phase.name(),
                        data.activePlayers,
                        data.victoryReached,
                        game.restartsCompleted,
                        game.completedRuns,
                        lobby.restartRequestId,
                        "");
                initiateWorldRestart(server, data, true);
            } else {
                LOGGER.info(
                        "Ignored lobby restart request #{} because {} players are still active.",
                        lobby.restartRequestId,
                        data.activePlayers.size());
                this.sharedState.updateGameSnapshot(
                        data.phase.name(),
                        data.activePlayers,
                        data.victoryReached,
                        game.restartsCompleted,
                        game.completedRuns,
                        lobby.restartRequestId,
                        "Restart rejected: active players present");
            }
        }
    }

    private void handleTimerExpired(MinecraftServer server, TimeLoopWorldData data) {
        long shiftTicks = minutesToTicks(data.shiftMinutes);
        switch (data.phase) {
            case RUNNING -> {
                if (Config.CHECK_STATUS_BEFORE_REWIND.get()) {
                    CommandOutcome status = this.bridge.status(server);
                    if (!status.success()) {
                        notifyGracefulStop(
                                server,
                                data,
                                "No active salolib checkpoint found (cleared externally or salolib missing).");
                        return;
                    }
                }
                CommandOutcome rewind = this.bridge.rewind(server);
                if (!rewind.success()) {
                    notifyGracefulStop(server, data, "Rewind failed: " + rewind.summary());
                    return;
                }
                data.loopCount++;
                if (data.loopCount == 1) {
                    DungeonManager.grantCompassToAll(server);
                    broadcastMessage(server, Component.translatable("message.time_retrieval.first_loop_lore_chat"));
                    for (ServerPlayer online : server.getPlayerList().getPlayers()) {
                        ModNetwork.sendFirstLoopLore(online);
                    }
                }

                long oldBudget = data.currentBudgetTicks;
                if (oldBudget <= shiftTicks) {
                    data.currentBudgetTicks = 0L;
                    data.remainingTicks = oldBudget;
                    data.phase = LoopPhase.FINAL_SPRINT;
                    broadcastMessage(
                            server,
                            Component.translatable("message.time_retrieval.final_sprint", formatTime(oldBudget)));
                } else {
                    data.currentBudgetTicks = oldBudget - shiftTicks;
                    data.remainingTicks = shiftTicks;
                    data.phase = LoopPhase.SHIFT_BEFORE_SAVE;
                    broadcastMessage(
                            server,
                            Component.translatable(
                                    "message.time_retrieval.rewind_shift_pending", formatTime(shiftTicks)));
                }
                data.setDirty();
                pushGameState(data);
            }
            case SHIFT_BEFORE_SAVE -> {
                CommandOutcome save = this.bridge.save(server);
                if (!save.success()) {
                    notifyGracefulStop(server, data, "Shifted '/timeloop save' failed: " + save.summary());
                    return;
                }
                data.remainingTicks = data.currentBudgetTicks;
                data.phase = LoopPhase.RUNNING;
                data.setDirty();
                pushGameState(data);
                broadcastMessage(
                        server,
                        Component.translatable(
                                "message.time_retrieval.new_anchor_saved", formatTime(data.remainingTicks)));
            }
            case FINAL_SPRINT -> {
                CommandOutcome clear = this.bridge.clear(server);
                if (!clear.success()) {
                    LOGGER.warn("Game over '/timeloop clear' reported: {}", clear.summary());
                }
                int delaySeconds = Config.GAME_OVER_DELAY_SECONDS.get();
                data.phase = LoopPhase.GAME_OVER_WAIT;
                data.remainingTicks = 0L;
                data.currentBudgetTicks = 0L;
                data.gameOverWaitTicks = delaySeconds * 20;
                data.setDirty();
                pushGameState(data);
                sendTitle(
                        server,
                        Component.translatable("title.time_retrieval.game_over"),
                        Component.translatable("subtitle.time_retrieval.game_over", delaySeconds));
            }
            default -> {}
        }
    }

    public void initiateWorldRestart(MinecraftServer server, TimeLoopWorldData data, boolean regenerateWorld) {
        ServerRole role = Config.SERVER_ROLE.get();
        if (!data.victoryReached && data.phase != LoopPhase.VICTORY && data.phase != LoopPhase.GAME_OVER_WAIT) {
            this.bridge.clear(server);
        }

        if (role == ServerRole.SINGLE_SERVER) {
            GameState gameState = this.sharedState.readGameState();
            data.activePlayers.clear();
            for (ServerPlayer player : List.copyOf(server.getPlayerList().getPlayers())) {
                TransferHelper.sendToLobby(player);
            }
            data.resetRunState();
            this.sharedState.updateGameSnapshot(
                    data.phase.name(),
                    data.activePlayers,
                    false,
                    gameState.restartsCompleted + 1,
                    gameState.completedRuns,
                    gameState.lastHandledRestartRequestId,
                    "");
            this.sharedState.syncLobbySettingsUnlock();
            broadcastMessage(server, Component.translatable("message.time_retrieval.single_server_reset_complete"));
            updateBossBar(server, data);
            return;
        }

        // GAME server two-server flow:
        // 1. Update game_state.json (restartsCompleted++, empty activePlayers) so LOBBY unlocks settings.
        GameState gameState = this.sharedState.readGameState();
        data.activePlayers.clear();
        this.sharedState.updateGameSnapshot(
                "TRANSFERRING_SHUTDOWN",
                data.activePlayers,
                false,
                gameState.restartsCompleted + 1,
                gameState.completedRuns,
                gameState.lastHandledRestartRequestId,
                "");

        // 2. Write regenerate_world.flag so start.bat / start.sh wipes and recreates world on exit.
        if (regenerateWorld) {
            writeRegenerateFlag();
        }

        // 3. Send ClientboundTransferPacket to every online player and wait for disconnects before halt().
        data.phase = LoopPhase.TRANSFERRING_SHUTDOWN;
        data.shutdownWillRegenerate = regenerateWorld;
        data.transferWaitTicks = Config.TRANSFER_WAIT_TIMEOUT_SECONDS.get() * 20;
        data.setDirty();

        for (ServerPlayer player : List.copyOf(server.getPlayerList().getPlayers())) {
            TransferHelper.sendToLobbyForced(player);
        }
        updateBossBar(server, data);
    }

    private void tickTransferShutdown(MinecraftServer server, TimeLoopWorldData data) {
        if (data.transferWaitTicks > 0) {
            data.transferWaitTicks--;
        }
        int online = server.getPlayerCount();
        if (online == 0 || data.transferWaitTicks <= 0) {
            LOGGER.info(
                    "Halting GAME server for world regeneration (remainingOnline={}, timeoutLeftTicks={}).",
                    online,
                    data.transferWaitTicks);
            server.halt(false);
        }
    }

    private void writeRegenerateFlag() {
        Path flag = this.sharedState.regenerateFlagFile();
        try {
            if (flag.toAbsolutePath().getParent() != null) {
                Files.createDirectories(flag.toAbsolutePath().getParent());
            }
            Files.writeString(flag, "regenerate=" + System.currentTimeMillis() + "\n", StandardCharsets.UTF_8);
            LOGGER.info("Created regenerate marker file: {}", flag.toAbsolutePath());
        } catch (IOException ex) {
            LOGGER.error("Failed to create regenerate marker file '{}': {}", flag, ex.getMessage(), ex);
        }
    }

    private void notifyGracefulStop(MinecraftServer server, TimeLoopWorldData data, String reason) {
        LOGGER.warn("Stopping loop gracefully: {}", reason);
        data.phase = LoopPhase.IDLE;
        data.paused = false;
        data.remainingTicks = 0L;
        data.currentBudgetTicks = 0L;
        data.lastError = reason;
        data.setDirty();
        pushGameState(data);
        broadcastMessage(server, Component.translatable("message.time_retrieval.loop_stopped_gracefully", reason));
        updateBossBar(server, data);
    }

    private void pushGameState(TimeLoopWorldData data) {
        if (Config.SERVER_ROLE.get() == ServerRole.LOBBY) {
            return;
        }
        GameState existing = this.sharedState.readGameState();
        this.sharedState.updateGameSnapshot(
                data.phase.name(),
                data.activePlayers,
                data.victoryReached,
                existing.restartsCompleted,
                existing.completedRuns,
                existing.lastHandledRestartRequestId,
                data.lastError);
    }

    public void ensureNpcNear(ServerLevel level, BlockPos doorOrigin, Direction facing, NpcRole role, int sideOffset) {
        AABB search = new AABB(doorOrigin).inflate(14.0);
        List<LoopNpcEntity> existing =
                level.getEntitiesOfClass(LoopNpcEntity.class, search, e -> e.getNpcRole() == role);
        if (existing.isEmpty()) {
            spawnNpcNear(level, doorOrigin, facing, role, sideOffset);
        }
    }

    public void spawnNpcNear(ServerLevel level, BlockPos doorOrigin, Direction facing, NpcRole role, int sideOffset) {
        Direction right = facing.getClockWise();
        BlockPos pos = doorOrigin.relative(facing, 3).relative(right, sideOffset);
        LoopNpcEntity npc = ModEntities.LOOP_NPC.get().create(level);
        if (npc != null) {
            npc.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, facing.toYRot(), 0.0F);
            npc.setNpcRole(role);
            level.addFreshEntity(npc);
        }
    }

    private void updateBossBar(MinecraftServer server, TimeLoopWorldData data) {
        if (data.phase == LoopPhase.IDLE || (data.phase == LoopPhase.RUNNING && data.loopCount == 0)) {
            this.bossBar.setVisible(false);
            return;
        }
        this.bossBar.setVisible(true);
        boolean effectivelyPaused = data.paused || server.getPlayerCount() == 0;
        Component pauseSuffix = effectivelyPaused ? Component.literal(" [PAUSED]") : Component.empty();

        switch (data.phase) {
            case RUNNING -> {
                this.bossBar.setColor(BossEvent.BossBarColor.GREEN);
                float maxTicks = Math.max(1L, minutesToTicks(data.initialBudgetMinutes));
                this.bossBar.setProgress(clamp01(data.remainingTicks / maxTicks));
                this.bossBar.setName(Component.literal(
                                "Loop #" + (data.loopCount + 1) + " | Left: " + formatTime(data.remainingTicks))
                        .append(pauseSuffix));
            }
            case SHIFT_BEFORE_SAVE -> {
                this.bossBar.setColor(BossEvent.BossBarColor.BLUE);
                float maxTicks = Math.max(1L, minutesToTicks(data.shiftMinutes));
                this.bossBar.setProgress(clamp01(data.remainingTicks / maxTicks));
                long totalLeft = data.remainingTicks + data.currentBudgetTicks;
                this.bossBar.setName(Component.literal(
                                "Next save: " + formatTime(data.remainingTicks) + " | Total: " + formatTime(totalLeft))
                        .append(pauseSuffix));
            }
            case FINAL_SPRINT -> {
                this.bossBar.setColor(BossEvent.BossBarColor.RED);
                float maxTicks = Math.max(1L, minutesToTicks(data.shiftMinutes));
                this.bossBar.setProgress(clamp01(data.remainingTicks / maxTicks));
                this.bossBar.setName(Component.literal("FINAL SPRINT: " + formatTime(data.remainingTicks))
                        .append(pauseSuffix));
            }
            case VICTORY -> {
                if (data.voteActive) {
                    this.bossBar.setColor(BossEvent.BossBarColor.BLUE);
                    float maxVote = Math.max(1, data.voteSeconds * 20);
                    this.bossBar.setProgress(clamp01(data.voteTicksRemaining / maxVote));
                    this.bossBar.setName(
                            Component.literal("Restart Vote: " + data.votes.size() + "/" + requiredMajority(server)
                                    + " (" + formatTime(data.voteTicksRemaining) + ") /vote restart"));
                } else {
                    this.bossBar.setColor(BossEvent.BossBarColor.YELLOW);
                    this.bossBar.setProgress(1.0F);
                    this.bossBar.setName(Component.literal("VICTORY - Loop Destroyed"));
                }
            }
            case GAME_OVER_WAIT -> {
                this.bossBar.setColor(BossEvent.BossBarColor.RED);
                float maxWait = Math.max(1, Config.GAME_OVER_DELAY_SECONDS.get() * 20);
                this.bossBar.setProgress(clamp01(data.gameOverWaitTicks / maxWait));
                this.bossBar.setName(
                        Component.literal("GAME OVER - Returning in " + formatTime(data.gameOverWaitTicks)));
            }
            case TRANSFERRING_SHUTDOWN -> {
                this.bossBar.setColor(BossEvent.BossBarColor.PURPLE);
                this.bossBar.setProgress(0.0F);
                this.bossBar.setName(Component.literal("Transferring to Lobby & Regenerating..."));
            }
            default -> this.bossBar.setVisible(false);
        }
    }

    public static long minutesToTicks(double minutes) {
        return Math.round(minutes * 60.0 * 20.0);
    }

    private static float clamp01(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }

    public static String formatTime(long ticks) {
        long totalSeconds = Math.max(0L, (ticks + 19L) / 20L);
        long minutes = totalSeconds / 60L;
        long seconds = totalSeconds % 60L;
        return String.format("%02d:%02d", minutes, seconds);
    }

    public static void broadcastMessage(MinecraftServer server, Component message) {
        server.getPlayerList().broadcastSystemMessage(message, false);
    }

    private static void sendTitle(MinecraftServer server, Component title, Component subtitle) {
        ClientboundSetTitlesAnimationPacket anim = new ClientboundSetTitlesAnimationPacket(10, 120, 20);
        ClientboundSetTitleTextPacket titlePacket = new ClientboundSetTitleTextPacket(title);
        ClientboundSetSubtitleTextPacket subPacket = new ClientboundSetSubtitleTextPacket(subtitle);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.connection.send(anim);
            player.connection.send(titlePacket);
            player.connection.send(subPacket);
        }
    }
}
