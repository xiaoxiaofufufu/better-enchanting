package com.xiaofu.be.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.inventory.InventoryMenu;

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

}
