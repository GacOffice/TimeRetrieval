package com.gachipack.time_retrieval.client;

import com.gachipack.time_retrieval.TimeRetrieval;
import com.gachipack.time_retrieval.block.DoorControllerBlock;
import com.gachipack.time_retrieval.block.DoorControllerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

/**
 * Renders the entire 5x1x6 Time Loop Door multiblock as one unified framed double door
 * with 4 glowing key sockets that light up as each key is inserted, plus a smooth swing-open
 * animation when all 4 keys unlock victory.
 */
public class DoorMultiblockRenderer implements BlockEntityRenderer<DoorControllerBlockEntity> {
    private static final ResourceLocation DOOR_TEX =
            ResourceLocation.fromNamespaceAndPath(TimeRetrieval.MODID, "textures/entity/door_multiblock.png");
    private static final ResourceLocation WHITE_TEX = ResourceLocation.withDefaultNamespace("textures/misc/white.png");

    private static final int[] KEY_COLORS = {
        0xFF66E2FF, // Frost Key (cyan)
        0xFFFFD84A, // Bell Key (gold)
        0xFFCF8BFF, // Star Key (lavender/star)
        0xFF55F062 // Grinch Victory Key (emerald green)
    };

    private final Map<DoorControllerBlockEntity, Float> openProgress = new WeakHashMap<>();

    public DoorMultiblockRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public AABB getRenderBoundingBox(DoorControllerBlockEntity be) {
        BlockPos p = be.getBlockPos();
        return new AABB(p.getX() - 4, p.getY() - 1, p.getZ() - 4, p.getX() + 5, p.getY() + 7, p.getZ() + 5);
    }

    @Override
    public boolean shouldRenderOffScreen(DoorControllerBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public void render(
            DoorControllerBlockEntity be,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay) {
        Direction facing = be.getBlockState().hasProperty(DoorControllerBlock.FACING)
                ? be.getBlockState().getValue(DoorControllerBlock.FACING)
                : Direction.SOUTH;
        int mask = be.getInsertedMask();
        float targetOpen = be.isOpen() ? 1.0F : 0.0F;
        float current = openProgress.getOrDefault(be, targetOpen);
        current += (targetOpen - current) * Math.min(1.0F, partialTick * 0.08F + 0.02F);
        openProgress.put(be, current);

        poseStack.pushPose();
        // Center on the controller block (bottom-center of the 5x1x6 structure) and orient outward
        poseStack.translate(0.5, 0.0, 0.5);
        float yRot = -facing.toYRot();
        poseStack.mulPose(Axis.YP.rotationDegrees(yRot));

        // 1. Solid outer frame border (left/right pillars + top lintel + bottom sill) — always static
        VertexConsumer doorVc = bufferSource.getBuffer(RenderType.entitySolid(DOOR_TEX));
        drawFrame(poseStack, doorVc, packedLight);

        // 2. Warm glowing portal backdrop inside the doorway when opening
        if (current > 0.01F) {
            VertexConsumer portalVc = bufferSource.getBuffer(RenderType.entityTranslucentEmissive(WHITE_TEX));
            int alpha = (int) (Math.min(1.0F, current * 1.4F) * 200);
            int portalColor = (alpha << 24) | 0xFFD966;
            drawSolidQuadFront(
                    poseStack.last().pose(), portalVc, -2.0F, 0.375F, 0.0F, 2.0F, 5.375F, portalColor, 0x00F000F0);
            drawSolidQuadBack(
                    poseStack.last().pose(), portalVc, -2.0F, 0.375F, 0.0F, 2.0F, 5.375F, portalColor, 0x00F000F0);
        }

        // 3. Left & right double-door leaves (each 2.0 wide x 5.0 tall, hinged at x=-2.0 and x=+2.0)
        float swingAngle = current * 78.0F;

        // Left leaf: UV u=[0.1, 0.5], v=[0.104, 0.9375], local x=[0..2.0], pivoted at (-2.0, 0, 0.0)
        poseStack.pushPose();
        poseStack.translate(-2.0, 0.375, 0.0);
        poseStack.mulPose(Axis.YP.rotationDegrees(-swingAngle));
        drawLeafBox(poseStack, doorVc, 0.0F, 0.0F, -0.22F, 2.0F, 5.0F, 0.22F, 0.1F, 0.5F, 0.104F, 0.9375F, packedLight);
        poseStack.popPose();

        // Right leaf: UV u=[0.5, 0.9], v=[0.104, 0.9375], local x=[-2.0..0], pivoted at (+2.0, 0, 0.0)
        poseStack.pushPose();
        poseStack.translate(2.0, 0.375, 0.0);
        poseStack.mulPose(Axis.YP.rotationDegrees(swingAngle));
        drawLeafBox(
                poseStack, doorVc, -2.0F, 0.0F, -0.22F, 0.0F, 5.0F, 0.22F, 0.5F, 0.9F, 0.104F, 0.9375F, packedLight);
        poseStack.popPose();

        // 4. Four glowing key sockets mounted prominently along the top iron lintel (front & back)
        VertexConsumer glowVc = bufferSource.getBuffer(RenderType.entityTranslucentEmissive(WHITE_TEX));
        float[] socketX = {-1.35F, -0.45F, 0.45F, 1.35F};
        for (int i = 0; i < 4; i++) {
            boolean lit = (mask & (1 << i)) != 0;
            int color = lit ? KEY_COLORS[i] : 0xFF2B2F36;
            int light = lit ? 0x00F000F0 : packedLight;
            float cx = socketX[i];
            float cy = 5.66F;
            float r = lit ? 0.20F : 0.16F;
            // Front crystal
            drawSolidQuadFront(poseStack.last().pose(), glowVc, cx - r, cy - r, 0.53F, cx + r, cy + r, color, light);
            // Back crystal
            drawSolidQuadBack(poseStack.last().pose(), glowVc, cx - r, cy - r, -0.53F, cx + r, cy + r, color, light);
        }

        poseStack.popPose();
    }

    private static void drawFrame(PoseStack poseStack, VertexConsumer vc, int light) {
        // Left pillar (-2.5..-2.0, 0..6)
        drawLeafBox(poseStack, vc, -2.5F, 0.0F, -0.5F, -2.0F, 6.0F, 0.5F, 0.0F, 0.1F, 0.0F, 1.0F, light);
        // Right pillar (2.0..2.5, 0..6)
        drawLeafBox(poseStack, vc, 2.0F, 0.0F, -0.5F, 2.5F, 6.0F, 0.5F, 0.9F, 1.0F, 0.0F, 1.0F, light);
        // Top lintel (-2.0..2.0, 5.375..6.0)
        drawLeafBox(poseStack, vc, -2.0F, 5.375F, -0.5F, 2.0F, 6.0F, 0.5F, 0.1F, 0.9F, 0.0F, 0.104F, light);
        // Bottom sill (-2.0..2.0, 0.0..0.375)
        drawLeafBox(poseStack, vc, -2.0F, 0.0F, -0.5F, 2.0F, 0.375F, 0.5F, 0.1F, 0.9F, 0.9375F, 1.0F, light);
    }

    private static void drawLeafBox(
            PoseStack ps,
            VertexConsumer vc,
            float x0,
            float y0,
            float z0,
            float x1,
            float y1,
            float z1,
            float u0,
            float u1,
            float v0,
            float v1,
            int light) {
        Matrix4f m = ps.last().pose();
        int ov = OverlayTexture.NO_OVERLAY;
        // Front (+Z)
        vertex(vc, m, x0, y1, z1, u0, v0, 0, 0, 1, light, ov);
        vertex(vc, m, x0, y0, z1, u0, v1, 0, 0, 1, light, ov);
        vertex(vc, m, x1, y0, z1, u1, v1, 0, 0, 1, light, ov);
        vertex(vc, m, x1, y1, z1, u1, v0, 0, 0, 1, light, ov);
        // Back (-Z)
        vertex(vc, m, x1, y1, z0, u0, v0, 0, 0, -1, light, ov);
        vertex(vc, m, x1, y0, z0, u0, v1, 0, 0, -1, light, ov);
        vertex(vc, m, x0, y0, z0, u1, v1, 0, 0, -1, light, ov);
        vertex(vc, m, x0, y1, z0, u1, v0, 0, 0, -1, light, ov);
        // Right (+X)
        vertex(vc, m, x1, y1, z1, u0, v0, 1, 0, 0, light, ov);
        vertex(vc, m, x1, y0, z1, u0, v1, 1, 0, 0, light, ov);
        vertex(vc, m, x1, y0, z0, u1, v1, 1, 0, 0, light, ov);
        vertex(vc, m, x1, y1, z0, u1, v0, 1, 0, 0, light, ov);
        // Left (-X)
        vertex(vc, m, x0, y1, z0, u0, v0, -1, 0, 0, light, ov);
        vertex(vc, m, x0, y0, z0, u0, v1, -1, 0, 0, light, ov);
        vertex(vc, m, x0, y0, z1, u1, v1, -1, 0, 0, light, ov);
        vertex(vc, m, x0, y1, z1, u1, v0, -1, 0, 0, light, ov);
        // Top (+Y)
        vertex(vc, m, x0, y1, z0, u0, v0, 0, 1, 0, light, ov);
        vertex(vc, m, x0, y1, z1, u0, v1, 0, 1, 0, light, ov);
        vertex(vc, m, x1, y1, z1, u1, v1, 0, 1, 0, light, ov);
        vertex(vc, m, x1, y1, z0, u1, v0, 0, 1, 0, light, ov);
        // Bottom (-Y)
        vertex(vc, m, x0, y0, z1, u0, v0, 0, -1, 0, light, ov);
        vertex(vc, m, x0, y0, z0, u0, v1, 0, -1, 0, light, ov);
        vertex(vc, m, x1, y0, z0, u1, v1, 0, -1, 0, light, ov);
        vertex(vc, m, x1, y0, z1, u1, v0, 0, -1, 0, light, ov);
    }

    private static void vertex(
            VertexConsumer vc,
            Matrix4f m,
            float x,
            float y,
            float z,
            float u,
            float v,
            float nx,
            float ny,
            float nz,
            int light,
            int overlay) {
        vc.addVertex(m, x, y, z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(nx, ny, nz);
    }

    private static void drawSolidQuadFront(
            Matrix4f m, VertexConsumer vc, float x0, float y0, float z, float x1, float y1, int argb, int light) {
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        vc.addVertex(m, x0, y1, z)
                .setColor(r, g, b, a)
                .setUv(0, 0)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(0, 0, 1);
        vc.addVertex(m, x0, y0, z)
                .setColor(r, g, b, a)
                .setUv(0, 1)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(0, 0, 1);
        vc.addVertex(m, x1, y0, z)
                .setColor(r, g, b, a)
                .setUv(1, 1)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(0, 0, 1);
        vc.addVertex(m, x1, y1, z)
                .setColor(r, g, b, a)
                .setUv(1, 0)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(0, 0, 1);
    }

    private static void drawSolidQuadBack(
            Matrix4f m, VertexConsumer vc, float x0, float y0, float z, float x1, float y1, int argb, int light) {
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        vc.addVertex(m, x1, y1, z)
                .setColor(r, g, b, a)
                .setUv(0, 0)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(0, 0, -1);
        vc.addVertex(m, x1, y0, z)
                .setColor(r, g, b, a)
                .setUv(0, 1)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(0, 0, -1);
        vc.addVertex(m, x0, y0, z)
                .setColor(r, g, b, a)
                .setUv(1, 1)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(0, 0, -1);
        vc.addVertex(m, x0, y1, z)
                .setColor(r, g, b, a)
                .setUv(1, 0)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(0, 0, -1);
    }
}
