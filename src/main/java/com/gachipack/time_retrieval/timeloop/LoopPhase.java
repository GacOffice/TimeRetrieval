package com.gachipack.time_retrieval.timeloop;

public enum LoopPhase {
    IDLE,
    RUNNING,
    SHIFT_BEFORE_SAVE,
    FINAL_SPRINT,
    VICTORY,
    GAME_OVER_WAIT,
    TRANSFERRING_SHUTDOWN;

    public boolean isActiveCountdown() {
        return this == RUNNING || this == SHIFT_BEFORE_SAVE || this == FINAL_SPRINT;
    }
}
