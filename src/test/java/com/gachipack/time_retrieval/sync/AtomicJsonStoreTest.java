package com.gachipack.time_retrieval.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.gachipack.time_retrieval.sync.AtomicJsonStore.ReadResult;
import com.gachipack.time_retrieval.sync.AtomicJsonStore.ReadStatus;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AtomicJsonStoreTest {

    @TempDir
    Path tempDir;

    @Test
    void readReturnsMissingAndFallbackWhenFileDoesNotExist() {
        Path missing = tempDir.resolve("missing.json");
        GameState fallback = new GameState();
        fallback.phase = "FALLBACK";

        ReadResult<GameState> result = AtomicJsonStore.read(missing, GameState.class, () -> fallback);

        assertEquals(ReadStatus.MISSING, result.status());
        assertFalse(result.isOk());
        assertFalse(result.isError());
        assertEquals("FALLBACK", result.value().phase);
        assertEquals("", result.error());
    }

    @Test
    void readReturnsErrorOnBlankFile() throws IOException {
        Path file = tempDir.resolve("blank.json");
        Files.writeString(file, "   \n\t  ", StandardCharsets.UTF_8);

        ReadResult<GameState> result = AtomicJsonStore.read(file, GameState.class, GameState::new);

        assertEquals(ReadStatus.ERROR, result.status());
        assertTrue(result.isError());
        assertEquals("File is blank", result.error());
    }

    @Test
    void readReturnsErrorOnNullJsonLiteral() throws IOException {
        Path file = tempDir.resolve("null.json");
        Files.writeString(file, "null", StandardCharsets.UTF_8);

        ReadResult<GameState> result = AtomicJsonStore.read(file, GameState.class, GameState::new);

        assertEquals(ReadStatus.ERROR, result.status());
        assertTrue(result.isError());
        assertEquals("Parsed JSON was null", result.error());
    }

    @Test
    void readReturnsErrorOnMalformedOrTruncatedJson() throws IOException {
        Path malformed = tempDir.resolve("corrupted.json");
        Files.writeString(malformed, "{broken json", StandardCharsets.UTF_8);
        GameState fallback = new GameState();
        fallback.restartsCompleted = 3;

        ReadResult<GameState> malformedResult = AtomicJsonStore.read(malformed, GameState.class, () -> fallback);

        assertEquals(ReadStatus.ERROR, malformedResult.status());
        assertTrue(malformedResult.isError());
        assertFalse(malformedResult.error().isEmpty());
        assertEquals(3, malformedResult.value().restartsCompleted);

        Path truncated = tempDir.resolve("truncated.json");
        Files.writeString(truncated, "{\"phase\":\"RUNNING\",\"completedRuns\":", StandardCharsets.UTF_8);

        ReadResult<GameState> truncatedResult = AtomicJsonStore.read(truncated, GameState.class, () -> fallback);

        assertEquals(ReadStatus.ERROR, truncatedResult.status());
        assertTrue(truncatedResult.isError());
        assertEquals(3, truncatedResult.value().restartsCompleted);
    }

    @Test
    void readOrDefaultReturnsFallbackOnMissingAndError() throws IOException {
        Path missing = tempDir.resolve("absent.json");
        GameState fallback = new GameState();
        fallback.completedRuns = 7;

        assertEquals(7, AtomicJsonStore.readOrDefault(missing, GameState.class, () -> fallback).completedRuns);

        Path corrupted = tempDir.resolve("bad.json");
        Files.writeString(corrupted, "[1, 2, 3]", StandardCharsets.UTF_8);
        assertEquals(7, AtomicJsonStore.readOrDefault(corrupted, GameState.class, () -> fallback).completedRuns);
    }

    @Test
    void writeAtomicallyCreatesMissingParentDirectoriesAndRoundTrips() throws IOException {
        Path nested = tempDir.resolve("a/b/c/game_state.json");
        GameState state = new GameState();
        state.phase = "RUNNING";
        state.completedRuns = 2;
        state.restartsCompleted = 4;
        state.victoryReached = true;
        state.activePlayers = List.of("player-1", "player-2");

        boolean written = AtomicJsonStore.writeAtomically(nested, state);

        assertTrue(written);
        assertTrue(Files.exists(nested));

        ReadResult<GameState> readBack = AtomicJsonStore.read(nested, GameState.class, GameState::new);
        assertTrue(readBack.isOk());
        assertEquals("RUNNING", readBack.value().phase);
        assertEquals(2, readBack.value().completedRuns);
        assertEquals(4, readBack.value().restartsCompleted);
        assertTrue(readBack.value().victoryReached);
        assertEquals(List.of("player-1", "player-2"), readBack.value().activePlayers);

        try (Stream<Path> files = Files.list(nested.getParent())) {
            List<Path> entries = files.toList();
            assertEquals(1, entries.size(), "No temporary sibling files should remain");
        }
    }

    @Test
    void writeAtomicallyOverwritesExistingFileRepeatedly() throws IOException {
        Path file = tempDir.resolve("lobby_state.json");

        LobbyState first = new LobbyState();
        first.initialBudgetMinutes = 45.0;
        first.configRevision = 1L;
        assertTrue(AtomicJsonStore.writeAtomically(file, first));

        LobbyState second = new LobbyState();
        second.initialBudgetMinutes = 90.0;
        second.configRevision = 2L;
        second.settingsUnlocked = true;
        assertTrue(AtomicJsonStore.writeAtomically(file, second));

        LobbyState third = new LobbyState();
        third.initialBudgetMinutes = 30.0;
        third.configRevision = 3L;
        third.settingsUnlocked = false;
        assertTrue(AtomicJsonStore.writeAtomically(file, third));

        ReadResult<LobbyState> readBack = AtomicJsonStore.read(file, LobbyState.class, LobbyState::new);
        assertTrue(readBack.isOk());
        assertEquals(30.0, readBack.value().initialBudgetMinutes);
        assertEquals(3L, readBack.value().configRevision);
        assertFalse(readBack.value().settingsUnlocked);

        try (Stream<Path> files = Files.list(tempDir)) {
            List<Path> entries = files.toList();
            assertEquals(1, entries.size(), "No temporary sibling files should remain after repeated overwrites");
        }
    }

    @Test
    void writeAtomicallyReturnsFalseWhenTargetIsExistingDirectory() throws IOException {
        Path directory = tempDir.resolve("not_a_file");
        Files.createDirectory(directory);

        assertFalse(AtomicJsonStore.writeAtomically(directory, new GameState()));

        try (Stream<Path> files = Files.list(tempDir)) {
            assertEquals(1, files.toList().size(), "Temp file should be cleaned up on write failure");
        }
    }
}
