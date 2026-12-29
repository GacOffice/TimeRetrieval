package com.gachipack.time_retrieval.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * Catalyst item found in the Tainted Workshop dungeon used to activate the Cursed Grinch Altar.
 */
public class StolenOrnamentItem extends Item {
    public StolenOrnamentItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag flag) {
        tooltipComponents.add(
                Component.translatable("tooltip.time_retrieval.stolen_ornament").withStyle(ChatFormatting.GRAY));
    }
}
