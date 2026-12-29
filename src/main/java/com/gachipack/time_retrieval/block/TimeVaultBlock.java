package com.gachipack.time_retrieval.block;

import com.gachipack.time_retrieval.menu.TimeVaultMenu;
import com.gachipack.time_retrieval.sync.VaultScope;
import com.gachipack.time_retrieval.timeloop.TimeLoopWorldData;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Persistent Vault block backed by TimeLoopWorldData (outside salolib snapshots
 * and safe across player death). Supports configurable slot count and PER_PLAYER / SHARED scope.
 */
public class TimeVaultBlock extends Block {
    public static final MapCodec<TimeVaultBlock> CODEC = simpleCodec(TimeVaultBlock::new);

    public TimeVaultBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    public static void openVault(ServerPlayer serverPlayer) {
        if (serverPlayer.getServer() == null) {
            return;
        }
        TimeLoopWorldData data = TimeLoopWorldData.get(serverPlayer.getServer());
        int slots = Math.max(1, data.vaultSlots);
        boolean shared = data.vaultScope == VaultScope.SHARED;
        Component title = Component.translatable(
                shared ? "container.time_retrieval.vault_shared" : "container.time_retrieval.vault_personal");
        serverPlayer.openMenu(
                new SimpleMenuProvider(
                        (containerId, inv, p) -> TimeVaultMenu.createServer(containerId, inv, data, p.getUUID()),
                        title),
                buf -> {
                    buf.writeVarInt(slots);
                    buf.writeBoolean(shared);
                });
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            openVault(serverPlayer);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
