package com.gachipack.time_retrieval.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class LoopLimitsTest {

    @Test
    void clampMinutesAcceptsFiniteValuesAtOrAboveMinimum() {
        assertEquals(LoopLimits.MIN_MINUTES, LoopLimits.clampMinutes(LoopLimits.MIN_MINUTES, 60.0));
        assertEquals(
                Math.nextUp(LoopLimits.MIN_MINUTES),
                LoopLimits.clampMinutes(Math.nextUp(LoopLimits.MIN_MINUTES), 60.0));
        assertEquals(12.5, LoopLimits.clampMinutes(12.5, 60.0));
        assertEquals(999.0, LoopLimits.clampMinutes(999.0, 60.0));
    }

    @Test
    void clampMinutesReturnsFallbackForInvalidOrTooSmallValues() {
        assertEquals(60.0, LoopLimits.clampMinutes(0.0, 60.0));
        assertEquals(60.0, LoopLimits.clampMinutes(-0.0, 60.0));
        assertEquals(60.0, LoopLimits.clampMinutes(-10.0, 60.0));
        assertEquals(10.0, LoopLimits.clampMinutes(Math.nextDown(LoopLimits.MIN_MINUTES), 10.0));
        assertEquals(10.0, LoopLimits.clampMinutes(Double.NaN, 10.0));
        assertEquals(10.0, LoopLimits.clampMinutes(Double.POSITIVE_INFINITY, 10.0));
        assertEquals(10.0, LoopLimits.clampMinutes(Double.NEGATIVE_INFINITY, 10.0));
    }

    @Test
    void clampVoteSecondsEnforcesMinimum() {
        assertEquals(LoopLimits.MIN_VOTE_SECONDS, LoopLimits.clampVoteSeconds(Integer.MIN_VALUE));
        assertEquals(LoopLimits.MIN_VOTE_SECONDS, LoopLimits.clampVoteSeconds(-5));
        assertEquals(LoopLimits.MIN_VOTE_SECONDS, LoopLimits.clampVoteSeconds(0));
        assertEquals(LoopLimits.MIN_VOTE_SECONDS, LoopLimits.clampVoteSeconds(LoopLimits.MIN_VOTE_SECONDS - 1));
        assertEquals(LoopLimits.MIN_VOTE_SECONDS, LoopLimits.clampVoteSeconds(LoopLimits.MIN_VOTE_SECONDS));
        assertEquals(LoopLimits.MIN_VOTE_SECONDS + 1, LoopLimits.clampVoteSeconds(LoopLimits.MIN_VOTE_SECONDS + 1));
    }

    @Test
    void clampVaultSlotsEnforcesMinimumAndMaximum() {
        assertEquals(LoopLimits.MIN_VAULT_SLOTS, LoopLimits.clampVaultSlots(-1, 9));
        assertEquals(LoopLimits.MIN_VAULT_SLOTS, LoopLimits.clampVaultSlots(LoopLimits.MIN_VAULT_SLOTS - 1, 9));
        assertEquals(LoopLimits.MIN_VAULT_SLOTS, LoopLimits.clampVaultSlots(LoopLimits.MIN_VAULT_SLOTS, 9));
        assertEquals(LoopLimits.MIN_VAULT_SLOTS + 1, LoopLimits.clampVaultSlots(LoopLimits.MIN_VAULT_SLOTS + 1, 9));
        assertEquals(8, LoopLimits.clampVaultSlots(8, 9));
        assertEquals(9, LoopLimits.clampVaultSlots(9, 9));
        assertEquals(9, LoopLimits.clampVaultSlots(10, 9));
    }
}
