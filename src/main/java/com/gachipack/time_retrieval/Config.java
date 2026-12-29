package com.gachipack.time_retrieval;

import com.gachipack.time_retrieval.sync.LoopLimits;
import com.gachipack.time_retrieval.sync.ServerRole;
import com.gachipack.time_retrieval.sync.VaultScope;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.EnumValue<ServerRole> SERVER_ROLE = BUILDER.comment(
                    "Server role: LOBBY, GAME, or SINGLE_SERVER (for local testing on one server).")
            .defineEnum("serverRole", ServerRole.SINGLE_SERVER);

    public static final ModConfigSpec.ConfigValue<String> LOBBY_HOST = BUILDER.comment(
                    "Hostname or IP used by ClientboundTransferPacket when transferring players to LOBBY.")
            .define("lobbyHost", "127.0.0.1");

    public static final ModConfigSpec.IntValue LOBBY_PORT = BUILDER.comment(
                    "Port used by ClientboundTransferPacket when transferring players to LOBBY.")
            .defineInRange("lobbyPort", 25565, 1, 65535);

    public static final ModConfigSpec.ConfigValue<String> GAME_HOST = BUILDER.comment(
                    "Hostname or IP used by ClientboundTransferPacket when transferring players to GAME.")
            .define("gameHost", "127.0.0.1");

    public static final ModConfigSpec.IntValue GAME_PORT = BUILDER.comment(
                    "Port used by ClientboundTransferPacket when transferring players to GAME.")
            .defineInRange("gamePort", 25566, 1, 65535);

    public static final ModConfigSpec.IntValue TARGET_SERVER_PROBE_TIMEOUT_MS = BUILDER.comment(
                    "TCP reachability check timeout (ms) before transferring players to another server.")
            .defineInRange("targetServerProbeTimeoutMs", 1500, 200, 10000);

    public static final ModConfigSpec.ConfigValue<String> SHARED_DIR = BUILDER.comment(
                    "Directory containing the two single-writer state files (lobby_state.json and game_state.json).")
            .define("sharedDir", "../shared");

    public static final ModConfigSpec.ConfigValue<String> LOBBY_STATE_FILE = BUILDER.comment(
                    "Filename inside sharedDir written exclusively by LOBBY (and read by GAME).")
            .define("lobbyStateFile", "lobby_state.json");

    public static final ModConfigSpec.ConfigValue<String> GAME_STATE_FILE = BUILDER.comment(
                    "Filename inside sharedDir written exclusively by GAME (and read by LOBBY).")
            .define("gameStateFile", "game_state.json");

    public static final ModConfigSpec.ConfigValue<String> REGENERATE_FLAG_FILE = BUILDER.comment(
                    "Marker file created inside sharedDir (or absolute path) before shutdown so start scripts regenerate the world.")
            .define("regenerateFlagFile", "regenerate_world.flag");

    public static final ModConfigSpec.DoubleValue DEFAULT_INITIAL_MINUTES = BUILDER.comment(
                    "Default loop duration N in minutes.")
            .defineInRange(
                    "defaultInitialBudgetMinutes", LoopLimits.DEFAULT_INITIAL_MINUTES, LoopLimits.MIN_MINUTES, 1440);

    public static final ModConfigSpec.DoubleValue DEFAULT_SHIFT_MINUTES = BUILDER.comment(
                    "Default post-rewind save shift M in minutes.")
            .defineInRange("defaultShiftMinutes", LoopLimits.DEFAULT_SHIFT_MINUTES, LoopLimits.MIN_MINUTES, 1440);

    public static final ModConfigSpec.IntValue DEFAULT_VOTE_SECONDS = BUILDER.comment(
                    "Default duration of the post-victory restart majority vote in seconds.")
            .defineInRange("defaultVoteSeconds", LoopLimits.DEFAULT_VOTE_SECONDS, LoopLimits.MIN_VOTE_SECONDS, 3600);

    public static final ModConfigSpec.IntValue DEFAULT_VAULT_SLOTS = BUILDER.comment(
                    "Default number of persistent vault slots.")
            .defineInRange("defaultVaultSlots", LoopLimits.DEFAULT_VAULT_SLOTS, LoopLimits.MIN_VAULT_SLOTS, 27);

    public static final ModConfigSpec.IntValue MAX_VAULT_SLOTS = BUILDER.comment(
                    "Maximum number of persistent vault slots configurable from the lobby.")
            .defineInRange("maxVaultSlots", 9, LoopLimits.MIN_VAULT_SLOTS, 27);

    public static final ModConfigSpec.EnumValue<VaultScope> DEFAULT_VAULT_SCOPE = BUILDER.comment(
                    "Default vault scope: PER_PLAYER or SHARED.")
            .defineEnum("defaultVaultScope", VaultScope.PER_PLAYER);

    public static final ModConfigSpec.IntValue GAME_OVER_DELAY_SECONDS = BUILDER.comment(
                    "Seconds to wait after showing GAME OVER title before transferring players to lobby and restarting.")
            .defineInRange("gameOverDelaySeconds", 10, 0, 120);

    public static final ModConfigSpec.IntValue TRANSFER_WAIT_TIMEOUT_SECONDS = BUILDER.comment(
                    "Maximum seconds to wait for players to disconnect after sending ClientboundTransferPacket before halting the server.")
            .defineInRange("transferWaitTimeoutSeconds", 10, 1, 60);

    public static final ModConfigSpec.BooleanValue AUTO_PLACE_DOOR_ON_START = BUILDER.comment(
                    "Automatically place the 5x1x6 multiblock starting door near spawn on fresh GAME / SINGLE_SERVER worlds.")
            .define("autoPlaceDoorOnStart", true);

    public static final ModConfigSpec.ConfigValue<String> CHRISTMAS_TREE_TEMPLATE = BUILDER.comment(
                    "Structure template ResourceLocation to place on victory (falls back to huge procedural tree if absent).")
            .define("christmasTreeTemplate", "time_retrieval:christmas_tree");

    public static final ModConfigSpec.BooleanValue CHECK_STATUS_BEFORE_REWIND = BUILDER.comment(
                    "Whether to run '/timeloop status' before '/timeloop rewind' to detect an externally cleared checkpoint gracefully.")
            .define("checkStatusBeforeRewind", true);

    public static final ModConfigSpec.ConfigValue<String> SINGLE_SERVER_LOBBY_DIM = BUILDER.comment(
                    "Dimension ID used as lobby in SINGLE_SERVER testing mode (or same dimension if missing).")
            .define("singleServerLobbyDimension", "minecraft:overworld");

    static final ModConfigSpec SPEC = BUILDER.build();

    private Config() {}
}
