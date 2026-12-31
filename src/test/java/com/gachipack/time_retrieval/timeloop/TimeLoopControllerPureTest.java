package com.gachipack.time_retrieval.timeloop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TimeLoopControllerPureTest {

    @Test
    void minutesToTicksConvertsAndRoundsCorrectly() {
        assertEquals(0L, TimeLoopController.minutesToTicks(0.0));
        assertEquals(12L, TimeLoopController.minutesToTicks(0.01));
        assertEquals(120L, TimeLoopController.minutesToTicks(0.1));
        assertEquals(600L, TimeLoopController.minutesToTicks(0.5));
        assertEquals(1200L, TimeLoopController.minutesToTicks(1.0));
        assertEquals(72000L, TimeLoopController.minutesToTicks(60.0));

        // Rounding boundaries (1 minute = 1200 ticks)
        assertEquals(0L, TimeLoopController.minutesToTicks(0.499 / 1200.0));
        assertEquals(1L, TimeLoopController.minutesToTicks(0.5 / 1200.0));
        assertEquals(1L, TimeLoopController.minutesToTicks(0.001));
        assertEquals(2L, TimeLoopController.minutesToTicks(1.5 / 1200.0));

        // Negative values
        assertEquals(-1L, TimeLoopController.minutesToTicks(-0.001));
        assertEquals(-120L, TimeLoopController.minutesToTicks(-0.1));
        assertEquals(-1200L, TimeLoopController.minutesToTicks(-1.0));
    }

    @Test
    void formatTimeCeilsPartialSecondsAndClampsNegativeTicks() {
        assertEquals("00:00", TimeLoopController.formatTime(-100L));
        assertEquals("00:00", TimeLoopController.formatTime(-1L));
        assertEquals("00:00", TimeLoopController.formatTime(0L));
        assertEquals("00:01", TimeLoopController.formatTime(1L));
        assertEquals("00:01", TimeLoopController.formatTime(20L));
        assertEquals("00:02", TimeLoopController.formatTime(21L));
        assertEquals("00:09", TimeLoopController.formatTime(180L));
        assertEquals("01:00", TimeLoopController.formatTime(1200L));
        assertEquals("01:01", TimeLoopController.formatTime(1220L));
        assertEquals("01:09", TimeLoopController.formatTime(1380L));
        assertEquals("60:00", TimeLoopController.formatTime(72000L));
        assertEquals("61:01", TimeLoopController.formatTime(73220L));
        assertEquals("75:00", TimeLoopController.formatTime(90000L));
    }
}
