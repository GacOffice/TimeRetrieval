package com.gachipack.time_retrieval.registry;

import com.gachipack.time_retrieval.TimeRetrieval;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TimeRetrieval.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB = CREATIVE_MODE_TABS.register(
            "main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.time_retrieval"))
                    .icon(() -> ModItems.GRINCH_VICTORY_KEY.get().getDefaultInstance())
                    .displayItems((params, output) -> {
                        output.accept(ModItems.TIME_VAULT_ITEM.get());
                        output.accept(ModItems.DOOR_CONTROLLER_ITEM.get());
                        output.accept(ModItems.GRINCH_ALTAR_ITEM.get());
                        output.accept(ModItems.DUNGEON_COMPASS.get());
                        output.accept(ModItems.FROST_KEY.get());
                        output.accept(ModItems.BELL_KEY.get());
                        output.accept(ModItems.STAR_KEY.get());
                        output.accept(ModItems.GRINCH_LURE.get());
                        output.accept(ModItems.STOLEN_ORNAMENT.get());
                        output.accept(ModItems.GRINCH_VICTORY_KEY.get());
                    })
                    .build());

    private ModCreativeTabs() {}
}
