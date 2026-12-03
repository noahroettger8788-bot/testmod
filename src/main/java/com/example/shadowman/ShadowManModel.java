package com.example.shadowman;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class ShadowManModel extends EntityModel<ShadowManEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(ShadowmanMod.MODID, "shadow_man"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public ShadowManModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition pd = mesh.getRoot();

        pd.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, -14.0F, 0.0F));

        pd.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(16, 16).addBox(-3.0F, 0.0F, -2.0F, 6.0F, 18.0F, 4.0F),
                PartPose.offset(0.0F, -14.0F, 0.0F));

        pd.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(40, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 22.0F, 2.0F),
                PartPose.offset(-4.0F, -12.0F, 0.0F));

        pd.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(48, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 22.0F, 2.0F),
                PartPose.offset(4.0F, -12.0F, 0.0F));

        pd.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 20.0F, 2.0F),
                PartPose.offset(-1.5F, 4.0F, 0.0F));

        pd.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(8, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 20.0F, 2.0F),
                PartPose.offset(1.5F, 4.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(ShadowManEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float rad = (float) Math.PI / 180.0F;
        this.head.yRot = netHeadYaw * rad;
        this.head.xRot = headPitch * rad;
        this.head.zRot = Mth.sin(ageInTicks * 0.03F) * 0.06F; // leicht schiefer Kopf

        float swing = Mth.cos(limbSwing * 0.5F) * limbSwingAmount;
        this.rightLeg.xRot = swing * 1.2F;
        this.leftLeg.xRot = -swing * 1.2F;

        float sway = Mth.sin(ageInTicks * 0.05F) * 0.04F;
        this.rightArm.xRot = -swing * 0.6F + sway;
        this.leftArm.xRot = swing * 0.6F - sway;
        this.rightArm.zRot = 0.05F + Mth.cos(ageInTicks * 0.07F) * 0.03F;
        this.leftArm.zRot = -0.05F - Mth.cos(ageInTicks * 0.07F) * 0.03F;

        if (entity.isAggressive()) {
            this.rightArm.xRot = -1.4F + sway;
            this.leftArm.xRot = -1.4F - sway;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight,
                               int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
