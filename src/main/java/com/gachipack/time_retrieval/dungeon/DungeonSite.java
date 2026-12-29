package com.gachipack.time_retrieval.dungeon;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

public final class DungeonSite {
    public final DungeonType type;
    public BlockPos pos;
    public boolean generated;
    public boolean visited;

    public DungeonSite(DungeonType type, BlockPos pos, boolean generated, boolean visited) {
        this.type = type;
        this.pos = pos.immutable();
        this.generated = generated;
        this.visited = visited;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Type", type.id());
        tag.putLong("Pos", pos.asLong());
        tag.putBoolean("Generated", generated);
        tag.putBoolean("Visited", visited);
        return tag;
    }

    public static DungeonSite load(CompoundTag tag) {
        DungeonType type = DungeonType.fromId(tag.getString("Type"));
        BlockPos pos = BlockPos.of(tag.getLong("Pos"));
        boolean generated = tag.getBoolean("Generated");
        boolean visited = tag.getBoolean("Visited");
        return new DungeonSite(type, pos, generated, visited);
    }
}
