package com.gachipack.time_retrieval.block;

import com.gachipack.time_retrieval.entity.GrinchBossEntity;
import com.gachipack.time_retrieval.registry.ModEntities;
import com.gachipack.time_retrieval.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Grinch Summon Method #2 (placed inside the Tainted Workshop dungeon):
 * Right-click with a Stolen Ornament (or 4 Emeralds) to awaken the Grinch Boss.
 */
public class GrinchAltarBlock extends Block {
    public GrinchAltarBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hitResult) {
        if (!level.isClientSide && level instanceof ServerLevel serverLevel && player instanceof ServerPlayer sp) {
            boolean isOrnament = stack.is(ModItems.STOLEN_ORNAMENT.get());
            boolean isEmeralds = stack.is(Items.EMERALD) && stack.getCount() >= 4;
            if (!isOrnament && !isEmeralds) {
                sp.sendSystemMessage(Component.translatable("message.time_retrieval.grinch_altar_hint"));
                return ItemInteractionResult.SUCCESS;
            }
            if (GrinchBossEntity.isGrinchNearby(serverLevel, pos, 64.0)) {
                sp.sendSystemMessage(Component.translatable("message.time_retrieval.grinch_already_active"));
                return ItemInteractionResult.FAIL;
            }
            GrinchBossEntity grinch = ModEntities.GRINCH_BOSS.get().create(serverLevel);
            if (grinch == null) {
                return ItemInteractionResult.FAIL;
            }
            if (!player.getAbilities().instabuild) {
                stack.shrink(isOrnament ? 1 : 4);
            }
            grinch.moveTo(pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 0.0F, 0.0F);
            serverLevel.addFreshEntity(grinch);
            serverLevel.sendParticles(
                    ParticleTypes.WITCH, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 45, 1.0, 1.2, 1.0, 0.08);
            serverLevel.playSound(null, pos, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.8F, 1.15F);
            for (ServerPlayer online : serverLevel.getServer().getPlayerList().getPlayers()) {
                online.sendSystemMessage(
                        Component.translatable("message.time_retrieval.grinch_summoned_altar", sp.getName()));
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }
}
