package com.example.neomocreatures.client;

import java.util.Optional;

import com.example.neomocreatures.entity.gorilla.GorillaAppearance;
import com.example.neomocreatures.entity.gorilla.GorillaHelmet;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;

/**
 * Knuckle-walking gorilla. Males and females share the mesh; only the head crest differs.
 * UV sheet is 256x256 model units and the PNGs are 512x512 (2 texels per unit).
 */
public class MoCGorillaModel<T extends Mob & GorillaAppearance> extends HierarchicalModel<T> {

    private static final float LIMB_FREQUENCY = 0.6662F;
    private static final float ARM_SWING = 0.7F;
    private static final float LEG_SWING = 0.8F;
    private static final float ELBOW_BEND = 0.3F;
    private static final float ATTACK_SWING = 1.4F;
    private static final float ATTACK_TWIST = 0.25F;
    private static final int SCRATCH_PERIOD = 240;
    private static final int SCRATCH_TICKS = 50;
    private static final int MOUTH_PERIOD = 300;
    private static final int MOUTH_CLOSED_TICKS = 100;
    private static final float MOUTH_TRANSITION_TICKS = 6.0F;
    private static final float MOUTH_CLOSE_OFFSET = 1.0F;

    private static final float SLAM_RAISE_END = 0.4F;
    private static final float SLAM_STRIKE_END = 0.5F;
    private static final float SLAM_RECOVER_START = 0.7F;
    private static final float SLAM_JAW_OPEN = 0.35F;

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart crest;
    private final ModelPart crown;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftForearm;
    private final ModelPart rightForearm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart leftShin;
    private final ModelPart rightShin;
    private final GorillaHelmetParts helmets;

    public MoCGorillaModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.crest = this.head.getChild("crest");
        this.crown = this.head.getChild("crown");
        this.helmets = new GorillaHelmetParts(this.head);
        this.leftArm = this.body.getChild("left_arm");
        this.rightArm = this.body.getChild("right_arm");
        this.leftForearm = this.leftArm.getChild("forearm");
        this.rightForearm = this.rightArm.getChild("forearm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        this.leftShin = this.leftLeg.getChild("shin");
        this.rightShin = this.rightLeg.getChild("shin");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-9F, -9F, -11F, 18F, 15F, 13F)
                        .texOffs(0, 61).addBox(-8F, -10F, -6F, 16F, 1F, 8F)
                        .texOffs(62, 0).addBox(-7F, -7F, 2F, 14F, 11F, 10F)
                        .texOffs(0, 70).addBox(-6F, 5F, -8F, 12F, 1F, 9F),
                PartPose.offsetAndRotation(0F, 8F, 2F, -0.35F, 0F, 0F));

        addHead(body);
        addArm(body, "left_arm", 12.5F);
        addArm(body, "right_arm", -12.5F);
        addLeg(root, "left_leg", 5F);
        addLeg(root, "right_leg", -5F);

        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void addHead(PartDefinition body) {
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(62, 21).addBox(-5F, -8F, -7F, 10F, 10F, 9F)
                        .texOffs(110, 4).addBox(-5F, -6.5F, -8.5F, 4F, 1.5F, 2F)
                        .texOffs(110, 4).addBox(1F, -6.5F, -8.5F, 4F, 1.5F, 2F)
                        .texOffs(98, 52).addBox(-4.5F, -5F, -7.5F, 9F, 2.5F, 0.5F)
                        .texOffs(122, 5).addBox(-4F, -5F, -8F, 2.5F, 2F, 0.5F)
                        .texOffs(122, 8).addBox(1.5F, -5F, -8F, 2.5F, 2F, 0.5F)
                        .texOffs(36, 28).addBox(-4F, -2.5F, -11F, 8F, 4F, 4F)
                        .texOffs(110, 8).addBox(-1.5F, -3F, -10F, 3F, 0.5F, 3F)
                        .texOffs(122, 0).addBox(-6F, -5F, -3F, 1F, 3F, 2F)
                        .texOffs(122, 0).addBox(5F, -5F, -3F, 1F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -3F, -12F, 0.4F, 0F, 0F));

        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(36, 36).addBox(-3.5F, 0F, -3.5F, 7F, 1F, 3F)
                        .texOffs(98, 46).addBox(-3.5F, 1F, -4F, 7F, 2F, 4F),
                PartPose.offset(0F, 1.5F, -6.5F));

        head.addOrReplaceChild("crest",
                CubeListBuilder.create()
                        .texOffs(100, 38).addBox(-2.5F, -10F, -4F, 5F, 2F, 6F)
                        .texOffs(110, 0).addBox(-1.5F, -11F, -2F, 3F, 1F, 3F),
                PartPose.ZERO);

        head.addOrReplaceChild("crown",
                CubeListBuilder.create()
                        .texOffs(100, 31).addBox(-3.5F, -9F, -5F, 7F, 1F, 6F),
                PartPose.ZERO);

        GorillaHelmetParts.create(head);
    }

    private static void addArm(PartDefinition body, String name, float x) {
        PartDefinition arm = body.addOrReplaceChild(name,
                CubeListBuilder.create()
                        .texOffs(36, 40).addBox(-4F, -3F, -4F, 8F, 12F, 8F),
                PartPose.offsetAndRotation(x, -5F, -6F, 0.35F, 0F, 0F));

        arm.addOrReplaceChild("forearm",
                CubeListBuilder.create()
                        .texOffs(0, 28).addBox(-4.5F, 0F, -4.5F, 9F, 10F, 9F)
                        .texOffs(0, 47).addBox(-4F, 9.5F, -5F, 8F, 4.5F, 9F),
                PartPose.offset(0F, 9F, 0F));
    }

    private static void addLeg(PartDefinition root, String name, float x) {
        PartDefinition leg = root.addOrReplaceChild(name,
                CubeListBuilder.create()
                        .texOffs(68, 40).addBox(-3.5F, -3F, -4F, 7F, 9F, 8F),
                PartPose.offset(x, 13F, 9F));

        leg.addOrReplaceChild("shin",
                CubeListBuilder.create()
                        .texOffs(100, 21).addBox(-3F, 0F, -3F, 6F, 4F, 6F)
                        .texOffs(68, 57).addBox(-3.5F, 3F, -6F, 7F, 3F, 10F),
                PartPose.offset(0F, 5F, 0F));
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);

        boolean adultMale = !entity.isFemale() && !entity.isBaby();
        Optional<GorillaHelmet> helmet = GorillaHelmet.of(entity.getItemBySlot(EquipmentSlot.HEAD));
        this.helmets.show(helmet);
        this.crest.visible = adultMale && helmet.isEmpty();
        this.crown.visible = !adultMale && helmet.isEmpty();

        this.head.yRot += netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot += headPitch * Mth.DEG_TO_RAD;

        if (entity.isInSittingPose()) {
            animateSitting();
            animateIdle(ageInTicks);
            animateMouthClose(entity.getId(), ageInTicks);
            return;
        }

        animateWalk(limbSwing, limbSwingAmount);
        animateAttack(entity.punchesWithLeftArm());
        animateIdle(ageInTicks);
        if (limbSwingAmount < 0.05F && this.attackTime <= 0.0F
                && entity.getGroundSlamProgress(0.0F) <= 0.0F) {
            animateHeadScratch(entity.getId(), ageInTicks);
            animateMouthClose(entity.getId(), ageInTicks);
        }
        animateBipedal(entity.getBipedalProgress(ageInTicks - entity.tickCount), limbSwing, limbSwingAmount);
        animateGroundSlam(entity.getGroundSlamProgress(ageInTicks - entity.tickCount));
    }

    /** Upright torso, knees out, feet in front and hands resting on them. */
    private void animateSitting() {
        this.body.y = 9.5F;
        this.body.z = 4.0F;
        this.body.xRot = -1.3F;
        this.head.xRot += 1.05F;

        poseSittingArm(this.leftArm, this.leftForearm, 1.0F);
        poseSittingArm(this.rightArm, this.rightForearm, -1.0F);
        poseSittingLeg(this.leftLeg, this.leftShin, 1.0F);
        poseSittingLeg(this.rightLeg, this.rightShin, -1.0F);
    }

    private static void poseSittingArm(ModelPart arm, ModelPart forearm, float side) {
        arm.xRot = 0.85F;
        arm.zRot = 0.04F * side;
        forearm.xRot = -0.45F;
        forearm.zRot = 0.42F * side;
    }

    private static void poseSittingLeg(ModelPart leg, ModelPart shin, float side) {
        leg.x = 11.0F * side;
        leg.y = 19.5F;
        leg.z = -3.0F;
        leg.xRot = -1.52F;
        leg.yRot = -1.15F * side;
        shin.xRot = 0.09F;
        shin.zRot = 2.34F * side;
    }

    private void animateWalk(float limbSwing, float limbSwingAmount) {
        float swing = Mth.cos(limbSwing * LIMB_FREQUENCY) * limbSwingAmount;

        this.leftArm.xRot += swing * ARM_SWING;
        this.rightArm.xRot -= swing * ARM_SWING;
        this.leftForearm.xRot -= Math.max(0.0F, -swing) * ELBOW_BEND;
        this.rightForearm.xRot -= Math.max(0.0F, swing) * ELBOW_BEND;
        this.leftLeg.xRot -= swing * LEG_SWING;
        this.rightLeg.xRot += swing * LEG_SWING;
    }

    /** Blends from knuckle walking to an upright walk. */
    private void animateBipedal(float progress, float limbSwing, float limbSwingAmount) {
        if (progress <= 0.0F) {
            return;
        }
        float swing = Mth.cos(limbSwing * LIMB_FREQUENCY) * limbSwingAmount;

        this.body.y = Mth.lerp(progress, this.body.y, 5.0F);
        this.body.z = Mth.lerp(progress, this.body.z, 3.0F);
        this.body.xRot = Mth.lerp(progress, this.body.xRot, -1.15F);
        this.head.xRot = Mth.lerp(progress, this.head.xRot, 1.2F);
        this.head.yRot = Mth.lerp(progress, this.head.yRot, 0.0F);
        this.head.zRot = Mth.lerp(progress, this.head.zRot, 0.0F);

        poseUprightSide(progress, this.leftArm, this.leftForearm, this.leftLeg, swing, 1.0F);
        poseUprightSide(progress, this.rightArm, this.rightForearm, this.rightLeg, -swing, -1.0F);
    }

    private static void poseUprightSide(float progress, ModelPart arm, ModelPart forearm,
                                        ModelPart leg, float swing, float side) {
        arm.xRot = Mth.lerp(progress, arm.xRot, 1.15F + swing * 0.4F);
        arm.zRot = Mth.lerp(progress, arm.zRot, 0.06F * side);
        forearm.xRot = Mth.lerp(progress, forearm.xRot, -0.25F);
        leg.z = Mth.lerp(progress, leg.z, 4.0F);
        leg.xRot = Mth.lerp(progress, leg.xRot, -swing);
    }

    private void animateAttack(boolean leftPunch) {
        float swing = Mth.sin(this.attackTime * Mth.PI);
        ModelPart arm = leftPunch ? this.leftArm : this.rightArm;
        ModelPart forearm = leftPunch ? this.leftForearm : this.rightForearm;

        arm.xRot -= swing * ATTACK_SWING;
        forearm.xRot -= swing * ELBOW_BEND;
        this.body.yRot += swing * (leftPunch ? ATTACK_TWIST : -ATTACK_TWIST);
    }

    private void animateIdle(float ageInTicks) {
        float breath = Mth.sin(ageInTicks * 0.09F);

        this.body.xRot += breath * 0.025F;
        this.leftArm.zRot -= breath * 0.04F + 0.04F;
        this.rightArm.zRot += breath * 0.04F + 0.04F;
        this.head.yRot += Mth.sin(ageInTicks * 0.03F) * 0.12F;
    }

    /** Periodic scratch, offset by entity id and switching arms every time. */
    private void animateHeadScratch(int entityId, float ageInTicks) {
        float time = ageInTicks + entityId * 37;
        float phase = time % SCRATCH_PERIOD;
        if (phase >= SCRATCH_TICKS) {
            return;
        }
        boolean left = (int) (time / SCRATCH_PERIOD) % 2 == 0;
        ModelPart arm = left ? this.leftArm : this.rightArm;
        ModelPart forearm = left ? this.leftForearm : this.rightForearm;
        float side = left ? 1.0F : -1.0F;
        float blend = Math.min(1.0F, Mth.sin(phase / SCRATCH_TICKS * Mth.PI) * 2.0F);

        arm.xRot -= 1.22F * blend;
        arm.zRot -= 0.79F * side * blend;
        forearm.xRot += (-1.85F + Mth.sin(ageInTicks * 1.4F) * 0.2F) * blend;
        this.head.zRot += 0.15F * side * blend;
    }

    private void animateGroundSlam(float progress) {
        if (progress <= 0.0F) {
            return;
        }
        float arms = slamPose(progress, -2.4F, -0.45F);
        float torso = slamPose(progress, -0.45F, 0.2F);
        float elbows = slamPose(progress, -0.6F, 0.0F);

        this.body.xRot += torso;
        this.leftArm.xRot += arms;
        this.rightArm.xRot += arms;
        this.leftForearm.xRot += elbows;
        this.rightForearm.xRot += elbows;
        this.jaw.xRot += Mth.sin(progress * Mth.PI) * SLAM_JAW_OPEN;
    }

    /** Keyframes: rest, raised, struck (held), rest. */
    private static float slamPose(float progress, float raised, float struck) {
        if (progress < SLAM_RAISE_END) {
            return Mth.lerp(progress / SLAM_RAISE_END, 0.0F, raised);
        }
        if (progress < SLAM_STRIKE_END) {
            float strike = (progress - SLAM_RAISE_END) / (SLAM_STRIKE_END - SLAM_RAISE_END);
            return Mth.lerp(strike, raised, struck);
        }
        if (progress < SLAM_RECOVER_START) {
            return struck;
        }
        float recover = (progress - SLAM_RECOVER_START) / (1.0F - SLAM_RECOVER_START);
        return Mth.lerp(Math.min(recover, 1.0F), struck, 0.0F);
    }

    /** Closes the mouth for a while, then opens it again. Offset by entity id to avoid group sync. */
    private void animateMouthClose(int entityId, float ageInTicks) {
        float phase = (ageInTicks + entityId * 71) % MOUTH_PERIOD;
        if (phase >= MOUTH_CLOSED_TICKS) {
            return;
        }
        float edge = Math.min(phase, MOUTH_CLOSED_TICKS - phase);
        float closed = Math.min(1.0F, edge / MOUTH_TRANSITION_TICKS);

        this.jaw.y -= MOUTH_CLOSE_OFFSET * closed;
    }
}