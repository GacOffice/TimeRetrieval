package com.gachipack.time_retrieval.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LobbyStateTest {

    @TempDir
    Path tempDir;

    @Test
    void copyCreatesIndependentSnapshotAndNormalizesNullScope() {
        LobbyState original = new LobbyState();
        original.initialBudgetMinutes = 30.0;
        original.shiftMinutes = 5.0;
        original.voteSeconds = 120;
        original.vaultSlots = 4;
        original.vaultScope = null;
        original.settingsUnlocked = true;
        original.restartRequestId = 7L;
        original.restartForce = true;
        original.configRevision = 3L;
        original.updatedAtEpochMs = 555L;

        LobbyState copy = original.copy();

        assertNotSame(original, copy);
        assertEquals(30.0, copy.initialBudgetMinutes);
        assertEquals(5.0, copy.shiftMinutes);
        assertEquals(120, copy.voteSeconds);
        assertEquals(4, copy.vaultSlots);
        assertEquals(VaultScope.PER_PLAYER, copy.vaultScope);
        assertTrue(copy.settingsUnlocked);
        assertEquals(7L, copy.restartRequestId);
        assertTrue(copy.restartForce);
        assertEquals(3L, copy.configRevision);
        assertEquals(555L, copy.updatedAtEpochMs);

        copy.initialBudgetMinutes = 10.0;
        copy.shiftMinutes = 2.0;
        copy.voteSeconds = 30;
        copy.vaultSlots = 1;
        copy.vaultScope = VaultScope.SHARED;
        copy.settingsUnlocked = false;
        copy.restartRequestId = 99L;
        copy.restartForce = false;
        copy.configRevision = 10L;
        copy.updatedAtEpochMs = 999L;

        assertEquals(30.0, original.initialBudgetMinutes);
        assertEquals(5.0, original.shiftMinutes);
        assertEquals(120, original.voteSeconds);
        assertEquals(4, original.vaultSlots);
        assertTrue(original.settingsUnlocked);
        assertEquals(7L, original.restartRequestId);
        assertTrue(original.restartForce);
        assertEquals(3L, original.configRevision);
        assertEquals(555L, original.updatedAtEpochMs);
    }

    @Test
    void sanitizeClampsOutOfRangeValuesAndDefaultsNullScope() {
        LobbyState state = new LobbyState();
        state.initialBudgetMinutes = -1.0;
        state.shiftMinutes = Double.NaN;
        state.voteSeconds = 2;
        state.vaultSlots = 99;
        state.vaultScope = null;

        state.sanitize(9);

        assertEquals(LoopLimits.DEFAULT_INITIAL_MINUTES, state.initialBudgetMinutes);
        assertEquals(LoopLimits.DEFAULT_SHIFT_MINUTES, state.shiftMinutes);
        assertEquals(LoopLimits.MIN_VOTE_SECONDS, state.voteSeconds);
        assertEquals(9, state.vaultSlots);
        assertEquals(VaultScope.PER_PLAYER, state.vaultScope);
    }

    @Test
    void readsJsonWithMissingFieldsAndRetainsDefaults() throws IOException {
        Path file = tempDir.resolve("empty_lobby_state.json");
        Files.writeString(file, "{}", StandardCharsets.UTF_8);

        AtomicJsonStore.ReadResult<LobbyState> loaded = AtomicJsonStore.read(file, LobbyState.class, LobbyState::new);

        assertTrue(loaded.isOk());
        assertEquals(LoopLimits.DEFAULT_INITIAL_MINUTES, loaded.value().initialBudgetMinutes);
        assertEquals(LoopLimits.DEFAULT_SHIFT_MINUTES, loaded.value().shiftMinutes);
        assertEquals(LoopLimits.DEFAULT_VOTE_SECONDS, loaded.value().voteSeconds);
        assertEquals(LoopLimits.DEFAULT_VAULT_SLOTS, loaded.value().vaultSlots);
        assertEquals(VaultScope.PER_PLAYER, loaded.value().vaultScope);
        assertFalse(loaded.value().settingsUnlocked);
    }

    @Test
    void readsJsonWithNegativeAndOutOfRangeNumbersAndSanitizes() throws IOException {
        Path file = tempDir.resolve("out_of_range_lobby_state.json");
        Files.writeString(
                file,
                "{\"initialBudgetMinutes\":-10.0,\"shiftMinutes\":0.0,\"voteSeconds\":-5,\"vaultSlots\":999}",
                StandardCharsets.UTF_8);

        AtomicJsonStore.ReadResult<LobbyState> loaded = AtomicJsonStore.read(file, LobbyState.class, LobbyState::new);

        assertTrue(loaded.isOk());
        loaded.value().sanitize(9);
        assertEquals(LoopLimits.DEFAULT_INITIAL_MINUTES, loaded.value().initialBudgetMinutes);
        assertEquals(LoopLimits.DEFAULT_SHIFT_MINUTES, loaded.value().shiftMinutes);
        assertEquals(LoopLimits.MIN_VOTE_SECONDS, loaded.value().voteSeconds);
        assertEquals(9, loaded.value().vaultSlots);
    }
}
