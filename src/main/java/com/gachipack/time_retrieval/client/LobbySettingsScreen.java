package com.gachipack.time_retrieval.client;

import com.gachipack.time_retrieval.network.LobbyActionPayload;
import com.gachipack.time_retrieval.network.OpenSettingsPayload;
import com.gachipack.time_retrieval.network.UpdateSettingsPayload;
import com.gachipack.time_retrieval.sync.VaultScope;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public class LobbySettingsScreen extends Screen {
    private final OpenSettingsPayload initial;
    private int nMinutes;
    private int mMinutes;
    private int voteSeconds;
    private int vaultSlots;
    private VaultScope vaultScope;

    public LobbySettingsScreen(OpenSettingsPayload payload) {
        super(Component.translatable("screen.time_retrieval.lobby_settings"));
        this.initial = payload;
        this.nMinutes = payload.nMinutes();
        this.mMinutes = payload.mMinutes();
        this.voteSeconds = payload.voteSeconds();
        this.vaultSlots = payload.vaultSlots();
        this.vaultScope = payload.scopeEnum();
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int top = Math.max(24, this.height / 2 - 96);

        // N minutes row
        addStepperRow(cx, top, -5, 5, () -> this.nMinutes, v -> this.nMinutes = Math.max(1, v));
        // M minutes row
        addStepperRow(cx, top + 26, -1, 1, () -> this.mMinutes, v -> this.mMinutes = Math.max(1, v));
        // Vote seconds row
        addStepperRow(cx, top + 52, -30, 30, () -> this.voteSeconds, v -> this.voteSeconds = Math.max(10, v));
        // Vault slots row
        addStepperRow(cx, top + 78, -1, 1, () -> this.vaultSlots, v -> this.vaultSlots = Math.max(1, Math.min(this.initial.maxVaultSlots(), v)));

        // Vault scope toggle
        this.addRenderableWidget(Button.builder(
                Component.translatable("screen.time_retrieval.vault_scope", this.vaultScope.name()),
                btn -> {
                    this.vaultScope = (this.vaultScope == VaultScope.PER_PLAYER) ? VaultScope.SHARED : VaultScope.PER_PLAYER;
                    btn.setMessage(Component.translatable("screen.time_retrieval.vault_scope", this.vaultScope.name()));
                }
        ).bounds(cx - 100, top + 106, 200, 20).build());

        // Save settings
        this.addRenderableWidget(Button.builder(
                Component.translatable("screen.time_retrieval.save_settings"),
                btn -> {
                    PacketDistributor.sendToServer(new UpdateSettingsPayload(
                            this.nMinutes, this.mMinutes, this.voteSeconds, this.vaultSlots, this.vaultScope.name()
                    ));
                    this.onClose();
                }
        ).bounds(cx - 100, top + 132, 98, 20).build());

        // Enter Game button
        Button joinBtn = Button.builder(
                Component.translatable("screen.time_retrieval.join_game"),
                btn -> {
                    PacketDistributor.sendToServer(new LobbyActionPayload(LobbyActionPayload.Action.JOIN_GAME));
                    this.onClose();
                }
        ).bounds(cx + 2, top + 132, 98, 20).build();
        joinBtn.active = !this.initial.isSingleServer();
        this.addRenderableWidget(joinBtn);

        // Restart Game World button
        boolean canRestartNormally = this.initial.activePlayersCount() == 0;
        boolean canRestart = canRestartNormally || this.initial.canForceRestart();
        Component restartLabel = (!canRestartNormally && this.initial.canForceRestart())
                ? Component.translatable("screen.time_retrieval.force_restart_game", this.initial.activePlayersCount())
                : Component.translatable("screen.time_retrieval.restart_game");

        Button restartBtn = Button.builder(
                restartLabel,
                btn -> {
                    LobbyActionPayload.Action action = (!canRestartNormally && this.initial.canForceRestart())
                            ? LobbyActionPayload.Action.FORCE_RESTART_GAME
                            : LobbyActionPayload.Action.RESTART_GAME;
                    PacketDistributor.sendToServer(new LobbyActionPayload(action));
                    this.onClose();
                }
        ).bounds(cx - 100, top + 158, 200, 20).build();
        restartBtn.active = canRestart;
        this.addRenderableWidget(restartBtn);
    }

    private void addStepperRow(int cx, int y, int dec, int inc, java.util.function.IntSupplier getter, java.util.function.IntConsumer setter) {
        this.addRenderableWidget(Button.builder(
                Component.literal(String.valueOf(dec)),
                btn -> setter.accept(getter.getAsInt() + dec)
        ).bounds(cx + 20, y, 36, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("+" + inc),
                btn -> setter.accept(getter.getAsInt() + inc)
        ).bounds(cx + 62, y, 38, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);

        int cx = this.width / 2;
        int top = Math.max(24, this.height / 2 - 96);

        graphics.drawCenteredString(this.font, this.title, cx, top - 16, 0xFFFFFF);
        graphics.drawString(this.font, Component.translatable("screen.time_retrieval.label_n", this.nMinutes), cx - 100, top + 6, 0xFFE0E0E0);
        graphics.drawString(this.font, Component.translatable("screen.time_retrieval.label_m", this.mMinutes), cx - 100, top + 32, 0xFFE0E0E0);
        graphics.drawString(this.font, Component.translatable("screen.time_retrieval.label_vote", this.voteSeconds), cx - 100, top + 58, 0xFFE0E0E0);
        graphics.drawString(this.font, Component.translatable("screen.time_retrieval.label_vault_slots", this.vaultSlots), cx - 100, top + 84, 0xFFE0E0E0);

        String statusText = this.initial.settingsUnlocked()
                ? "Unlocked for everyone"
                : "Admin only (until 1st restart)";
        graphics.drawCenteredString(this.font, Component.literal(statusText), cx, top + 184, 0xAAAAAA);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
