package com.example.neomocreatures.client;

import com.example.neomocreatures.entity.chimpanzee.MoCChimpanzeeEntity;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Chimpanzee model rebuilt from the only surviving reference (a render of the
 * unreleased original). Proportions were fitted against that render: sloped
 * back, long thick arms, shorter bent hind legs, two separate angled brows,
 * a wide muzzle with a separate jaw, tilted ears, and hands/feet with fingers.
 * Wrists and ankles are counter-rotated every tick so hands and feet stay flat.
 */
public class MoCChimpanzeeModel extends HierarchicalModel<MoCChimpanzeeEntity> {

    private static final int TEXTURE_WIDTH = 128;
    private static final int TEXTURE_HEIGHT = 128;

    private static final float LIMB_SWING_SPEED = 0.6662F;
    private static final float ARM_SWING_AMPLITUDE = 0.7F;
    private static final float LEG_SWING_AMPLITUDE = 0.8F;
    private static final float SHIN_BEND_ON_SWING = 0.6F;

    private static final float ARM_REST_X = 0.15F;
    private static final float FOREARM_REST_X = -0.2F;
    private static final float THIGH_REST_X = -0.6F;
    private static final float SHIN_REST_X = 1F;
    // The face detail is painted at twice the model resolution: 1 texel = 0.5 model units.
    private static final float FACE_SCALE = 0.5F;
    // Slight downward tilt of the lower muzzle piece so the mouth looks a little open.
    private static final float JAW_OPEN_X_ROT = 0.08F;
    // Moves the hand backwards (+Z) relative to the arm so it does not reach forward.
    private static final float HAND_BACK_OFFSET = 1.5F;

    private final ModelPart root;
    private final ModelPart head;
    private final Limb armRight;
    private final Limb armLeft;
    private final Limb legRight;
    private final Limb legLeft;

    /** Three chained joints of one limb: upper segment, lower segment and the flat end (hand or foot). */
    private record Limb(ModelPart upper, ModelPart lower, ModelPart end) { }

    public MoCChimpanzeeModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        ModelPart face = this.head.getChild("face");
        face.xScale = FACE_SCALE * 0.99F; // slightly narrower than the head to avoid z-fighting on the sides
        face.yScale = FACE_SCALE;
        face.zScale = FACE_SCALE;
        ModelPart muzzle = this.head.getChild("muzzle");
        muzzle.xScale = FACE_SCALE;
        muzzle.yScale = FACE_SCALE;
        muzzle.zScale = FACE_SCALE;
        this.armRight = armOf(root, "right");
        this.armLeft = armOf(root, "left");
        this.legRight = legOf(root, "right");
        this.legLeft = legOf(root, "left");
    }

    private static Limb armOf(ModelPart root, String side) {
        ModelPart upper = root.getChild("arm_" + side);
        ModelPart lower = upper.getChild("forearm_" + side);
        ModelPart wrist = lower.getChild("wrist_" + side);
        scaleToTexels(wrist.getChild("hand_" + side));
        return new Limb(upper, lower, wrist);
    }

    private static Limb legOf(ModelPart root, String side) {
        ModelPart upper = root.getChild("thigh_" + side);
        ModelPart lower = upper.getChild("shin_" + side);
        ModelPart foot = lower.getChild("foot_" + side);
        scaleToTexels(foot);
        return new Limb(upper, lower, foot);
    }

    /** Scales a part modelled in texels (twice the model resolution) back to model units. */
    private static void scaleToTexels(ModelPart part) {
        part.xScale = FACE_SCALE;
        part.yScale = FACE_SCALE;
        part.zScale = FACE_SCALE;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        addBody(root);
        addHead(root);
        addArm(root, "right", -1);
        addArm(root, "left", 1);
        addLeg(root, "right", -1);
        addLeg(root, "left", 1);

        return LayerDefinition.create(mesh, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }

    private static void addBody(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -3.5F, -8F, 9, 7, 16),
                PartPose.offsetAndRotation(0F, 11.3F, 1.7F, -0.48F, 0F, 0F));
        body.addOrReplaceChild("neck",
                CubeListBuilder.create().texOffs(0, 23).addBox(-3.5F, -4F, -11F, 7, 6, 5),
                PartPose.ZERO);
    }

    private static void addHead(PartDefinition root) {
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(50, 0).addBox(-4F, -4F, -4F, 8, 8, 8),
                PartPose.offset(0F, 3F, -5F));
        // The muzzle pivots at its top-back edge so it points slightly downwards; the jaw follows it.
        // Muzzle pieces are modelled in texels (scaled by FACE_SCALE in the constructor): 8x6x6 and 8x4x6.
        PartDefinition muzzle = head.addOrReplaceChild("muzzle",
                CubeListBuilder.create().texOffs(24, 34).addBox(-4F, 0F, -6F, 8, 6, 6),
                PartPose.offsetAndRotation(0F, 0F, -4F, 0.22F, 0F, 0F));
        // The jaw hinges at the back of the muzzle's lower edge, so tilting it opens the mouth slightly.
        muzzle.addOrReplaceChild("jaw",
                CubeListBuilder.create().texOffs(24, 46).addBox(-4F, 0F, -6F, 8, 4, 6),
                PartPose.offsetAndRotation(0F, 6F, 0F, JAW_OPEN_X_ROT, 0F, 0F));
        head.addOrReplaceChild("ear_right",
                CubeListBuilder.create().texOffs(60, 23).addBox(-1F, -2.5F, -2F, 1, 5, 4),
                PartPose.offsetAndRotation(-4F, -0.25F, 0.75F, 0F, -0.5F, -0.1F));
        head.addOrReplaceChild("ear_left",
                CubeListBuilder.create().texOffs(70, 23).addBox(0F, -2.5F, -2F, 1, 5, 4),
                PartPose.offsetAndRotation(4F, -0.25F, 0.75F, 0F, 0.5F, 0.1F));
        addFace(head);
    }

    /**
     * Upper face painted at twice the model resolution (16x8 texels over 8x4 units): two fur rows,
     * two brow rows and four eye rows. Only the brows are raised; the rest sits flush on the head.
     * The part is scaled by FACE_SCALE in the constructor, so every size below is in texels.
     */
    private static void addFace(PartDefinition head) {
        PartDefinition face = head.addOrReplaceChild("face", CubeListBuilder.create(),
                PartPose.offset(0F, -4F, -3.6F));
        face.addOrReplaceChild("face_plate",
                CubeListBuilder.create().texOffs(88, 34).addBox(-8F, 0F, -1F, 16, 16, 1),
                PartPose.ZERO);
        face.addOrReplaceChild("brow_right",
                CubeListBuilder.create().texOffs(68, 34).addBox(-7F, 2F, -3F, 6, 2, 2),
                PartPose.ZERO);
        face.addOrReplaceChild("brow_left",
                CubeListBuilder.create().texOffs(68, 38).addBox(1F, 2F, -3F, 6, 2, 2),
                PartPose.ZERO);
    }

    private static void addArm(PartDefinition root, String side, int sign) {
        PartDefinition arm = root.addOrReplaceChild("arm_" + side,
                CubeListBuilder.create().texOffs(82, 0).addBox(-3F, 0F, -3F, 6, 7, 6),
                PartPose.offsetAndRotation(sign * 5F, 6.3F, -4.2F, ARM_REST_X, 0F, 0F));
        PartDefinition forearm = arm.addOrReplaceChild("forearm_" + side,
                CubeListBuilder.create().texOffs(106, 0).addBox(-2.5F, 0F, -2.5F, 5, 8, 5),
                PartPose.offsetAndRotation(0F, 6.5F, 0F, FOREARM_REST_X, 0F, 0F));
        // Joint only (no cube): it keeps the hand flat, but nothing is drawn at the end of the arm.
        PartDefinition wrist = forearm.addOrReplaceChild("wrist_" + side,
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 7.5F, 0F, 0.05F, 0F, 0F));
        // A single flat pad: finger and nail detail is painted on the texture instead of modelled.
        wrist.addOrReplaceChild("hand_" + side,
                CubeListBuilder.create().texOffs(0, 64).addBox(-4F, 0F, -5F, 8, 4, 10),
                PartPose.offset(0F, 0.8F, HAND_BACK_OFFSET));
    }

    private static void addLeg(PartDefinition root, String side, int sign) {
        PartDefinition thigh = root.addOrReplaceChild("thigh_" + side,
                CubeListBuilder.create().texOffs(24, 23).addBox(-2.5F, 0F, -2.5F, 5, 5, 5),
                PartPose.offsetAndRotation(sign * 5F, 13.1F, 8.3F, THIGH_REST_X, 0F, 0F));
        PartDefinition shin = thigh.addOrReplaceChild("shin_" + side,
                CubeListBuilder.create().texOffs(44, 23).addBox(-2F, 0F, -2F, 4, 6, 4),
                PartPose.offsetAndRotation(0F, 4.5F, 0F, SHIN_REST_X, 0F, 0F));
        // Foot as wide as the leg, twice as tall and long towards the front. The pivot is raised 2.2 so the sole
        // stays at the same height as before.
        shin.addOrReplaceChild("foot_" + side,
                CubeListBuilder.create().texOffs(0, 80).addBox(-4F, 0F, -10F, 8, 4, 12),
                PartPose.offsetAndRotation(0F, 5.6F, 0F, -0.4F, 0F, 0F));
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(MoCChimpanzeeEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD;

        // Diagonal gait: right arm moves together with the left leg, and vice versa.
        float swing = limbSwing * LIMB_SWING_SPEED;
        float phaseA = Mth.cos(swing) * limbSwingAmount;
        float phaseB = Mth.cos(swing + Mth.PI) * limbSwingAmount;

        poseArm(this.armRight, phaseA);
        poseArm(this.armLeft, phaseB);
        poseLeg(this.legLeft, phaseA);
        poseLeg(this.legRight, phaseB);
    }

    private static void poseArm(Limb arm, float phase) {
        arm.upper().xRot = ARM_REST_X + phase * ARM_SWING_AMPLITUDE;
        arm.lower().xRot = FOREARM_REST_X;
        arm.end().xRot = -(arm.upper().xRot + arm.lower().xRot); // keeps the hand flat on the ground
    }

    private static void poseLeg(Limb leg, float phase) {
        leg.upper().xRot = THIGH_REST_X + phase * LEG_SWING_AMPLITUDE;
        leg.lower().xRot = SHIN_REST_X + Math.max(0F, -phase) * SHIN_BEND_ON_SWING;
        leg.end().xRot = -(leg.upper().xRot + leg.lower().xRot); // keeps the foot flat on the ground
    }
}