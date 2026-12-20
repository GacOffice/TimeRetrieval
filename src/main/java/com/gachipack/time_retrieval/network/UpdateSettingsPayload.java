package com.gachipack.time_retrieval.network;

import com.gachipack.time_retrieval.TimeRetrival;
import com.gachipack.time_retrieval.sync.VaultScope;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record UpdateSettingsPayload(
        double initialBudgetMinutes,
        double shiftMinutes,
        int voteSeconds,
        int vaultSlots,
        String vaultScope
) implements CustomPacketPayload {
    public static final Type<UpdateSettingsPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TimeRetrival.MODID, "update_settings"));

    public static final StreamCodec<FriendlyByteBuf, UpdateSettingsPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeDouble(p.initialBudgetMinutes);
                buf.writeDouble(p.shiftMinutes);
                buf.writeVarInt(p.voteSeconds);
                buf.writeVarInt(p.vaultSlots);
                buf.writeUtf(p.vaultScope);
            },
            buf -> new UpdateSettingsPayload(
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readUtf()
            )
    );

    public VaultScope scopeEnum() {
        return VaultScope.fromName(this.vaultScope);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
