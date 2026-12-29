package com.gachipack.time_retrieval.timeloop;

import com.gachipack.time_retrieval.Config;
import com.gachipack.time_retrieval.sync.ServerRole;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ClientboundTransferPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;

public final class TransferHelper {
    private static final Logger LOGGER = LogUtils.getLogger();

    private TransferHelper() {}

    public static void sendToLobby(ServerPlayer player) {
        sendToLobby(player, true);
    }

    public static void sendToLobbyForced(ServerPlayer player) {
        sendToLobby(player, false);
    }

    private static void sendToLobby(ServerPlayer player, boolean checkReachability) {
        ServerRole role = Config.SERVER_ROLE.get();
        if (role == ServerRole.SINGLE_SERVER) {
            teleportToSingleServerLobby(player);
            return;
        }
        String host = Config.LOBBY_HOST.get();
        int port = Config.LOBBY_PORT.get();
        transferWithCheck(
                player,
                host,
                port,
                checkReachability,
                "message.time_retrieval.transferring_lobby",
                "message.time_retrieval.lobby_server_offline");
    }

    public static void sendToGame(ServerPlayer player) {
        ServerRole role = Config.SERVER_ROLE.get();
        if (role == ServerRole.SINGLE_SERVER) {
            player.sendSystemMessage(Component.translatable("message.time_retrieval.single_server_already_in_game"));
            return;
        }
        String host = Config.GAME_HOST.get();
        int port = Config.GAME_PORT.get();
        transferWithCheck(
                player,
                host,
                port,
                true,
                "message.time_retrieval.transferring_game",
                "message.time_retrieval.game_server_offline");
    }

    private static void transferWithCheck(
            ServerPlayer player,
            String host,
            int port,
            boolean checkReachability,
            String transferringKey,
            String offlineKey) {
        if (!checkReachability) {
            player.sendSystemMessage(Component.translatable(transferringKey));
            player.connection.send(new ClientboundTransferPacket(host, port));
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        int timeoutMs = Config.TARGET_SERVER_PROBE_TIMEOUT_MS.get();
        CompletableFuture.supplyAsync(() -> isTcpReachable(host, port, timeoutMs))
                .thenAccept(reachable -> server.execute(() -> {
                    if (player.hasDisconnected()) {
                        return;
                    }
                    if (!reachable) {
                        LOGGER.warn("Transfer target {}:{} is unreachable (timeout {}ms).", host, port, timeoutMs);
                        player.sendSystemMessage(Component.translatable(offlineKey, host, port));
                        return;
                    }
                    player.sendSystemMessage(Component.translatable(transferringKey));
                    player.connection.send(new ClientboundTransferPacket(host, port));
                }));
    }

    private static boolean isTcpReachable(String host, int port, int timeoutMs) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), timeoutMs);
            return true;
        } catch (IOException ex) {
            return false;
        }
    }

    private static void teleportToSingleServerLobby(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        ResourceLocation dimId = ResourceLocation.tryParse(Config.SINGLE_SERVER_LOBBY_DIM.get());
        ServerLevel target =
                dimId != null ? server.getLevel(ResourceKey.create(Registries.DIMENSION, dimId)) : server.overworld();
        if (target == null) {
            target = server.overworld();
        }
        player.teleportTo(
                target,
                target.getSharedSpawnPos().getX() + 0.5,
                target.getSharedSpawnPos().getY(),
                target.getSharedSpawnPos().getZ() + 0.5,
                player.getYRot(),
                player.getXRot());
        player.sendSystemMessage(Component.translatable("message.time_retrieval.returned_to_lobby_local"));
    }
}
