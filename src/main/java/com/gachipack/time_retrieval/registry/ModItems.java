package com.gachipack.time_retrieval.registry;

import com.gachipack.time_retrieval.TimeRetrival;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TimeRetrival.MODID);

    public static final DeferredItem<BlockItem> TIME_VAULT_ITEM = ITEMS.registerSimpleBlockItem("time_vault", ModBlocks.TIME_VAULT);
    public static final DeferredItem<BlockItem> DOOR_CONTROLLER_ITEM = ITEMS.registerSimpleBlockItem("door_controller", ModBlocks.DOOR_CONTROLLER);

    public static final DeferredItem<Item> FROST_KEY = ITEMS.registerSimpleItem(
            "frost_key",
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );
    public static final DeferredItem<Item> BELL_KEY = ITEMS.registerSimpleItem(
            "bell_key",
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );
    public static final DeferredItem<Item> STAR_KEY = ITEMS.registerSimpleItem(
            "star_key",
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );
    public static final DeferredItem<Item> GRINCH_VICTORY_KEY = ITEMS.registerSimpleItem(
            "grinch_victory_key",
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
    );

    private ModItems() {
    }
}
