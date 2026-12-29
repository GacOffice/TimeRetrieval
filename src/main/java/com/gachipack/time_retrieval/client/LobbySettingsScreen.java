package com.gachipack.time_retrieval.client;

import com.gachipack.time_retrieval.network.LobbyActionPayload;
import com.gachipack.time_retrieval.network.OpenSettingsPayload;
import com.gachipack.time_retrieval.network.UpdateSettingsPayload;
import com.gachipack.time_retrieval.sync.LoopLimits;
import com.gachipack.time_retrieval.sync.VaultScope;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public class LobbySettingsScreen extends Screen {
    private final OpenSettingsPayload initial;
    private double initialBudgetMinutes;
    private double shiftMinutes;
    private int voteSeconds;
    private int vaultSlots;
    private VaultScope vaultScope;

    private static final int INPUT_WIDTH = 80;
    private static final int GAP = 12;
    private static final int ROW_HEIGHT = 26;
    private static final int TOTAL_CONTENT_HEIGHT = 184;

    private int panelLeft;
    private int panelWidth;
    private int inputX;
    private int top;

    private void computeLayout() {
        int maxLabelWidth = Math.max(
                Math.max(
                        this.font.width(
                                Component.translatable("screen.time_retrieval.label_n", this.initialBudgetMinutes)),
                        this.font.width(Component.translatable("screen.time_retrieval.label_m", this.shiftMinutes))),
                Math.max(
                        this.font.width(Component.translatable("screen.time_retrieval.label_vote", this.voteSeconds)),
                        this.font.width(
                                Component.translatable("screen.time_retrieval.label_vault_slots", this.vaultSlots))));

        int desiredWidth = Math.max(220, maxLabelWidth + GAP + INPUT_WIDTH);
        this.panelWidth = Math.min(desiredWidth, this.width - 32);
        this.panelLeft = (this.width - this.panelWidth) / 2;
        this.inputX = this.panelLeft + this.panelWidth - INPUT_WIDTH;
        this.top = Math.max(24, (this.height - TOTAL_CONTENT_HEIGHT) / 2);
    }

    public LobbySettingsScreen(OpenSettingsPayload payload) {
        super(Component.translatable("screen.time_retrieval.lobby_settings"));
        this.initial = payload;
        this.initialBudgetMinutes = payload.initialBudgetMinutes();
        this.shiftMinutes = payload.shiftMinutes();
        this.voteSeconds = payload.voteSeconds();
        this.vaultSlots = payload.vaultSlots();
        this.vaultScope = payload.scopeEnum();
    }

    @Override
    protected void init() {
        computeLayout();

        int cx = this.width / 2;
        int halfBtn = (this.panelWidth - 4) / 2;

        addNumberRow(
                this.inputX,
                this.top,
                true,
                this.initialBudgetMinutes,
                v -> this.initialBudgetMinutes = Math.max(LoopLimits.MIN_MINUTES, v));
        addNumberRow(
                this.inputX,
                this.top + ROW_HEIGHT,
                true,
                this.shiftMinutes,
                v -> this.shiftMinutes = Math.max(LoopLimits.MIN_MINUTES, v));
        addNumberRow(
                this.inputX,
                this.top + ROW_HEIGHT * 2,
                false,
                this.voteSeconds,
                v -> this.voteSeconds = Math.max(10, (int) Math.round(v)));
        addNumberRow(
                this.inputX,
                this.top + ROW_HEIGHT * 3,
                false,
                this.vaultSlots,
                v -> this.vaultSlots = Math.max(1, Math.min(this.initial.maxVaultSlots(), (int) Math.round(v))));

        // Vault scope toggle (full panel width)
        this.addRenderableWidget(Button.builder(
                        Component.translatable("screen.time_retrieval.vault_scope", this.vaultScope.name()), btn -> {
                            this.vaultScope = (this.vaultScope == VaultScope.PER_PLAYER)
                                    ? VaultScope.SHARED
                                    : VaultScope.PER_PLAYER;
                            btn.setMessage(Component.translatable(
                                    "screen.time_retrieval.vault_scope", this.vaultScope.name()));
                        })
                .bounds(this.panelLeft, this.top + 106, this.panelWidth, 20)
                .build());

        // Save settings (left half)
        this.addRenderableWidget(Button.builder(Component.translatable("screen.time_retrieval.save_settings"), btn -> {
                    PacketDistributor.sendToServer(new UpdateSettingsPayload(
                            this.initialBudgetMinutes,
                            this.shiftMinutes,
                            this.voteSeconds,
                            this.vaultSlots,
                            this.vaultScope.name()));
                    this.onClose();
                })
                .bounds(this.panelLeft, this.top + 132, halfBtn, 20)
                .build());

        // Enter Game (right half)
        Button joinBtn = Button.builder(Component.translatable("screen.time_retrieval.join_game"), btn -> {
                    PacketDistributor.sendToServer(new LobbyActionPayload(LobbyActionPayload.Action.JOIN_GAME));
                    this.onClose();
                })
                .bounds(this.panelLeft + halfBtn + 4, this.top + 132, this.panelWidth - halfBtn - 4, 20)
                .build();
        joinBtn.active = !this.initial.isSingleServer();
        this.addRenderableWidget(joinBtn);

        // Restart Game World (full panel width)
        boolean canRestartNormally = this.initial.activePlayersCount() == 0;
        boolean canRestart = canRestartNormally || this.initial.canForceRestart();
        Component restartLabel = (!canRestartNormally && this.initial.canForceRestart())
                ? Component.translatable("screen.time_retrieval.force_restart_game", this.initial.activePlayersCount())
                : Component.translatable("screen.time_retrieval.restart_game");

        Button restartBtn = Button.builder(restartLabel, btn -> {
                    LobbyActionPayload.Action action = (!canRestartNormally && this.initial.canForceRestart())
                            ? LobbyActionPayload.Action.FORCE_RESTART_GAME
                            : LobbyActionPayload.Action.RESTART_GAME;
                    PacketDistributor.sendToServer(new LobbyActionPayload(action));
                    this.onClose();
                })
                .bounds(this.panelLeft, this.top + 158, this.panelWidth, 20)
                .build();
        restartBtn.active = canRestart;
        this.addRenderableWidget(restartBtn);
    }

    private void addNumberRow(
            int x, int y, boolean allowDecimal, double initialValue, java.util.function.DoubleConsumer setter) {
        EditBox box = new EditBox(this.font, x, y, INPUT_WIDTH, 20, Component.empty());
        String initialText = (allowDecimal && initialValue % 1.0 != 0.0)
                ? String.valueOf(initialValue)
                : String.valueOf((long) Math.round(initialValue));
        box.setValue(initialText);

        String pattern = allowDecimal ? "^\\d*(\\.\\d*)?$" : "^\\d*$";
        box.setFilter(text -> text.matches(pattern));
        box.setResponder(text -> {
            if (text.isEmpty() || text.equals(".")) {
                return;
            }
            try {
                double parsed = Double.parseDouble(text);
                if (Double.isFinite(parsed)) {
                    setter.accept(parsed);
                }
            } catch (NumberFormatException ignored) {
            }
        });

        this.addRenderableWidget(box);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);

        int cx = this.width / 2;
        graphics.drawCenteredString(this.font, this.title, cx, this.top - 16, 0xFFFFFF);
        graphics.drawString(
                this.font,
                Component.translatable("screen.time_retrieval.label_n", this.initialBudgetMinutes),
                this.panelLeft,
                this.top + 6,
                0xFFE0E0E0);
        graphics.drawString(
                this.font,
                Component.translatable("screen.time_retrieval.label_m", this.shiftMinutes),
                this.panelLeft,
                this.top + 32,
                0xFFE0E0E0);
        graphics.drawString(
                this.font,
                Component.translatable("screen.time_retrieval.label_vote", this.voteSeconds),
                this.panelLeft,
                this.top + 58,
                0xFFE0E0E0);
        graphics.drawString(
                this.font,
                Component.translatable("screen.time_retrieval.label_vault_slots", this.vaultSlots),
                this.panelLeft,
                this.top + 84,
                0xFFE0E0E0);

        String statusText =
                this.initial.settingsUnlocked() ? "Unlocked for everyone" : "Admin only (until 1st restart)";
        graphics.drawCenteredString(this.font, Component.literal(statusText), cx, this.top + 184, 0xAAAAAA);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
