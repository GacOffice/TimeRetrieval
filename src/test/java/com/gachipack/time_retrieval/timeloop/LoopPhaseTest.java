package com.gachipack.time_retrieval.timeloop;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LoopPhaseTest {

    @Test
    void isActiveCountdownMatchesOnlyCountdownPhases() {
        assertTrue(LoopPhase.RUNNING.isActiveCountdown());
        assertTrue(LoopPhase.SHIFT_BEFORE_SAVE.isActiveCountdown());
        assertTrue(LoopPhase.FINAL_SPRINT.isActiveCountdown());

        assertFalse(LoopPhase.IDLE.isActiveCountdown());
        assertFalse(LoopPhase.VICTORY.isActiveCountdown());
        assertFalse(LoopPhase.GAME_OVER_WAIT.isActiveCountdown());
        assertFalse(LoopPhase.TRANSFERRING_SHUTDOWN.isActiveCountdown());
    }
}
