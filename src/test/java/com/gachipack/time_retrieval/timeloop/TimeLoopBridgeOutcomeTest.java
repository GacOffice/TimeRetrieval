package com.gachipack.time_retrieval.timeloop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.gachipack.time_retrieval.timeloop.TimeLoopBridge.CommandOutcome;
import java.util.List;
import org.junit.jupiter.api.Test;

class TimeLoopBridgeOutcomeTest {

    @Test
    void summaryHandlesEmptySingleAndMultipleMessages() {
        assertEquals("(no command output)", new CommandOutcome(true, 1, List.of()).summary());
        assertEquals("Saved checkpoint", new CommandOutcome(true, 1, List.of("Saved checkpoint")).summary());
        assertEquals(
                "line1 | line2 | line3", new CommandOutcome(false, 0, List.of("line1", "line2", "line3")).summary());
    }
}
