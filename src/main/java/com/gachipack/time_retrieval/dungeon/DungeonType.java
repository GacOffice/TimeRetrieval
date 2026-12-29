package com.gachipack.time_retrieval.dungeon;

import com.gachipack.time_retrieval.TimeRetrieval;
import net.minecraft.resources.ResourceLocation;

public enum DungeonType {
    FROST_CITADEL(
            "frost_citadel", "dungeon.time_retrieval.frost_citadel", "dungeon.time_retrieval.reward.frost_key", true),
    BELFRY_SANCTUM(
            "belfry_sanctum", "dungeon.time_retrieval.belfry_sanctum", "dungeon.time_retrieval.reward.bell_key", true),
    STARLIGHT_OBSERVATORY(
            "starlight_observatory",
            "dungeon.time_retrieval.starlight_observatory",
            "dungeon.time_retrieval.reward.star_key",
            true),
    CINDER_HEARTH_CRYPT(
            "cinder_hearth_crypt",
            "dungeon.time_retrieval.cinder_hearth_crypt",
            "dungeon.time_retrieval.reward.grinch_lure",
            false),
    TAINTED_WORKSHOP(
            "tainted_workshop",
            "dungeon.time_retrieval.tainted_workshop",
            "dungeon.time_retrieval.reward.grinch_altar",
            false);

    private final String id;
    private final String nameKey;
    private final String rewardKey;
    private final boolean keyDungeon;

    DungeonType(String id, String nameKey, String rewardKey, boolean keyDungeon) {
        this.id = id;
        this.nameKey = nameKey;
        this.rewardKey = rewardKey;
        this.keyDungeon = keyDungeon;
    }

    public String id() {
        return id;
    }

    public String nameKey() {
        return nameKey;
    }

    public String rewardKey() {
        return rewardKey;
    }

    public boolean isKeyDungeon() {
        return keyDungeon;
    }

    public ResourceLocation templateLocation() {
        return ResourceLocation.fromNamespaceAndPath(TimeRetrieval.MODID, "dungeon_" + id);
    }

    public static DungeonType fromId(String id) {
        for (DungeonType t : values()) {
            if (t.id.equalsIgnoreCase(id) || t.name().equalsIgnoreCase(id)) {
                return t;
            }
        }
        return FROST_CITADEL;
    }
}
