package com.example.shadowman;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Leuchtende Augen (immer volle Helligkeit, auch im Dunkeln sichtbar). */
public class ShadowManEyesLayer extends RenderLayer<ShadowManEntity, ShadowManModel> {
    private static final ResourceLocation EYES =
            new ResourceLocation(ShadowmanMod.MODID, "textures/entity/shadow_man_eyes.png");

    public ShadowManEyesLayer(RenderLayerParent<ShadowManEntity, ShadowManModel> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, ShadowManEntity entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(EYES));
        this.getParentModel().renderToBuffer(poseStack, consumer, 0xF000F0,
                OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
    }
}
