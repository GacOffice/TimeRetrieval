package com.gachipack.time_retrieval.network;

import com.gachipack.time_retrieval.TimeRetrieval;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record FirstLoopLorePayload() implements CustomPacketPayload {
    public static final Type<FirstLoopLorePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TimeRetrieval.MODID, "first_loop_lore"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FirstLoopLorePayload> STREAM_CODEC =
            StreamCodec.unit(new FirstLoopLorePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
