package com.gachipack.time_retrieval.command;

import com.gachipack.time_retrieval.TimeRetrieval;
import com.gachipack.time_retrieval.block.DoorControllerBlock;
import com.gachipack.time_retrieval.dungeon.DungeonManager;
import com.gachipack.time_retrieval.dungeon.DungeonSite;
import com.gachipack.time_retrieval.entity.GrinchBossEntity;
import com.gachipack.time_retrieval.entity.LoopNpcEntity;
import com.gachipack.time_retrieval.entity.NpcRole;
import com.gachipack.time_retrieval.item.DungeonCompassItem;
import com.gachipack.time_retrieval.network.ModNetwork;
import com.gachipack.time_retrieval.registry.ModEntities;
import com.gachipack.time_retrieval.registry.ModItems;
import com.gachipack.time_retrieval.timeloop.TimeLoopController;
import com.gachipack.time_retrieval.timeloop.TimeLoopWorldData;
import com.gachipack.time_retrieval.timeloop.TransferHelper;
import com.gachipack.time_retrieval.world.ChristmasTreePlacer;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

/**
 * Registers '/vote restart' and '/tloop ...' (intentionally named 'tloop' so it never
 * collides with salolib's '/timeloop' command).
 */
public final class ModCommands {
    private ModCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        TimeLoopController controller = TimeRetrieval.controller();

        dispatcher.register(Commands.literal("vote")
                .then(Commands.literal("restart").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    return controller.castOrStartRestartVote(player) ? 1 : 0;
                })));

        dispatcher.register(Commands.literal("tloop")
                .then(Commands.literal("status").executes(ctx -> {
                    TimeLoopWorldData data =
                            TimeLoopWorldData.get(ctx.getSource().getServer());
                    String msg = "Phase=" + data.phase
                            + ", paused=" + data.paused
                            + ", loopCount=" + data.loopCount
                            + ", remaining=" + TimeLoopController.formatTime(data.remainingTicks)
                            + ", nextBudget=" + TimeLoopController.formatTime(data.currentBudgetTicks)
                            + ", vault=" + data.vaultSlots + " (" + data.vaultScope + ")"
                            + ", activePlayers=" + data.activePlayers.size()
                            + ", voteActive=" + data.voteActive + " (" + data.votes.size() + " votes)"
                            + (data.lastError.isEmpty() ? "" : ", lastError=" + data.lastError);
                    ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
                    return 1;
                }))
                .then(Commands.literal("settings").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    ModNetwork.sendOpenSettingsIfAllowed(player);
                    return 1;
                }))
                .then(Commands.literal("join_game").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    TransferHelper.sendToGame(player);
                    return 1;
                }))
                .then(Commands.literal("return_lobby").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    controller.onReturnToLobbyRequested(player);
                    return 1;
                }))
                .then(Commands.literal("restart_game")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            return controller.requestGameRestart(player, false) ? 1 : 0;
                        })
                        .then(Commands.argument("force", BoolArgumentType.bool())
                                .requires(src -> src.hasPermission(2))
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    boolean force = BoolArgumentType.getBool(ctx, "force");
                                    return controller.requestGameRestart(player, force) ? 1 : 0;
                                })))
                .then(Commands.literal("start")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> {
                            var lobby = controller.sharedState().readLobbyState();
                            return controller.startRun(
                                            ctx.getSource().getServer(), lobby.initialBudgetMinutes, lobby.shiftMinutes)
                                    ? 1
                                    : 0;
                        })
                        .then(Commands.argument("initialBudgetMinutes", IntegerArgumentType.integer(1))
                                .then(Commands.argument("shiftMinutes", IntegerArgumentType.integer(1))
                                        .executes(ctx -> {
                                            int n = IntegerArgumentType.getInteger(ctx, "initialBudgetMinutes");
                                            int m = IntegerArgumentType.getInteger(ctx, "shiftMinutes");
                                            return controller.startRun(
                                                            ctx.getSource().getServer(), n, m)
                                                    ? 1
                                                    : 0;
                                        }))))
                .then(Commands.literal("pause")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> {
                            controller.setPaused(ctx.getSource().getServer(), true);
                            return 1;
                        }))
                .then(Commands.literal("resume")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> {
                            controller.setPaused(ctx.getSource().getServer(), false);
                            return 1;
                        }))
                .then(Commands.literal("reset")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> {
                            controller.resetLocalRun(ctx.getSource().getServer());
                            return 1;
                        }))
                .then(Commands.literal("force_expire")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> {
                            controller.forceExpireSoon(ctx.getSource().getServer());
                            return 1;
                        }))
                .then(Commands.literal("give_keys")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            player.getInventory()
                                    .placeItemBackInInventory(
                                            ModItems.FROST_KEY.get().getDefaultInstance());
                            player.getInventory()
                                    .placeItemBackInInventory(
                                            ModItems.BELL_KEY.get().getDefaultInstance());
                            player.getInventory()
                                    .placeItemBackInInventory(
                                            ModItems.STAR_KEY.get().getDefaultInstance());
                            player.getInventory()
                                    .placeItemBackInInventory(
                                            ModItems.GRINCH_VICTORY_KEY.get().getDefaultInstance());
                            ctx.getSource().sendSuccess(() -> Component.literal("Gave all 4 keys."), false);
                            return 1;
                        }))
                .then(Commands.literal("place_door")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            ServerLevel level = player.serverLevel();
                            Direction facing = player.getDirection().getOpposite();
                            BlockPos origin = player.blockPosition().relative(player.getDirection(), 3);
                            DoorControllerBlock.placeDoorStructure(level, origin, facing);
                            controller.ensureNpcNear(level, origin, facing, NpcRole.RETURN_TO_LOBBY, -3);
                            ctx.getSource()
                                    .sendSuccess(
                                            () -> Component.literal("Placed 5x1x6 starting door and lobby NPC at "
                                                    + origin.toShortString()),
                                            true);
                            return 1;
                        }))
                .then(Commands.literal("spawn_npc")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.argument("role", StringArgumentType.word())
                                .suggests((ctx, builder) -> {
                                    for (NpcRole role : NpcRole.values()) {
                                        builder.suggest(role.name().toLowerCase());
                                    }
                                    return builder.buildFuture();
                                })
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    NpcRole role = NpcRole.fromName(StringArgumentType.getString(ctx, "role"));
                                    BlockPos origin = player.blockPosition();
                                    controller.spawnNpcNear(
                                            player.serverLevel(),
                                            origin,
                                            player.getDirection().getOpposite(),
                                            role,
                                            0);
                                    ctx.getSource()
                                            .sendSuccess(() -> Component.literal("Spawned NPC: " + role.name()), true);
                                    return 1;
                                })))
                .then(Commands.literal("dungeons")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> {
                            var server = ctx.getSource().getServer();
                            DungeonManager.ensureDungeonTargets(server);
                            TimeLoopWorldData data = TimeLoopWorldData.get(server);
                            for (DungeonSite site : data.dungeons) {
                                ctx.getSource()
                                        .sendSuccess(
                                                () -> Component.literal(site.type.id() + " @ "
                                                        + site.pos.toShortString()
                                                        + " [gen=" + site.generated
                                                        + ", visited=" + site.visited + "]"),
                                                false);
                            }
                            return 1;
                        }))
                .then(Commands.literal("give_compass")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            player.getInventory()
                                    .placeItemBackInInventory(DungeonCompassItem.createFor(
                                            ctx.getSource().getServer(), 0));
                            ctx.getSource().sendSuccess(() -> Component.literal("Gave Dungeon Compass."), false);
                            return 1;
                        }))
                .then(Commands.literal("summon_grinch")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            ServerLevel level = player.serverLevel();
                            GrinchBossEntity grinch =
                                    ModEntities.GRINCH_BOSS.get().create(level);
                            if (grinch != null) {
                                BlockPos pos = player.blockPosition().relative(player.getDirection(), 4);
                                grinch.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
                                level.addFreshEntity(grinch);
                            }
                            ctx.getSource().sendSuccess(() -> Component.literal("Summoned Grinch Boss."), true);
                            return 1;
                        }))
                .then(Commands.literal("place_lobby_npcs")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            ServerLevel level = player.serverLevel();
                            AABB search = new AABB(player.blockPosition()).inflate(32.0);
                            List<LoopNpcEntity> settingsNpcs = level.getEntitiesOfClass(
                                    LoopNpcEntity.class, search, e -> e.getNpcRole() == NpcRole.LOBBY_SETTINGS);

                            BlockPos basePos;
                            Direction facing;
                            LoopNpcEntity existingSettings = settingsNpcs.isEmpty() ? null : settingsNpcs.getFirst();
                            if (existingSettings != null) {
                                basePos = existingSettings.blockPosition();
                                facing = existingSettings.getDirection();
                            } else {
                                basePos = player.blockPosition();
                                facing = player.getDirection().getOpposite();
                            }
                            Direction back = facing.getOpposite();
                            Direction left = facing.getCounterClockWise();
                            Direction right = facing.getClockWise();
                            BlockPos settingsPos = basePos.relative(back, 1).relative(left, 1);
                            BlockPos startPos = basePos.relative(back, 1).relative(right, 1);

                            if (existingSettings != null) {
                                existingSettings.moveTo(
                                        settingsPos.getX() + 0.5,
                                        settingsPos.getY(),
                                        settingsPos.getZ() + 0.5,
                                        facing.toYRot(),
                                        0.0F);
                            } else {
                                LoopNpcEntity sNpc = ModEntities.LOOP_NPC.get().create(level);
                                if (sNpc != null) {
                                    sNpc.moveTo(
                                            settingsPos.getX() + 0.5,
                                            settingsPos.getY(),
                                            settingsPos.getZ() + 0.5,
                                            facing.toYRot(),
                                            0.0F);
                                    sNpc.setNpcRole(NpcRole.LOBBY_SETTINGS);
                                    level.addFreshEntity(sNpc);
                                }
                            }

                            LoopNpcEntity startNpc = ModEntities.LOOP_NPC.get().create(level);
                            if (startNpc != null) {
                                startNpc.moveTo(
                                        startPos.getX() + 0.5,
                                        startPos.getY(),
                                        startPos.getZ() + 0.5,
                                        facing.toYRot(),
                                        0.0F);
                                startNpc.setNpcRole(NpcRole.START_GAME);
                                level.addFreshEntity(startNpc);
                            }
                            ctx.getSource()
                                    .sendSuccess(
                                            () -> Component.literal("Placed LOBBY_SETTINGS at "
                                                    + settingsPos.toShortString()
                                                    + " and START_GAME at "
                                                    + startPos.toShortString()),
                                            true);
                            return 1;
                        }))
                .then(Commands.literal("remove_npcs")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> {
                            int removed = 0;
                            for (ServerLevel lvl : ctx.getSource().getServer().getAllLevels()) {
                                for (Entity e :
                                        List.copyOf(lvl.getEntities(ModEntities.LOOP_NPC.get(), entity -> true))) {
                                    e.discard();
                                    removed++;
                                }
                            }
                            int total = removed;
                            ctx.getSource()
                                    .sendSuccess(
                                            () -> Component.literal("Removed " + total + " Time Retrieval NPC(s)."),
                                            true);
                            return total;
                        }))
                .then(Commands.literal("test_lore")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            ModNetwork.sendFirstLoopLore(player);
                            player.sendSystemMessage(
                                    Component.translatable("message.time_retrieval.first_loop_lore_chat"));
                            return 1;
                        }))
                .then(Commands.literal("test_tree")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            BlockPos origin = player.blockPosition().relative(player.getDirection(), 6);
                            boolean fromTemplate = ChristmasTreePlacer.placeVictoryTree(
                                    player.serverLevel(),
                                    origin,
                                    player.getDirection().getOpposite());
                            ctx.getSource()
                                    .sendSuccess(
                                            () -> Component.literal(
                                                    fromTemplate
                                                            ? "Placed victory tree from .nbt template."
                                                            : "Placed procedural victory tree fallback."),
                                            true);
                            return 1;
                        })));
    }
}
