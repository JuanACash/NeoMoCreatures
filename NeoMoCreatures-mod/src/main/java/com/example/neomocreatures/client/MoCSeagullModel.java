package com.example.neomocreatures.client;

import com.example.neomocreatures.entity.seagull.MoCSeagullEntity;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class MoCSeagullModel<T extends MoCSeagullEntity> extends HierarchicalModel<T> {

    private static final float BODY_PITCH = 1.047F;
    private static final float TAIL_PITCH = 0.3F;
    private static final float WING_PITCH = -0.3F;
    private static final float FLIGHT_PITCH = 1.5708F;
    private static final float TRAILING_LEG_PITCH = 1.45F;
    private static final float FLAP_SPEED = 0.6F;
    private static final float FLAP_RANGE = 0.6F;
    private static final float WING_LIFT = 0.2F;
    private static final float SHOULDER_X = 2.0F;
    private static final float SHOULDER_Y = 15.0F;
    private static final float WING_ROOT_OFFSET = 3.0F;

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart leftWing;
    private final ModelPart rightWing;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart body;
    private final ModelPart tail;

    public MoCSeagullModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.leftWing = root.getChild("left_wing");
        this.rightWing = root.getChild("right_wing");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        this.body = root.getChild("body");
        this.tail = root.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, -3.0F, -2.0F, 3, 3, 3), PartPose.offset(0.0F, 15.0F, -4.0F));
        head.addOrReplaceChild("beak", CubeListBuilder.create()
                .texOffs(12, 0).addBox(-0.5F, -1.5F, -5.0F, 1, 1, 3), PartPose.ZERO);

        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 8).addBox(-2.0F, -4.0F, -3.0F, 4, 8, 4),
                PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, BODY_PITCH, 0.0F, 0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(16, 8).addBox(-2.0F, 3.0F, 0.5F, 4, 1, 5),
                PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, TAIL_PITCH, 0.0F, 0.0F));

        addWing(root, "left_wing", 36, 0, 0.0F, 2.0F);
        addWing(root, "right_wing", 36, 14, -1.0F, -2.0F);
        addLeg(root, "left_leg", 1.5F);
        addLeg(root, "right_leg", -1.5F);

        return LayerDefinition.create(mesh, 64, 32);
    }

    private static void addWing(PartDefinition root, String name, int u, int v, float boxX, float pivotX) {
        root.addOrReplaceChild(name, CubeListBuilder.create()
                .texOffs(u, v).addBox(boxX, 0.0F, -3.0F, 1, 5, 8),
                PartPose.offsetAndRotation(pivotX, 14.6F, 0.0F, WING_PITCH, 0.0F, 0.0F));
    }

    private static void addLeg(PartDefinition root, String name, float pivotX) {
        root.addOrReplaceChild(name, CubeListBuilder.create()
                .texOffs(20, 0).addBox(-0.5F, 0.0F, -0.5F, 1, 5, 1, new CubeDeformation(-0.25F, 0.0F, -0.25F))
                // Flat plane: the toes are drawn by the texture
                .texOffs(25, 0).addBox(-1.5F, 4.98F, -2.0F, 3, 0, 3),
                PartPose.offset(pivotX, 19.0F, 0.0F));
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);

        head.xRot = headPitch * Mth.DEG_TO_RAD;
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD;

        boolean flying = !entity.onGround() && !entity.isInWater();

        if (flying) {
            applyFlightPose(ageInTicks);
        } else {
            applyWalkPose(limbSwing, limbSwingAmount);
        }
    }

    private void applyWalkPose(float limbSwing, float limbSwingAmount) {
        leftLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        rightLeg.xRot = -leftLeg.xRot;
    }

    private void applyFlightPose(float ageInTicks) {
        // Horizontal body, head forward, flat tail and legs trailing behind
        body.xRot = FLIGHT_PITCH;
        head.setPos(0.0F, 17.5F, -5.0F);
        tail.xRot = 0.0F;
        tail.setPos(0.0F, 13.0F, 3.0F);
        leftLeg.setPos(1.5F, 18.5F, 1.0F);
        rightLeg.setPos(-1.5F, 18.5F, 1.0F);
        leftLeg.xRot = TRAILING_LEG_PITCH;
        rightLeg.xRot = TRAILING_LEG_PITCH;
        float flap = WING_LIFT + Mth.sin(ageInTicks * FLAP_SPEED) * FLAP_RANGE;
        spreadWing(leftWing, 1.0F, flap);
        spreadWing(rightWing, -1.0F, flap);
    }

    /** Lays the folded wing plate flat, sticking out from the shoulder, and flaps it around that joint. */
    private void spreadWing(ModelPart wing, float side, float flap) {
        wing.xRot = Mth.HALF_PI;
        wing.zRot = side * (Mth.HALF_PI - flap);
        // The box starts behind its pivot, so the pivot is pushed outwards to keep the root on the shoulder
        wing.setPos(side * (SHOULDER_X + WING_ROOT_OFFSET * Mth.cos(flap)),
                SHOULDER_Y - WING_ROOT_OFFSET * Mth.sin(flap),
                -3.0F);
    }

    @Override
    public ModelPart root() {
        return root;
    }
}