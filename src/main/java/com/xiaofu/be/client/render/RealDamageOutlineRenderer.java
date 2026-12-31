package com.xiaofu.be.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;

import java.util.List;

public class RealDamageOutlineRenderer {

    private static final float GUI_WIDTH = 0.0625F;
    private static final float WORLD_WIDTH = 0.015625F;
    private static final float OUTLINE_RED = 1.0F;
    private static final float OUTLINE_GREEN = 0.16F;
    private static final float OUTLINE_BLUE = 0.12F;
    private static final float[] OUTLINE_SIGNS = new float[]{-1.0F, 1.0F};

    private static final BufferBuilder OUTLINE_BUILDER = new BufferBuilder(512);

    public static void render(BakedModel model, ItemDisplayContext displayContext, int light, int overlay, PoseStack poseStack, MultiBufferSource bufferSource) {
        if (BeShaders.RealDamageOutlineShader == null) {
            return;
        }
        if (bufferSource instanceof MultiBufferSource.BufferSource source) {
            source.endBatch(Sheets.solidBlockSheet());
        }
        boolean gui = displayContext == ItemDisplayContext.GUI;
        // GUI 顶点已包含物品槽的平移和缩放，流光按物品自身坐标计算。
        BeShaders.setOutlineTransform(poseStack.last().pose(), gui);
        float width = gui ? GUI_WIDTH : WORLD_WIDTH;
        float depth = width * 0.5F;
        OUTLINE_BUILDER.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.NEW_ENTITY);
        for (float x : OUTLINE_SIGNS) {
            for (float y : OUTLINE_SIGNS) {
                for (float z : OUTLINE_SIGNS) {
                    renderOffset(model, light, overlay, poseStack, OUTLINE_BUILDER, x * width, y * width, z * depth);
                }
            }
        }
        BeRenderTypes.RealDamageOutline.end(OUTLINE_BUILDER, RenderSystem.getVertexSorting());
    }

    private static void renderOffset(BakedModel model, int light, int overlay, PoseStack poseStack, VertexConsumer consumer, float offsetX, float offsetY, float offsetZ) {
        poseStack.pushPose();
        poseStack.translate(offsetX, offsetY, offsetZ);
        RandomSource random = RandomSource.create();
        for (Direction direction : Direction.values()) {
            random.setSeed(42L);
            renderQuads(model.getQuads(null, direction, random), light, overlay, poseStack, consumer, offsetX, offsetY, offsetZ);
        }
        random.setSeed(42L);
        renderQuads(model.getQuads(null, null, random), light, overlay, poseStack, consumer, offsetX, offsetY, offsetZ);
        poseStack.popPose();
    }

    private static void renderQuads(List<BakedQuad> quads, int light, int overlay, PoseStack poseStack, VertexConsumer consumer, float offsetX, float offsetY, float offsetZ) {
        for (BakedQuad quad : quads) {
            if (!facesOffset(quad, offsetX, offsetY, offsetZ)) {
                continue;
            }
            consumer.putBulkData(poseStack.last(), quad, OUTLINE_RED, OUTLINE_GREEN, OUTLINE_BLUE, 1.0F, light, overlay, true);
        }
    }

    private static boolean facesOffset(BakedQuad quad, float offsetX, float offsetY, float offsetZ) {
        Vec3i normal = quad.getDirection().getNormal();
        return offsetX * normal.getX() + offsetY * normal.getY() + offsetZ * normal.getZ() > 0.0F;
    }

}
