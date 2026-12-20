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
import java.util.function.Supplier;
import org.slf4j.Logger;

/**
 * Atomic JSON read/write helper using a sibling temp file and atomic rename.
 * Ensures readers never observe partially written JSON files.
 */
public final class AtomicJsonStore {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private AtomicJsonStore() {
    }

    public static <T> T readOrDefault(Path path, Class<T> type, Supplier<T> fallback) {
        if (!Files.exists(path)) {
            return fallback.get();
        }
        try {
            String raw = Files.readString(path, StandardCharsets.UTF_8);
            if (raw.isBlank()) {
                return fallback.get();
            }
            T parsed = GSON.fromJson(raw, type);
            return parsed != null ? parsed : fallback.get();
        } catch (Exception ex) {
            LOGGER.warn("Failed to read state file '{}': {}", path, ex.getMessage());
            return fallback.get();
        }
    }

    public static boolean writeAtomically(Path path, Object value) {
        Path parent = path.toAbsolutePath().getParent();
        try {
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path temp = path.resolveSibling(path.getFileName().toString() + ".tmp");
            String json = GSON.toJson(value);

            byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
            try (FileChannel channel = FileChannel.open(
                    temp,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE
            )) {
                ByteBuffer buffer = ByteBuffer.wrap(bytes);
                while (buffer.hasRemaining()) {
                    channel.write(buffer);
                }
                channel.force(true);
            }

            try {
                Files.move(temp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException ex) {
            LOGGER.error("Failed to atomically write state file '{}': {}", path, ex.getMessage(), ex);
            return false;
        }
    }
}
