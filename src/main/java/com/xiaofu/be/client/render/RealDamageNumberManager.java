package com.xiaofu.be.client.render;

import com.xiaofu.be.Be;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = Be.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class RealDamageNumberManager {

    private static final List<RealDamageNumber> Numbers = new ArrayList<>();

    public static void add(int entityId, float damage, boolean killed) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        Entity entity = minecraft.level.getEntity(entityId);
        if (entity == null) {
            return;
        }
        double angle = minecraft.level.random.nextDouble() * Math.PI * 2.0D;
        double radius = 0.25D + minecraft.level.random.nextDouble() * 0.25D;
        double x = entity.getX() + Math.cos(angle) * radius;
        double y = entity.getY() + entity.getBbHeight() * 0.9D;
        double z = entity.getZ() + Math.sin(angle) * radius;
        double directionX = Math.cos(angle);
        double directionZ = Math.sin(angle);
        if (minecraft.player != null) {
            double dx = entity.getX() - minecraft.player.getX();
            double dz = entity.getZ() - minecraft.player.getZ();
            double length = Math.sqrt(dx * dx + dz * dz);
            if (length > 1.0E-4D) {
                directionX = dx / length;
                directionZ = dz / length;
            }
        }
        Numbers.add(new RealDamageNumber(x, y, z, directionX, directionZ, formatDamage(damage), killed, Util.getMillis()));
    }

    private static String formatDamage(float damage) {
        float rounded = Math.round(damage * 10.0F) / 10.0F;
        if (rounded == (int) rounded) {
            return String.valueOf((int) rounded);
        }
        return String.valueOf(rounded);
    }

    @SubscribeEvent
    static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || Numbers.isEmpty()) {
            return;
        }
        long now = Util.getMillis();
        Numbers.removeIf(number -> now - number.startTime >= (number.killed ? RealDamageNumber.KILL_LIFETIME_MILLIS : RealDamageNumber.NORMAL_LIFETIME_MILLIS));
    }

    @SubscribeEvent
    static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || Numbers.isEmpty()) {
            return;
        }
        Camera camera = event.getCamera();
        for (RealDamageNumber number : Numbers) {
            RealDamageNumberRenderer.render(number, event.getPoseStack(), camera);
        }
    }

}
