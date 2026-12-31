package com.gachipack.time_retrieval.item;

import com.gachipack.time_retrieval.entity.GrinchBossEntity;
import com.gachipack.time_retrieval.registry.ModEntities;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Grinch Summon Method #1 (found inside the Cinder Hearth Crypt dungeon):
 * A cursed holiday bell that lures and spawns the Grinch Boss near the player.
 */
public class GrinchLureItem extends Item {
    private static final float BOSS_HALF_WIDTH = 0.85F * 0.5F;
    private static final float BOSS_HEIGHT = 2.3F;

    public GrinchLureItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel serverLevel && player instanceof ServerPlayer sp) {
            if (GrinchBossEntity.isGrinchNearby(serverLevel)) {
                sp.sendSystemMessage(Component.translatable("message.time_retrieval.grinch_already_active"));
                return InteractionResultHolder.fail(stack);
            }

            BlockPos spawnPos = findSafeSpawnPos(serverLevel, player);
            if (spawnPos == null) {
                sp.sendSystemMessage(Component.translatable("message.time_retrieval.grinch_no_safe_spot"));
                return InteractionResultHolder.fail(stack);
            }

            GrinchBossEntity grinch = ModEntities.GRINCH_BOSS.get().create(serverLevel);
            if (grinch == null) {
                return InteractionResultHolder.fail(stack);
            }
            grinch.moveTo(
                    spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, player.getYRot() + 180.0F, 0.0F);
            serverLevel.addFreshEntity(grinch);

            serverLevel.sendParticles(
                    ParticleTypes.SNOWFLAKE,
                    grinch.getX(),
                    grinch.getY() + 1.1,
                    grinch.getZ(),
                    32,
                    1.3,
                    1.0,
                    1.3,
                    0.12);
            serverLevel.sendParticles(
                    ParticleTypes.LARGE_SMOKE,
                    grinch.getX(),
                    grinch.getY() + 1.0,
                    grinch.getZ(),
                    16,
                    1.0,
                    0.8,
                    1.0,
                    0.05);
            serverLevel.sendParticles(
                    ParticleTypes.ANGRY_VILLAGER,
                    grinch.getX(),
                    grinch.getY() + 1.8,
                    grinch.getZ(),
                    10,
                    0.8,
                    0.5,
                    0.8,
                    0.04);
            serverLevel.playSound(null, spawnPos, SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 0.9F, 0.7F);

            for (ServerPlayer online : serverLevel.getServer().getPlayerList().getPlayers()) {
                online.sendSystemMessage(
                        Component.translatable("message.time_retrieval.grinch_summoned_lure", sp.getName()));
            }
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            return InteractionResultHolder.consume(stack);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static BlockPos findSafeSpawnPos(ServerLevel level, Player player) {
        BlockPos origin = player.blockPosition();
        double baseYaw = Math.toRadians(player.getYRot() + 90.0F);
        int[] radii = {4, 5, 3, 6};
        int[] angleOffsetsDeg = {0, 25, -25, 50, -50, 75, -75, 110, -110, 145, -145, 180};
        int[] yOffsets = {0, 1, -1, 2, -2};

        for (int radius : radii) {
            for (int angleDeg : angleOffsetsDeg) {
                double angle = baseYaw + Math.toRadians(angleDeg);
                int dx = (int) Math.round(Math.cos(angle) * radius);
                int dz = (int) Math.round(Math.sin(angle) * radius);
                for (int dy : yOffsets) {
                    BlockPos candidate = origin.offset(dx, dy, dz);
                    if (isSafeSpawnPos(level, candidate)) {
                        return candidate;
                    }
                }
            }
        }
        return null;
    }

    private static boolean isSafeSpawnPos(ServerLevel level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        if (belowState.getCollisionShape(level, below).isEmpty()) {
            return false;
        }
        if (isHazardBlock(level, below)) {
            return false;
        }

        for (int y = 0; y < 3; y++) {
            if (isHazardBlock(level, pos.above(y))) {
                return false;
            }
        }

        double x = pos.getX() + 0.5;
        double y = pos.getY();
        double z = pos.getZ() + 0.5;
        AABB bossBox = new AABB(
                x - BOSS_HALF_WIDTH, y, z - BOSS_HALF_WIDTH, x + BOSS_HALF_WIDTH, y + BOSS_HEIGHT, z + BOSS_HALF_WIDTH);
        return level.noCollision(bossBox);
    }

    private static boolean isHazardBlock(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.is(Blocks.LAVA)
                || state.is(Blocks.FIRE)
                || state.is(Blocks.SOUL_FIRE)
                || state.is(Blocks.MAGMA_BLOCK)) {
            return true;
        }
        return level.getFluidState(pos).is(FluidTags.LAVA);
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag flag) {
        tooltipComponents.add(
                Component.translatable("tooltip.time_retrieval.grinch_lure").withStyle(ChatFormatting.GRAY));
    }
}
