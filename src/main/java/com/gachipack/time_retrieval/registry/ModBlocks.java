package com.gachipack.time_retrieval.registry;

import com.gachipack.time_retrieval.TimeRetrival;
import com.gachipack.time_retrieval.block.DoorControllerBlock;
import com.gachipack.time_retrieval.block.DoorPartBlock;
import com.gachipack.time_retrieval.block.TimeVaultBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TimeRetrival.MODID);

    public static final DeferredBlock<DoorControllerBlock> DOOR_CONTROLLER = BLOCKS.register(
            "door_controller",
            () -> new DoorControllerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<DoorPartBlock> DOOR_PART = BLOCKS.register(
            "door_part",
            () -> new DoorPartBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<TimeVaultBlock> TIME_VAULT = BLOCKS.register(
            "time_vault",
            () -> new TimeVaultBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(5.0F, 1200.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    private ModBlocks() {
    }
}
