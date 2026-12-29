package com.gachipack.time_retrieval.item;

import com.gachipack.time_retrieval.dungeon.DungeonManager;
import com.gachipack.time_retrieval.dungeon.DungeonSite;
import com.gachipack.time_retrieval.registry.ModItems;
import com.gachipack.time_retrieval.timeloop.TimeLoopWorldData;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CompassItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;

/**
 * Time-anchored compass given to all players after the first blank loop (loopCount >= 1).
 * Extends CompassItem so the vanilla 32-direction needle smoothly tracks the selected dungeon
 * via DataComponents.LODESTONE_TRACKER (with tracked=false so no physical lodestone is needed).
 */
public class DungeonCompassItem extends CompassItem {
    private static final String KEY_INDEX = "TargetDungeonIndex";
    private static final String KEY_NAME = "TargetDungeonNameKey";
    private static final String KEY_REWARD = "TargetDungeonRewardKey";
    private static final String KEY_VISITED = "TargetDungeonVisited";

    public DungeonCompassItem(Properties properties) {
        super(properties);
    }

    public static ItemStack createFor(MinecraftServer server, int index) {
        ItemStack stack = new ItemStack(ModItems.DUNGEON_COMPASS.get());
        applyTarget(stack, server, index);
        return stack;
    }

    public static int getTargetIndex(ItemStack stack) {
        CustomData cd = stack.get(DataComponents.CUSTOM_DATA);
        if (cd == null) {
            return 0;
        }
        return Math.max(0, cd.copyTag().getInt(KEY_INDEX));
    }

    public static void applyTarget(ItemStack stack, MinecraftServer server, int index) {
        DungeonManager.ensureDungeonTargets(server);
        TimeLoopWorldData data = TimeLoopWorldData.get(server);
        if (data.dungeons.isEmpty()) {
            return;
        }
        int wrapped = Math.floorMod(index, data.dungeons.size());
        DungeonSite site = data.dungeons.get(wrapped);
        GlobalPos target = GlobalPos.of(server.overworld().dimension(), site.pos);
        stack.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(Optional.of(target), false));

        CompoundTag tag = new CompoundTag();
        tag.putInt(KEY_INDEX, wrapped);
        tag.putString(KEY_NAME, site.type.nameKey());
        tag.putString(KEY_REWARD, site.type.rewardKey());
        tag.putBoolean(KEY_VISITED, site.visited);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp && sp.getServer() != null) {
            MinecraftServer server = sp.getServer();
            DungeonManager.ensureDungeonTargets(server);
            TimeLoopWorldData data = TimeLoopWorldData.get(server);
            if (data.dungeons.isEmpty()) {
                return InteractionResultHolder.fail(stack);
            }

            if (sp.isShiftKeyDown()) {
                sp.sendSystemMessage(Component.translatable("message.time_retrieval.compass_list_header"));
                for (int i = 0; i < data.dungeons.size(); i++) {
                    DungeonSite s = data.dungeons.get(i);
                    int dist = (int) Math.round(Math.hypot(s.pos.getX() - sp.getX(), s.pos.getZ() - sp.getZ()));
                    Component status = Component.translatable(
                            s.visited
                                    ? "message.time_retrieval.dungeon_visited"
                                    : "message.time_retrieval.dungeon_unvisited");
                    sp.sendSystemMessage(Component.translatable(
                            "message.time_retrieval.compass_list_entry",
                            i + 1,
                            Component.translatable(s.type.nameKey()),
                            Component.translatable(s.type.rewardKey()),
                            dist,
                            status));
                }
                return InteractionResultHolder.success(stack);
            }

            int next = (getTargetIndex(stack) + 1) % data.dungeons.size();
            applyTarget(stack, server, next);
            DungeonSite site = data.dungeons.get(next);
            int dist = (int) Math.round(Math.hypot(site.pos.getX() - sp.getX(), site.pos.getZ() - sp.getZ()));
            Component status = Component.translatable(
                    site.visited
                            ? "message.time_retrieval.dungeon_visited"
                            : "message.time_retrieval.dungeon_unvisited");
            sp.displayClientMessage(
                    Component.translatable(
                            "message.time_retrieval.compass_target",
                            next + 1,
                            data.dungeons.size(),
                            Component.translatable(site.type.nameKey()),
                            Component.translatable(site.type.rewardKey()),
                            dist,
                            status),
                    true);
            level.playSound(
                    null, sp.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.7F, 1.25F);
            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(this.getDescriptionId(stack));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return false;
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag flag) {
        CustomData cd = stack.get(DataComponents.CUSTOM_DATA);
        if (cd != null) {
            CompoundTag tag = cd.copyTag();
            String nameKey = tag.getString(KEY_NAME);
            String rewardKey = tag.getString(KEY_REWARD);
            if (!nameKey.isEmpty()) {
                tooltipComponents.add(
                        Component.translatable("tooltip.time_retrieval.compass_target", Component.translatable(nameKey))
                                .withStyle(ChatFormatting.GOLD));
            }
            if (!rewardKey.isEmpty()) {
                tooltipComponents.add(Component.translatable(
                                "tooltip.time_retrieval.compass_reward", Component.translatable(rewardKey))
                        .withStyle(ChatFormatting.AQUA));
            }
        }
        tooltipComponents.add(
                Component.translatable("tooltip.time_retrieval.compass_usage").withStyle(ChatFormatting.GRAY));
    }
}
