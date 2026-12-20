package com.gachipack.time_retrieval;

import com.gachipack.time_retrieval.client.LoopNpcRenderer;
import com.gachipack.time_retrieval.client.TimeVaultScreen;
import com.gachipack.time_retrieval.command.ModCommands;
import com.gachipack.time_retrieval.entity.LoopNpcEntity;
import com.gachipack.time_retrieval.network.ModNetwork;
import com.gachipack.time_retrieval.registry.ModBlockEntities;
import com.gachipack.time_retrieval.registry.ModBlocks;
import com.gachipack.time_retrieval.registry.ModCreativeTabs;
import com.gachipack.time_retrieval.registry.ModEntities;
import com.gachipack.time_retrieval.registry.ModItems;
import com.gachipack.time_retrieval.registry.ModMenus;
import com.gachipack.time_retrieval.timeloop.TimeLoopController;
import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;

@Mod(TimeRetrival.MODID)
public class TimeRetrival {
    public static final String MODID = "time_retrieval";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final TimeLoopController CONTROLLER = new TimeLoopController();

    public TimeRetrival(IEventBus modEventBus, ModContainer modContainer) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);

        modEventBus.addListener(this::registerAttributes);
        modEventBus.addListener(ModNetwork::register);

        NeoForge.EVENT_BUS.addListener(this::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(this::onServerStarted);
        NeoForge.EVENT_BUS.addListener(this::onServerStopping);
        NeoForge.EVENT_BUS.addListener(this::onServerTick);
        NeoForge.EVENT_BUS.addListener(this::onPlayerLoggedIn);
        NeoForge.EVENT_BUS.addListener(this::onPlayerLoggedOut);

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    public static TimeLoopController controller() {
        return CONTROLLER;
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.LOOP_NPC.get(), LoopNpcEntity.createAttributes().build());
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        ModCommands.register(event.getDispatcher());
    }

    private void onServerStarted(ServerStartedEvent event) {
        CONTROLLER.onServerStarted(event.getServer());
    }

    private void onServerStopping(ServerStoppingEvent event) {
        CONTROLLER.onServerStopping();
    }

    private void onServerTick(ServerTickEvent.Post event) {
        CONTROLLER.onServerTick(event.getServer());
    }

    private void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            CONTROLLER.onPlayerLoggedIn(serverPlayer);
        }
    }

    private void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            CONTROLLER.onPlayerLoggedOut(serverPlayer);
        }
    }

    @EventBusSubscriber(modid = TimeRetrival.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    static class ClientModEvents {
        @SubscribeEvent
        static void registerScreens(RegisterMenuScreensEvent event) {
            event.register(ModMenus.TIME_VAULT.get(), TimeVaultScreen::new);
        }

        @SubscribeEvent
        static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ModEntities.LOOP_NPC.get(), LoopNpcRenderer::new);
        }
    }
}
