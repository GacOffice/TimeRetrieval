package com.gachipack.time_retrieval.timeloop;

import com.gachipack.time_retrieval.Config;
import com.gachipack.time_retrieval.sync.ServerRole;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ClientboundTransferPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public final class TransferHelper {
    private TransferHelper() {
    }

    public static void sendToLobby(ServerPlayer player) {
        ServerRole role = Config.SERVER_ROLE.get();
        if (role == ServerRole.SINGLE_SERVER) {
            teleportToSingleServerLobby(player);
            return;
        }
        String host = Config.LOBBY_HOST.get();
        int port = Config.LOBBY_PORT.get();
        player.sendSystemMessage(Component.translatable("message.time_retrieval.transferring_lobby"));
        player.connection.send(new ClientboundTransferPacket(host, port));
    }

    public static void sendToGame(ServerPlayer player) {
        ServerRole role = Config.SERVER_ROLE.get();
        if (role == ServerRole.SINGLE_SERVER) {
            player.sendSystemMessage(Component.translatable("message.time_retrieval.single_server_already_in_game"));
            return;
        }
        String host = Config.GAME_HOST.get();
        int port = Config.GAME_PORT.get();
        player.sendSystemMessage(Component.translatable("message.time_retrieval.transferring_game"));
        player.connection.send(new ClientboundTransferPacket(host, port));
    }

    private static void teleportToSingleServerLobby(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        ResourceLocation dimId = ResourceLocation.tryParse(Config.SINGLE_SERVER_LOBBY_DIM.get());
        ServerLevel target = dimId != null
                ? server.getLevel(ResourceKey.create(Registries.DIMENSION, dimId))
                : server.overworld();
        if (target == null) {
            target = server.overworld();
        }
        player.teleportTo(
                target,
                target.getSharedSpawnPos().getX() + 0.5,
                target.getSharedSpawnPos().getY(),
                target.getSharedSpawnPos().getZ() + 0.5,
                player.getYRot(),
                player.getXRot()
        );
        player.sendSystemMessage(Component.translatable("message.time_retrieval.returned_to_lobby_local"));
    }
}
