package com.example.shadowman;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ShadowManRenderer extends MobRenderer<ShadowManEntity, ShadowManModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(ShadowmanMod.MODID, "textures/entity/shadow_man.png");

    public ShadowManRenderer(EntityRendererProvider.Context context) {
        super(context, new ShadowManModel(context.bakeLayer(ShadowManModel.LAYER_LOCATION)), 0.4F);
        this.addLayer(new ShadowManEyesLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(ShadowManEntity entity) {
        return TEXTURE;
    }
}
