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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Grinch Summon Method #1 (found inside the Cinder Hearth Crypt dungeon):
 * A cursed holiday bell that lures and spawns the Grinch Boss near the player.
 */
public class GrinchLureItem extends Item {
    public GrinchLureItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel serverLevel && player instanceof ServerPlayer sp) {
            BlockPos spawnPos = player.blockPosition().relative(player.getDirection(), 5);
            if (GrinchBossEntity.isGrinchNearby(serverLevel, player.blockPosition(), 64.0)) {
                sp.sendSystemMessage(Component.translatable("message.time_retrieval.grinch_already_active"));
                return InteractionResultHolder.fail(stack);
            }
            GrinchBossEntity grinch = ModEntities.GRINCH_BOSS.get().create(serverLevel);
            if (grinch == null) {
                return InteractionResultHolder.fail(stack);
            }
            grinch.moveTo(spawnPos.getX() + 0.5, spawnPos.getY() + 0.5, spawnPos.getZ() + 0.5, 0.0F, 0.0F);
            serverLevel.addFreshEntity(grinch);
            serverLevel.sendParticles(
                    ParticleTypes.HAPPY_VILLAGER,
                    grinch.getX(),
                    grinch.getY() + 1.0,
                    grinch.getZ(),
                    35,
                    1.2,
                    1.0,
                    1.2,
                    0.1);
            serverLevel.playSound(null, spawnPos, SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 1.8F, 0.55F);
            serverLevel.playSound(null, spawnPos, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 0.8F, 1.2F);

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

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag flag) {
        tooltipComponents.add(
                Component.translatable("tooltip.time_retrieval.grinch_lure").withStyle(ChatFormatting.GRAY));
    }
}
