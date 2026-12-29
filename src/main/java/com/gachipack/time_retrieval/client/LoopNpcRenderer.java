package com.gachipack.time_retrieval.client;

import com.gachipack.time_retrieval.TimeRetrieval;
import com.gachipack.time_retrieval.entity.LoopNpcEntity;
import com.gachipack.time_retrieval.entity.NpcRole;
import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renders LoopNpcEntity with distinct 64x64 villager-UV textures per role
 * so NPCs are visually distinguishable immediately without model UV mismatch.
 */
public class LoopNpcRenderer extends MobRenderer<LoopNpcEntity, VillagerModel<LoopNpcEntity>> {
    private static final ResourceLocation TEX_LOBBY =
            ResourceLocation.withDefaultNamespace("textures/entity/villager/villager.png");
    private static final ResourceLocation TEX_VOTE =
            ResourceLocation.withDefaultNamespace("textures/entity/wandering_trader.png");
    private static final ResourceLocation TEX_SETTINGS =
            ResourceLocation.fromNamespaceAndPath(TimeRetrieval.MODID, "textures/entity/npc_settings.png");
    private static final ResourceLocation TEX_START_GAME =
            ResourceLocation.fromNamespaceAndPath(TimeRetrieval.MODID, "textures/entity/npc_start_game.png");

    public LoopNpcRenderer(EntityRendererProvider.Context context) {
        super(context, new VillagerModel<>(context.bakeLayer(ModelLayers.VILLAGER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(LoopNpcEntity entity) {
        NpcRole role = entity.getNpcRole();
        return switch (role) {
            case RETURN_TO_LOBBY -> TEX_LOBBY;
            case RESTART_VOTE -> TEX_VOTE;
            case LOBBY_SETTINGS -> TEX_SETTINGS;
            case START_GAME -> TEX_START_GAME;
        };
    }
}
