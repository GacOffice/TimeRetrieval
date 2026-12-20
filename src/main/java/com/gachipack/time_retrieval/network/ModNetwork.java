package com.gachipack.time_retrieval.network;

import com.gachipack.time_retrieval.Config;
import com.gachipack.time_retrieval.TimeRetrival;
import com.gachipack.time_retrieval.client.ClientPayloadHandler;
import com.gachipack.time_retrieval.sync.GameState;
import com.gachipack.time_retrieval.sync.LobbyState;
import com.gachipack.time_retrieval.sync.ServerRole;
import com.gachipack.time_retrieval.timeloop.TimeLoopController;
import com.gachipack.time_retrieval.timeloop.TransferHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetwork {
    private ModNetwork() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(
                OpenSettingsPayload.TYPE,
                OpenSettingsPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> ClientPayloadHandler.handleOpenSettings(payload))
        );
        registrar.playToServer(
                UpdateSettingsPayload.TYPE,
                UpdateSettingsPayload.STREAM_CODEC,
                ModNetwork::handleUpdateSettings
        );
        registrar.playToServer(
                LobbyActionPayload.TYPE,
                LobbyActionPayload.STREAM_CODEC,
                ModNetwork::handleLobbyAction
        );
    }

    public static void sendOpenSettingsIfAllowed(ServerPlayer player) {
        TimeLoopController controller = TimeRetrival.controller();
        controller.sharedState().syncLobbySettingsUnlock();
        LobbyState lobby = controller.sharedState().readLobbyState();
        GameState game = controller.sharedState().readGameState();

        boolean isAdmin = player.hasPermissions(2);
        boolean canEdit = lobby.settingsUnlocked || isAdmin;
        if (!canEdit) {
            player.sendSystemMessage(Component.translatable("message.time_retrieval.settings_locked_admin_only"));
            return;
        }

        int activeCount = game.activePlayers != null ? game.activePlayers.size() : 0;
        OpenSettingsPayload payload = new OpenSettingsPayload(
                lobby.initialBudgetMinutes,
                lobby.shiftMinutes,
                lobby.voteSeconds,
                lobby.vaultSlots,
                lobby.vaultScope.name(),
                Config.MAX_VAULT_SLOTS.get(),
                activeCount,
                true,
                isAdmin,
                lobby.settingsUnlocked,
                Config.SERVER_ROLE.get() == ServerRole.SINGLE_SERVER
        );
        PacketDistributor.sendToPlayer(player, payload);
    }

    private static void handleUpdateSettings(UpdateSettingsPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer serverPlayer) {
                TimeRetrival.controller().applyLobbySettings(
                        serverPlayer,
                        payload.initialBudgetMinutes(),
                        payload.shiftMinutes(),
                        payload.voteSeconds(),
                        payload.vaultSlots(),
                        payload.scopeEnum()
                );
            }
        });
    }

    private static void handleLobbyAction(LobbyActionPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer serverPlayer)) {
                return;
            }
            switch (payload.action()) {
                case JOIN_GAME -> TransferHelper.sendToGame(serverPlayer);
                case RESTART_GAME -> TimeRetrival.controller().requestGameRestartFromLobby(serverPlayer, false);
                case FORCE_RESTART_GAME -> TimeRetrival.controller().requestGameRestartFromLobby(serverPlayer, true);
            }
        });
    }
}
