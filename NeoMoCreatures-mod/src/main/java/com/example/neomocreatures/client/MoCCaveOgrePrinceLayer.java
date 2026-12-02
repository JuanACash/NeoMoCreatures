package com.example.neomocreatures.client;

import com.example.neomocreatures.NeoMoCreatures;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Model layer of the Cave Ogre Prince, built from the reference renders.
 * <p>
 * It extends the base ogre geometry ({@link MoCOgreModel#createBodyMesh(boolean)}, without the stock
 * hammers): the prince's own pieces are attached as children of the existing parts, so they animate
 * with them and {@link MoCOgreModel} needs no changes. The texture is a 256x256 atlas whose top-left
 * 128x128 quarter is the regular ogre layout. The prince is single-headed.
 */
public final class MoCCaveOgrePrinceLayer {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID, "moc_cave_ogre_prince"), "main");

    private static final int TEXTURE_SIZE = 256;

    /** The staff arm points straight forward and the hand turns back down by the same angle, so arm and hand form an L. */
    private static final float STAFF_ARM_PITCH = -Mth.HALF_PI;

    /** Stock parts the prince replaces. MoCOgreModel looks them up by name, so they stay (empty). */
    private static final String[] HIDDEN_STOCK_PARTS = {
            "hair_rope", "hair_1", "hair_2", "hair_3", "diamond_horn", "right_horn", "right_horn_tip",
            "left_horn", "left_horn_tip", "right_ring", "right_ring_hole", "left_ring", "left_ring_hole"};

    /** Crystal kinds: texture offset and box size (width, height, depth). */
    private static final int[][] CRYSTAL_UV = {{86, 176}, {236, 128}, {106, 176}};
    private static final int[][] CRYSTAL_SIZE = {{2, 3, 2}, {3, 4, 3}, {2, 2, 2}};

    /** Crystal placements: x, y, z and kind (index into the two tables above). */
    private static final float[][] HEAD_CRYSTALS = {
            {-4.5F, -15F, -3.5F, 0F}, {1F, -16F, -1F, 1F}, {-2F, -14F, 3F, 2F}, {3F, -14F, 3F, 0F}};
    private static final float[][] RIGHT_SHOULDER_CRYSTALS = {
            {2F, -11F, -1F, 1F}, {5.5F, -9.5F, 2F, 0F}, {-0.5F, -8.5F, 0.5F, 2F}};
    private static final float[][] RIGHT_ARM_CRYSTALS = {{-2.5F, 2F, -1F, 0F}, {-1.5F, 5F, 2F, 2F}};
    private static final float[][] RIGHT_HAND_CRYSTALS = {{-5F, 3F, -2F, 1F}};
    private static final float[][] STAFF_SHOULDER_CRYSTALS = {{2F, -11F, -1F, 1F}, {5.5F, -9.5F, 2F, 0F}};
    private static final float[][] STAFF_ARM_CRYSTALS = {{6.5F, 2F, -1F, 0F}, {6.5F, 5F, 2F, 2F}};
    private static final float[][] STAFF_HAND_CRYSTALS = {{4F, 3F, -2F, 1F}};

    private static final float[] FRONT_MERLON_X = {-9F, -5F, 3F, 7F};
    private static final float[] BACK_MERLON_X = {-9F, -5F, -1F, 3F, 7F};
    private static final float[] SIDE_MERLON_Z = {-5F, -1F, 3F};
    private static final float[] CLAW_X = {-3F, -0.5F, 2F};

    private MoCCaveOgrePrinceLayer() {
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = MoCOgreModel.createBodyMesh(false);
        PartDefinition root = mesh.getRoot();

        PartDefinition rightShoulder = root.getChild("right_shoulder");
        PartDefinition rightArm = rightShoulder.getChild("right_arm");
        PartDefinition rightHand = rightArm.getChild("right_hand");

        hideStockParts(root);
        addHeadArmor(root.getChild("head"));
        addChestPlates(root.getChild("chest"));
        addRightArmArmor(rightShoulder, rightArm, rightHand);
        addBelt(root);
        addLoinCloths(root);
        addCape(root);
        addStaffArm(root);

        return LayerDefinition.create(mesh, TEXTURE_SIZE, TEXTURE_SIZE);
    }

    private static void hideStockParts(PartDefinition root) {
        for (String name : HIDDEN_STOCK_PARTS) {
            root.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
        }
    }

    /** Wide battlement crown with crystals inside, and a single curved horn rising from the middle of the unibrow. */
    private static void addHeadArmor(PartDefinition head) {
        piece(head, "rim_front_left", 196, 192, -9F, -14F, -9F, 7, 3, 2, PartPose.ZERO);
        piece(head, "rim_front_right", 196, 192, 2F, -14F, -9F, 7, 3, 2, PartPose.ZERO);
        piece(head, "rim_back", 214, 192, -9F, -14F, 7F, 18, 3, 2, PartPose.ZERO);
        piece(head, "rim_left", 0, 192, 7F, -14F, -7F, 2, 3, 14, PartPose.ZERO);
        piece(head, "rim_right", 0, 192, -9F, -14F, -7F, 2, 3, 14, PartPose.ZERO);
        piece(head, "crown_liner", 32, 192, -7F, -13F, -7F, 14, 1, 14, PartPose.ZERO);
        addMerlons(head);
        crystals(head, "head_crystal", HEAD_CRYSTALS);

        // The front rim is split in two to leave room for the horn. Each segment is shifted
        // sideways and back, so the horn curves as it rises.
        piece(head, "horn_0", 14, 176, -1F, -13F, -7.5F, 2, 4, 2, PartPose.ZERO);
        piece(head, "horn_1", 14, 176, -0.5F, -17F, -7F, 2, 4, 2, PartPose.ZERO);
        piece(head, "horn_2", 14, 176, 0.5F, -21F, -6.5F, 2, 4, 2, PartPose.ZERO);
        piece(head, "horn_tip", 114, 176, 2.5F, -24F, -6F, 1, 3, 1, PartPose.ZERO);
    }

    private static void addMerlons(PartDefinition head) {
        for (int i = 0; i < FRONT_MERLON_X.length; i++) {
            piece(head, "merlon_front_" + i, 10, 209, FRONT_MERLON_X[i], -16F, -9F, 2, 2, 2, PartPose.ZERO);
        }
        for (int i = 0; i < BACK_MERLON_X.length; i++) {
            piece(head, "merlon_back_" + i, 10, 209, BACK_MERLON_X[i], -16F, 7F, 2, 2, 2, PartPose.ZERO);
        }
        for (int i = 0; i < SIDE_MERLON_Z.length; i++) {
            piece(head, "merlon_left_" + i, 10, 209, 7F, -16F, SIDE_MERLON_Z[i], 2, 2, 2, PartPose.ZERO);
            piece(head, "merlon_right_" + i, 10, 209, -9F, -16F, SIDE_MERLON_Z[i], 2, 2, 2, PartPose.ZERO);
        }
    }

    /** Three big gem plates on the chest and a small one under the chin (children of the chest, so they keep its tilt). */
    private static void addChestPlates(PartDefinition chest) {
        piece(chest, "plate_center", 174, 128, -4F, -16F, -9.3F, 8, 8, 2, PartPose.ZERO);
        piece(chest, "plate_left", 210, 128, -9.5F, -15F, -9.3F, 5, 6, 2, PartPose.ZERO);
        piece(chest, "plate_right", 210, 128, 4.5F, -15F, -9.3F, 5, 6, 2, PartPose.ZERO);
        piece(chest, "plate_neck", 94, 176, -2F, -19F, -8.3F, 4, 3, 2, PartPose.ZERO);
    }

    private static void addRightArmArmor(PartDefinition shoulder, PartDefinition arm, PartDefinition hand) {
        piece(shoulder, "right_plate", 0, 176, 1.5F, -2F, -6F, 5, 5, 2, PartPose.ZERO);
        piece(shoulder, "right_pad", 88, 192, -1F, -7F, -5F, 10, 4, 10, PartPose.ZERO);
        piece(shoulder, "right_clasp", 0, 209, 4F, -6F, 5F, 3, 3, 2, PartPose.ZERO);
        crystals(shoulder, "right_shoulder_crystal", RIGHT_SHOULDER_CRYSTALS);
        crystals(arm, "right_arm_crystal", RIGHT_ARM_CRYSTALS);
        crystals(hand, "right_hand_crystal", RIGHT_HAND_CRYSTALS);
        claws(hand, "right");
    }

    /** Checkered belt with green studs, same offset as the stomach. */
    private static void addBelt(PartDefinition root) {
        piece(root, "belt", 46, 128, -11.5F, -0.5F, -6.5F, 23, 3, 15, PartPose.offset(0F, 5F, 0F));
    }

    /** Pale front and back cloths over a shorter chain mail layer, rebuilt in place so they keep the walk sway. */
    private static void addLoinCloths(PartDefinition root) {
        addCloth(root, "loin_cloth", "loin_mail", -4F, -2F, -1.5F);
        addCloth(root, "butt_cover", "butt_mail", 6F, 0F, 0.5F);
    }

    private static void addCloth(PartDefinition root, String name, String mailName, float pivotZ, float clothZ, float mailZ) {
        PartDefinition cloth = root.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(122, 128).addBox(-5F, 0F, clothZ, 10, 14, 2),
                PartPose.offset(0F, 8F, pivotZ));
        cloth.addOrReplaceChild(mailName,
                CubeListBuilder.create().texOffs(150, 192).addBox(-11F, 0F, mailZ, 22, 7, 1),
                PartPose.ZERO);
    }

    /** Long cape hanging from the shoulder pads down the back; the pad clasps hold its top corners. */
    private static void addCape(PartDefinition root) {
        piece(root, "cape", 8, 128, -9F, -15F, 8F, 18, 26, 1, PartPose.ZERO);
    }

    /**
     * The arm that holds the portal staff points forward and never animates. MoCOgreModel animates the
     * stock left limb chain, so that chain is emptied and an identical static copy is built under the root.
     * The hand hangs under the end of the arm, so both form an L instead of one merged block.
     */
    private static void addStaffArm(PartDefinition root) {
        PartDefinition stockShoulder = root.addOrReplaceChild("left_shoulder",
                CubeListBuilder.create(), PartPose.offset(7F, -10F, 2F));
        PartDefinition stockArm = stockShoulder.addOrReplaceChild("left_arm",
                CubeListBuilder.create(), PartPose.offset(6F, -1F, 1F));
        PartDefinition stockHand = stockArm.addOrReplaceChild("left_hand",
                CubeListBuilder.create(), PartPose.offset(3F, 8F, -1F));
        stockHand.addOrReplaceChild("left_elbow", CubeListBuilder.create(), PartPose.offset(0F, 2.5F, 4F));

        PartDefinition shoulder = root.addOrReplaceChild("staff_shoulder",
                CubeListBuilder.create().texOffs(96, 31).addBox(0F, -3F, -4F, 8, 7, 8),
                PartPose.offset(7F, -10F, 2F));
        PartDefinition arm = shoulder.addOrReplaceChild("staff_arm",
                CubeListBuilder.create().texOffs(100, 66).addBox(0F, 0F, -4F, 6, 9, 8),
                PartPose.offsetAndRotation(7F, -1F, 1F, STAFF_ARM_PITCH, 0F, 0F));
        PartDefinition hand = arm.addOrReplaceChild("staff_hand",
                CubeListBuilder.create().texOffs(96, 46).addBox(-4F, 0F, -4F, 8, 12, 8),
                PartPose.offsetAndRotation(3F, 10F, 4F, -STAFF_ARM_PITCH, 0F, 0F));
        hand.addOrReplaceChild("staff_elbow",
                CubeListBuilder.create().texOffs(86, 64).addBox(-2F, -1.5F, -0.5F, 4, 3, 1),
                PartPose.offset(0F, 2.5F, 4F));

        piece(shoulder, "staff_shoulder_plate", 0, 176, 1.5F, -2F, -6F, 5, 5, 2, PartPose.ZERO);
        piece(shoulder, "staff_pad", 88, 192, -1F, -7F, -5F, 10, 4, 10, PartPose.ZERO);
        piece(shoulder, "staff_clasp", 0, 209, 1F, -6F, 5F, 3, 3, 2, PartPose.ZERO);
        crystals(shoulder, "staff_shoulder_crystal", STAFF_SHOULDER_CRYSTALS);
        crystals(arm, "staff_arm_crystal", STAFF_ARM_CRYSTALS);
        crystals(hand, "staff_hand_crystal", STAFF_HAND_CRYSTALS);
        claws(hand, "staff");
        addPortalStaff(hand);
    }

    /** Tall segmented staff through the fist: pole down to the ground, ring, stone cap and green gem on top. */
    private static void addPortalStaff(PartDefinition hand) {
        piece(hand, "staff_pole", 0, 128, -1F, -14F, -1F, 2, 45, 2, PartPose.ZERO);
        piece(hand, "staff_ring", 22, 176, -2F, -16F, -2F, 4, 2, 4, PartPose.ZERO);
        piece(hand, "staff_cap", 194, 128, -2F, -21F, -2F, 4, 5, 4, PartPose.ZERO);
        piece(hand, "staff_gem", 38, 176, -1.5F, -24F, -1.5F, 3, 3, 3, PartPose.ZERO);
    }

    /** Three parallel light blue claws jutting forward from the knuckles of a hand, like Wolverine's. */
    private static void claws(PartDefinition hand, String prefix) {
        for (int i = 0; i < CLAW_X.length; i++) {
            piece(hand, prefix + "_claw_" + i, 128, 192, CLAW_X[i], 7F, -14F, 1, 1, 10, PartPose.ZERO);
        }
    }

    private static void crystals(PartDefinition parent, String prefix, float[][] placements) {
        for (int i = 0; i < placements.length; i++) {
            float[] placement = placements[i];
            int kind = (int) placement[3];
            int[] uv = CRYSTAL_UV[kind];
            int[] size = CRYSTAL_SIZE[kind];
            piece(parent, prefix + "_" + i, uv[0], uv[1], placement[0], placement[1], placement[2],
                    size[0], size[1], size[2], PartPose.ZERO);
        }
    }

    private static void piece(PartDefinition parent, String name, int u, int v, float x, float y, float z,
                              int width, int height, int depth, PartPose pose) {
        parent.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, width, height, depth), pose);
    }
}