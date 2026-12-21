package com.gachipack.time_retrieval.block;

import com.gachipack.time_retrieval.registry.ModBlocks;
import com.gachipack.time_retrieval.timeloop.TimeLoopWorldData;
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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class DoorControllerBlock extends BaseEntityBlock {
    public static final MapCodec<DoorControllerBlock> CODEC = simpleCodec(DoorControllerBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 4);

    public DoorControllerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(
                this.stateDefinition.any().setValue(FACING, Direction.SOUTH).setValue(STAGE, 0));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, STAGE);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DoorControllerBlockEntity(pos, state);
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
            if (be instanceof DoorControllerBlockEntity controller) {
                controller.handleInteract(serverPlayer, stack);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /**
     * Places the 5 wide x 1 deep x 6 high starting door centered at origin (bottom-center).
     */
    public static void placeDoorStructure(ServerLevel level, BlockPos origin, Direction facing) {
        Direction horizontalFacing = facing.getAxis().isHorizontal() ? facing : Direction.SOUTH;
        Direction right = horizontalFacing.getClockWise();

        for (int w = -2; w <= 2; w++) {
            for (int h = 0; h < 6; h++) {
                BlockPos pos = origin.relative(right, w).above(h);
                if (w == 0 && h == 0) {
                    level.setBlock(
                            pos,
                            ModBlocks.DOOR_CONTROLLER
                                    .get()
                                    .defaultBlockState()
                                    .setValue(FACING, horizontalFacing)
                                    .setValue(STAGE, 0),
                            Block.UPDATE_ALL);
                } else {
                    level.setBlock(
                            pos,
                            ModBlocks.DOOR_PART.get().defaultBlockState().setValue(FACING, horizontalFacing),
                            Block.UPDATE_ALL);
                    BlockEntity be = level.getBlockEntity(pos);
                    if (be instanceof DoorPartBlockEntity part) {
                        part.setMasterPos(origin);
                    }
                }
            }
        }

        TimeLoopWorldData data = TimeLoopWorldData.get(level.getServer());
        data.doorOrigin = origin.immutable();
        data.doorDimension = level.dimension().location();
        data.doorFacing = horizontalFacing;
        data.setDirty();
    }
}
