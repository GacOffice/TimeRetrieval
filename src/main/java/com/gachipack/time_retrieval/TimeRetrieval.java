package com.gachipack.time_retrieval;

import com.gachipack.time_retrieval.command.ModCommands;
import com.gachipack.time_retrieval.dungeon.DungeonManager;
import com.gachipack.time_retrieval.entity.GrinchBossEntity;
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
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;

@Mod(TimeRetrieval.MODID)
public class TimeRetrieval {
    public static final String MODID = "time_retrieval";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final TimeLoopController CONTROLLER = new TimeLoopController();

    public TimeRetrieval(IEventBus modEventBus, ModContainer modContainer) {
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
        NeoForge.EVENT_BUS.addListener(this::onPlayerRespawn);
        NeoForge.EVENT_BUS.addListener(this::onChunkLoad);

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        warnDeprecatedConfigKeys();
    }

    public static TimeLoopController controller() {
        return CONTROLLER;
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.LOOP_NPC.get(), LoopNpcEntity.createAttributes().build());
        event.put(
                ModEntities.GRINCH_BOSS.get(),
                GrinchBossEntity.createAttributes().build());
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

    private void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            CONTROLLER.onPlayerRespawn(serverPlayer);
        }
    }

    private void onChunkLoad(ChunkEvent.Load event) {
        DungeonManager.onChunkLoaded(event);
    }

    private static void warnDeprecatedConfigKeys() {
        Path cfg = FMLPaths.CONFIGDIR.get().resolve(MODID + "-common.toml");
        if (!Files.exists(cfg)) {
            return;
        }
        try {
            String raw = Files.readString(cfg, StandardCharsets.UTF_8);
            if (raw.contains("defaultinitialBudgetMinutes") || raw.contains("defaultshiftMinutes")) {
                LOGGER.warn(
                        "Deprecated config keys detected in '{}'. Please rename 'defaultinitialBudgetMinutes' -> "
                                + "'defaultInitialBudgetMinutes' and 'defaultshiftMinutes' -> 'defaultShiftMinutes'.",
                        cfg.toAbsolutePath());
            }
        } catch (IOException ex) {
            LOGGER.debug("Could not inspect config file '{}' for deprecated keys: {}", cfg, ex.getMessage());
        }
    }
}
