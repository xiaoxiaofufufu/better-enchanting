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
    public static ShaderInstance RealDamageNumberShader;

    private static float NumberTextWidth;
    private static float NumberTextHeight;
    private static float NumberSplit;

    @SubscribeEvent
    static void onRegisterShaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(
                new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(Be.MODID, "real_damage_outline"), DefaultVertexFormat.NEW_ENTITY),
                shader -> RealDamageOutlineShader = shader);
        event.registerShader(
                new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(Be.MODID, "real_damage_number"), DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP),
                shader -> RealDamageNumberShader = shader);
    }

    public static void setNumberUniforms(float textWidth, float textHeight, float split) {
        NumberTextWidth = textWidth;
        NumberTextHeight = textHeight;
        NumberSplit = split;
    }

    public static ShaderInstance getRealDamageOutlineShader() {
        ShaderInstance shader = RealDamageOutlineShader;
        if (shader != null) {
            setUniform(shader, "Time", (float) (System.currentTimeMillis() % 100000L) / 1000.0F);
        }
        return shader;
    }

    public static ShaderInstance getRealDamageNumberShader() {
        ShaderInstance shader = RealDamageNumberShader;
        if (shader != null) {
            setUniform(shader, "Time", (float) (System.currentTimeMillis() % 100000L) / 1000.0F);
            setUniform(shader, "TextWidth", NumberTextWidth);
            setUniform(shader, "TextHeight", NumberTextHeight);
            setUniform(shader, "Split", NumberSplit);
        }
        return shader;
    }

    private static void setUniform(ShaderInstance shader, String name, float value) {
        Uniform uniform = shader.getUniform(name);
        if (uniform != null) {
            uniform.set(value);
        }
    }

}
