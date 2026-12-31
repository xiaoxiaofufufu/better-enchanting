package com.xiaofu.be.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class RealDamageNumberRenderer {

    private static final float BASE_SCALE = 0.016F;
    private static final float ADVANCE = 6.0F;
    private static final float TEXT_HEIGHT = 8.0F;
    private static final float GLYPH_WIDTH = 5.0F;
    private static final float DOT_WIDTH = 2.0F;
    private static final float NORMAL_AWAY_DISTANCE = 0.50F;
    private static final float KILL_AWAY_DISTANCE = 0.65F;
    private static final float NORMAL_UP_SPEED = 1.0F;
    private static final float KILL_UP_SPEED = 1.35F;
    private static final float GRAVITY = 7.0F;
    private static final float FADE_START = 0.30F;
    private static final float KILL_SPLIT_DISTANCE = 2.25F;
    private static final float KILL_SCALE = 1.35F;
    private static final float POP_TIME_MILLIS = 80.0F;
    private static final float KILL_POP_TIME_MILLIS = 60.0F;
    private static final float SETTLE_TIME_MILLIS = 150.0F;
    private static final float KILL_SETTLE_TIME_MILLIS = 190.0F;
    private static final float[] BOLD_OFFSETS = new float[]{-0.20F, 0.20F};

    private static final BufferBuilder NUMBER_BUILDER = new BufferBuilder(512);

    public static void render(RealDamageNumber number, PoseStack poseStack, Camera camera) {
        if (BeShaders.RealDamageNumberShader == null) {
            return;
        }
        long age = Util.getMillis() - number.startTime;
        long lifetime = number.killed ? RealDamageNumber.KILL_LIFETIME_MILLIS : RealDamageNumber.NORMAL_LIFETIME_MILLIS;
        if (age >= lifetime) {
            return;
        }
        float pop = getPopScale(age, number.killed);
        float scale = BASE_SCALE * pop * (number.killed ? KILL_SCALE : 1.0F);
        float split = 0.0F;
        if (number.killed) {
            float progress = Mth.clamp(age / (float) RealDamageNumber.KILL_SPLIT_MILLIS, 0.0F, 1.0F);
            // 首帧就留出切口，抵消缩放回弹对两半间距的影响。
            split = Mth.lerp(easeOutCubic(progress), 0.08F, 1.0F) / pop;
        }
        float driftMillis = number.killed ? RealDamageNumber.KILL_DRIFT_MILLIS : RealDamageNumber.NORMAL_DRIFT_MILLIS;
        float elapsed = Math.max(0.0F, age - (lifetime - driftMillis));
        float drift = elapsed / driftMillis;
        float away = (number.killed ? KILL_AWAY_DISTANCE : NORMAL_AWAY_DISTANCE) * drift;
        // 抛出后按秒计算竖直位移，两半共用同一条抛物线。
        float seconds = elapsed / 1000.0F;
        float upSpeed = number.killed ? KILL_UP_SPEED : NORMAL_UP_SPEED;
        float height = upSpeed * seconds - 0.5F * GRAVITY * seconds * seconds;
        float fade = Mth.clamp((drift - FADE_START) / (1.0F - FADE_START), 0.0F, 1.0F);
        float alpha = 1.0F - smoothStep(fade);
        Vec3 cameraPos = camera.getPosition();
        int color = ((int) (alpha * 255.0F) << 24) | 0xFFFFFF;
        poseStack.pushPose();
        poseStack.translate(number.x + number.directionX * away - cameraPos.x, number.y + height - cameraPos.y, number.z + number.directionZ * away - cameraPos.z);
        poseStack.mulPose(camera.rotation());
        poseStack.scale(-scale, -scale, scale);
        RenderSystem.disableDepthTest();
        if (split > 0.0F) {
            renderText(poseStack, number.text, color, -split);
            renderText(poseStack, number.text, color, split);
        } else {
            renderText(poseStack, number.text, color, 0.0F);
        }
        RenderSystem.enableDepthTest();
        poseStack.popPose();
    }

    private static float getPopScale(long age, boolean killed) {
        float popTime = killed ? KILL_POP_TIME_MILLIS : POP_TIME_MILLIS;
        float settleTime = killed ? KILL_SETTLE_TIME_MILLIS : SETTLE_TIME_MILLIS;
        float peak = killed ? 1.32F : 1.15F;
        if (age < popTime) {
            return Mth.lerp(easeOutCubic(age / popTime), 0.6F, peak);
        }
        if (age < settleTime) {
            return Mth.lerp(smoothStep((age - popTime) / (settleTime - popTime)), peak, 1.0F);
        }
        return 1.0F;
    }

    private static float easeOutCubic(float progress) {
        float remaining = 1.0F - progress;
        return 1.0F - remaining * remaining * remaining;
    }

    private static float smoothStep(float progress) {
        return progress * progress * (3.0F - 2.0F * progress);
    }

    private static void renderText(PoseStack poseStack, String text, int color, float split) {
        float textWidth = (text.length() - 1) * ADVANCE + GLYPH_WIDTH;
        float startX = -textWidth * 0.5F;
        float startY = -TEXT_HEIGHT * 0.5F;
        BeShaders.setNumberUniforms(textWidth, TEXT_HEIGHT, split);
        poseStack.pushPose();
        if (split != 0.0F) {
            // 沿整串数字对角线的法线移动，负值为左上，正值为右下。
            float offset = KILL_SPLIT_DISTANCE * split / Mth.sqrt(textWidth * textWidth + TEXT_HEIGHT * TEXT_HEIGHT);
            poseStack.translate(TEXT_HEIGHT * offset, textWidth * offset, 0.0F);
        }
        Matrix4f matrix = poseStack.last().pose();
        NUMBER_BUILDER.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            float charX = startX + i * ADVANCE;
            for (float offsetX : BOLD_OFFSETS) {
                for (float offsetY : BOLD_OFFSETS) {
                    renderChar(matrix, NUMBER_BUILDER, c, charX + offsetX, startY + offsetY, color);
                }
            }
        }
        BeRenderTypes.RealDamageNumber.end(NUMBER_BUILDER, RenderSystem.getVertexSorting());
        poseStack.popPose();
    }

    private static void renderChar(Matrix4f matrix, VertexConsumer consumer, char c, float x, float y, int color) {
        int column = c & 15;
        int row = c >> 4;
        float u0 = column * 8.0F / 128.0F;
        float v0 = row * 8.0F / 128.0F;
        float width = c == '.' ? DOT_WIDTH : GLYPH_WIDTH;
        float u1 = u0 + width / 128.0F;
        float v1 = v0 + TEXT_HEIGHT / 128.0F;
        vertex(matrix, consumer, x, y, u0, v0, color);
        vertex(matrix, consumer, x, y + TEXT_HEIGHT, u0, v1, color);
        vertex(matrix, consumer, x + width, y + TEXT_HEIGHT, u1, v1, color);
        vertex(matrix, consumer, x + width, y, u1, v0, color);
    }

    private static void vertex(Matrix4f matrix, VertexConsumer consumer, float x, float y, float u, float v, int color) {
        // UV2 保存变换前的文字坐标，精度为 0.01 像素。
        consumer.vertex(matrix, x, y, 0.0F).color(color).uv(u, v).uv2(Math.round(x * 100.0F), Math.round(y * 100.0F)).endVertex();
    }

}
