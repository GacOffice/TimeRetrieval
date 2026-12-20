package com.gachipack.time_retrieval.network;

import com.gachipack.time_retrieval.TimeRetrival;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record LobbyActionPayload(Action action) implements CustomPacketPayload {
    public enum Action {
        JOIN_GAME,
        RESTART_GAME,
        FORCE_RESTART_GAME
    }

    public static final Type<LobbyActionPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TimeRetrival.MODID, "lobby_action"));

    public static final StreamCodec<FriendlyByteBuf, LobbyActionPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> buf.writeEnum(p.action),
            buf -> new LobbyActionPayload(buf.readEnum(Action.class))
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
