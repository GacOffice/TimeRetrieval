package com.gachipack.time_retrieval.block;

import com.gachipack.time_retrieval.TimeRetrieval;
import com.gachipack.time_retrieval.registry.ModBlockEntities;
import com.gachipack.time_retrieval.registry.ModBlocks;
import com.gachipack.time_retrieval.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class DoorControllerBlockEntity extends BlockEntity {
    public static final int ALL_KEYS_MASK = 0b1111;

    private int insertedMask = 0;

    public DoorControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DOOR_CONTROLLER.get(), pos, state);
    }

    public int getInsertedMask() {
        return this.insertedMask;
    }

    public int getInsertedCount() {
        return Integer.bitCount(this.insertedMask & ALL_KEYS_MASK);
    }

    public boolean isOpen() {
        return (this.insertedMask & ALL_KEYS_MASK) == ALL_KEYS_MASK;
    }

    public boolean validateStructure() {
        if (this.level == null) {
            return true;
        }
        BlockState state = getBlockState();
        Direction facing = state.hasProperty(DoorControllerBlock.FACING)
                ? state.getValue(DoorControllerBlock.FACING)
                : Direction.SOUTH;
        Direction right = facing.getClockWise();
        for (int w = -DoorControllerBlock.HALF_WIDTH; w <= DoorControllerBlock.HALF_WIDTH; w++) {
            for (int h = 0; h < DoorControllerBlock.HEIGHT; h++) {
                if (w == 0 && h == 0) {
                    continue;
                }
                BlockPos pos = this.worldPosition.relative(right, w).above(h);
                if (!this.level.getBlockState(pos).is(ModBlocks.DOOR_PART.get())) {
                    return false;
                }
            }
        }
        return true;
    }

    public void handleInteract(ServerPlayer player, ItemStack held) {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return;
        }
        int keyBit = keyBitFor(held.getItem());
        if (keyBit == 0) {
            player.sendSystemMessage(Component.translatable(
                    "message.time_retrieval.door_progress", getInsertedCount(), missingKeysSummary()));
            return;
        }
        if ((this.insertedMask & keyBit) != 0) {
            player.sendSystemMessage(
                    Component.translatable("message.time_retrieval.door_key_already_inserted", held.getHoverName()));
            return;
        }

        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }

        this.insertedMask |= keyBit;
        int count = getInsertedCount();

        BlockState current = getBlockState();
        BlockState updated = current.hasProperty(DoorControllerBlock.STAGE)
                ? current.setValue(DoorControllerBlock.STAGE, count)
                : current;
        if (updated != current) {
            serverLevel.setBlock(this.worldPosition, updated, Block.UPDATE_ALL);
        }
        setChanged();
        serverLevel.sendBlockUpdated(this.worldPosition, current, updated, Block.UPDATE_ALL);

        serverLevel.playSound(
                null, this.worldPosition, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.0F, 0.85F + count * 0.1F);
        serverLevel.playSound(
                null,
                this.worldPosition,
                SoundEvents.EXPERIENCE_ORB_PICKUP,
                SoundSource.BLOCKS,
                0.9F,
                1.0F + count * 0.1F);

        if (isOpen()) {
            Direction facing = updated.hasProperty(DoorControllerBlock.FACING)
                    ? updated.getValue(DoorControllerBlock.FACING)
                    : Direction.SOUTH;
            TimeRetrieval.controller().triggerVictory(serverLevel, this.worldPosition, facing);
        } else {
            player.sendSystemMessage(Component.translatable(
                    "message.time_retrieval.door_key_inserted", held.getHoverName(), count, missingKeysSummary()));
        }
    }

    private int keyBitFor(Item item) {
        if (item == ModItems.FROST_KEY.get()) return 1 << 0;
        if (item == ModItems.BELL_KEY.get()) return 1 << 1;
        if (item == ModItems.STAR_KEY.get()) return 1 << 2;
        if (item == ModItems.GRINCH_VICTORY_KEY.get()) return 1 << 3;
        return 0;
    }

    private String missingKeysSummary() {
        List<String> missing = new ArrayList<>();
        if ((this.insertedMask & (1 << 0)) == 0)
            missing.add(ModItems.FROST_KEY.get().getDescription().getString());
        if ((this.insertedMask & (1 << 1)) == 0)
            missing.add(ModItems.BELL_KEY.get().getDescription().getString());
        if ((this.insertedMask & (1 << 2)) == 0)
            missing.add(ModItems.STAR_KEY.get().getDescription().getString());
        if ((this.insertedMask & (1 << 3)) == 0)
            missing.add(ModItems.GRINCH_VICTORY_KEY.get().getDescription().getString());
        return missing.isEmpty() ? "-" : String.join(", ", missing);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("InsertedMask", this.insertedMask);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.insertedMask = tag.getInt("InsertedMask") & ALL_KEYS_MASK;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
