package com.xiaofu.be.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import org.lwjgl.opengl.GL11;

public class BeRenderTypes {

    private static final RenderStateShard.ShaderStateShard REAL_DAMAGE_OUTLINE_SHADER = new RenderStateShard.ShaderStateShard(BeShaders::getRealDamageOutlineShader);
    private static final RenderStateShard.TextureStateShard REAL_DAMAGE_OUTLINE_TEXTURE = new RenderStateShard.TextureStateShard(InventoryMenu.BLOCK_ATLAS, false, false);
    private static final RenderStateShard.TransparencyStateShard REAL_DAMAGE_OUTLINE_TRANSPARENCY = new RenderStateShard.TransparencyStateShard("be_real_damage_outline_transparency", () -> {
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
    }, () -> {
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    });
    private static final RenderStateShard.WriteMaskStateShard REAL_DAMAGE_OUTLINE_WRITE_MASK = new RenderStateShard.WriteMaskStateShard(true, false);

    public static RenderType RealDamageOutline = RenderType.create("be_real_damage_outline", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, false, false, RenderType.CompositeState.builder()
            .setShaderState(REAL_DAMAGE_OUTLINE_SHADER)
            .setTextureState(REAL_DAMAGE_OUTLINE_TEXTURE)
            .setTransparencyState(REAL_DAMAGE_OUTLINE_TRANSPARENCY)
            .setWriteMaskState(REAL_DAMAGE_OUTLINE_WRITE_MASK)
            .createCompositeState(false));

    private static final RenderStateShard.ShaderStateShard REAL_DAMAGE_NUMBER_SHADER = new RenderStateShard.ShaderStateShard(BeShaders::getRealDamageNumberShader);
    private static final RenderStateShard.TextureStateShard REAL_DAMAGE_NUMBER_TEXTURE = new RenderStateShard.TextureStateShard(ResourceLocation.withDefaultNamespace("textures/font/ascii.png"), false, false);
    private static final RenderStateShard.TransparencyStateShard REAL_DAMAGE_NUMBER_TRANSPARENCY = new RenderStateShard.TransparencyStateShard("be_real_damage_number_transparency", () -> {
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
    }, () -> {
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    });
    private static final RenderStateShard.CullStateShard REAL_DAMAGE_NUMBER_CULL = new RenderStateShard.CullStateShard(false);
    private static final RenderStateShard.DepthTestStateShard REAL_DAMAGE_NUMBER_DEPTH = new RenderStateShard.DepthTestStateShard("be_real_damage_number_depth", GL11.GL_ALWAYS);
    private static final RenderStateShard.WriteMaskStateShard REAL_DAMAGE_NUMBER_WRITE_MASK = new RenderStateShard.WriteMaskStateShard(true, false);

    public static RenderType RealDamageNumber = RenderType.create("be_real_damage_number", DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, VertexFormat.Mode.QUADS, 256, false, false, RenderType.CompositeState.builder()
            .setShaderState(REAL_DAMAGE_NUMBER_SHADER)
            .setTextureState(REAL_DAMAGE_NUMBER_TEXTURE)
            .setTransparencyState(REAL_DAMAGE_NUMBER_TRANSPARENCY)
            .setCullState(REAL_DAMAGE_NUMBER_CULL)
            .setDepthTestState(REAL_DAMAGE_NUMBER_DEPTH)
            .setWriteMaskState(REAL_DAMAGE_NUMBER_WRITE_MASK)
            .createCompositeState(false));

}
