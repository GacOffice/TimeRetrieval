package com.gachipack.time_retrieval.client;

import com.gachipack.time_retrieval.network.OpenSettingsPayload;
import net.minecraft.client.Minecraft;

public final class ClientPayloadHandler {
    private ClientPayloadHandler() {}

    public static void handleOpenSettings(OpenSettingsPayload payload) {
        Minecraft.getInstance().setScreen(new LobbySettingsScreen(payload));
    }

    public static void handleFirstLoopLore() {
        Minecraft.getInstance().setScreen(new FirstLoopLoreScreen());
    }
}
