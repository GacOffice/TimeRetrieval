package com.gachipack.time_retrieval.dungeon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DungeonTypeTest {

    @Test
    void fromIdMatchesIdsAndEnumNamesCaseInsensitively() {
        assertEquals(DungeonType.BELFRY_SANCTUM, DungeonType.fromId("belfry_sanctum"));
        assertEquals(DungeonType.STARLIGHT_OBSERVATORY, DungeonType.fromId("STARLIGHT_OBSERVATORY"));
        assertEquals(DungeonType.CINDER_HEARTH_CRYPT, DungeonType.fromId("Cinder_Hearth_Crypt"));
        assertEquals(DungeonType.TAINTED_WORKSHOP, DungeonType.fromId("tainted_workshop"));
    }

    @Test
    void fromIdTrimsSurroundingWhitespace() {
        assertEquals(DungeonType.BELFRY_SANCTUM, DungeonType.fromId("  belfry_sanctum  "));
        assertEquals(DungeonType.STARLIGHT_OBSERVATORY, DungeonType.fromId("\tSTARLIGHT_OBSERVATORY\n"));
    }

    @Test
    void fromIdFallsBackToFrostCitadelForUnknownOrNull() {
        assertEquals(DungeonType.FROST_CITADEL, DungeonType.fromId(null));
        assertEquals(DungeonType.FROST_CITADEL, DungeonType.fromId(""));
        assertEquals(DungeonType.FROST_CITADEL, DungeonType.fromId("   "));
        assertEquals(DungeonType.FROST_CITADEL, DungeonType.fromId("unknown_dungeon"));
    }

    @Test
    void classifiesThreeKeyDungeonsAndTwoSummonDungeons() {
        int keyCount = 0;
        int nonKeyCount = 0;
        for (DungeonType type : DungeonType.values()) {
            if (type.isKeyDungeon()) {
                keyCount++;
            } else {
                nonKeyCount++;
            }
        }
        assertEquals(3, keyCount);
        assertEquals(2, nonKeyCount);
        assertTrue(DungeonType.FROST_CITADEL.isKeyDungeon());
        assertFalse(DungeonType.TAINTED_WORKSHOP.isKeyDungeon());
    }
}
