package com.gachipack.time_retrieval.registry;

import com.gachipack.time_retrieval.TimeRetrieval;
import com.gachipack.time_retrieval.entity.GiftBombProjectile;
import com.gachipack.time_retrieval.entity.GrinchBossEntity;
import com.gachipack.time_retrieval.entity.LoopNpcEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, TimeRetrieval.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<LoopNpcEntity>> LOOP_NPC = ENTITIES.register(
            "loop_npc",
            () -> EntityType.Builder.of(LoopNpcEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build("loop_npc"));

    public static final DeferredHolder<EntityType<?>, EntityType<GrinchBossEntity>> GRINCH_BOSS = ENTITIES.register(
            "grinch_boss",
            () -> EntityType.Builder.of(GrinchBossEntity::new, MobCategory.MONSTER)
                    .sized(0.85F, 2.3F)
                    .clientTrackingRange(12)
                    .build("grinch_boss"));

    public static final DeferredHolder<EntityType<?>, EntityType<GiftBombProjectile>> GIFT_BOMB = ENTITIES.register(
            "gift_bomb",
            () -> EntityType.Builder.<GiftBombProjectile>of(GiftBombProjectile::new, MobCategory.MISC)
                    .sized(0.35F, 0.35F)
                    .clientTrackingRange(8)
                    .updateInterval(2)
                    .build("gift_bomb"));

    private ModEntities() {}
}
