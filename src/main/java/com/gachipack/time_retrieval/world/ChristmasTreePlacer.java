package com.gachipack.time_retrieval.world;

import com.gachipack.time_retrieval.Config;
import com.mojang.logging.LogUtils;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.slf4j.Logger;

/**
 * Replaces the 5x1x6 starting door with either the configured .nbt structure template
 * or a huge (~21 blocks tall) decorated procedural Christmas tree fallback.
 */
public final class ChristmasTreePlacer {
    private static final Logger LOGGER = LogUtils.getLogger();

    private ChristmasTreePlacer() {
    }

    public static void clearDoorArea(ServerLevel level, BlockPos origin, Direction facing) {
        Direction right = facing.getClockWise();
        for (int w = -2; w <= 2; w++) {
            for (int h = 0; h < 6; h++) {
                BlockPos pos = origin.relative(right, w).above(h);
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
    }

    public static boolean placeVictoryTree(ServerLevel level, BlockPos origin, Direction facing) {
        clearDoorArea(level, origin, facing);

        ResourceLocation templateId = ResourceLocation.tryParse(Config.CHRISTMAS_TREE_TEMPLATE.get());
        if (templateId != null) {
            Optional<StructureTemplate> opt = level.getStructureManager().get(templateId);
            if (opt.isPresent()) {
                StructureTemplate template = opt.get();
                Vec3i size = template.getSize();
                BlockPos placePos = origin.offset(-size.getX() / 2, 0, -size.getZ() / 2);
                StructurePlaceSettings settings = new StructurePlaceSettings();
                template.placeInWorld(level, placePos, placePos, settings, level.getRandom(), Block.UPDATE_ALL);
                LOGGER.info("Placed victory Christmas tree template '{}' at {}", templateId, placePos);
                return true;
            }
        }

        placeHugeProceduralTree(level, origin);
        LOGGER.info("Placed huge procedural victory Christmas tree fallback at {}", origin);
        return false;
    }

    public static void placeHugeProceduralTree(ServerLevel level, BlockPos base) {
        int height = 21;
        BlockState trunk = Blocks.SPRUCE_LOG.defaultBlockState();
        BlockState leaves = Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
        BlockState[] ornaments = new BlockState[]{
                Blocks.RED_WOOL.defaultBlockState(),
                Blocks.GOLD_BLOCK.defaultBlockState(),
                Blocks.BLUE_CONCRETE.defaultBlockState(),
                Blocks.WHITE_CONCRETE.defaultBlockState(),
                Blocks.GLOWSTONE.defaultBlockState(),
                Blocks.EMERALD_BLOCK.defaultBlockState()
        };

        // Sturdy 3x3 base trunk fading to 1x1 upward
        for (int y = 0; y < height - 2; y++) {
            if (y < 4) {
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (Math.abs(dx) + Math.abs(dz) <= 1 || y < 2) {
                            level.setBlock(base.offset(dx, y, dz), trunk, Block.UPDATE_ALL);
                        }
                    }
                }
            } else {
                level.setBlock(base.offset(0, y, 0), trunk, Block.UPDATE_ALL);
            }
        }

        // Layered wide conical spruce tiers from y=3 to y=20
        for (int y = 3; y <= height; y++) {
            int maxRadius;
            if (y == height) {
                maxRadius = 0;
            } else {
                float progress = (float) (y - 3) / (height - 3);
                // Tiered scallop effect for a dramatic silhouette
                float baseR = 7.2F * (1.0F - progress);
                int tierWave = ((y - 3) % 3 == 0) ? 1 : (((y - 3) % 3 == 2) ? -1 : 0);
                maxRadius = Math.max(1, Math.round(baseR + tierWave * 0.65F));
            }

            for (int dx = -maxRadius; dx <= maxRadius; dx++) {
                for (int dz = -maxRadius; dz <= maxRadius; dz++) {
                    if (dx == 0 && dz == 0 && y < height - 1) {
                        continue;
                    }
                    double dist = Math.sqrt(dx * dx + dz * dz);
                    if (dist <= maxRadius + 0.35) {
                        BlockPos pos = base.offset(dx, y, dz);
                        boolean isOuterRim = dist >= maxRadius - 0.7 && y > 3 && y < height - 1;
                        int hash = Math.abs(dx * 31 + dz * 17 + y * 53);
                        if (isOuterRim && hash % 7 == 0) {
                            level.setBlock(pos, ornaments[hash % ornaments.length], Block.UPDATE_ALL);
                        } else if (isOuterRim && hash % 11 == 0) {
                            level.setBlock(pos, Blocks.SHROOMLIGHT.defaultBlockState(), Block.UPDATE_ALL);
                        } else {
                            level.setBlock(pos, leaves, Block.UPDATE_ALL);
                        }
                    }
                }
            }
        }

        // Glowing golden star topper
        BlockPos top = base.above(height);
        level.setBlock(top, Blocks.GOLD_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(top.above(1), Blocks.GLOWSTONE.defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(top.above(2), Blocks.GOLD_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(top.above(1).north(), Blocks.GOLD_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(top.above(1).south(), Blocks.GOLD_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(top.above(1).east(), Blocks.GOLD_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(top.above(1).west(), Blocks.GOLD_BLOCK.defaultBlockState(), Block.UPDATE_ALL);

        // Snow blanket + gift boxes around the base
        BlockState[] giftColors = new BlockState[]{
                Blocks.RED_CONCRETE.defaultBlockState(),
                Blocks.LIME_CONCRETE.defaultBlockState(),
                Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState(),
                Blocks.YELLOW_CONCRETE.defaultBlockState(),
                Blocks.MAGENTA_CONCRETE.defaultBlockState()
        };
        int[][] gifts = {
                {-3, 0, 2}, {3, 0, 2}, {-2, 0, -3}, {2, 0, -3},
                {4, 0, -1}, {-4, 0, -1}, {0, 0, 4}, {0, 0, -4}
        };
        for (int i = 0; i < gifts.length; i++) {
            BlockPos gPos = base.offset(gifts[i][0], gifts[i][1], gifts[i][2]);
            level.setBlock(gPos, giftColors[i % giftColors.length], Block.UPDATE_ALL);
            if (i % 2 == 0) {
                level.setBlock(gPos.above(), Blocks.GOLD_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
            } else {
                level.setBlock(gPos.above(), Blocks.WHITE_CARPET.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
    }
}
