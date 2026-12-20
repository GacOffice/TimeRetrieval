package com.gachipack.time_retrieval.network;

import com.gachipack.time_retrieval.TimeRetrival;
import com.gachipack.time_retrieval.sync.VaultScope;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record OpenSettingsPayload(
        double initialBudgetMinutes,
        double shiftMinutes,
        int voteSeconds,
        int vaultSlots,
        String vaultScope,
        int maxVaultSlots,
        int activePlayersCount,
        boolean canEdit,
        boolean canForceRestart,
        boolean settingsUnlocked,
        boolean isSingleServer
) implements CustomPacketPayload {
    public static final Type<OpenSettingsPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TimeRetrival.MODID, "open_settings"));

    public static final StreamCodec<FriendlyByteBuf, OpenSettingsPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeDouble(p.initialBudgetMinutes);
                buf.writeDouble(p.shiftMinutes);
                buf.writeVarInt(p.voteSeconds);
                buf.writeVarInt(p.vaultSlots);
                buf.writeUtf(p.vaultScope);
                buf.writeVarInt(p.maxVaultSlots);
                buf.writeVarInt(p.activePlayersCount);
                buf.writeBoolean(p.canEdit);
                buf.writeBoolean(p.canForceRestart);
                buf.writeBoolean(p.settingsUnlocked);
                buf.writeBoolean(p.isSingleServer);
            },
            buf -> new OpenSettingsPayload(
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readUtf(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readBoolean(),
                    buf.readBoolean(),
                    buf.readBoolean(),
                    buf.readBoolean()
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
