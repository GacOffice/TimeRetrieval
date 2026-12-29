package com.gachipack.time_retrieval.network;

import com.gachipack.time_retrieval.Config;
import com.gachipack.time_retrieval.TimeRetrieval;
import com.gachipack.time_retrieval.block.TimeVaultBlock;
import com.gachipack.time_retrieval.sync.GameState;
import com.gachipack.time_retrieval.sync.LobbyState;
import com.gachipack.time_retrieval.sync.ServerRole;
import com.gachipack.time_retrieval.timeloop.TimeLoopController;
import com.gachipack.time_retrieval.timeloop.TransferHelper;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetwork {
    private static volatile Consumer<OpenSettingsPayload> clientOpenSettingsHandler = payload -> {};
    private static volatile Runnable clientFirstLoopLoreHandler = () -> {};

    private ModNetwork() {}

    /**
     * Installed strictly from ClientModEvents on Dist.CLIENT so dedicated servers
     * never load any client screen or Minecraft client class via ModNetwork.
     */
    public static void setClientOpenSettingsHandler(Consumer<OpenSettingsPayload> handler) {
        clientOpenSettingsHandler = handler != null ? handler : payload -> {};
    }

    public static void setClientFirstLoopLoreHandler(Runnable handler) {
        clientFirstLoopLoreHandler = handler != null ? handler : () -> {};
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(
                OpenSettingsPayload.TYPE,
                OpenSettingsPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> clientOpenSettingsHandler.accept(payload)));
        registrar.playToClient(
                FirstLoopLorePayload.TYPE,
                FirstLoopLorePayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> clientFirstLoopLoreHandler.run()));
        registrar.playToServer(
                UpdateSettingsPayload.TYPE, UpdateSettingsPayload.STREAM_CODEC, ModNetwork::handleUpdateSettings);
        registrar.playToServer(LobbyActionPayload.TYPE, LobbyActionPayload.STREAM_CODEC, ModNetwork::handleLobbyAction);
        registrar.playToServer(OpenVaultPayload.TYPE, OpenVaultPayload.STREAM_CODEC, ModNetwork::handleOpenVault);
    }

    public static void sendFirstLoopLore(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new FirstLoopLorePayload());
    }

    public static void sendOpenSettingsIfAllowed(ServerPlayer player) {
        ServerRole role = Config.SERVER_ROLE.get();
        if (role == ServerRole.GAME) {
            player.sendSystemMessage(Component.translatable("message.time_retrieval.settings_lobby_only"));
            return;
        }
        TimeLoopController controller = TimeRetrieval.controller();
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
                role == ServerRole.SINGLE_SERVER);
        PacketDistributor.sendToPlayer(player, payload);
    }

    private static void handleUpdateSettings(UpdateSettingsPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer serverPlayer)) {
                return;
            }
            if (Config.SERVER_ROLE.get() == ServerRole.GAME) {
                serverPlayer.sendSystemMessage(Component.translatable("message.time_retrieval.settings_lobby_only"));
                return;
            }
            TimeRetrieval.controller()
                    .applyLobbySettings(
                            serverPlayer,
                            payload.initialBudgetMinutes(),
                            payload.shiftMinutes(),
                            payload.voteSeconds(),
                            payload.vaultSlots(),
                            payload.scopeEnum());
        });
    }

    private static void handleLobbyAction(LobbyActionPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer serverPlayer)) {
                return;
            }
            ServerRole role = Config.SERVER_ROLE.get();
            switch (payload.action()) {
                case JOIN_GAME -> {
                    if (role == ServerRole.GAME) {
                        serverPlayer.sendSystemMessage(
                                Component.translatable("message.time_retrieval.already_in_game"));
                        return;
                    }
                    TransferHelper.sendToGame(serverPlayer);
                }
                case RESTART_GAME -> TimeRetrieval.controller().requestGameRestart(serverPlayer, false);
                case FORCE_RESTART_GAME -> TimeRetrieval.controller().requestGameRestart(serverPlayer, true);
            }
        });
    }

    private static void handleOpenVault(OpenVaultPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer serverPlayer)) {
                return;
            }
            if (Config.SERVER_ROLE.get() == ServerRole.LOBBY) {
                serverPlayer.sendSystemMessage(Component.translatable("message.time_retrieval.vault_game_only"));
                return;
            }
            TimeVaultBlock.openVault(serverPlayer);
        });
    }
}
