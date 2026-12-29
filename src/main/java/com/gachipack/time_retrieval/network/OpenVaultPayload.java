package com.gachipack.time_retrieval.network;

import com.gachipack.time_retrieval.TimeRetrieval;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record OpenVaultPayload() implements CustomPacketPayload {
    public static final Type<OpenVaultPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TimeRetrieval.MODID, "open_vault"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenVaultPayload> STREAM_CODEC =
            StreamCodec.unit(new OpenVaultPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
