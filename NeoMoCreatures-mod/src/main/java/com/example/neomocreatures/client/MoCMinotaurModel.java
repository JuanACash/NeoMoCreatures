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

/**
 * Minotaur model built from the reference renders (no original model exists).
 * UV sheet is 128x64 model units; the PNGs are 256x128 (2 texels per unit, same density as the Werewolf).
 * Legs use three segments (thigh, calf, shin) plus hoof so the knee folds like "/ ¬ / []".
 */
public class MoCMinotaurModel<T extends MoCMinotaurEntity> extends HierarchicalModel<T> {

    private static final float DEG_TO_RAD = (float) (Math.PI / 180.0D);
    private static final float LIMB_FREQUENCY = 0.6662F;
    private static final float THIGH_SWING = 0.6F;
    private static final float CALF_BEND = 0.5F;
    private static final float ARM_SWING = 0.7F;

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftThigh;
    private final ModelPart rightThigh;
    private final ModelPart leftCalf;
    private final ModelPart rightCalf;

    public MoCMinotaurModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.leftArm = this.body.getChild("left_arm");
        this.rightArm = this.body.getChild("right_arm");
        this.leftThigh = root.getChild("left_thigh");
        this.rightThigh = root.getChild("right_thigh");
        this.leftCalf = this.leftThigh.getChild("left_calf");
        this.rightCalf = this.rightThigh.getChild("right_calf");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(48, 20).addBox(-4.5F, -4F, -3.5F, 9F, 4F, 7F)
                        .texOffs(48, 0).addBox(-6.5F, -14F, -4.5F, 13F, 10F, 9F),
                PartPose.offsetAndRotation(0F, 9F, 0F, 0.12F, 0F, 0F));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(92, 0).addBox(-4F, -8F, -7F, 8F, 8F, 8F),
                PartPose.offsetAndRotation(0F, -13.5F, -3F, 0.18F, 0F, 0F));

        head.addOrReplaceChild("snout",
                CubeListBuilder.create()
                        .texOffs(40, 32).addBox(-2.5F, -3F, -12F, 5F, 4F, 5F),
                PartPose.ZERO);

        // Fur bulges on top of the head, where the horns grow out
        head.addOrReplaceChild("left_tuft",
                CubeListBuilder.create()
                        .texOffs(92, 32).addBox(1F, -11F, -6F, 3F, 3F, 5F),
                PartPose.ZERO);

        head.addOrReplaceChild("right_tuft",
                CubeListBuilder.create()
                        .texOffs(92, 32).addBox(-4F, -11F, -6F, 3F, 3F, 5F),
                PartPose.ZERO);

        // Horn: thick flat piece going sideways, then the horn rising at its end
        head.addOrReplaceChild("left_horn",
                CubeListBuilder.create()
                        .texOffs(44, 42).addBox(4F, -10F, -6F, 4F, 2F, 5F)
                        .texOffs(62, 42).addBox(6F, -15F, -4.5F, 2F, 5F, 2F),
                PartPose.ZERO);

        head.addOrReplaceChild("right_horn",
                CubeListBuilder.create()
                        .texOffs(70, 42).addBox(-8F, -10F, -6F, 4F, 2F, 5F)
                        .texOffs(88, 42).addBox(-8F, -15F, -4.5F, 2F, 5F, 2F),
                PartPose.ZERO);

        PartDefinition leftArm = body.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3F, 0F, -3F, 6F, 14F, 6F),
                PartPose.offsetAndRotation(9.7F, -14F, 0F, 0F, 0F, -0.09F));

        leftArm.addOrReplaceChild("left_hand",
                CubeListBuilder.create()
                        .texOffs(80, 20).addBox(-3F, 0F, -3F, 6F, 4F, 6F),
                PartPose.offset(0F, 14F, 0F));

        PartDefinition rightArm = body.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(24, 0).addBox(-3F, 0F, -3F, 6F, 14F, 6F),
                PartPose.offsetAndRotation(-9.7F, -14F, 0F, 0F, 0F, 0.09F));

        rightArm.addOrReplaceChild("right_hand",
                CubeListBuilder.create()
                        .texOffs(104, 20).addBox(-3F, 0F, -3F, 6F, 4F, 6F),
                PartPose.offset(0F, 14F, 0F));

        PartDefinition leftThigh = root.addOrReplaceChild("left_thigh",
                CubeListBuilder.create()
                        .texOffs(0, 20).addBox(-3F, 0F, -3F, 6F, 6F, 6F),
                PartPose.offsetAndRotation(3.2F, 8.7F, 1.5F, -0.75F, 0F, 0F));

        PartDefinition leftCalf = leftThigh.addOrReplaceChild("left_calf",
                CubeListBuilder.create()
                        .texOffs(0, 32).addBox(-2.5F, 0F, -2.5F, 5F, 5F, 5F),
                PartPose.offsetAndRotation(0F, 6F, 0F, 1.35F, 0F, 0F));

        PartDefinition leftShin = leftCalf.addOrReplaceChild("left_shin",
                CubeListBuilder.create()
                        .texOffs(60, 32).addBox(-2F, 0F, -2F, 4F, 5F, 4F),
                PartPose.offsetAndRotation(0F, 5F, 0F, -0.9F, 0F, 0F));

        leftShin.addOrReplaceChild("left_hoof",
                CubeListBuilder.create()
                        .texOffs(0, 42).addBox(-2.5F, 0F, -3.5F, 5F, 2F, 6F),
                PartPose.offsetAndRotation(0F, 5F, 0F, 0.3F, 0F, 0F));

        PartDefinition rightThigh = root.addOrReplaceChild("right_thigh",
                CubeListBuilder.create()
                        .texOffs(24, 20).addBox(-3F, 0F, -3F, 6F, 6F, 6F),
                PartPose.offsetAndRotation(-3.2F, 8.7F, 1.5F, -0.75F, 0F, 0F));

        PartDefinition rightCalf = rightThigh.addOrReplaceChild("right_calf",
                CubeListBuilder.create()
                        .texOffs(20, 32).addBox(-2.5F, 0F, -2.5F, 5F, 5F, 5F),
                PartPose.offsetAndRotation(0F, 6F, 0F, 1.35F, 0F, 0F));

        PartDefinition rightShin = rightCalf.addOrReplaceChild("right_shin",
                CubeListBuilder.create()
                        .texOffs(76, 32).addBox(-2F, 0F, -2F, 4F, 5F, 4F),
                PartPose.offsetAndRotation(0F, 5F, 0F, -0.9F, 0F, 0F));

        rightShin.addOrReplaceChild("right_hoof",
                CubeListBuilder.create()
                        .texOffs(22, 42).addBox(-2.5F, 0F, -3.5F, 5F, 2F, 6F),
                PartPose.offsetAndRotation(0F, 5F, 0F, 0.3F, 0F, 0F));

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
        this.rightThigh.xRot += swing * THIGH_SWING;
        this.leftThigh.xRot -= swing * THIGH_SWING;
        this.rightCalf.xRot += Math.max(0.0F, -swing) * CALF_BEND;
        this.leftCalf.xRot += Math.max(0.0F, swing) * CALF_BEND;
        this.leftArm.xRot += swing * ARM_SWING;
        this.rightArm.xRot -= swing * ARM_SWING;

        // Idle breathing: slight arm sway and chest bob
        float breath = Mth.cos(ageInTicks * 0.09F) * 0.02F + 0.02F;
        this.leftArm.zRot -= breath;
        this.rightArm.zRot += breath;
        this.body.xRot += Mth.sin(ageInTicks * 0.067F) * 0.01F;
    }
}