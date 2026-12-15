package com.example.neomocreatures.client;

import java.util.List;

import com.example.neomocreatures.client.MoCChimpanzeeModel.Limb;

import net.minecraft.client.model.geom.ModelPart;

/**
 * Sitting pose of the chimpanzee: upright torso resting on the haunches, thighs pointing forward,
 * feet flat on the ground and arms folded over the knees with the hands towards the centre.
 * <p>
 * It remembers the standing placement of every part it moves, so the model can restore it each tick
 * and only call {@link #apply()} while the chimpanzee sits.
 */
final class ChimpanzeeSitPose {

    // Torso: more upright than the standing slope, its lowest corner touches the ground (model y = 24).
    private static final float BODY_Y = 15.0F;
    private static final float BODY_Z = -1.5F;
    private static final float BODY_X_ROT = -0.95F;

    // Head pivot: above the shoulders; its yaw and pitch still come from the entity's look direction.
    private static final float HEAD_Y = 4.8F;
    private static final float HEAD_Z = -9.2F;

    // Arms: upper arm forward and down, forearm folded back over the knee, hands pulled inwards.
    private static final float SHOULDER_Y = 7.6F;
    private static final float SHOULDER_Z = -7.5F;
    private static final float ARM_X_ROT = -0.7F;
    private static final float FOREARM_X_ROT = 1.6F;
    private static final float FOREARM_INWARD_Z_ROT = 0.6F;
    private static final float WRIST_X_ROT = 0.05F;

    // Legs: thighs forward, shins down; the foot is counter-rotated so the sole stays flat.
    private static final float HIP_Y = 17.0F;
    private static final float HIP_Z = 0.0F;
    private static final float THIGH_X_ROT = -1.7F;
    private static final float SHIN_X_ROT = 1.6F;

    private static final int RIGHT = -1;
    private static final int LEFT = 1;

    /** Offset and rotation of one part, copied before any pose touches it. */
    private record RestPose(ModelPart part, float x, float y, float z, float xRot, float yRot, float zRot) {

        static RestPose of(ModelPart part) {
            return new RestPose(part, part.x, part.y, part.z, part.xRot, part.yRot, part.zRot);
        }

        void restore() {
            this.part.x = this.x;
            this.part.y = this.y;
            this.part.z = this.z;
            this.part.xRot = this.xRot;
            this.part.yRot = this.yRot;
            this.part.zRot = this.zRot;
        }
    }

    private final ModelPart body;
    private final ModelPart head;
    private final Limb armRight;
    private final Limb armLeft;
    private final Limb legRight;
    private final Limb legLeft;
    private final List<RestPose> standing;

    ChimpanzeeSitPose(ModelPart body, ModelPart head, Limb armRight, Limb armLeft, Limb legRight, Limb legLeft) {
        this.body = body;
        this.head = head;
        this.armRight = armRight;
        this.armLeft = armLeft;
        this.legRight = legRight;
        this.legLeft = legLeft;
        this.standing = List.of(
                body, head,
                armRight.upper(), armRight.lower(), armRight.end(),
                armLeft.upper(), armLeft.lower(), armLeft.end(),
                legRight.upper(), legRight.lower(), legRight.end(),
                legLeft.upper(), legLeft.lower(), legLeft.end())
                .stream().map(RestPose::of).toList();
    }

    /** Puts every part this class can move back at its standing placement. */
    void restoreStanding() {
        this.standing.forEach(RestPose::restore);
    }

    /** Moves the parts into the sitting pose. Call after {@link #restoreStanding()}. */
    void apply() {
        this.body.y = BODY_Y;
        this.body.z = BODY_Z;
        this.body.xRot = BODY_X_ROT;
        this.head.y = HEAD_Y;
        this.head.z = HEAD_Z;
        poseArm(this.armRight, RIGHT);
        poseArm(this.armLeft, LEFT);
        poseLeg(this.legRight);
        poseLeg(this.legLeft);
    }

    private static void poseArm(Limb arm, int side) {
        arm.upper().y = SHOULDER_Y;
        arm.upper().z = SHOULDER_Z;
        arm.upper().xRot = ARM_X_ROT;
        arm.lower().xRot = FOREARM_X_ROT;
        arm.lower().zRot = -side * FOREARM_INWARD_Z_ROT;
        arm.end().xRot = WRIST_X_ROT;
    }

    private static void poseLeg(Limb leg) {
        leg.upper().y = HIP_Y;
        leg.upper().z = HIP_Z;
        leg.upper().xRot = THIGH_X_ROT;
        leg.lower().xRot = SHIN_X_ROT;
        leg.end().xRot = -(THIGH_X_ROT + SHIN_X_ROT);
    }
}