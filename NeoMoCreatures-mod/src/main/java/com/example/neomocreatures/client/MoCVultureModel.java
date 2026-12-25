package com.example.neomocreatures.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/** Vulture model with a hunched perched pose and a spread-wing soaring pose. */
public class MoCVultureModel<T extends Entity> extends HierarchicalModel<T> {

    private static final float PERCH_BODY_PITCH = -14.0F * Mth.DEG_TO_RAD;
    private static final float PERCH_TAIL_PITCH = -10.0F * Mth.DEG_TO_RAD;
    private static final float MANTLE_PITCH = -8.0F * Mth.DEG_TO_RAD;
    private static final float FLIGHT_COLLAR_DROP = 2.75F;
    private static final float FLIGHT_LEG_PITCH = 1.4F;
    private static final float WING_HEIGHT = -1.5F;
    private static final float WING_DIHEDRAL = 0.14F;
    private static final float FLAP_SPEED = 0.45F;
    private static final float CLIMB_FLAP = 0.55F;
    private static final float GLIDE_FLAP = 0.06F;
    private static final double CLIMB_THRESHOLD = 0.02D;
    private static final float HEAD_TEXTURE_SCALE = 0.5F;

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart collar;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart rightFoldedWing;
    private final ModelPart leftFoldedWing;
    private final ModelPart rightWing;
    private final ModelPart leftWing;
    private final ModelPart rightWingTip;
    private final ModelPart leftWingTip;

    public MoCVultureModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.tail = this.body.getChild("tail");
        this.collar = this.body.getChild("collar");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.rightFoldedWing = this.body.getChild("right_folded_wing");
        this.leftFoldedWing = this.body.getChild("left_folded_wing");
        this.rightWing = this.body.getChild("right_wing");
        this.leftWing = this.body.getChild("left_wing");
        this.rightWingTip = this.rightWing.getChild("tip");
        this.leftWingTip = this.leftWing.getChild("tip");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4F, -3F, -5F, 8, 8, 11)
                        .texOffs(38, 0).addBox(-3.5F, -2.5F, -7F, 7, 7, 3),
                PartPose.offset(0F, 13F, 0F));

        body.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(88, 20).addBox(-3F, 0F, 0F, 6, 1, 7),
                PartPose.offset(0F, 3F, 6F));

        addNeckFeathers(body);
        addHead(root);
        addLeg(root, "right_leg", -2.3F);
        addLeg(root, "left_leg", 2.3F);
        addFoldedWing(body, "right_folded_wing", -1);
        addFoldedWing(body, "left_folded_wing", 1);
        addSpreadWing(body, "right_wing", -1);
        addSpreadWing(body, "left_wing", 1);

        return LayerDefinition.create(mesh, 128, 64);
    }

    private static void addNeckFeathers(PartDefinition body) {
        body.addOrReplaceChild("collar", CubeListBuilder.create()
                        .texOffs(58, 0).addBox(-4F, -6F, -7F, 8, 6, 4, new CubeDeformation(0.25F))
                        .texOffs(82, 0).addBox(-3F, -7F, -7F, 6, 2, 3)
                        .texOffs(100, 0).addBox(-3F, -1.5F, -8F, 6, 3, 3),
                PartPose.ZERO);

        // Sloped feather layer that blends the collar into the back
        body.addOrReplaceChild("mantle", CubeListBuilder.create()
                        .texOffs(94, 32).addBox(-4F, -1.5F, 0F, 8, 2, 9, new CubeDeformation(0.2F)),
                PartPose.offsetAndRotation(0F, -3F, -4F, MANTLE_PITCH, 0F, 0F));
    }

    private static void addHead(PartDefinition root) {
        // The skull uses a double-density texture to fit detailed eyes
        root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(82, 10).addBox(-1.5F, -1.5F, -4F, 3, 3, 4)
                        .texOffs(44, 22).addBox(-2.5F, -3F, -8F, 5, 5, 5,
                                CubeDeformation.NONE, HEAD_TEXTURE_SCALE, HEAD_TEXTURE_SCALE)
                        .texOffs(58, 10).addBox(-3F, -3.5F, -8.25F, 6, 1, 4)
                        .texOffs(96, 10).addBox(-1.5F, -1.8F, -11F, 3, 3, 3)
                        .texOffs(110, 10).addBox(-1.5F, -1.4F, -13F, 3, 3, 2)
                        .texOffs(120, 10).addBox(-1F, 1.6F, -13F, 2, 1, 1),
                PartPose.offset(0F, 9.5F, -6F));
    }

    private static void addLeg(PartDefinition root, String name, float x) {
        root.addOrReplaceChild(name, CubeListBuilder.create()
                        .texOffs(114, 20).addBox(-1F, 0F, -1F, 2, 3, 2)
                        .texOffs(122, 20).addBox(-0.5F, 1.9F, -0.5F, 1, 4, 1)
                        .texOffs(88, 29).addBox(-1.6F, 5F, -3.4F, 1, 1, 3)
                        .texOffs(88, 29).addBox(-0.5F, 5F, -3.4F, 1, 1, 3)
                        .texOffs(88, 29).addBox(0.6F, 5F, -3.4F, 1, 1, 3)
                        .texOffs(96, 29).addBox(-0.5F, 5F, 0.6F, 1, 1, 2),
                PartPose.offset(x, 18F, 0F));
    }

    private static void addFoldedWing(PartDefinition body, String name, int side) {
        boolean mirror = side < 0;
        body.addOrReplaceChild(name, CubeListBuilder.create().mirror(mirror)
                        .texOffs(0, 20).addBox(sided(side, 4F, 2), -4F, -4F, 2, 7, 11)
                        .texOffs(26, 20).addBox(sided(side, 4.3F, 2), -1F, 1F, 2, 5, 10)
                        .texOffs(50, 20).addBox(sided(side, 3.6F, 1), 2F, 7F, 1, 3, 8)
                        .texOffs(68, 20).addBox(sided(side, 3.5F, 2), -5F, -3.7F, 2, 3, 8),
                PartPose.ZERO);
    }

    private static void addSpreadWing(PartDefinition body, String name, int side) {
        boolean mirror = side < 0;
        PartDefinition wing = body.addOrReplaceChild(name, CubeListBuilder.create().mirror(mirror)
                        .texOffs(0, 40).addBox(sided(side, 0F, 9), 0F, -4F, 9, 1, 8)
                        .texOffs(34, 40).addBox(sided(side, 0F, 9), 0.3F, 4F, 9, 1, 3),
                PartPose.offset(side * 4F, WING_HEIGHT, 0F));

        // Separated primary feathers give the wing tip its "fingers"
        wing.addOrReplaceChild("tip", CubeListBuilder.create().mirror(mirror)
                        .texOffs(58, 40).addBox(sided(side, 0F, 8), 0.1F, -4F, 8, 1, 8)
                        .texOffs(0, 56).addBox(sided(side, 8F, 8), 0F, -4F, 8, 1, 2)
                        .texOffs(22, 56).addBox(sided(side, 8F, 9), 0F, -1.5F, 9, 1, 2)
                        .texOffs(44, 56).addBox(sided(side, 8F, 8), 0F, 1F, 8, 1, 2)
                        .texOffs(66, 56).addBox(sided(side, 8F, 6), 0F, 3.5F, 6, 1, 2),
                PartPose.offset(side * 9F, 0F, 0F));
    }

    /** Returns the box origin on X, mirrored for the right side (negative X). */
    private static float sided(int side, float x, int width) {
        return side > 0 ? x : -x - width;
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        boolean flying = !entity.onGround();
        applyPose(flying);
        animateHead(netHeadYaw, headPitch);

        if (flying) {
            animateWings(entity, ageInTicks);
        } else {
            animateLegs(limbSwing, limbSwingAmount);
        }
    }

    private void applyPose(boolean flying) {
        this.body.xRot = flying ? 0F : PERCH_BODY_PITCH;
        this.tail.xRot = flying ? 0F : PERCH_TAIL_PITCH;
        this.collar.y = flying ? FLIGHT_COLLAR_DROP : 0F;
        this.head.y = flying ? 13F : 9.5F;
        this.head.z = flying ? -7F : -6F;
        this.leftLeg.xRot = FLIGHT_LEG_PITCH;
        this.rightLeg.xRot = FLIGHT_LEG_PITCH;

        this.leftFoldedWing.visible = !flying;
        this.rightFoldedWing.visible = !flying;
        this.leftWing.visible = flying;
        this.rightWing.visible = flying;
    }

    private void animateHead(float netHeadYaw, float headPitch) {
        this.head.xRot = headPitch * Mth.DEG_TO_RAD;
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
    }

    private void animateLegs(float limbSwing, float limbSwingAmount) {
        float swing = ModelAnimations.walkSwing(limbSwing, limbSwingAmount, 1.0F);
        this.leftLeg.xRot = swing;
        this.rightLeg.xRot = -swing;
    }

    /** Flaps hard only while climbing; otherwise the vulture soars. */
    private void animateWings(T entity, float ageInTicks) {
        boolean climbing = entity.getY() - entity.yo > CLIMB_THRESHOLD;
        float amplitude = climbing ? CLIMB_FLAP : GLIDE_FLAP;
        float lift = WING_DIHEDRAL + Mth.sin(ageInTicks * FLAP_SPEED) * amplitude;

        this.rightWing.zRot = lift;
        this.leftWing.zRot = -lift;
        this.rightWingTip.zRot = lift * 0.5F;
        this.leftWingTip.zRot = -lift * 0.5F;
    }
}