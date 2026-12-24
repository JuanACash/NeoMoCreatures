package com.example.neomocreatures.client;

import com.example.neomocreatures.entity.meerkat.MeerkatPose;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

/**
 * Meerkat with two meshes, on all fours and standing upright; only one is visible at a time.
 * UV sheet is 64x64 model units and the PNG is 128x128 (2 texels per unit).
 */
public class MoCMeerkatModel<T extends Mob & MeerkatPose> extends HierarchicalModel<T> {

    private static final float LIMB_FREQUENCY = 0.6662F;
    private static final float LEG_SWING = 1.0F;
    private static final float TAIL_SPEED = 0.1F;
    private static final float TAIL_SWAY = 0.15F;

    private final ModelPart root;
    private final ModelPart quadruped;
    private final ModelPart upright;
    private final ModelPart head;
    private final ModelPart standingHead;
    private final ModelPart tail;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightHindLeg;
    private final ModelPart leftHindLeg;

    public MoCMeerkatModel(ModelPart root) {
        this.root = root;
        this.quadruped = root.getChild("quadruped");
        this.upright = root.getChild("upright");
        this.head = this.quadruped.getChild("head");
        this.standingHead = this.upright.getChild("head");
        this.tail = this.quadruped.getChild("tail");
        this.rightFrontLeg = this.quadruped.getChild("right_front_leg");
        this.leftFrontLeg = this.quadruped.getChild("left_front_leg");
        this.rightHindLeg = this.quadruped.getChild("right_hind_leg");
        this.leftHindLeg = this.quadruped.getChild("left_hind_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition quadruped = root.addOrReplaceChild("quadruped", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        quadruped.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.0F, -2.0F, -4.0F, 4.0F, 4.0F, 9.0F)
                .texOffs(26, 0).addBox(-1.5F, -3.0F, -5.5F, 3.0F, 3.0F, 2.5F),
                PartPose.offset(0.0F, 18.0F, 0.0F));
        quadruped.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(37, 0).addBox(-2.0F, -3.5F, -3.5F, 4.0F, 4.0F, 4.0F)
                .texOffs(53, 0).addBox(-1.0F, -1.5F, -5.5F, 2.0F, 1.5F, 2.0F)
                .texOffs(61, 0).addBox(2.0F, -3.0F, -1.5F, 0.5F, 1.0F, 1.0F)
                .texOffs(61, 0).addBox(-2.5F, -3.0F, -1.5F, 0.5F, 1.0F, 1.0F),
                PartPose.offset(0.0F, 16.5F, -4.5F));
        quadruped.addOrReplaceChild("right_front_leg", CubeListBuilder.create()
                .texOffs(0, 13).addBox(-0.75F, 0.0F, -0.75F, 1.5F, 4.0F, 1.5F)
                .texOffs(6, 13).addBox(-0.75F, 4.0F, -1.25F, 1.5F, 0.5F, 2.0F),
                PartPose.offset(-1.25F, 19.5F, -2.75F));
        quadruped.addOrReplaceChild("left_front_leg", CubeListBuilder.create()
                .texOffs(0, 13).addBox(-0.75F, 0.0F, -0.75F, 1.5F, 4.0F, 1.5F)
                .texOffs(6, 13).addBox(-0.75F, 4.0F, -1.25F, 1.5F, 0.5F, 2.0F),
                PartPose.offset(1.25F, 19.5F, -2.75F));
        quadruped.addOrReplaceChild("right_hind_leg", CubeListBuilder.create()
                .texOffs(0, 13).addBox(-0.75F, 0.0F, -0.75F, 1.5F, 4.0F, 1.5F)
                .texOffs(6, 13).addBox(-0.75F, 4.0F, -1.25F, 1.5F, 0.5F, 2.0F),
                PartPose.offset(-1.25F, 19.5F, 3.75F));
        quadruped.addOrReplaceChild("left_hind_leg", CubeListBuilder.create()
                .texOffs(0, 13).addBox(-0.75F, 0.0F, -0.75F, 1.5F, 4.0F, 1.5F)
                .texOffs(6, 13).addBox(-0.75F, 4.0F, -1.25F, 1.5F, 0.5F, 2.0F),
                PartPose.offset(1.25F, 19.5F, 3.75F));
        PartDefinition tail = quadruped.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(13, 13).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 4.5F),
                PartPose.offsetAndRotation(0.0F, 17.0F, 5.0F, -0.35F, 0.0F, 0.0F));
        tail.addOrReplaceChild("tail_end", CubeListBuilder.create()
                .texOffs(24, 13).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 4.0F)
                .texOffs(34, 13).addBox(-0.5F, -0.5F, 4.0F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 4.5F, 0.35F, 0.0F, 0.0F));
        PartDefinition upright = root.addOrReplaceChild("upright", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        upright.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(40, 13).addBox(-2.0F, -9.0F, -1.5F, 4.0F, 9.0F, 3.5F)
                .texOffs(0, 26).addBox(-1.5F, -10.0F, -1.0F, 3.0F, 1.0F, 2.5F),
                PartPose.offset(0.0F, 21.0F, 0.0F));
        upright.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(11, 26).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(27, 26).addBox(-1.0F, -2.0F, -4.0F, 2.0F, 1.5F, 2.0F)
                .texOffs(61, 0).addBox(2.0F, -3.5F, 0.0F, 0.5F, 1.0F, 1.0F)
                .texOffs(61, 0).addBox(-2.5F, -3.5F, 0.0F, 0.5F, 1.0F, 1.0F),
                PartPose.offset(0.0F, 11.5F, 0.0F));
        upright.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(35, 26).addBox(-0.5F, 0.0F, -1.0F, 1.0F, 3.0F, 1.5F)
                .texOffs(40, 26).addBox(-0.5F, 2.0F, -3.0F, 1.0F, 1.0F, 2.0F)
                .texOffs(46, 26).addBox(-0.5F, 3.0F, -3.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offset(-2.5F, 13.5F, -0.5F));
        upright.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(35, 26).addBox(-0.5F, 0.0F, -1.0F, 1.0F, 3.0F, 1.5F)
                .texOffs(40, 26).addBox(-0.5F, 2.0F, -3.0F, 1.0F, 1.0F, 2.0F)
                .texOffs(46, 26).addBox(-0.5F, 3.0F, -3.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offset(2.5F, 13.5F, -0.5F));
        upright.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(50, 26).addBox(-0.75F, -0.5F, -1.5F, 1.5F, 3.5F, 2.5F)
                .texOffs(0, 34).addBox(-0.75F, 3.0F, -3.0F, 1.5F, 1.0F, 4.0F),
                PartPose.offset(-1.75F, 20.0F, 0.5F));
        upright.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(50, 26).addBox(-0.75F, -0.5F, -1.5F, 1.5F, 3.5F, 2.5F)
                .texOffs(0, 34).addBox(-0.75F, 3.0F, -3.0F, 1.5F, 1.0F, 4.0F),
                PartPose.offset(1.75F, 20.0F, 0.5F));
        upright.addOrReplaceChild("stand_tail", CubeListBuilder.create()
                .texOffs(11, 34).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 4.0F, 1.0F)
                .texOffs(15, 34).addBox(-0.5F, 1.0F, 0.5F, 1.0F, 1.0F, 6.0F)
                .texOffs(34, 13).addBox(-0.5F, 1.0F, 6.5F, 1.0F, 1.0F, 2.0F),
                PartPose.offset(0.0F, 22.0F, 2.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.quadruped.visible = !entity.isStanding();
        this.upright.visible = entity.isStanding();

        float yaw = netHeadYaw * Mth.DEG_TO_RAD;
        float pitch = headPitch * Mth.DEG_TO_RAD;
        this.head.yRot = yaw;
        this.head.xRot = pitch;
        this.standingHead.yRot = yaw;
        this.standingHead.xRot = pitch;

        float swing = Mth.cos(limbSwing * LIMB_FREQUENCY) * LEG_SWING * limbSwingAmount;
        this.rightFrontLeg.xRot = swing;
        this.leftFrontLeg.xRot = -swing;
        this.rightHindLeg.xRot = -swing;
        this.leftHindLeg.xRot = swing;

        this.tail.yRot = Mth.sin(ageInTicks * TAIL_SPEED) * TAIL_SWAY;
    }
}