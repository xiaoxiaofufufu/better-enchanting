package com.xiaofu.be.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.xiaofu.be.client.render.RealDamageOutlineRenderer;
import com.xiaofu.be.common.enchantment.BeEnchantment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {

    @Unique
    private ItemDisplayContext be$displayContext;
    @Unique
    private MultiBufferSource be$bufferSource;
    @Unique
    private boolean be$outlineDrawn;

    @Inject(method = "render", at = @At("HEAD"))
    private void be$beginRender(ItemStack stack, ItemDisplayContext displayContext, boolean leftHand, PoseStack poseStack, MultiBufferSource bufferSource, int light, int overlay, BakedModel model, CallbackInfo ci) {
        this.be$displayContext = displayContext;
        this.be$bufferSource = bufferSource;
        this.be$outlineDrawn = false;
    }

    @Redirect(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderModelLists(Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/item/ItemStack;IILcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;)V"))
    private void be$renderModelLists(ItemRenderer itemRenderer, BakedModel model, ItemStack stack, int light, int overlay, PoseStack poseStack, VertexConsumer vertexConsumer) {
        if (!this.be$outlineDrawn && BeEnchantment.hasRealDamage(stack)) {
            this.be$outlineDrawn = true;
            RealDamageOutlineRenderer.render(model, this.be$displayContext, light, overlay, poseStack, this.be$bufferSource);
        }
        itemRenderer.renderModelLists(model, stack, light, overlay, poseStack, vertexConsumer);
    }

}
