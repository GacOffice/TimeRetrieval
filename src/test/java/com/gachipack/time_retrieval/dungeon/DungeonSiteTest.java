package com.gachipack.time_retrieval.dungeon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

class DungeonSiteTest {

    @Test
    void saveAndLoadRoundTripPreservesAllFields() {
        BlockPos pos = new BlockPos(-128, 72, 256);
        DungeonSite original = new DungeonSite(DungeonType.STARLIGHT_OBSERVATORY, pos, true, true);

        CompoundTag tag = original.save();
        DungeonSite loaded = DungeonSite.load(tag);

        assertEquals(DungeonType.STARLIGHT_OBSERVATORY, loaded.type);
        assertEquals(pos, loaded.pos);
        assertTrue(loaded.generated);
        assertTrue(loaded.visited);
    }

    @Test
    void constructorStoresImmutableBlockPosCopy() {
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos(10, 64, -20);
        DungeonSite site = new DungeonSite(DungeonType.BELFRY_SANCTUM, mutable, false, false);

        mutable.set(99, 100, 99);

        assertEquals(new BlockPos(10, 64, -20), site.pos);
    }

    @Test
    void loadDefaultsMissingAndUnknownFieldsSafely() {
        DungeonSite fromEmpty = DungeonSite.load(new CompoundTag());
        assertEquals(DungeonType.FROST_CITADEL, fromEmpty.type);
        assertEquals(BlockPos.ZERO, fromEmpty.pos);
        assertFalse(fromEmpty.generated);
        assertFalse(fromEmpty.visited);

        CompoundTag unknownType = new CompoundTag();
        unknownType.putString("Type", "nonexistent_dungeon");
        DungeonSite fromUnknown = DungeonSite.load(unknownType);
        assertEquals(DungeonType.FROST_CITADEL, fromUnknown.type);
    }
}
