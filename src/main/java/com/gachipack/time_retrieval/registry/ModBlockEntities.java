package com.gachipack.time_retrieval.registry;

import com.gachipack.time_retrieval.TimeRetrieval;
import com.gachipack.time_retrieval.block.DoorControllerBlockEntity;
import com.gachipack.time_retrieval.block.DoorPartBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, TimeRetrieval.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DoorControllerBlockEntity>> DOOR_CONTROLLER =
            BLOCK_ENTITIES.register(
                    "door_controller",
                    () -> BlockEntityType.Builder.of(DoorControllerBlockEntity::new, ModBlocks.DOOR_CONTROLLER.get())
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DoorPartBlockEntity>> DOOR_PART =
            BLOCK_ENTITIES.register(
                    "door_part",
                    () -> BlockEntityType.Builder.of(DoorPartBlockEntity::new, ModBlocks.DOOR_PART.get())
                            .build(null));

    private ModBlockEntities() {}
}
