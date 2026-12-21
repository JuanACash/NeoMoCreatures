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
 * Minotaur model (bull-like, hunched), built from the reference image and the measurements given for
 * every body part. UV sheet is 128x128 model units; the PNGs are 256x256 (2 texels per unit, same
 * density as the Werewolf).
 * <p>
 * Legs are chained as thigh -> mid (knee) -> shin -> hoof so the leg forms a Z: the thigh slants forward, the short mid piece goes back almost horizontally, and the shin drops to the hoof.
 * The thigh sinks into the stomach, the mid piece sinks into the thigh and the hoof sinks into the
 * shin, so every joint looks connected.
 */
public class MoCMinotaurModel<T extends MoCMinotaurEntity> extends HierarchicalModel<T> {

    private static final float DEG_TO_RAD = (float) (Math.PI / 180.0D);
    private static final float LIMB_FREQUENCY = 0.6662F;
    private static final float THIGH_SWING = 0.6F;
    private static final float KNEE_BEND = 0.5F;
    private static final float ARM_SWING = 0.7F;

    /** Arm angle that points the arm straight forward, compensating the body's 0.3 forward lean. */
    private static final float SWIPE_ARM_ANGLE = -1.87F;
    private static final float SWIPE_STRIKE_PHASE =
            (float) MoCMinotaurEntity.SWIPE_STRIKE_TICK / MoCMinotaurEntity.SWIPE_DURATION_TICKS;

    /** Extra forward lean of the torso on all fours (added to the resting 0.3). */
    private static final float CHARGE_BODY_LEAN = 1.05F;
    /** Head pitch in world terms; around 1.1 to 1.3 points the horns forward like a charging bull. */
    private static final float CHARGE_HEAD_DOWN = 1.1F;

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftThigh;
    private final ModelPart rightThigh;
    private final ModelPart leftMid;
    private final ModelPart rightMid;
    private final ModelPart leftHoof;
    private final ModelPart rightHoof;

    public MoCMinotaurModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.leftArm = this.body.getChild("left_arm");
        this.rightArm = this.body.getChild("right_arm");
        this.leftThigh = root.getChild("left_thigh");
        this.rightThigh = root.getChild("right_thigh");
        this.leftMid = this.leftThigh.getChild("left_mid");
        this.rightMid = this.rightThigh.getChild("right_mid");
        this.leftHoof = this.leftMid.getChild("left_shin").getChild("left_hoof");
        this.rightHoof = this.rightMid.getChild("right_shin").getChild("right_hoof");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(76, 72).addBox(-7F, -9F, -6F, 14F, 10F, 12F)
                        .texOffs(0, 38).addBox(-12F, -25F, -10F, 24F, 16F, 18F),
                PartPose.offsetAndRotation(0F, -1.64F, 0F, 0.3F, 0F, 0F));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(32, 72).addBox(-6F, -14F, -8F, 12F, 15F, 10F),
                PartPose.offsetAndRotation(0F, -22F, -4F, -0.1F, 0F, 0F));

        PartDefinition snout = head.addOrReplaceChild("snout",
                CubeListBuilder.create()
                        .texOffs(0, 98).addBox(-4F, -10F, -15.5F, 8F, 8F, 8F),
                PartPose.ZERO);

        PartDefinition leftHorn = head.addOrReplaceChild("left_horn",
                CubeListBuilder.create()
                        .texOffs(88, 114).addBox(4F, -16F, -5F, 2F, 2F, 4F)
                        .texOffs(40, 114).addBox(4F, -13.5F, -5F, 8F, 3F, 4F)
                        .texOffs(64, 98).addBox(10F, -23.5F, -4F, 2F, 10F, 2F),
                PartPose.ZERO);

        PartDefinition leftArm = body.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5F, 0F, -5F, 10F, 28F, 10F),
                PartPose.offsetAndRotation(17F, -24F, -1F, -0.3F, 0F, -0.05F));

        PartDefinition leftThigh = root.addOrReplaceChild("left_thigh",
                CubeListBuilder.create()
                        .texOffs(84, 38).addBox(-4F, 0F, -4F, 8F, 18F, 8F),
                PartPose.offsetAndRotation(6F, -4.64F, 1F, -0.45F, 0F, 0F));

        // Mid piece starts at the back-bottom of the thigh and points backwards (visible step)
        PartDefinition leftMid = leftThigh.addOrReplaceChild("left_mid",
                CubeListBuilder.create()
                        .texOffs(80, 98).addBox(-2F, 0F, -2F, 4F, 6F, 4F),
                // Mid: glued to the back face of the thigh, flush with its bottom end, same rotation
                PartPose.offsetAndRotation(0F, 12F, 6F, 0F, 0F, 0F));

        // Shin hangs from the end of the mid piece, parallel to the thigh
        PartDefinition leftShin = leftMid.addOrReplaceChild("left_shin",
                CubeListBuilder.create()
                        .texOffs(32, 98).addBox(-2F, 0F, -2F, 4F, 12F, 4F),
                // Shin: glued to the back face of the mid, top aligned with the mid's top, same rotation
                PartPose.offsetAndRotation(0F, 0F, 4F, 0F, 0F, 0F));

        // Hoof rotation cancels the chain (-0.45 + 2.02 - 2.02 + 0.45 = 0) so it stays flat on the ground
        PartDefinition leftHoof = leftShin.addOrReplaceChild("left_hoof",
                CubeListBuilder.create()
                        .texOffs(96, 98).addBox(-3F, 0F, -4F, 6F, 4F, 6F),
                // Hoof: sunk into the bottom of the shin; counter-rotation keeps it flat on the ground
                PartPose.offsetAndRotation(0F, 10.5F, 0F, 0.45F, 0F, 0F));

        PartDefinition rightHorn = head.addOrReplaceChild("right_horn",
                CubeListBuilder.create()
                        .texOffs(100, 114).addBox(-6F, -16F, -5F, 2F, 2F, 4F)
                        .texOffs(64, 114).addBox(-12F, -13.5F, -5F, 8F, 3F, 4F)
                        .texOffs(72, 98).addBox(-12F, -23.5F, -4F, 2F, 10F, 2F),
                PartPose.ZERO);

        PartDefinition rightArm = body.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-5F, 0F, -5F, 10F, 28F, 10F),
                PartPose.offsetAndRotation(-17F, -24F, -1F, -0.3F, 0F, 0.05F));

        PartDefinition rightThigh = root.addOrReplaceChild("right_thigh",
                CubeListBuilder.create()
                        .texOffs(0, 72).addBox(-4F, 0F, -4F, 8F, 18F, 8F),
                PartPose.offsetAndRotation(-6F, -4.64F, 1F, -0.45F, 0F, 0F));

        PartDefinition rightMid = rightThigh.addOrReplaceChild("right_mid",
                CubeListBuilder.create()
                        .texOffs(0, 114).addBox(-2F, 0F, -2F, 4F, 6F, 4F),
                // Mid: glued to the back face of the thigh, flush with its bottom end, same rotation
                PartPose.offsetAndRotation(0F, 12F, 6F, 0F, 0F, 0F));

        PartDefinition rightShin = rightMid.addOrReplaceChild("right_shin",
                CubeListBuilder.create()
                        .texOffs(48, 98).addBox(-2F, 0F, -2F, 4F, 12F, 4F),
                // Shin: glued to the back face of the mid, top aligned with the mid's top, same rotation
                PartPose.offsetAndRotation(0F, 0F, 4F, 0F, 0F, 0F));

        PartDefinition rightHoof = rightShin.addOrReplaceChild("right_hoof",
                CubeListBuilder.create()
                        .texOffs(16, 114).addBox(-3F, 0F, -4F, 6F, 4F, 6F),
                // Hoof: sunk into the bottom of the shin; counter-rotation keeps it flat on the ground
                PartPose.offsetAndRotation(0F, 10.5F, 0F, 0.45F, 0F, 0F));

        return LayerDefinition.create(mesh, 128, 128);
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
        float rightThighSwing = swing * THIGH_SWING;
        float leftThighSwing = -swing * THIGH_SWING;
        float rightKnee = Math.max(0.0F, -swing) * KNEE_BEND;
        float leftKnee = Math.max(0.0F, swing) * KNEE_BEND;

        this.rightThigh.xRot += rightThighSwing;
        this.leftThigh.xRot += leftThighSwing;
        this.rightMid.xRot += rightKnee;
        this.leftMid.xRot += leftKnee;
        // Counter-rotate the hooves so they stay flat while the leg swings
        this.rightHoof.xRot -= rightThighSwing + rightKnee;
        this.leftHoof.xRot -= leftThighSwing + leftKnee;

        this.leftArm.xRot += swing * ARM_SWING;
        this.rightArm.xRot -= swing * ARM_SWING;

        // Idle breathing: slight arm sway and chest bob
        float breath = Mth.cos(ageInTicks * 0.09F) * 0.02F + 0.02F;
        this.leftArm.zRot -= breath;
        this.rightArm.zRot += breath;
        this.body.xRot += Mth.sin(ageInTicks * 0.067F) * 0.01F;

        this.animateChargePose(entity, ageInTicks);
        this.animateSwipe(entity, ageInTicks);
    }

    /** Arms go from hanging down to straight forward at the strike tick, then return to rest. */
    private void animateSwipe(T entity, float ageInTicks) {
        float partialTick = ageInTicks - entity.tickCount;
        float raise = swipeRaiseAmount(entity.getSwipeProgress(partialTick));
        if (raise <= 0.0F) {
            return;
        }
        this.leftArm.xRot = Mth.lerp(raise, this.leftArm.xRot, SWIPE_ARM_ANGLE);
        this.rightArm.xRot = Mth.lerp(raise, this.rightArm.xRot, SWIPE_ARM_ANGLE);
        this.leftArm.zRot = Mth.lerp(raise, this.leftArm.zRot, 0.0F);
        this.rightArm.zRot = Mth.lerp(raise, this.rightArm.zRot, 0.0F);
    }

    /** Leans the torso forward, keeps the arms hanging as front legs and lowers the head. */
    private void animateChargePose(T entity, float ageInTicks) {
        float partialTick = ageInTicks - entity.tickCount;
        float pose = entity.getChargePoseAmount(partialTick);
        if (pose <= 0.0F) {
            return;
        }
        float lean = pose * CHARGE_BODY_LEAN;
        this.body.xRot += lean;
        // Counter-rotate the arms so they keep pointing down (arms and head are children of the body)
        this.leftArm.xRot -= lean;
        this.rightArm.xRot -= lean;
        // Cancel the lean on the head, then pitch it down so the horns point forward
        this.head.xRot += pose * CHARGE_HEAD_DOWN - lean;
    }

    /** 0 = rest, 1 = arms fully forward. Accelerates into the hit, then recovers. */
    private static float swipeRaiseAmount(float progress) {
        if (progress <= 0.0F) {
            return 0.0F;
        }
        if (progress < SWIPE_STRIKE_PHASE) {
            float t = progress / SWIPE_STRIKE_PHASE;
            return t * t;
        }
        float recovery = (progress - SWIPE_STRIKE_PHASE) / (1.0F - SWIPE_STRIKE_PHASE);
        return 1.0F - recovery;
    }

}