package com.gachipack.time_retrieval.dungeon;

import com.gachipack.time_retrieval.TimeRetrieval;
import com.gachipack.time_retrieval.item.DungeonCompassItem;
import com.gachipack.time_retrieval.registry.ModBlocks;
import com.gachipack.time_retrieval.registry.ModItems;
import com.gachipack.time_retrieval.timeloop.TimeLoopWorldData;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Stray;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.neoforge.event.level.ChunkEvent;

/**
 * Coordinates the 5 multi-floor festive dungeons across each run:
 * 3 key dungeons (Frost Citadel, Belfry Sanctum, Starlight Observatory) and
 * 2 Grinch summon dungeons (Cinder Hearth Crypt, Tainted Workshop).
 *
 * Avoids ocean/river biomes, guarantees sea-level+ elevation with solid foundations,
 * prevents vertical double-building, includes mob spawners, armored guards, and
 * randomized datapack chest loot tables alongside dedicated key/summon vault chests.
 */
public final class DungeonManager {
    private static final int MIN_RADIUS = 190;
    private static final int MAX_RADIUS = 440;
    private static final int VISIT_RADIUS_SQ = 22 * 22;

    private DungeonManager() {}

    private static ResourceKey<LootTable> lootTableKey(DungeonType type) {
        return ResourceKey.create(
                Registries.LOOT_TABLE,
                ResourceLocation.fromNamespaceAndPath(TimeRetrieval.MODID, "chests/" + type.id()));
    }

    public static void ensureDungeonTargets(MinecraftServer server) {
        TimeLoopWorldData data = TimeLoopWorldData.get(server);
        if (data.dungeons.size() == DungeonType.values().length) {
            return;
        }
        data.dungeons.clear();
        ServerLevel overworld = server.overworld();
        BlockPos spawn = overworld.getSharedSpawnPos();
        Random rng = new Random(overworld.getSeed() ^ 0x4752494E4348L);
        double baseAngle = rng.nextDouble() * Math.PI * 2.0;

        DungeonType[] types = DungeonType.values();
        for (int i = 0; i < types.length; i++) {
            double sectorAngle = baseAngle + (i * (Math.PI * 2.0 / types.length));
            BlockPos chosen = findDryCandidate(overworld, spawn, sectorAngle, rng);
            data.dungeons.add(new DungeonSite(types[i], chosen, false, false));
        }
        data.setDirty();
        TimeRetrieval.LOGGER.info(
                "Initialized {} dungeon sites around spawn {}.", data.dungeons.size(), spawn.toShortString());
    }

    private static BlockPos findDryCandidate(ServerLevel overworld, BlockPos spawn, double sectorAngle, Random rng) {
        BlockPos fallback = null;
        for (int attempt = 0; attempt < 20; attempt++) {
            double angle = sectorAngle + (rng.nextDouble() - 0.5) * 0.55;
            double dist = MIN_RADIUS + rng.nextInt(MAX_RADIUS - MIN_RADIUS + 1);
            int x = spawn.getX() + (int) Math.round(Math.cos(angle) * dist);
            int z = spawn.getZ() + (int) Math.round(Math.sin(angle) * dist);
            BlockPos candidate = new BlockPos(x, Math.max(overworld.getSeaLevel() + 2, spawn.getY()), z);
            if (fallback == null) {
                fallback = candidate;
            }
            // Query biome without forcing chunk generation
            Holder<Biome> biome = overworld.getUncachedNoiseBiome(x >> 2, overworld.getSeaLevel() >> 2, z >> 2);
            if (!biome.is(BiomeTags.IS_OCEAN) && !biome.is(BiomeTags.IS_DEEP_OCEAN) && !biome.is(BiomeTags.IS_RIVER)) {
                return candidate;
            }
        }
        return fallback;
    }

    public static void onChunkLoaded(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (serverLevel != serverLevel.getServer().overworld()) {
            return;
        }
        TimeLoopWorldData data = TimeLoopWorldData.get(serverLevel.getServer());
        if (data.dungeons.isEmpty()) {
            return;
        }
        ChunkPos loaded = event.getChunk().getPos();
        for (DungeonSite site : data.dungeons) {
            if (!site.generated) {
                ChunkPos target = new ChunkPos(site.pos);
                if (loaded.x == target.x && loaded.z == target.z) {
                    buildDungeon(serverLevel, site, data);
                }
            }
        }
    }

    public static void tickProximityChecks(MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        TimeLoopWorldData data = TimeLoopWorldData.get(server);
        if (data.dungeons.isEmpty()) {
            return;
        }
        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        if (players.isEmpty()) {
            return;
        }
        for (DungeonSite site : data.dungeons) {
            for (ServerPlayer player : players) {
                if (player.serverLevel() != overworld) {
                    continue;
                }
                double dx = player.getX() - (site.pos.getX() + 0.5);
                double dz = player.getZ() - (site.pos.getZ() + 0.5);
                double distSq = dx * dx + dz * dz;
                if (!site.generated && distSq < 96.0 * 96.0) {
                    buildDungeon(overworld, site, data);
                }
                if (!site.visited && distSq <= VISIT_RADIUS_SQ) {
                    site.visited = true;
                    data.setDirty();
                    for (ServerPlayer online : players) {
                        online.sendSystemMessage(Component.translatable(
                                "message.time_retrieval.dungeon_discovered",
                                player.getName(),
                                Component.translatable(site.type.nameKey())));
                    }
                }
            }
        }
    }

    public static void grantCompassToAll(MinecraftServer server) {
        ensureDungeonTargets(server);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            grantCompassIfMissing(player);
        }
    }

    public static void grantCompassIfMissing(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        ensureDungeonTargets(server);
        TimeLoopWorldData data = TimeLoopWorldData.get(server);
        if (data.loopCount < 1) {
            return;
        }
        boolean alreadyHas = false;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(ModItems.DUNGEON_COMPASS.get())) {
                alreadyHas = true;
                break;
            }
        }
        if (!alreadyHas) {
            ItemStack compass = DungeonCompassItem.createFor(server, 0);
            player.getInventory().placeItemBackInInventory(compass);
            player.sendSystemMessage(Component.translatable("message.time_retrieval.compass_granted"));
        }
    }

    public static void buildDungeon(ServerLevel level, DungeonSite site, TimeLoopWorldData data) {
        if (site.generated) {
            return;
        }
        // Guard against vertical double-building if the world wasn't wiped between runs
        int heightY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, site.pos.getX(), site.pos.getZ());
        int minSafeY = level.getSeaLevel() + 1;
        int maxSafeY = level.getMaxBuildHeight() - 40;
        int surfaceY = Math.max(minSafeY, Math.min(maxSafeY, heightY));

        BlockPos belowRoof =
                new BlockPos(site.pos.getX(), Math.max(level.getMinBuildHeight() + 2, heightY - 1), site.pos.getZ());
        BlockState topState = level.getBlockState(belowRoof);
        if (isLikelyExistingDungeonBlock(topState) && heightY > minSafeY + 6) {
            TimeRetrieval.LOGGER.warn(
                    "Detected existing structure block {} at {} — skipping duplicate build of dungeon {}.",
                    topState.getBlock(),
                    belowRoof.toShortString(),
                    site.type.id());
            site.generated = true;
            data.setDirty();
            return;
        }

        // Prevent building inside a deep hole / underwater ravine
        if (surfaceY <= minSafeY) {
            surfaceY = minSafeY + 1;
        }

        BlockPos origin = new BlockPos(site.pos.getX(), surfaceY, site.pos.getZ());
        site.pos = origin.immutable();
        site.generated = true;
        data.setDirty();

        // Support optional .nbt structure template override
        Optional<StructureTemplate> template = level.getStructureManager().get(site.type.templateLocation());
        if (template.isPresent()) {
            StructurePlaceSettings settings = new StructurePlaceSettings();
            BlockPos placePos = origin.offset(
                    -template.get().getSize().getX() / 2,
                    -1,
                    -template.get().getSize().getZ() / 2);
            template.get().placeInWorld(level, placePos, placePos, settings, level.random, Block.UPDATE_ALL);
            TimeRetrieval.LOGGER.info(
                    "Placed dungeon {} from .nbt template at {}.", site.type.id(), origin.toShortString());
            return;
        }

        ResourceKey<LootTable> loot = lootTableKey(site.type);
        switch (site.type) {
            case FROST_CITADEL -> buildFrostCitadel(level, origin, loot);
            case BELFRY_SANCTUM -> buildBelfrySanctum(level, origin, loot);
            case STARLIGHT_OBSERVATORY -> buildStarlightObservatory(level, origin, loot);
            case CINDER_HEARTH_CRYPT -> buildCinderHearthCrypt(level, origin, loot);
            case TAINTED_WORKSHOP -> buildTaintedWorkshop(level, origin, loot);
        }
        TimeRetrieval.LOGGER.info("Procedurally built dungeon {} at {}.", site.type.id(), origin.toShortString());
    }

    private static boolean isLikelyExistingDungeonBlock(BlockState state) {
        return state.is(Blocks.BLUE_ICE)
                || state.is(Blocks.DARK_PRISMARINE)
                || state.is(Blocks.NETHER_BRICKS)
                || state.is(Blocks.AMETHYST_BLOCK)
                || state.is(Blocks.SEA_LANTERN)
                || state.is(Blocks.GOLD_BLOCK)
                || state.is(ModBlocks.GRINCH_ALTAR.get());
    }

    // -------------------------------------------------------------------------
    // 1. FROST CITADEL (3-floor icy fortress, Stray spawner, key vault on floor 2)
    // -------------------------------------------------------------------------
    private static void buildFrostCitadel(ServerLevel level, BlockPos o, ResourceKey<LootTable> loot) {
        clearAndFoundation(level, o, 10, 20, Blocks.DEEPSLATE_BRICKS);
        // Floor 1 outer walls (radius 8, y=1..6)
        hollowRect(level, o, -8, -8, 8, 8, 0, 6, Blocks.DEEPSLATE_BRICKS, Blocks.BLUE_ICE, Blocks.PACKED_ICE);
        // Floor 1 frost carpet + ice courtyard pillars
        for (int x = -7; x <= 7; x++) {
            set(level, o.offset(x, 0, 0), Blocks.LIGHT_BLUE_CARPET);
        }
        for (int z = -7; z <= 7; z++) {
            set(level, o.offset(0, 0, z), Blocks.LIGHT_BLUE_CARPET);
        }
        for (int sx : new int[] {-4, 4}) {
            for (int sz : new int[] {-4, 4}) {
                for (int y = 1; y <= 5; y++) {
                    set(level, o.offset(sx, y, sz), Blocks.BLUE_ICE);
                }
                set(level, o.offset(sx, 3, sz), Blocks.SEA_LANTERN);
            }
        }
        // Subtle powder-snow frost traps flanking the entrance aisle
        for (int z : new int[] {3, 4}) {
            set(level, o.offset(-2, 0, z), Blocks.POWDER_SNOW);
            set(level, o.offset(2, 0, z), Blocks.POWDER_SNOW);
        }
        // Gatehouse doorway (south)
        carveDoorway(level, o.offset(0, 1, 8), Direction.SOUTH, 3, 4);
        set(level, o.offset(-2, 4, 9), Blocks.SOUL_LANTERN);
        set(level, o.offset(2, 4, 9), Blocks.SOUL_LANTERN);

        // Floor 1 side chests & Stray spawner
        placeRandomLootChest(level, o.offset(-6, 1, -5), Direction.SOUTH, loot);
        placeRandomLootChest(level, o.offset(6, 1, -5), Direction.SOUTH, loot);
        placeSpawner(level, o.offset(0, 1, 0), EntityType.STRAY);

        // Staircase up to Floor 2 (west wing)
        buildStaircaseNorth(level, o.offset(-6, 1, 5), 6, Blocks.DEEPSLATE_BRICK_STAIRS, Blocks.DEEPSLATE_BRICKS);

        // Floor 2 keep (radius 7, y=6..12)
        hollowRect(level, o, -7, -7, 7, 7, 6, 12, Blocks.PACKED_ICE, Blocks.DEEPSLATE_BRICKS, Blocks.BLUE_ICE);
        // Carve stairwell opening from floor 1
        for (int z = 0; z <= 5; z++) {
            set(level, o.offset(-6, 6, z), Blocks.AIR);
        }
        // Corner watchtowers rising to y=17
        for (int sx : new int[] {-8, 8}) {
            for (int sz : new int[] {-8, 8}) {
                for (int y = 0; y <= 16; y++) {
                    set(level, o.offset(sx, y, sz), Blocks.DEEPSLATE_BRICKS);
                }
                set(level, o.offset(sx, 17, sz), Blocks.SEA_LANTERN);
                // Battlements
                set(level, o.offset(sx, 16, sz + (sz > 0 ? -1 : 1)), Blocks.DEEPSLATE_BRICK_WALL);
                set(level, o.offset(sx + (sx > 0 ? -1 : 1), 16, sz), Blocks.DEEPSLATE_BRICK_WALL);
            }
        }
        // Floor 2 battlements around roof edge
        for (int i = -7; i <= 7; i += 2) {
            set(level, o.offset(i, 13, -7), Blocks.DEEPSLATE_BRICKS);
            set(level, o.offset(i, 13, 7), Blocks.DEEPSLATE_BRICKS);
            set(level, o.offset(-7, 13, i), Blocks.DEEPSLATE_BRICKS);
            set(level, o.offset(7, 13, i), Blocks.DEEPSLATE_BRICKS);
        }
        // Floor 2 windows & lighting
        for (int i : new int[] {-3, 0, 3}) {
            set(level, o.offset(i, 9, -7), Blocks.LIGHT_BLUE_STAINED_GLASS);
            set(level, o.offset(i, 9, 7), Blocks.LIGHT_BLUE_STAINED_GLASS);
            set(level, o.offset(-7, 9, i), Blocks.LIGHT_BLUE_STAINED_GLASS);
            set(level, o.offset(7, 9, i), Blocks.LIGHT_BLUE_STAINED_GLASS);
        }
        set(level, o.offset(-3, 11, -3), Blocks.SEA_LANTERN);
        set(level, o.offset(3, 11, -3), Blocks.SEA_LANTERN);
        set(level, o.offset(-3, 11, 3), Blocks.SEA_LANTERN);
        set(level, o.offset(3, 11, 3), Blocks.SEA_LANTERN);

        // Floor 2 extra loot + Vault pedestal with Frost Key
        placeRandomLootChest(level, o.offset(5, 7, 4), Direction.WEST, loot);
        placeRandomLootChest(level, o.offset(-4, 7, -5), Direction.SOUTH, loot);
        BlockPos ped = o.offset(0, 7, -4);
        set(level, ped, Blocks.DIAMOND_BLOCK);
        placeVaultChest(
                level, ped.above(), Direction.SOUTH, ModItems.FROST_KEY.get().getDefaultInstance(), loot);

        // Armored guards
        spawnArmoredGuard(
                level,
                o.offset(-3, 1, 2),
                EntityType.STRAY,
                Items.CHAINMAIL_HELMET,
                Items.CHAINMAIL_CHESTPLATE,
                Items.BOW);
        spawnArmoredGuard(
                level,
                o.offset(3, 1, 2),
                EntityType.SKELETON,
                Items.IRON_HELMET,
                Items.CHAINMAIL_CHESTPLATE,
                Items.IRON_SWORD);
        spawnArmoredGuard(
                level, o.offset(0, 7, -1), EntityType.STRAY, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.BOW);
        spawnArmoredGuard(
                level,
                o.offset(3, 7, -3),
                EntityType.SKELETON,
                Items.IRON_HELMET,
                Items.IRON_CHESTPLATE,
                Items.IRON_AXE);
    }

    // -------------------------------------------------------------------------
    // 2. BELFRY SANCTUM (3-story gothic stone belltower + side nave & crypt)
    // -------------------------------------------------------------------------
    private static void buildBelfrySanctum(ServerLevel level, BlockPos o, ResourceKey<LootTable> loot) {
        clearAndFoundation(level, o, 9, 26, Blocks.STONE_BRICKS);
        // Floor 1 nave (radius 7, y=0..6)
        hollowRect(level, o, -7, -7, 7, 7, 0, 6, Blocks.STONE_BRICKS, Blocks.SPRUCE_PLANKS, Blocks.POLISHED_ANDESITE);
        carveDoorway(level, o.offset(0, 1, 7), Direction.SOUTH, 3, 4);
        // Red carpet nave runner + wooden pews
        for (int z = -5; z <= 6; z++) {
            set(level, o.offset(0, 0, z), Blocks.RED_WOOL);
        }
        for (int z : new int[] {1, 3}) {
            for (int x = -5; x <= -2; x++) {
                set(level, o.offset(x, 1, z), Blocks.SPRUCE_STAIRS);
            }
            for (int x = 2; x <= 5; x++) {
                set(level, o.offset(x, 1, z), Blocks.SPRUCE_STAIRS);
            }
        }
        // Stained glass windows
        for (int z : new int[] {-4, 0, 4}) {
            for (int y = 2; y <= 4; y++) {
                set(level, o.offset(-7, y, z), Blocks.YELLOW_STAINED_GLASS);
                set(level, o.offset(7, y, z), Blocks.RED_STAINED_GLASS);
            }
        }
        placeRandomLootChest(level, o.offset(-5, 1, -5), Direction.SOUTH, loot);
        placeRandomLootChest(level, o.offset(5, 1, -5), Direction.SOUTH, loot);
        placeSpawner(level, o.offset(0, 1, -2), EntityType.ZOMBIE);
        // Stairs from Floor 1 to Floor 2
        buildStaircaseNorth(level, o.offset(5, 1, 4), 6, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_PLANKS);

        // Floor 2 gallery (radius 6, y=6..12)
        hollowRect(level, o, -6, -6, 6, 6, 6, 12, Blocks.STONE_BRICKS, Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS);
        for (int z = -1; z <= 4; z++) {
            set(level, o.offset(5, 6, z), Blocks.AIR);
        }
        set(level, o.offset(-4, 7, -4), Blocks.LANTERN);
        set(level, o.offset(4, 7, -4), Blocks.LANTERN);
        set(level, o.offset(-4, 7, 4), Blocks.LANTERN);
        placeRandomLootChest(level, o.offset(-1, 7, -4), Direction.SOUTH, loot);
        placeSpawner(level, o.offset(0, 7, 0), EntityType.VINDICATOR);
        // Stairs from Floor 2 to Floor 3 belfry
        buildStaircaseNorth(level, o.offset(-4, 7, 3), 6, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_PLANKS);

        // Floor 3 open belfry spire (radius 5, y=12..18)
        hollowRect(level, o, -5, -5, 5, 5, 12, 18, Blocks.STONE_BRICKS, Blocks.DARK_OAK_PLANKS, Blocks.SPRUCE_PLANKS);
        for (int z = -2; z <= 3; z++) {
            set(level, o.offset(-4, 12, z), Blocks.AIR);
        }
        // Large gothic belfry arches on all 4 sides
        for (int i = -2; i <= 2; i++) {
            for (int y = 13; y <= 16; y++) {
                set(level, o.offset(i, y, -5), Blocks.AIR);
                set(level, o.offset(i, y, 5), Blocks.AIR);
                set(level, o.offset(-5, y, i), Blocks.AIR);
                set(level, o.offset(5, y, i), Blocks.AIR);
            }
        }
        // Hanging gold bell centerpiece
        for (int y = 15; y <= 17; y++) {
            set(level, o.offset(0, y, 0), Blocks.CHAIN);
        }
        set(level, o.offset(0, 14, 0), Blocks.BELL);
        // Stepped spire roof (y=18..23)
        for (int step = 0; step <= 4; step++) {
            for (int x = -5 + step; x <= 5 - step; x++) {
                for (int z = -5 + step; z <= 5 - step; z++) {
                    if (Math.abs(x) == 5 - step || Math.abs(z) == 5 - step || step == 4) {
                        set(level, o.offset(x, 18 + step, z), Blocks.DARK_OAK_PLANKS);
                    }
                }
            }
        }
        set(level, o.offset(0, 23, 0), Blocks.GOLD_BLOCK);
        set(level, o.offset(0, 24, 0), Blocks.LANTERN);

        // Vault chest with Bell Key on floor 3
        BlockPos ped = o.offset(0, 13, -3);
        set(level, ped, Blocks.GOLD_BLOCK);
        placeVaultChest(
                level, ped.above(), Direction.SOUTH, ModItems.BELL_KEY.get().getDefaultInstance(), loot);
        placeRandomLootChest(level, o.offset(3, 13, -3), Direction.SOUTH, loot);

        spawnArmoredGuard(
                level,
                o.offset(-3, 1, 2),
                EntityType.ZOMBIE,
                Items.GOLDEN_HELMET,
                Items.CHAINMAIL_CHESTPLATE,
                Items.IRON_SWORD);
        spawnArmoredGuard(
                level,
                o.offset(3, 1, 2),
                EntityType.ZOMBIE,
                Items.GOLDEN_HELMET,
                Items.CHAINMAIL_CHESTPLATE,
                Items.IRON_AXE);
        spawnArmoredGuard(
                level,
                o.offset(-1, 7, -2),
                EntityType.VINDICATOR,
                Items.IRON_HELMET,
                Items.IRON_CHESTPLATE,
                Items.IRON_AXE);
        spawnArmoredGuard(
                level,
                o.offset(2, 13, 0),
                EntityType.VINDICATOR,
                Items.GOLDEN_HELMET,
                Items.IRON_CHESTPLATE,
                Items.IRON_AXE);
    }

    // -------------------------------------------------------------------------
    // 3. STARLIGHT OBSERVATORY (Circular dome + arcane basement cellar)
    // -------------------------------------------------------------------------
    private static void buildStarlightObservatory(ServerLevel level, BlockPos o, ResourceKey<LootTable> loot) {
        clearAndFoundation(level, o, 10, 16, Blocks.DARK_PRISMARINE);

        // Basement arcane cellar (y=-5..0, radius 6)
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                boolean border = Math.abs(x) == 6 || Math.abs(z) == 6;
                set(level, o.offset(x, -5, z), Blocks.DEEPSLATE_TILES);
                for (int y = -4; y <= -1; y++) {
                    set(level, o.offset(x, y, z), border ? Blocks.AMETHYST_BLOCK : Blocks.AIR);
                }
            }
        }
        set(level, o.offset(-4, -4, -4), Blocks.BOOKSHELF);
        set(level, o.offset(-3, -4, -4), Blocks.BOOKSHELF);
        set(level, o.offset(4, -4, -4), Blocks.BOOKSHELF);
        set(level, o.offset(3, -4, -4), Blocks.BOOKSHELF);
        set(level, o.offset(0, -4, 0), Blocks.ENCHANTING_TABLE);
        placeSpawner(level, o.offset(-3, -4, 2), EntityType.SKELETON);
        placeRandomLootChest(level, o.offset(-4, -4, -2), Direction.EAST, loot);
        placeRandomLootChest(level, o.offset(2, -4, -4), Direction.SOUTH, loot);

        // Main circular ground chamber (radius 8, y=0..7)
        int r = 8;
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                double d = Math.hypot(x, z);
                if (d <= r + 0.35) {
                    set(level, o.offset(x, 0, z), (d <= 3.2) ? Blocks.AMETHYST_BLOCK : Blocks.QUARTZ_BRICKS);
                    for (int y = 1; y <= 7; y++) {
                        if (d >= r - 0.8) {
                            Block b = (y >= 3 && y <= 5 && (x + z) % 2 == 0)
                                    ? Blocks.BLUE_STAINED_GLASS
                                    : Blocks.DARK_PRISMARINE;
                            set(level, o.offset(x, y, z), b);
                        } else {
                            set(level, o.offset(x, y, z), Blocks.AIR);
                        }
                    }
                }
            }
        }
        // Starlight glass & amethyst dome (y=8..13)
        for (int y = 8; y <= 13; y++) {
            int dr = Math.max(1, r - (y - 7));
            for (int x = -dr; x <= dr; x++) {
                for (int z = -dr; z <= dr; z++) {
                    double d = Math.hypot(x, z);
                    if (d <= dr + 0.3 && d >= dr - 1.05) {
                        Block b = ((x * x + z * z) % 5 == 0)
                                ? Blocks.SEA_LANTERN
                                : (y % 2 == 0 ? Blocks.AMETHYST_BLOCK : Blocks.BLUE_STAINED_GLASS);
                        set(level, o.offset(x, y, z), b);
                    }
                }
            }
        }
        set(level, o.offset(0, 14, 0), Blocks.GLOWSTONE);
        carveDoorway(level, o.offset(0, 1, 8), Direction.SOUTH, 3, 4);

        // Stairwell down to basement cellar (east side, descending north with FACING=SOUTH)
        for (int i = 0; i < 5; i++) {
            BlockPos step = o.offset(4, -i, 2 - i);
            level.setBlock(
                    step,
                    Blocks.QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH),
                    Block.UPDATE_ALL);
            set(level, step.below(), Blocks.QUARTZ_BRICKS);
            for (int h = 1; h <= 4; h++) {
                set(level, step.above(h), Blocks.AIR);
            }
        }
        // Upper balcony ring at y=4
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                double d = Math.hypot(x, z);
                if (d >= 4.8 && d <= 6.8) {
                    set(level, o.offset(x, 4, z), Blocks.PURPUR_BLOCK);
                }
            }
        }
        buildStaircaseNorth(level, o.offset(-5, 1, 2), 4, Blocks.QUARTZ_STAIRS, Blocks.QUARTZ_BRICKS);
        placeRandomLootChest(level, o.offset(0, 5, -6), Direction.SOUTH, loot);

        // Glowing center pedestal with Star Key
        BlockPos ped = o.offset(0, 1, 0);
        set(level, ped, Blocks.SEA_LANTERN);
        set(level, ped.above(), Blocks.AMETHYST_BLOCK);
        placeVaultChest(
                level, ped.above(2), Direction.SOUTH, ModItems.STAR_KEY.get().getDefaultInstance(), loot);

        spawnArmoredGuard(level, o.offset(-3, 1, -2), EntityType.WITCH, null, null, null);
        spawnArmoredGuard(
                level,
                o.offset(3, 1, -2),
                EntityType.SKELETON,
                Items.IRON_HELMET,
                Items.CHAINMAIL_CHESTPLATE,
                Items.BOW);
        spawnArmoredGuard(
                level, o.offset(-2, -4, 1), EntityType.SKELETON, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.BOW);
        spawnArmoredGuard(level, o.offset(2, -4, 1), EntityType.WITCH, null, null, null);
    }

    // -------------------------------------------------------------------------
    // 4. CINDER HEARTH CRYPT (Surface gatehouse + deep nether-brick ossuary & vault)
    // -------------------------------------------------------------------------
    private static void buildCinderHearthCrypt(ServerLevel level, BlockPos o, ResourceKey<LootTable> loot) {
        clearAndFoundation(level, o, 9, 10, Blocks.NETHER_BRICKS);
        // Surface ruined gatehouse (radius 5, y=0..6)
        hollowRect(
                level, o, -5, -5, 5, 5, 0, 6, Blocks.NETHER_BRICKS, Blocks.POLISHED_BASALT, Blocks.RED_NETHER_BRICKS);
        carveDoorway(level, o.offset(0, 1, 5), Direction.SOUTH, 3, 4);
        for (int sx : new int[] {-3, 3}) {
            set(level, o.offset(sx, 1, 3), Blocks.MAGMA_BLOCK);
            set(level, o.offset(sx, 2, 3), Blocks.SOUL_CAMPFIRE);
        }
        placeRandomLootChest(level, o.offset(-3, 1, -3), Direction.SOUTH, loot);

        // Cleanly enclosed 3-wide descending staircase to crypt (y=0 down to y=-7, heading north)
        for (int i = 0; i < 7; i++) {
            int sy = -i;
            int sz = -2 - i;
            for (int x = -2; x <= 2; x++) {
                if (Math.abs(x) == 2) {
                    // Solid stairwell side walls
                    for (int h = -1; h <= 4; h++) {
                        set(level, o.offset(x, sy + h, sz), Blocks.NETHER_BRICKS);
                    }
                } else {
                    BlockPos step = o.offset(x, sy, sz);
                    set(level, step.below(), Blocks.NETHER_BRICKS);
                    level.setBlock(
                            step,
                            Blocks.NETHER_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH),
                            Block.UPDATE_ALL);
                    for (int h = 1; h <= 3; h++) {
                        set(level, step.above(h), Blocks.AIR);
                    }
                    set(level, step.above(4), Blocks.NETHER_BRICKS);
                }
            }
        }

        // Main subterranean ossuary hall (centered at o.offset(0, -7, -14), radius 8)
        BlockPos hall = o.offset(0, -7, -14);
        hollowRect(
                level,
                hall,
                -8,
                -8,
                8,
                8,
                0,
                6,
                Blocks.NETHER_BRICKS,
                Blocks.POLISHED_BASALT,
                Blocks.RED_NETHER_BRICKS);
        // Re-open staircase entry into hall
        for (int x = -1; x <= 1; x++) {
            for (int z = 5; z <= 8; z++) {
                for (int h = 1; h <= 5; h++) {
                    set(level, hall.offset(x, h, z), Blocks.AIR);
                }
            }
        }
        // Magma channels & soul campfires
        for (int z = -5; z <= 5; z++) {
            set(level, hall.offset(-4, 0, z), Blocks.MAGMA_BLOCK);
            set(level, hall.offset(4, 0, z), Blocks.MAGMA_BLOCK);
        }
        for (int sx : new int[] {-6, 6}) {
            for (int sz : new int[] {-6, 6}) {
                set(level, hall.offset(sx, 1, sz), Blocks.NETHER_BRICK_FENCE);
                set(level, hall.offset(sx, 2, sz), Blocks.SOUL_LANTERN);
            }
        }
        placeSpawner(level, hall.offset(0, 1, 2), EntityType.WITHER_SKELETON);
        placeRandomLootChest(level, hall.offset(-6, 1, -2), Direction.EAST, loot);
        placeRandomLootChest(level, hall.offset(6, 1, -2), Direction.WEST, loot);
        placeRandomLootChest(level, hall.offset(-6, 1, 4), Direction.EAST, loot);

        // Obsidian altar with Grinch Lure Bell (Summon Method #1)
        BlockPos ped = hall.offset(0, 1, -5);
        set(level, ped, Blocks.CRYING_OBSIDIAN);
        placeVaultChest(
                level, ped.above(), Direction.SOUTH, ModItems.GRINCH_LURE.get().getDefaultInstance(), loot);

        spawnArmoredGuard(
                level,
                hall.offset(-2, 1, 0),
                EntityType.WITHER_SKELETON,
                Items.IRON_HELMET,
                Items.CHAINMAIL_CHESTPLATE,
                Items.STONE_SWORD);
        spawnArmoredGuard(
                level,
                hall.offset(2, 1, 0),
                EntityType.WITHER_SKELETON,
                Items.IRON_HELMET,
                Items.CHAINMAIL_CHESTPLATE,
                Items.STONE_SWORD);
        spawnArmoredGuard(
                level,
                hall.offset(0, 1, -3),
                EntityType.SKELETON,
                Items.GOLDEN_HELMET,
                Items.IRON_CHESTPLATE,
                Items.BOW);
        spawnArmoredGuard(
                level,
                o.offset(0, 1, -1),
                EntityType.ZOMBIE,
                Items.IRON_HELMET,
                Items.IRON_CHESTPLATE,
                Items.IRON_SWORD);
    }

    // -------------------------------------------------------------------------
    // 5. TAINTED WORKSHOP (2-floor sabotaged toy factory + basement ornament cellar)
    // -------------------------------------------------------------------------
    private static void buildTaintedWorkshop(ServerLevel level, BlockPos o, ResourceKey<LootTable> loot) {
        clearAndFoundation(level, o, 10, 15, Blocks.CRACKED_STONE_BRICKS);
        // Floor 1 main factory (radius 8, y=0..6)
        hollowRect(
                level, o, -8, -8, 8, 8, 0, 6, Blocks.DARK_OAK_PLANKS, Blocks.MOSSY_STONE_BRICKS, Blocks.SPRUCE_PLANKS);
        carveDoorway(level, o.offset(0, 1, 8), Direction.SOUTH, 3, 4);
        // Chimney tower outside northeast corner
        for (int y = 0; y <= 13; y++) {
            set(level, o.offset(8, y, -8), Blocks.BRICKS);
            set(level, o.offset(7, y, -8), Blocks.BRICKS);
        }
        set(level, o.offset(8, 14, -8), Blocks.CAMPFIRE);

        // Giant festive sabotaged gift crates
        for (int[] c : new int[][] {{-5, -5}, {5, -5}, {-5, 3}, {5, 3}}) {
            set(level, o.offset(c[0], 1, c[1]), Blocks.GREEN_WOOL);
            set(level, o.offset(c[0] + (c[0] < 0 ? 1 : -1), 1, c[1]), Blocks.RED_WOOL);
            set(level, o.offset(c[0], 2, c[1]), Blocks.GOLD_BLOCK);
        }
        // Broken workbench / anvil station
        set(level, o.offset(-3, 1, 0), Blocks.ANVIL);
        set(level, o.offset(3, 1, 0), Blocks.CRAFTING_TABLE);
        set(level, o.offset(-6, 5, -2), Blocks.SOUL_LANTERN);
        set(level, o.offset(6, 5, -2), Blocks.SOUL_LANTERN);
        set(level, o.offset(-6, 5, 4), Blocks.SOUL_LANTERN);
        set(level, o.offset(6, 5, 4), Blocks.SOUL_LANTERN);

        // Centerpiece Cursed Grinch Altar (Summon Method #2)
        set(level, o.offset(0, 0, -2), Blocks.EMERALD_BLOCK);
        set(level, o.offset(0, 1, -2), ModBlocks.GRINCH_ALTAR.get());

        // Floor 1 spawner & loot chests
        placeSpawner(level, o.offset(0, 1, 4), EntityType.VINDICATOR);
        placeRandomLootChest(level, o.offset(-6, 1, -6), Direction.SOUTH, loot);
        placeRandomLootChest(level, o.offset(6, 1, -6), Direction.SOUTH, loot);

        // Stairs up to Floor 2 loft (west)
        buildStaircaseNorth(level, o.offset(-6, 1, 2), 6, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_PLANKS);
        // Floor 2 storage loft (radius 7, y=6..11)
        hollowRect(level, o, -7, -7, 7, 7, 6, 11, Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_PLANKS);
        for (int z = -3; z <= 2; z++) {
            set(level, o.offset(-6, 6, z), Blocks.AIR);
        }
        // Windows
        for (int i : new int[] {-3, 0, 3}) {
            set(level, o.offset(i, 8, 7), Blocks.GREEN_STAINED_GLASS);
            set(level, o.offset(i, 8, -7), Blocks.RED_STAINED_GLASS);
        }
        set(level, o.offset(-3, 10, 0), Blocks.LANTERN);
        set(level, o.offset(3, 10, 0), Blocks.LANTERN);
        placeRandomLootChest(level, o.offset(5, 7, 4), Direction.WEST, loot);

        // Vault chest with Stolen Ornament catalyst on Floor 2
        BlockPos ped = o.offset(0, 7, -4);
        set(level, ped, Blocks.EMERALD_BLOCK);
        placeVaultChest(
                level,
                ped.above(),
                Direction.SOUTH,
                ModItems.STOLEN_ORNAMENT.get().getDefaultInstance(),
                loot);

        spawnArmoredGuard(
                level,
                o.offset(-2, 1, 1),
                EntityType.VINDICATOR,
                Items.IRON_HELMET,
                Items.CHAINMAIL_CHESTPLATE,
                Items.IRON_AXE);
        spawnArmoredGuard(
                level,
                o.offset(2, 1, 1),
                EntityType.ZOMBIE,
                Items.IRON_HELMET,
                Items.IRON_CHESTPLATE,
                Items.IRON_SWORD);
        spawnArmoredGuard(
                level,
                o.offset(2, 7, -2),
                EntityType.VINDICATOR,
                Items.GOLDEN_HELMET,
                Items.IRON_CHESTPLATE,
                Items.IRON_AXE);
        spawnArmoredGuard(
                level,
                o.offset(-2, 7, -2),
                EntityType.SKELETON,
                Items.IRON_HELMET,
                Items.CHAINMAIL_CHESTPLATE,
                Items.BOW);
    }

    // -------------------------------------------------------------------------
    // Shared Building Helpers
    // -------------------------------------------------------------------------
    private static void set(ServerLevel level, BlockPos pos, Block block) {
        level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_ALL);
    }

    private static void clearAndFoundation(ServerLevel level, BlockPos o, int radius, int height, Block floor) {
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                // Solid plinth downward to ground/seafloor (up to 24 blocks so islands hold cleanly over water)
                for (int y = -1; y >= -24; y--) {
                    BlockPos p = o.offset(x, y, z);
                    if (level.getBlockState(p).isSolid()) {
                        break;
                    }
                    set(level, p, floor);
                }
                set(level, o.offset(x, 0, z), floor);
                for (int y = 1; y <= height; y++) {
                    set(level, o.offset(x, y, z), Blocks.AIR);
                }
            }
        }
    }

    private static void hollowRect(
            ServerLevel level,
            BlockPos o,
            int x0,
            int z0,
            int x1,
            int z1,
            int y0,
            int y1,
            Block wall,
            Block roof,
            Block floor) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                boolean border = x == x0 || x == x1 || z == z0 || z == z1;
                set(level, o.offset(x, y0, z), floor);
                for (int y = y0 + 1; y < y1; y++) {
                    set(level, o.offset(x, y, z), border ? wall : Blocks.AIR);
                }
                set(level, o.offset(x, y1, z), roof);
            }
        }
    }

    private static void buildStaircaseNorth(
            ServerLevel level, BlockPos start, int rise, Block stairBlock, Block supportBlock) {
        for (int i = 0; i < rise; i++) {
            BlockPos stepPos = start.offset(0, i, -i);
            BlockState stair = stairBlock.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);
            level.setBlock(stepPos, stair, Block.UPDATE_ALL);
            set(level, stepPos.below(), supportBlock);
            for (int h = 1; h <= 3; h++) {
                set(level, stepPos.above(h), Blocks.AIR);
            }
        }
    }

    private static void carveDoorway(
            ServerLevel level, BlockPos bottomCenter, Direction facing, int width, int height) {
        int hw = width / 2;
        for (int w = -hw; w <= hw; w++) {
            for (int h = 0; h < height; h++) {
                BlockPos p = bottomCenter.relative(facing.getClockWise(), w).above(h);
                set(level, p, Blocks.AIR);
            }
        }
    }

    private static void placeRandomLootChest(
            ServerLevel level, BlockPos pos, Direction facing, ResourceKey<LootTable> lootTable) {
        BlockState chestState = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing);
        level.setBlock(pos, chestState, Block.UPDATE_ALL);
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof ChestBlockEntity chest) {
            chest.setLootTable(lootTable, level.random.nextLong());
            chest.setChanged();
        }
    }

    private static void placeVaultChest(
            ServerLevel level,
            BlockPos pos,
            Direction facing,
            ItemStack guaranteedItem,
            ResourceKey<LootTable> bonusLoot) {
        BlockState chestState = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing);
        level.setBlock(pos, chestState, Block.UPDATE_ALL);
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof ChestBlockEntity chest) {
            // Roll bonus random loot immediately, then guarantee the key/summon item in center slot 13
            chest.setLootTable(bonusLoot, level.random.nextLong());
            chest.unpackLootTable(null);
            chest.setItem(13, guaranteedItem);
            chest.setChanged();
        }
    }

    private static void placeSpawner(ServerLevel level, BlockPos pos, EntityType<?> entityType) {
        set(level, pos, Blocks.SPAWNER);
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof SpawnerBlockEntity spawner) {
            spawner.setEntityId(entityType, level.random);
            spawner.setChanged();
        }
    }

    private static void spawnArmoredGuard(
            ServerLevel level,
            BlockPos pos,
            EntityType<? extends Mob> type,
            net.minecraft.world.item.Item helmet,
            net.minecraft.world.item.Item chestplate,
            net.minecraft.world.item.Item weapon) {
        Mob mob = type.create(level);
        if (mob == null) {
            return;
        }
        mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.random.nextFloat() * 360.0F, 0.0F);
        mob.setPersistenceRequired();
        if (helmet != null) {
            mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(helmet));
            mob.setDropChance(EquipmentSlot.HEAD, 0.15F);
        }
        if (chestplate != null) {
            mob.setItemSlot(EquipmentSlot.CHEST, new ItemStack(chestplate));
            mob.setDropChance(EquipmentSlot.CHEST, 0.15F);
        }
        if (weapon != null) {
            mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(weapon));
            mob.setDropChance(EquipmentSlot.MAINHAND, 0.15F);
        }
        if (!(mob instanceof Witch)) {
            mob.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, Integer.MAX_VALUE, 0, false, false));
        }
        if (mob instanceof Skeleton
                || mob instanceof Stray
                || mob instanceof WitherSkeleton
                || mob instanceof Vindicator
                || mob instanceof Zombie) {
            mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, Integer.MAX_VALUE, 0, false, false));
        }
        level.addFreshEntity(mob);
    }
}
