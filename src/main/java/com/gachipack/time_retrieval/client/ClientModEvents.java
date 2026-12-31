package com.gachipack.time_retrieval.client;

import com.gachipack.time_retrieval.TimeRetrieval;
import com.gachipack.time_retrieval.network.ModNetwork;
import com.gachipack.time_retrieval.network.OpenVaultPayload;
import com.gachipack.time_retrieval.registry.ModBlockEntities;
import com.gachipack.time_retrieval.registry.ModEntities;
import com.gachipack.time_retrieval.registry.ModItems;
import com.gachipack.time_retrieval.registry.ModMenus;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CompassItem;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = TimeRetrieval.MODID, value = Dist.CLIENT)
public final class ClientModEvents {
    public static final KeyMapping OPEN_VAULT_KEY = new KeyMapping(
            "key.time_retrieval.open_vault",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "key.categories.time_retrieval");

    private ClientModEvents() {}

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        ModNetwork.setClientOpenSettingsHandler(ClientPayloadHandler::handleOpenSettings);
        ModNetwork.setClientFirstLoopLoreHandler(ClientPayloadHandler::handleFirstLoopLore);
        NeoForge.EVENT_BUS.addListener(ClientModEvents::onClientTick);
        NeoForge.EVENT_BUS.addListener(ClientModEvents::onItemTooltip);
        event.enqueueWork(() -> ItemProperties.register(
                ModItems.DUNGEON_COMPASS.get(),
                ResourceLocation.withDefaultNamespace("angle"),
                new CompassItemPropertyFunction((level, stack, entity) -> {
                    if (stack.getItem() instanceof CompassItem) {
                        var tracker = stack.get(DataComponents.LODESTONE_TRACKER);
                        if (tracker != null && tracker.target().isPresent()) {
                            return tracker.target().get();
                        }
                    }
                    return null;
                })));
    }

    @SubscribeEvent
    static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_VAULT_KEY);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        while (OPEN_VAULT_KEY.consumeClick()) {
            if (mc.player != null && mc.screen == null) {
                PacketDistributor.sendToServer(new OpenVaultPayload());
            }
        }
    }

    private static void onItemTooltip(ItemTooltipEvent event) {
        Item item = event.getItemStack().getItem();
        String loreKey = null;
        if (item == ModItems.FROST_KEY.get()) {
            loreKey = "lore.time_retrieval.frost_key";
        } else if (item == ModItems.BELL_KEY.get()) {
            loreKey = "lore.time_retrieval.bell_key";
        } else if (item == ModItems.STAR_KEY.get()) {
            loreKey = "lore.time_retrieval.star_key";
        } else if (item == ModItems.GRINCH_VICTORY_KEY.get()) {
            loreKey = "lore.time_retrieval.grinch_victory_key";
        } else if (item == ModItems.DUNGEON_COMPASS.get()) {
            loreKey = "lore.time_retrieval.dungeon_compass";
        } else if (item == ModItems.GRINCH_LURE.get()) {
            loreKey = "lore.time_retrieval.grinch_lure";
        } else if (item == ModItems.STOLEN_ORNAMENT.get()) {
            loreKey = "lore.time_retrieval.stolen_ornament";
        } else if (item == ModItems.TIME_VAULT_ITEM.get()) {
            loreKey = "lore.time_retrieval.time_vault";
        } else if (item == ModItems.GRINCH_ALTAR_ITEM.get()) {
            loreKey = "lore.time_retrieval.grinch_altar";
        } else if (item == ModItems.DOOR_CONTROLLER_ITEM.get()) {
            loreKey = "lore.time_retrieval.door_controller";
        }
        if (loreKey != null) {
            event.getToolTip()
                    .add(Component.translatable(loreKey).withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC));
        }
    }

    @SubscribeEvent
    static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.TIME_VAULT.get(), TimeVaultScreen::new);
    }

    @SubscribeEvent
    static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GrinchBossModel.LAYER_LOCATION, GrinchBossModel::createBodyLayer);
    }

    @SubscribeEvent
    static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.LOOP_NPC.get(), LoopNpcRenderer::new);
        event.registerEntityRenderer(ModEntities.GRINCH_BOSS.get(), GrinchBossRenderer::new);
        event.registerEntityRenderer(ModEntities.GIFT_BOMB.get(), ThrownItemRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.DOOR_CONTROLLER.get(), DoorMultiblockRenderer::new);
    }
}
