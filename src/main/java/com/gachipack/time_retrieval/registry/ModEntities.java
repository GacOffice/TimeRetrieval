package com.gachipack.time_retrieval.registry;

import com.gachipack.time_retrieval.TimeRetrival;
import com.gachipack.time_retrieval.entity.LoopNpcEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, TimeRetrival.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<LoopNpcEntity>> LOOP_NPC = ENTITIES.register(
            "loop_npc",
            () -> EntityType.Builder.of(LoopNpcEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build("loop_npc"));

    private ModEntities() {}
}
