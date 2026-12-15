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
    private static final String BABY_ON_BACK = "baby_on_back";
    private static final String BABY_HEAD = "baby_head";
    // Head turn of the carried baby: positive looks to the adult's right side.
    private static final float CARRIED_BABY_HEAD_YAW = 1.0F;
    // The carried pose is tilted like the adult's back; its bottom centre sits on the entity origin (model y = 24).
    private static final float CARRIED_TILT_X = -0.48F;
    private static final float CARRIED_PIVOT_Y = 20.9F;
    private static final float CARRIED_PIVOT_Z = 1.6F;
    // Arms point forward, clinging to the adult's shoulders.
    private static final String[] SIDES = {"right", "left"};
    // Limbs of the carried baby spread sideways so hands and feet show past the adult's flanks.
    private static final float CARRIED_ARM_SPREAD = 1.2F;
    private static final float CARRIED_ARM_FORWARD_LEAN = -0.5F;
    private static final String BABY_MOUTH = "baby_mouth";
    private static final String BABY_NOSE = "baby_nose";
    // Baby snout pivots in head space: both stay inside the face height (the head spans -4 to 4).
    private static final float BABY_MOUTH_Y = 0.5F;
    private static final float BABY_NOSE_Y = -0.5F;
    private static final float CARRIED_LEG_SPREAD = 1.2F;
    private static final float BABY_HEAD_SCALE = 1.3F;
    private static final String CHEST_LOWER = "chest_lower";
    private static final String CHEST_UPPER = "chest_upper";
    // Same chest texture as the wyvern: modelled in texels (20x10x12) at twice the model
    // resolution, then scaled down, like the face parts. Both chests share one texture patch.
    private static final int CHEST_TEX_X = 0;
    private static final int CHEST_TEX_Y = 100;
    private static final float CHEST_SCALE = 0.4F;
    // Both chests lie on the back of the body box (local y = -3.5): one near the shoulders, one near the hips.
    private static final float BODY_BACK_Y = -3.5F;
    private static final float CHEST_HEIGHT = 10F * CHEST_SCALE;
    private static final float CHEST_SINK = 0.2F;
    private static final float CHEST_UPPER_Z = -2.0F;
    private static final float CHEST_LOWER_Z = 3.6F;

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart babyOnBack;
    private final ModelPart muzzle;
    private final ModelPart babyMouth;
    private final ModelPart babyNose;
    private final ModelPart browRight;
    private final ModelPart browLeft;
    private final Limb armRight;
    private final Limb armLeft;
    private final Limb legRight;
    private final Limb legLeft;
    private final ModelPart[] standingParts;
    private final ChimpanzeeSitPose sitPose;
    private final ChimpanzeeClingPose clingPose;
    private final ModelPart chestLower;
    private final ModelPart chestUpper;

    /** Three chained joints of one limb: upper segment, lower segment and the flat end (hand or foot). */
    record Limb(ModelPart upper, ModelPart lower, ModelPart end) { }

    public MoCChimpanzeeModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        scaleFaceParts(this.head);
        this.muzzle = this.head.getChild("muzzle");
        this.babyMouth = this.head.getChild(BABY_MOUTH);
        this.babyNose = this.head.getChild(BABY_NOSE);
        ModelPart face = this.head.getChild("face");
        this.browRight = face.getChild("brow_right");
        this.browLeft = face.getChild("brow_left");
        this.babyOnBack = root.getChild(BABY_ON_BACK);
        this.standingParts = new ModelPart[] {
                root.getChild("body"), this.head,
                root.getChild("arm_right"), root.getChild("arm_left"),
                root.getChild("thigh_right"), root.getChild("thigh_left")
        };
        scaleFaceParts(this.babyOnBack.getChild(BABY_HEAD));
        // The carried baby has flat brows too: they are only a colour change in the texture.
        ModelPart babyFace = this.babyOnBack.getChild(BABY_HEAD).getChild("face");
        babyFace.getChild("brow_right").visible = false;
        babyFace.getChild("brow_left").visible = false;
        // The carried baby uses the small closed snout instead of the adult muzzle.
        ModelPart babyHead = this.babyOnBack.getChild(BABY_HEAD);
        babyHead.getChild("muzzle").visible = false;
        scaleCarriedLimbEnds(this.babyOnBack);
        this.armRight = armOf(root, "right");
        this.armLeft = armOf(root, "left");
        this.legRight = legOf(root, "right");
        this.legLeft = legOf(root, "left");
        ModelPart bodyPart = root.getChild("body");
        this.chestLower = bodyPart.getChild(CHEST_LOWER);
        this.chestUpper = bodyPart.getChild(CHEST_UPPER);
        setUniformScale(this.chestLower, CHEST_SCALE);
        setUniformScale(this.chestUpper, CHEST_SCALE);
        this.sitPose = new ChimpanzeeSitPose(root.getChild("body"), this.head,
                this.armRight, this.armLeft, this.legRight, this.legLeft);
        this.clingPose = new ChimpanzeeClingPose(root.getChild("body"), this.head,
                this.armRight, this.armLeft, this.legRight, this.legLeft);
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

    private static void setUniformScale(ModelPart part, float scale) {
        part.xScale = scale;
        part.yScale = scale;
        part.zScale = scale;
    }

    /** Scales the face and muzzle of a head modelled with the shared head layout. */
    private static void scaleFaceParts(ModelPart head) {
        ModelPart face = head.getChild("face");
        face.xScale = FACE_SCALE * 0.99F; // slightly narrower than the head to avoid z-fighting on the sides
        face.yScale = FACE_SCALE;
        face.zScale = FACE_SCALE;
        scaleToTexels(head.getChild("muzzle"));
        scaleToTexels(head.getChild(BABY_MOUTH));
        scaleToTexels(head.getChild(BABY_NOSE));
    }

    /** Babies have flat brows and a small closed snout instead of the adult muzzle and jaw. */
    private void applyBabyFace(boolean baby) {
        this.browRight.visible = !baby;
        this.browLeft.visible = !baby;
        this.muzzle.visible = !baby;
        this.babyMouth.visible = baby;
        this.babyNose.visible = baby;
    }

    /** Hands and feet of the carried baby are modelled in texels, so they need the same rescale as the adult's. */
    private static void scaleCarriedLimbEnds(ModelPart baby) {
        for (String side : SIDES) {
            scaleToTexels(baby.getChild("baby_arm_" + side).getChild("baby_hand_" + side));
            scaleToTexels(baby.getChild("baby_leg_" + side).getChild("baby_foot_" + side));
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        addBody(root);
        addHead(root, "head", PartPose.offset(0F, 3F, -5F));
        addArm(root, "right", -1);
        addArm(root, "left", 1);
        addLeg(root, "right", -1);
        addLeg(root, "left", 1);
        addBabyOnBack(root);

        return LayerDefinition.create(mesh, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }

    private static void addBody(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -3.5F, -8F, 9, 7, 16),
                PartPose.offsetAndRotation(0F, 11.3F, 1.7F, -0.48F, 0F, 0F));
        body.addOrReplaceChild("neck",
                CubeListBuilder.create().texOffs(0, 23).addBox(-3.5F, -4F, -11F, 7, 6, 5),
                PartPose.ZERO);
        addChests(body);
    }

    /** One storage chest per flank, as children of the body so they follow its slope and the sitting pose. */
    /** Two chests on the back, one behind the other, as children of the body so they follow its slope and the sitting pose. */
    private static void addChests(PartDefinition body) {
        float chestY = BODY_BACK_Y - CHEST_HEIGHT / 2F + CHEST_SINK;
        body.addOrReplaceChild(CHEST_LOWER, chestCube(), PartPose.offset(0F, chestY, CHEST_LOWER_Z));
        body.addOrReplaceChild(CHEST_UPPER, chestCube(), PartPose.offset(0F, chestY, CHEST_UPPER_Z));
    }

    private static CubeListBuilder chestCube() {
        return CubeListBuilder.create().texOffs(CHEST_TEX_X, CHEST_TEX_Y).addBox(-10F, -5F, -6F, 20, 10, 12);
    }

    private static void addHead(PartDefinition parent, String name, PartPose pose) {
        PartDefinition head = parent.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(50, 0).addBox(-4F, -4F, -4F, 8, 8, 8),
                pose);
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
        addBabySnout(head);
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

    /**
     * Baby snout: one closed mouth piece (upper lip, lower lip and chin) with a thinner nose above it,
     * all inside the face height.
     * Modelled in texels, so the constructor rescales them with FACE_SCALE.
     */
    private static void addBabySnout(PartDefinition head) {
        head.addOrReplaceChild(BABY_MOUTH,
                CubeListBuilder.create().texOffs(24, 34).addBox(-4F, 0F, -4F, 8, 6, 4),
                PartPose.offset(0F, BABY_MOUTH_Y, -4F));
        head.addOrReplaceChild(BABY_NOSE,
                CubeListBuilder.create().texOffs(24, 46).addBox(-3F, 0F, -2F, 6, 2, 2),
                PartPose.offset(0F, BABY_NOSE_Y, -4F));
    }

    /** Pose of a baby carried on an adult's back; it replaces the standing parts while the baby is a passenger. */
    private static void addBabyOnBack(PartDefinition root) {
        PartDefinition baby = root.addOrReplaceChild(BABY_ON_BACK, CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, CARRIED_PIVOT_Y, CARRIED_PIVOT_Z, CARRIED_TILT_X, 0F, 0F));
        baby.addOrReplaceChild("baby_torso",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -3.5F, -8F, 9, 7, 16),
                PartPose.ZERO);
        addHead(baby, BABY_HEAD, PartPose.offsetAndRotation(0F, -6F, -9F, 0F, CARRIED_BABY_HEAD_YAW, 0F));
        addBabyArm(baby, "right", -1);
        addBabyArm(baby, "left", 1);
        addBabyLeg(baby, "right", -1);
        addBabyLeg(baby, "left", 1);
    }

    private static void addBabyArm(PartDefinition baby, String side, int sign) {
        PartDefinition arm = baby.addOrReplaceChild("baby_arm_" + side,
                CubeListBuilder.create().texOffs(82, 0).addBox(-3F, 0F, -3F, 6, 7, 6),
                PartPose.offsetAndRotation(sign * 6F, 1F, -5.5F,
                        CARRIED_ARM_FORWARD_LEAN, 0F, -sign * CARRIED_ARM_SPREAD));
        // Hand pad modelled in texels, like the adult one (rescaled in the constructor).
        arm.addOrReplaceChild("baby_hand_" + side,
                CubeListBuilder.create().texOffs(0, 64).addBox(-4F, 0F, -5F, 8, 4, 10),
                PartPose.offset(0F, 7F, 0F));
    }

    private static void addBabyLeg(PartDefinition baby, String side, int sign) {
        PartDefinition leg = baby.addOrReplaceChild("baby_leg_" + side,
                CubeListBuilder.create().texOffs(24, 23).addBox(-2.5F, 0F, -2.5F, 5, 5, 5),
                PartPose.offsetAndRotation(sign * 6F, 1F, 5F, 0.3F, 0F, -sign * CARRIED_LEG_SPREAD));
        // Foot pad modelled in texels, like the adult one (rescaled in the constructor).
        leg.addOrReplaceChild("baby_foot_" + side,
                CubeListBuilder.create().texOffs(0, 80).addBox(-4F, 0F, -6F, 8, 4, 12),
                PartPose.offset(0F, 5F, 0F));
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
        boolean carried = entity.isCarried();
        for (ModelPart part : this.standingParts) {
            part.visible = !carried;
        }
        this.babyOnBack.visible = carried;
        if (carried) {
            return;
        }
        this.chestLower.visible = entity.getChestCount() >= 1;
        this.chestUpper.visible = entity.getChestCount() >= 2;
        applyBabyFace(entity.isBaby());
        setUniformScale(this.head, entity.isBaby() ? BABY_HEAD_SCALE : 1F);

        // Every tick starts from the standing placement, so leaving the sitting pose needs no cleanup.
        boolean clinging = entity.isOnPlayerBack();
        boolean sitting = entity.isInSittingPose() && !clinging;
        this.sitPose.restoreStanding();
        if (clinging) {
            this.clingPose.apply();
        } else if (sitting) {
            this.sitPose.apply();
        }

        // On a player's back the head stays straight ahead of the body.
        this.head.yRot = clinging ? 0.0F : netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot = clinging ? 0.0F : headPitch * Mth.DEG_TO_RAD;
        if (sitting || clinging) {
            return;
        }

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