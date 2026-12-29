package com.gachipack.time_retrieval.block;

import com.gachipack.time_retrieval.TimeRetrieval;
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
import net.minecraft.world.level.block.Blocks;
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

    public static final int HALF_WIDTH = 2; // total width = 5 (-2..+2)
    public static final int HEIGHT = 6;

    static final ThreadLocal<Boolean> BREAKING_MULTIBLOCK = ThreadLocal.withInitial(() -> Boolean.FALSE);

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
        return RenderShape.ENTITYBLOCK_ANIMATED;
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

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide && level instanceof ServerLevel serverLevel) {
            if (!BREAKING_MULTIBLOCK.get()) {
                Direction facing = state.hasProperty(FACING) ? state.getValue(FACING) : Direction.SOUTH;
                disassembleMultiblock(serverLevel, pos, facing, pos);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /**
     * Breaks all sibling blocks belonging to this 5x1x6 multiblock and clears doorOrigin
     * if it matches this controller.
     */
    public static void disassembleMultiblock(
            ServerLevel level, BlockPos origin, Direction facing, @Nullable BlockPos skipPos) {
        if (BREAKING_MULTIBLOCK.get()) {
            return;
        }
        BREAKING_MULTIBLOCK.set(Boolean.TRUE);
        try {
            Direction horizontalFacing = facing.getAxis().isHorizontal() ? facing : Direction.SOUTH;
            Direction right = horizontalFacing.getClockWise();
            for (int w = -HALF_WIDTH; w <= HALF_WIDTH; w++) {
                for (int h = 0; h < HEIGHT; h++) {
                    BlockPos partPos = origin.relative(right, w).above(h);
                    if (partPos.equals(skipPos)) {
                        continue;
                    }
                    BlockState partState = level.getBlockState(partPos);
                    if (partState.is(ModBlocks.DOOR_CONTROLLER.get()) || partState.is(ModBlocks.DOOR_PART.get())) {
                        level.removeBlock(partPos, false);
                    }
                }
            }
            TimeLoopWorldData data = TimeLoopWorldData.get(level.getServer());
            if (origin.equals(data.doorOrigin)) {
                data.doorOrigin = null;
                data.setDirty();
            }
            TimeRetrieval.LOGGER.info("Disassembled 5x1x6 door multiblock at {}.", origin.toShortString());
        } finally {
            BREAKING_MULTIBLOCK.set(Boolean.FALSE);
        }
    }

    /**
     * Places the 5 wide x 1 deep x 6 high unified multiblock door centered at origin (bottom-center).
     */
    public static void placeDoorStructure(ServerLevel level, BlockPos origin, Direction facing) {
        Direction horizontalFacing = facing.getAxis().isHorizontal() ? facing : Direction.SOUTH;
        Direction right = horizontalFacing.getClockWise();

        // Replace any previously tracked door so worlds don't accumulate duplicate origins
        TimeLoopWorldData data = TimeLoopWorldData.get(level.getServer());
        if (data.doorOrigin != null
                && !data.doorOrigin.equals(origin)
                && level.dimension().location().equals(data.doorDimension)) {
            disassembleMultiblock(level, data.doorOrigin, data.doorFacing, null);
        }

        // Smoothly level and clear a generous plaza around the door so nearby NPCs and the vault
        // are never buried or walled into hillsides.
        int plazaHalfW = HALF_WIDTH + 4; // 6 blocks left/right
        int plazaBack = 4;
        int plazaFront = 7;
        for (int w = -plazaHalfW; w <= plazaHalfW; w++) {
            for (int d = -plazaBack; d <= plazaFront; d++) {
                BlockPos colBase = origin.relative(right, w).relative(horizontalFacing, d);
                // Clear space above the plaza floor
                for (int h = 0; h <= HEIGHT + 4; h++) {
                    BlockPos clearPos = colBase.above(h);
                    boolean isDoorSlot = (d == 0 && Math.abs(w) <= HALF_WIDTH && h < HEIGHT);
                    if (!isDoorSlot
                            && !level.getBlockState(clearPos).isAir()
                            && level.getBlockState(clearPos).getDestroySpeed(level, clearPos) >= 0) {
                        level.setBlock(clearPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                    }
                }
                // Fill solid support underneath (tapered up to 10 blocks deep)
                Block floorBlock = (Math.abs(w) <= HALF_WIDTH + 1 && d >= -1 && d <= 4)
                        ? Blocks.POLISHED_DEEPSLATE
                        : Blocks.STONE_BRICKS;
                level.setBlock(colBase.below(), floorBlock.defaultBlockState(), Block.UPDATE_ALL);
                for (int depth = 2; depth <= 10; depth++) {
                    BlockPos sub = colBase.below(depth);
                    if (level.getBlockState(sub).isSolid()) {
                        break;
                    }
                    level.setBlock(sub, Blocks.COBBLESTONE.defaultBlockState(), Block.UPDATE_ALL);
                }
            }
        }
        // Taper the outer ring (3 blocks beyond the plaza) to smooth steep cut walls into walkable slopes
        int blendRadius = 3;
        for (int w = -plazaHalfW - blendRadius; w <= plazaHalfW + blendRadius; w++) {
            for (int d = -plazaBack - blendRadius; d <= plazaFront + blendRadius; d++) {
                int dw = Math.max(0, Math.abs(w) - plazaHalfW);
                int dd = d < -plazaBack ? (-plazaBack - d) : (d > plazaFront ? (d - plazaFront) : 0);
                int ring = Math.max(dw, dd);
                if (ring == 0) {
                    continue;
                }
                BlockPos colBase = origin.relative(right, w).relative(horizontalFacing, d);
                int allowedAbove = ring * 2;
                for (int h = allowedAbove + 1; h <= allowedAbove + 6; h++) {
                    BlockPos p = colBase.above(h);
                    if (!level.getBlockState(p).isAir()
                            && level.getBlockState(p).getDestroySpeed(level, p) >= 0) {
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                    }
                }
            }
        }

        // Place a convenient Persistent Loop Vault beside the door frame, clear of both NPCs at (+/-3, +3)
        BlockPos vaultPos = origin.relative(right, 5).relative(horizontalFacing, 1);
        level.setBlock(vaultPos, ModBlocks.TIME_VAULT.get().defaultBlockState(), Block.UPDATE_ALL);

        BREAKING_MULTIBLOCK.set(Boolean.TRUE);
        try {
            for (int w = -HALF_WIDTH; w <= HALF_WIDTH; w++) {
                for (int h = 0; h < HEIGHT; h++) {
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
        } finally {
            BREAKING_MULTIBLOCK.set(Boolean.FALSE);
        }

        data.doorOrigin = origin.immutable();
        data.doorDimension = level.dimension().location();
        data.doorFacing = horizontalFacing;
        data.setDirty();
    }
}
