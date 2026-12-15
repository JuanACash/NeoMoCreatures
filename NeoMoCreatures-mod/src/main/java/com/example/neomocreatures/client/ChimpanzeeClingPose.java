package com.example.neomocreatures.client;

import com.example.neomocreatures.client.MoCChimpanzeeModel.Limb;

import net.minecraft.client.model.geom.ModelPart;

/**
 * Pose of a chimpanzee clinging to a player's back: upright torso against the back, hands over the
 * shoulders and feet pressed towards the lower back. Call after the sitting pose's
 * {@code restoreStanding()}, which resets every part this class moves.
 */
final class ChimpanzeeClingPose {

    // Torso hangs behind the player, leaning back a little.
    private static final float BODY_Y = 11.5F;
    private static final float BODY_Z = -0.8F;
    private static final float BODY_X_ROT = -1.26F;

    private static final float HEAD_Y = -0.4F;
    private static final float HEAD_Z = -2.0F;

    // Arms are stretched up and forward so the hands rest on the player's shoulders (never crossed).
    private static final float SHOULDER_Y = 4.5F;
    private static final float SHOULDER_Z = -3.8F;
    private static final float ARM_X_ROT = -2.9F;
    private static final float ARM_OUTWARD_Z_ROT = 0.09F;
    private static final float FOREARM_X_ROT = 1.66F;
    private static final float FOREARM_Z_ROT = 0.48F;
    private static final float WRIST_X_ROT = 0.05F;

    // Legs open to the sides; the feet are turned so their soles press on the player's lower back.
    private static final float HIP_Y = 19.3F;
    private static final float HIP_Z = 0.95F;
    private static final float THIGH_X_ROT = -2.17F;
    private static final float THIGH_Z_ROT = 0.39F;
    private static final float SHIN_X_ROT = 0.42F;
    private static final float FOOT_X_ROT = 0.9F;

    private static final int RIGHT = -1;
    private static final int LEFT = 1;

    private final ModelPart body;
    private final ModelPart head;
    private final Limb armRight;
    private final Limb armLeft;
    private final Limb legRight;
    private final Limb legLeft;

    ChimpanzeeClingPose(ModelPart body, ModelPart head, Limb armRight, Limb armLeft, Limb legRight, Limb legLeft) {
        this.body = body;
        this.head = head;
        this.armRight = armRight;
        this.armLeft = armLeft;
        this.legRight = legRight;
        this.legLeft = legLeft;
    }

    void apply() {
        this.body.y = BODY_Y;
        this.body.z = BODY_Z;
        this.body.xRot = BODY_X_ROT;
        this.head.y = HEAD_Y;
        this.head.z = HEAD_Z;
        poseArm(this.armRight, RIGHT);
        poseArm(this.armLeft, LEFT);
        poseLeg(this.legRight, RIGHT);
        poseLeg(this.legLeft, LEFT);
    }

    private static void poseArm(Limb arm, int side) {
        arm.upper().y = SHOULDER_Y;
        arm.upper().z = SHOULDER_Z;
        arm.upper().xRot = ARM_X_ROT;
        arm.upper().zRot = -side * ARM_OUTWARD_Z_ROT;
        arm.lower().xRot = FOREARM_X_ROT;
        arm.lower().zRot = side * FOREARM_Z_ROT;
        arm.end().xRot = WRIST_X_ROT;
    }

    private static void poseLeg(Limb leg, int side) {
        leg.upper().y = HIP_Y;
        leg.upper().z = HIP_Z;
        leg.upper().xRot = THIGH_X_ROT;
        leg.upper().zRot = side * THIGH_Z_ROT;
        leg.lower().xRot = SHIN_X_ROT;
        leg.end().xRot = FOOT_X_ROT;
    }
}