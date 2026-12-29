package com.gachipack.time_retrieval.sync;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;
import org.slf4j.Logger;

/**
 * Atomic JSON read/write helper using unique sibling temp files, retry backoff on
 * Windows file locks, and explicit read outcomes so callers never silently reset
 * persisted counters on transient I/O or JSON errors.
 */
public final class AtomicJsonStore {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final AtomicLong TEMP_SEQ = new AtomicLong();
    private static final int[] MOVE_RETRY_DELAYS_MS = {10, 25, 50, 100, 150};

    private AtomicJsonStore() {}

    public enum ReadStatus {
        OK,
        MISSING,
        ERROR
    }

    public record ReadResult<T>(ReadStatus status, T value, String error) {
        public boolean isOk() {
            return status == ReadStatus.OK;
        }

        public boolean isError() {
            return status == ReadStatus.ERROR;
        }
    }

    public static <T> ReadResult<T> read(Path path, Class<T> type, Supplier<T> fallback) {
        if (!Files.exists(path)) {
            return new ReadResult<>(ReadStatus.MISSING, fallback.get(), "");
        }
        try {
            String raw = Files.readString(path, StandardCharsets.UTF_8);
            if (raw.isBlank()) {
                LOGGER.warn("State file '{}' is blank.", path);
                return new ReadResult<>(ReadStatus.ERROR, fallback.get(), "File is blank");
            }
            T parsed = GSON.fromJson(raw, type);
            if (parsed == null) {
                LOGGER.warn("State file '{}' parsed as null JSON.", path);
                return new ReadResult<>(ReadStatus.ERROR, fallback.get(), "Parsed JSON was null");
            }
            return new ReadResult<>(ReadStatus.OK, parsed, "");
        } catch (Exception ex) {
            LOGGER.error("Failed to read state file '{}': {}", path, ex.getMessage());
            return new ReadResult<>(ReadStatus.ERROR, fallback.get(), ex.getMessage());
        }
    }

    public static <T> T readOrDefault(Path path, Class<T> type, Supplier<T> fallback) {
        return read(path, type, fallback).value();
    }

    public static boolean writeAtomically(Path path, Object value) {
        Path parent = path.toAbsolutePath().getParent();
        String tempName = path.getFileName().toString()
                + "."
                + ProcessHandle.current().pid()
                + "."
                + TEMP_SEQ.incrementAndGet()
                + "."
                + System.nanoTime()
                + ".tmp";
        Path temp = path.resolveSibling(tempName);
        try {
            if (parent != null) {
                Files.createDirectories(parent);
            }
            String json = GSON.toJson(value);
            byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
            try (FileChannel channel =
                    FileChannel.open(temp, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
                ByteBuffer buffer = ByteBuffer.wrap(bytes);
                while (buffer.hasRemaining()) {
                    channel.write(buffer);
                }
                channel.force(true);
            }

            moveWithRetries(temp, path);
            return true;
        } catch (IOException | RuntimeException ex) {
            LOGGER.error("Failed to atomically write state file '{}': {}", path, ex.getMessage(), ex);
            return false;
        } finally {
            try {
                Files.deleteIfExists(temp);
            } catch (IOException cleanupEx) {
                LOGGER.debug("Could not delete temp file '{}': {}", temp, cleanupEx.getMessage());
            }
        }
    }

    private static void moveWithRetries(Path temp, Path target) throws IOException {
        IOException lastError = null;
        for (int attempt = 0; attempt <= MOVE_RETRY_DELAYS_MS.length; attempt++) {
            try {
                try {
                    Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException ex) {
                    Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
                }
                return;
            } catch (IOException ex) {
                lastError = ex;
                if (attempt >= MOVE_RETRY_DELAYS_MS.length) {
                    break;
                }
                try {
                    Thread.sleep(MOVE_RETRY_DELAYS_MS[attempt]);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw ex;
                }
            }
        }
        throw lastError;
    }
}
