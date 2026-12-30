package com.xiaofu.be.client.render;

import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.xiaofu.be.Be;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;

@Mod.EventBusSubscriber(modid = Be.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class BeShaders {

    public static ShaderInstance RealDamageOutlineShader;

    @SubscribeEvent
    static void onRegisterShaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(
                new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(Be.MODID, "real_damage_outline"), DefaultVertexFormat.NEW_ENTITY),
                shader -> RealDamageOutlineShader = shader);
    }

    public static ShaderInstance getRealDamageOutlineShader() {
        ShaderInstance shader = RealDamageOutlineShader;
        if (shader != null) {
            Uniform time = shader.getUniform("Time");
            if (time != null) {
                time.set((float) (System.currentTimeMillis() % 100000L) / 1000.0F);
            }
        }
        return shader;
    }

}
