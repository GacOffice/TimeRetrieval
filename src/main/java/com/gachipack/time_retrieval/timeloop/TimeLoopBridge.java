package com.gachipack.time_retrieval.timeloop;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.CommandResultCallback;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;

/**
 * Executes salolib '/timeloop' commands without a Gradle dependency, capturing both
 * textual output and Brigadier CommandResultCallback results.
 */
public final class TimeLoopBridge {
    private static final Logger LOGGER = LogUtils.getLogger();

    public record CommandOutcome(boolean success, int resultValue, List<String> messages) {
        public String summary() {
            return messages.isEmpty() ? "(no command output)" : String.join(" | ", messages);
        }
    }

    public CommandOutcome save(MinecraftServer server) {
        return run(server, "timeloop save", true);
    }

    public CommandOutcome rewind(MinecraftServer server) {
        return run(server, "timeloop rewind", true);
    }

    public CommandOutcome clear(MinecraftServer server) {
        return run(server, "timeloop clear", true);
    }

    /**
     * Checks '/timeloop status'. Returns resultValue == 1 when active, 0 when inactive.
     * Does not spam admin errors when simply probing status.
     */
    public CommandOutcome status(MinecraftServer server) {
        return run(server, "timeloop status", false);
    }

    private CommandOutcome run(MinecraftServer server, String command, boolean notifyAdminsOnFailure) {
        List<String> messages = new ArrayList<>();
        boolean[] callbackInvoked = { false };
        boolean[] callbackSuccess = { false };
        int[] callbackResult = { 0 };

        CommandSource captureSource = new CommandSource() {
            @Override
            public void sendSystemMessage(Component message) {
                messages.add(message.getString());
            }

            @Override
            public boolean acceptsSuccess() {
                return true;
            }

            @Override
            public boolean acceptsFailure() {
                return true;
            }

            @Override
            public boolean shouldInformAdmins() {
                return false;
            }
        };

        CommandResultCallback callback = (success, result) -> {
            callbackInvoked[0] = true;
            callbackSuccess[0] = success;
            callbackResult[0] = result;
        };

        CommandSourceStack source = server.createCommandSourceStack()
                .withPermission(4)
                .withSource(captureSource)
                .withCallback(callback);

        try {
            server.getCommands().performPrefixedCommand(source, command);
        } catch (Exception ex) {
            String msg = "Exception executing '/" + command + "': " + ex.getMessage();
            LOGGER.error(msg, ex);
            messages.add(msg);
            if (notifyAdminsOnFailure) {
                notifyAdmins(server, msg);
            }
            return new CommandOutcome(false, 0, messages);
        }

        // Confirmed from salolib TimeLoopCommand: save/rewind/clear return 1 on success, 0 on failure;
        // status returns 1 when active, 0 when inactive.
        boolean ok = callbackInvoked[0] && callbackSuccess[0] && callbackResult[0] > 0;
        CommandOutcome outcome = new CommandOutcome(ok, callbackResult[0], messages);

        if (!ok) {
            String reason = !callbackInvoked[0]
                    ? "callback was not invoked (unknown command or salolib not loaded)"
                    : "success=" + callbackSuccess[0] + ", result=" + callbackResult[0]
                    + ", output=" + outcome.summary();
            if (notifyAdminsOnFailure) {
                String msg = "Failed '/" + command + "': " + reason;
                LOGGER.error(msg);
                notifyAdmins(server, msg);
            } else {
                LOGGER.debug("Probe '/{}' returned inactive/failure: {}", command, reason);
            }
        } else {
            LOGGER.info("Executed '/{}' -> result={}, output={}",
                    command, outcome.resultValue(), outcome.summary());
        }

        return outcome;
    }

    private void notifyAdmins(MinecraftServer server, String text) {
        Component alert = Component.literal("[TimeRetrieval ERROR] " + text);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.hasPermissions(2)) {
                player.sendSystemMessage(alert);
            }
        }
    }
}
