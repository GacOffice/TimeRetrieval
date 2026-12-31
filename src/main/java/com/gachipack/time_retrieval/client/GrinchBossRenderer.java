package com.gachipack.time_retrieval.client;

import com.gachipack.time_retrieval.TimeRetrieval;
import com.gachipack.time_retrieval.entity.GrinchBossEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class GrinchBossRenderer extends MobRenderer<GrinchBossEntity, GrinchBossModel> {
    private static final ResourceLocation TEX_GRINCH =
            ResourceLocation.fromNamespaceAndPath(TimeRetrieval.MODID, "textures/entity/grinch.png");

    public GrinchBossRenderer(EntityRendererProvider.Context context) {
        super(context, new GrinchBossModel(context.bakeLayer(GrinchBossModel.LAYER_LOCATION)), 0.65F);
    }

    @Override
    public ResourceLocation getTextureLocation(GrinchBossEntity entity) {
        return TEX_GRINCH;
    }
}
