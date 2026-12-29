package com.gachipack.time_retrieval.client;

import com.gachipack.time_retrieval.TimeRetrieval;
import com.gachipack.time_retrieval.entity.GrinchBossEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class GrinchBossRenderer extends HumanoidMobRenderer<GrinchBossEntity, HumanoidModel<GrinchBossEntity>> {
    private static final ResourceLocation TEX_GRINCH =
            ResourceLocation.fromNamespaceAndPath(TimeRetrieval.MODID, "textures/entity/grinch.png");

    public GrinchBossRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.65F);
    }

    @Override
    protected void scale(GrinchBossEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(1.25F, 1.25F, 1.25F);
    }

    @Override
    public ResourceLocation getTextureLocation(GrinchBossEntity entity) {
        return TEX_GRINCH;
    }
}
