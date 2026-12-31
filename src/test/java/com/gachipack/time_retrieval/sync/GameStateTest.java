package com.gachipack.time_retrieval.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GameStateTest {

    @TempDir
    Path tempDir;

    @Test
    void copyCreatesIndependentSnapshotWithAllFields() {
        GameState original = new GameState();
        original.phase = "RUNNING";
        original.activePlayers.add("uuid-1");
        original.completedRuns = 3;
        original.restartsCompleted = 5;
        original.lastHandledRestartRequestId = 42L;
        original.victoryReached = true;
        original.lastError = "none";
        original.updatedAtEpochMs = 123456L;

        GameState copy = original.copy();

        assertNotSame(original, copy);
        assertNotSame(original.activePlayers, copy.activePlayers);
        assertEquals("RUNNING", copy.phase);
        assertEquals(List.of("uuid-1"), copy.activePlayers);
        assertEquals(3, copy.completedRuns);
        assertEquals(5, copy.restartsCompleted);
        assertEquals(42L, copy.lastHandledRestartRequestId);
        assertTrue(copy.victoryReached);
        assertEquals("none", copy.lastError);
        assertEquals(123456L, copy.updatedAtEpochMs);

        copy.phase = "VICTORY";
        copy.activePlayers.add("uuid-2");
        copy.completedRuns = 99;
        copy.restartsCompleted = 88;
        copy.lastHandledRestartRequestId = 77L;
        copy.victoryReached = false;
        copy.lastError = "changed";
        copy.updatedAtEpochMs = 654321L;

        assertEquals("RUNNING", original.phase);
        assertEquals(List.of("uuid-1"), original.activePlayers);
        assertEquals(3, original.completedRuns);
        assertEquals(5, original.restartsCompleted);
        assertEquals(42L, original.lastHandledRestartRequestId);
        assertTrue(original.victoryReached);
        assertEquals("none", original.lastError);
        assertEquals(123456L, original.updatedAtEpochMs);
    }

    @Test
    void copyNormalizesNullFields() {
        GameState original = new GameState();
        original.phase = null;
        original.activePlayers = null;
        original.lastError = null;

        GameState copy = original.copy();

        assertEquals("IDLE", copy.phase);
        assertNotNull(copy.activePlayers);
        assertTrue(copy.activePlayers.isEmpty());
        assertEquals("", copy.lastError);
    }

    @Test
    void readsJsonWithMissingFieldsAndRetainsDefaults() throws IOException {
        Path file = tempDir.resolve("partial_game_state.json");
        Files.writeString(file, "{\"phase\":\"RUNNING\"}", StandardCharsets.UTF_8);

        AtomicJsonStore.ReadResult<GameState> loaded = AtomicJsonStore.read(file, GameState.class, GameState::new);

        assertTrue(loaded.isOk());
        assertEquals("RUNNING", loaded.value().phase);
        assertNotNull(loaded.value().activePlayers);
        assertTrue(loaded.value().activePlayers.isEmpty());
        assertEquals(0, loaded.value().completedRuns);
        assertEquals(0, loaded.value().restartsCompleted);
        assertEquals(0L, loaded.value().lastHandledRestartRequestId);
        assertEquals("", loaded.value().lastError);
        assertEquals(0L, loaded.value().updatedAtEpochMs);
    }

    @Test
    void readsJsonWithNegativeNumbersWithoutCrashing() throws IOException {
        Path file = tempDir.resolve("negative_game_state.json");
        Files.writeString(
                file,
                "{\"completedRuns\":-3,\"restartsCompleted\":-1,\"lastHandledRestartRequestId\":-9,\"updatedAtEpochMs\":-50}",
                StandardCharsets.UTF_8);

        AtomicJsonStore.ReadResult<GameState> loaded = AtomicJsonStore.read(file, GameState.class, GameState::new);

        assertTrue(loaded.isOk());
        assertEquals(-3, loaded.value().completedRuns);
        assertEquals(-1, loaded.value().restartsCompleted);
        assertEquals(-9L, loaded.value().lastHandledRestartRequestId);
        assertEquals(-50L, loaded.value().updatedAtEpochMs);
    }
}
