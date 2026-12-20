package com.gachipack.time_retrieval.block;

import com.gachipack.time_retrieval.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class DoorPartBlockEntity extends BlockEntity {
    private @Nullable BlockPos masterPos;

    public DoorPartBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DOOR_PART.get(), pos, state);
    }

    public @Nullable BlockPos getMasterPos() {
        return this.masterPos;
    }

    public void setMasterPos(BlockPos pos) {
        this.masterPos = pos.immutable();
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.masterPos != null) {
            tag.putLong("MasterPos", this.masterPos.asLong());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("MasterPos", Tag.TAG_LONG)) {
            this.masterPos = BlockPos.of(tag.getLong("MasterPos"));
        } else {
            this.masterPos = null;
        }
    }
}
