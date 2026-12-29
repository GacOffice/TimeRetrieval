package com.gachipack.time_retrieval.client;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

/**
 * Full-screen atmospheric overlay displayed after the first blank loop completes.
 */
public class FirstLoopLoreScreen extends Screen {
    private static final int FADE_IN_TICKS = 25;
    private int ageTicks = 0;

    public FirstLoopLoreScreen() {
        super(Component.translatable("screen.time_retrieval.first_loop_lore_title"));
    }

    @Override
    protected void init() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.level != null) {
            mc.level.playLocalSound(
                    mc.player.getX(),
                    mc.player.getY(),
                    mc.player.getZ(),
                    SoundEvents.BELL_RESONATE,
                    SoundSource.AMBIENT,
                    1.0F,
                    0.72F,
                    false);
        }
        int btnW = 160;
        this.addRenderableWidget(
                Button.builder(Component.translatable("screen.time_retrieval.first_loop_lore_dismiss"), b -> onClose())
                        .bounds((this.width - btnW) / 2, this.height - 46, btnW, 20)
                        .build());
    }

    @Override
    public void tick() {
        super.tick();
        this.ageTicks++;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Skip vanilla menu blur so the lore text renders crisp and legible
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        float progress = Mth.clamp((this.ageTicks + partialTick) / (float) FADE_IN_TICKS, 0.0F, 1.0F);
        int bgAlpha = (int) (progress * 218);
        int bgTop = (bgAlpha << 24) | 0x070B16;
        int bgBottom = (bgAlpha << 24) | 0x160918;
        graphics.fillGradient(0, 0, this.width, this.height, bgTop, bgBottom);

        super.render(graphics, mouseX, mouseY, partialTick);

        int textAlpha = Math.max(16, (int) (progress * 255));
        int gold = (textAlpha << 24) | 0xF0C95A;
        int cream = (textAlpha << 24) | 0xEAE4D6;
        int cyan = (textAlpha << 24) | 0x7EDFF5;

        int maxLineW = Math.min(460, this.width - 48);
        int centerX = this.width / 2;
        int topY = Math.max(36, this.height / 2 - 86);

        // Ornamental horizontal gold dividers
        int lineHalf = Math.min(180, maxLineW / 2);
        graphics.fill(centerX - lineHalf, topY - 14, centerX + lineHalf, topY - 12, gold);
        graphics.fill(centerX - lineHalf, topY + 20, centerX + lineHalf, topY + 22, gold);

        // Main title
        graphics.pose().pushPose();
        float titleScale = 1.65F;
        graphics.pose().translate(centerX, topY, 0);
        graphics.pose().scale(titleScale, titleScale, 1.0F);
        graphics.drawCenteredString(this.font, this.title, 0, 0, gold);
        graphics.pose().popPose();

        // Wrapped narrative body
        Component body = Component.translatable("screen.time_retrieval.first_loop_lore_body");
        List<FormattedCharSequence> lines = this.font.split(body, maxLineW);
        int y = topY + 34;
        for (FormattedCharSequence line : lines) {
            graphics.drawCenteredString(this.font, line, centerX, y, cream);
            y += 14;
        }

        // Subtle closing whisper
        Component hint = Component.translatable("screen.time_retrieval.first_loop_lore_hint");
        graphics.drawCenteredString(this.font, hint, centerX, y + 10, cyan);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
