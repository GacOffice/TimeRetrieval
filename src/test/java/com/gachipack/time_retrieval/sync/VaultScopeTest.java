package com.gachipack.time_retrieval.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class VaultScopeTest {

    @Test
    void fromNameParsesValidValuesCaseInsensitivelyAndTrimmed() {
        assertEquals(VaultScope.SHARED, VaultScope.fromName("SHARED"));
        assertEquals(VaultScope.SHARED, VaultScope.fromName("  shared "));
        assertEquals(VaultScope.PER_PLAYER, VaultScope.fromName("per_player"));
        assertEquals(VaultScope.PER_PLAYER, VaultScope.fromName("\tper_player\n"));
        assertEquals(VaultScope.PER_PLAYER, VaultScope.fromName("PER_PLAYER"));
    }

    @Test
    void fromNameDefaultsToPerPlayerForNullBlankOrUnknown() {
        assertEquals(VaultScope.PER_PLAYER, VaultScope.fromName(null));
        assertEquals(VaultScope.PER_PLAYER, VaultScope.fromName(""));
        assertEquals(VaultScope.PER_PLAYER, VaultScope.fromName("   "));
        assertEquals(VaultScope.PER_PLAYER, VaultScope.fromName("INVALID_SCOPE"));
    }
}
