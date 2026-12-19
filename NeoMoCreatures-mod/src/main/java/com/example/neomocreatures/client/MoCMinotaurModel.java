package com.example.neomocreatures.client;

import com.example.neomocreatures.entity.minotaur.MoCMinotaurEntity;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** Minotaur model, built from the reference renders (no original model exists). Texture sheet is 128x64. */
public class MoCMinotaurModel<T extends MoCMinotaurEntity> extends HierarchicalModel<T> {

    private static final float DEG_TO_RAD = (float) (Math.PI / 180.0D);
    private static final float LIMB_FREQUENCY = 0.6662F;
    private static final float LEG_SWING = 0.9F;
    private static final float ARM_SWING = 0.7F;
    private static final float KNEE_BEND = 0.6F;

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftThigh;
    private final ModelPart rightThigh;
    private final ModelPart leftShin;
    private final ModelPart rightShin;

    public MoCMinotaurModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.leftArm = this.body.getChild("left_arm");
        this.rightArm = this.body.getChild("right_arm");
        this.leftThigh = root.getChild("left_thigh");
        this.rightThigh = root.getChild("right_thigh");
        this.leftShin = this.leftThigh.getChild("left_shin");
        this.rightShin = this.rightThigh.getChild("right_shin");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(20, 17).addBox(-4F, -3F, -3F, 8F, 3F, 6F)
                        .texOffs(40, 0).addBox(-5.5F, -11F, -4F, 11F, 8F, 8F),
                PartPose.offsetAndRotation(0F, 10F, 0F, 0.12F, 0F, 0F));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(78, 0).addBox(-3.5F, -7F, -6F, 7F, 7F, 7F),
                PartPose.offsetAndRotation(0F, -10.5F, -2.5F, 0.18F, 0F, 0F));

        head.addOrReplaceChild("snout",
                CubeListBuilder.create()
                        .texOffs(112, 17).addBox(-2F, -3F, -9F, 4F, 4F, 3F),
                PartPose.ZERO);

        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create()
                        .texOffs(52, 29).addBox(1F, -9F, -4F, 2F, 2F, 2F),
                PartPose.ZERO);

        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create()
                        .texOffs(52, 29).addBox(-3F, -9F, -4F, 2F, 2F, 2F),
                PartPose.ZERO);

        head.addOrReplaceChild("left_horn",
                CubeListBuilder.create()
                        .texOffs(60, 29).addBox(1.5F, -9F, -4F, 5F, 2F, 2F)
                        .texOffs(36, 29).addBox(4.5F, -13F, -4F, 2F, 4F, 2F),
                PartPose.ZERO);

        head.addOrReplaceChild("right_horn",
                CubeListBuilder.create()
                        .texOffs(74, 29).addBox(-6.5F, -9F, -4F, 5F, 2F, 2F)
                        .texOffs(44, 29).addBox(-6.5F, -13F, -4F, 2F, 4F, 2F),
                PartPose.ZERO);

        PartDefinition leftArm = body.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.5F, 0F, -2.5F, 5F, 12F, 5F),
                PartPose.offsetAndRotation(8.3F, -11F, 0F, 0F, 0F, -0.09F));

        leftArm.addOrReplaceChild("left_hand",
                CubeListBuilder.create()
                        .texOffs(72, 17).addBox(-2.5F, 0F, -2.5F, 5F, 3F, 5F),
                PartPose.offset(0F, 12F, 0F));

        PartDefinition rightArm = body.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(20, 0).addBox(-2.5F, 0F, -2.5F, 5F, 12F, 5F),
                PartPose.offsetAndRotation(-8.3F, -11F, 0F, 0F, 0F, 0.09F));

        rightArm.addOrReplaceChild("right_hand",
                CubeListBuilder.create()
                        .texOffs(92, 17).addBox(-2.5F, 0F, -2.5F, 5F, 3F, 5F),
                PartPose.offset(0F, 12F, 0F));

        PartDefinition leftThigh = root.addOrReplaceChild("left_thigh",
                CubeListBuilder.create()
                        .texOffs(106, 0).addBox(-2.5F, 0F, -2.5F, 5F, 7F, 5F),
                PartPose.offsetAndRotation(2.5F, 10F, 0F, -0.35F, 0F, 0F));

        PartDefinition leftShin = leftThigh.addOrReplaceChild("left_shin",
                CubeListBuilder.create()
                        .texOffs(48, 17).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(0F, 7F, 0F, 0.7F, 0F, 0F));

        leftShin.addOrReplaceChild("left_hoof",
                CubeListBuilder.create()
                        .texOffs(0, 29).addBox(-2F, 0F, -3F, 4F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 6F, 0F, -0.35F, 0F, 0F));

        PartDefinition rightThigh = root.addOrReplaceChild("right_thigh",
                CubeListBuilder.create()
                        .texOffs(0, 17).addBox(-2.5F, 0F, -2.5F, 5F, 7F, 5F),
                PartPose.offsetAndRotation(-2.5F, 10F, 0F, -0.35F, 0F, 0F));

        PartDefinition rightShin = rightThigh.addOrReplaceChild("right_shin",
                CubeListBuilder.create()
                        .texOffs(60, 17).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(0F, 7F, 0F, 0.7F, 0F, 0F));

        rightShin.addOrReplaceChild("right_hoof",
                CubeListBuilder.create()
                        .texOffs(18, 29).addBox(-2F, 0F, -3F, 4F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 6F, 0F, -0.35F, 0F, 0F));

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        this.head.yRot += netHeadYaw * DEG_TO_RAD;
        this.head.xRot += headPitch * DEG_TO_RAD;

        float swing = Mth.cos(limbSwing * LIMB_FREQUENCY) * limbSwingAmount;
        this.rightThigh.xRot += swing * LEG_SWING;
        this.leftThigh.xRot -= swing * LEG_SWING;
        this.rightShin.xRot += Math.max(0.0F, -swing) * KNEE_BEND;
        this.leftShin.xRot += Math.max(0.0F, swing) * KNEE_BEND;
        this.leftArm.xRot += swing * ARM_SWING;
        this.rightArm.xRot -= swing * ARM_SWING;

        // Idle breathing: slight arm sway and chest bob
        float breath = Mth.cos(ageInTicks * 0.09F) * 0.02F + 0.02F;
        this.leftArm.zRot -= breath;
        this.rightArm.zRot += breath;
        this.body.xRot += Mth.sin(ageInTicks * 0.067F) * 0.01F;
    }
}