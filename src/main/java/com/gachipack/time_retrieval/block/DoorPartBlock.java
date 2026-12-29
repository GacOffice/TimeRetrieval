package com.gachipack.time_retrieval.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class DoorPartBlock extends BaseEntityBlock {
    public static final MapCodec<DoorPartBlock> CODEC = simpleCodec(DoorPartBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    public DoorPartBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.SOUTH));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        // Rendered as a single unified 5x1x6 multiblock by DoorMultiblockRenderer on DoorControllerBlockEntity
        return RenderShape.INVISIBLE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DoorPartBlockEntity(pos, state);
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
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof DoorPartBlockEntity part && part.getMasterPos() != null) {
                BlockEntity master = level.getBlockEntity(part.getMasterPos());
                if (master instanceof DoorControllerBlockEntity controller) {
                    controller.handleInteract(serverPlayer, stack);
                }
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide && level instanceof ServerLevel serverLevel) {
            if (!DoorControllerBlock.BREAKING_MULTIBLOCK.get()) {
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof DoorPartBlockEntity part && part.getMasterPos() != null) {
                    Direction facing = state.hasProperty(FACING) ? state.getValue(FACING) : Direction.SOUTH;
                    DoorControllerBlock.disassembleMultiblock(serverLevel, part.getMasterPos(), facing, pos);
                }
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
