package com.gachipack.time_retrieval.client;

import com.gachipack.time_retrieval.menu.TimeVaultMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/**
 * Clean dynamically-sized vault screen supporting 1..27 slots without requiring custom PNG backgrounds.
 */
public class TimeVaultScreen extends AbstractContainerScreen<TimeVaultMenu> {
    public TimeVaultScreen(TimeVaultMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 114 + menu.getRows() * 18;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        int w = this.imageWidth;
        int h = this.imageHeight;

        // Outer beveled panel
        graphics.fill(x, y, x + w, y + h, 0xFFC6C6C6);
        graphics.fill(x, y, x + w, y + 2, 0xFFFFFFFF);
        graphics.fill(x, y, x + 2, y + h, 0xFFFFFFFF);
        graphics.fill(x, y + h - 2, x + w, y + h, 0xFF555555);
        graphics.fill(x + w - 2, y, x + w, y + h, 0xFF555555);

        // Draw slot backgrounds for every slot in the menu
        for (Slot slot : this.menu.slots) {
            int sx = x + slot.x - 1;
            int sy = y + slot.y - 1;
            graphics.fill(sx, sy, sx + 18, sy + 18, 0xFF8B8B8B);
            graphics.fill(sx, sy, sx + 17, sy + 1, 0xFF373737);
            graphics.fill(sx, sy, sx + 1, sy + 17, 0xFF373737);
            graphics.fill(sx + 1, sy + 17, sx + 18, sy + 18, 0xFFFFFFFF);
            graphics.fill(sx + 17, sy + 1, sx + 18, sy + 18, 0xFFFFFFFF);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
