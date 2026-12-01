package com.example.neomocreatures.client;

import com.example.neomocreatures.NeoMoCreatures;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/**
 * Model layer of the Green Ogre Prince, built from the reference renders.
 * <p>
 * It extends the base ogre geometry ({@link MoCOgreModel#createBodyMesh(boolean)}, without the stock
 * hammers) instead of copying it: the prince's own pieces are attached as children of the existing
 * parts, so they animate with them and {@link MoCOgreModel} needs no changes to render it.
 * The texture is a 256x256 atlas whose top-left 128x128 quarter is the regular ogre layout.
 */
public final class MoCGreenOgrePrinceLayer {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID, "moc_green_ogre_prince"), "main");

    private static final int TEXTURE_SIZE = 256;

    private MoCGreenOgrePrinceLayer() {
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = MoCOgreModel.createBodyMesh(false);
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.getChild("head");
        PartDefinition rightShoulder = root.getChild("right_shoulder");
        PartDefinition leftShoulder = root.getChild("left_shoulder");
        PartDefinition rightArm = rightShoulder.getChild("right_arm");
        PartDefinition leftArm = leftShoulder.getChild("left_arm");
        PartDefinition rightWeaponRoot = rightArm.getChild("right_hand").getChild("right_weapon_root");
        PartDefinition leftWeaponRoot = leftArm.getChild("left_hand").getChild("left_weapon_root");
        PartDefinition rightHand = rightArm.getChild("right_hand");
        PartDefinition leftHand = leftArm.getChild("left_hand");
        PartDefinition rightLeg = root.getChild("right_thigh").getChild("right_leg");
        PartDefinition leftLeg = root.getChild("left_thigh").getChild("left_leg");

        removeBaseHornsAndHair(root);

        // Crown, beard and hair tail (children of the head, so they turn with it)
        piece(head, "crown_front", 196, 67, -7F, -14F, -7F, 14, 2, 1, PartPose.ZERO);
        piece(head, "crown_back", 196, 67, -7F, -14F, 6F, 14, 2, 1, PartPose.ZERO);
        piece(head, "crown_left", 168, 23, 6F, -14F, -6F, 1, 2, 12, PartPose.ZERO);
        piece(head, "crown_right", 168, 23, -7F, -14F, -6F, 1, 2, 12, PartPose.ZERO);
        piece(head, "crown_f0", 180, 37, -7F, -17F, -7F, 2, 3, 2, PartPose.ZERO);
        piece(head, "crown_b0", 180, 37, -7F, -17F, 5F, 2, 3, 2, PartPose.ZERO);
        piece(head, "crown_f1", 244, 56, -4F, -16F, -7F, 2, 2, 2, PartPose.ZERO);
        piece(head, "crown_b1", 244, 56, -4F, -16F, 5F, 2, 2, 2, PartPose.ZERO);
        piece(head, "crown_f2", 180, 37, -1F, -17F, -7F, 2, 3, 2, PartPose.ZERO);
        piece(head, "crown_b2", 180, 37, -1F, -17F, 5F, 2, 3, 2, PartPose.ZERO);
        piece(head, "crown_f3", 244, 56, 2F, -16F, -7F, 2, 2, 2, PartPose.ZERO);
        piece(head, "crown_b3", 244, 56, 2F, -16F, 5F, 2, 2, 2, PartPose.ZERO);
        piece(head, "crown_f4", 180, 37, 5F, -17F, -7F, 2, 3, 2, PartPose.ZERO);
        piece(head, "crown_b4", 180, 37, 5F, -17F, 5F, 2, 3, 2, PartPose.ZERO);
        piece(head, "crown_l0", 244, 56, 5F, -16F, -4F, 2, 2, 2, PartPose.ZERO);
        piece(head, "crown_r0", 244, 56, -7F, -16F, -4F, 2, 2, 2, PartPose.ZERO);
        piece(head, "crown_l1", 180, 37, 5F, -17F, -1F, 2, 3, 2, PartPose.ZERO);
        piece(head, "crown_r1", 180, 37, -7F, -17F, -1F, 2, 3, 2, PartPose.ZERO);
        piece(head, "crown_l2", 244, 56, 5F, -16F, 2F, 2, 2, 2, PartPose.ZERO);
        piece(head, "crown_r2", 244, 56, -7F, -16F, 2F, 2, 2, 2, PartPose.ZERO);
        piece(head, "beard_0", 234, 30, -4F, -1F, -8F, 2, 11, 2, PartPose.ZERO);
        piece(head, "beard_1", 228, 56, -2F, -1F, -8F, 2, 9, 2, PartPose.ZERO);
        piece(head, "beard_2", 242, 30, 0F, -1F, -8F, 2, 10, 2, PartPose.ZERO);
        piece(head, "beard_3", 236, 56, 2F, -1F, -8F, 2, 8, 2, PartPose.ZERO);
        piece(head, "hair_tail_a", 234, 43, -4F, -11F, 7F, 8, 10, 3, PartPose.ZERO);
        piece(head, "hair_tail_b", 234, 43, -4F, -1F, 9F, 8, 10, 3, PartPose.ZERO);

        // Right shoulder: neck-side plate (the obsidian is the base shoulder)
        // Right shoulder ring: front, back, top and bottom plates around the neck side of the shoulder
        piece(rightShoulder, "right_ring_front", 128, 200, 1F, -5F, -6F, 5, 11, 2, PartPose.ZERO);
        piece(rightShoulder, "right_ring_back", 128, 200, 1F, -5F, 4F, 5, 11, 2, PartPose.ZERO);
        piece(rightShoulder, "right_ring_top", 150, 200, 1F, -5F, -4F, 5, 2, 8, PartPose.ZERO);
        piece(rightShoulder, "right_ring_bottom", 180, 200, 1F, 4F, -4F, 5, 2, 8, PartPose.ZERO);

        // Right arm: obsidian guard, gold cuff and big framed plate on the outer face
        piece(rightArm, "right_arm_guard", 128, 150, -1F, 4F, -5F, 8, 3, 10, PartPose.ZERO);
        piece(rightHand, "right_hand_cuff", 170, 150, -5F, 1F, -5F, 10, 3, 10, PartPose.ZERO);
        piece(rightArm, "right_outer_plate", 128, 128, -3F, 5F, -4F, 2, 9, 8, PartPose.ZERO);
        piece(rightArm, "right_outer_frame_top", 128, 65, -4F, 5F, -4F, 1, 1, 8, PartPose.ZERO);
        piece(rightArm, "right_outer_frame_bottom", 128, 65, -4F, 13F, -4F, 1, 1, 8, PartPose.ZERO);
        piece(rightArm, "right_outer_frame_front", 176, 128, -4F, 6F, -4F, 1, 7, 1, PartPose.ZERO);
        piece(rightArm, "right_outer_frame_back", 176, 128, -4F, 6F, 3F, 1, 7, 1, PartPose.ZERO);

        // Left shoulder: neck-side plate (the obsidian is the base shoulder)
        // Left shoulder ring: front, back, top and bottom plates around the neck side of the shoulder
        piece(leftShoulder, "left_ring_front", 128, 200, 2F, -5F, -6F, 5, 11, 2, PartPose.ZERO);
        piece(leftShoulder, "left_ring_back", 128, 200, 2F, -5F, 4F, 5, 11, 2, PartPose.ZERO);
        piece(leftShoulder, "left_ring_top", 150, 200, 2F, -5F, -4F, 5, 2, 8, PartPose.ZERO);
        piece(leftShoulder, "left_ring_bottom", 180, 200, 2F, 4F, -4F, 5, 2, 8, PartPose.ZERO);

        // Left arm: obsidian guard, gold cuff and big framed plate on the outer face
        piece(leftArm, "left_arm_guard", 128, 150, -1F, 4F, -5F, 8, 3, 10, PartPose.ZERO);
        piece(leftHand, "left_hand_cuff", 170, 150, -5F, 1F, -5F, 10, 3, 10, PartPose.ZERO);
        piece(leftArm, "left_outer_plate", 128, 128, 7F, 5F, -4F, 2, 9, 8, PartPose.ZERO);
        piece(leftArm, "left_outer_frame_top", 128, 65, 9F, 5F, -4F, 1, 1, 8, PartPose.ZERO);
        piece(leftArm, "left_outer_frame_bottom", 128, 65, 9F, 13F, -4F, 1, 1, 8, PartPose.ZERO);
        piece(leftArm, "left_outer_frame_front", 176, 128, 9F, 6F, -4F, 1, 7, 1, PartPose.ZERO);
        piece(leftArm, "left_outer_frame_back", 176, 128, 9F, 6F, 3F, 1, 7, 1, PartPose.ZERO);

        // Hammers: a vertical pillar centred on each hand (it replaces the forearm, like in the render)
        addHammer(rightWeaponRoot, "right");
        addHammer(leftWeaponRoot, "left");

        // Belt and belly plate
        piece(root, "belt", 128, 0, -11.5F, -1.5F, -6.5F, 23, 8, 15, PartPose.ZERO);
        piece(root, "belly_plate", 204, 16, -6F, -2F, -8F, 12, 13, 2, PartPose.ZERO);
        piece(root, "belly_frame_top", 168, 43, -6F, -2F, -9F, 12, 1, 1, PartPose.ZERO);
        piece(root, "belly_frame_bottom", 168, 43, -6F, 10F, -9F, 12, 1, 1, PartPose.ZERO);
        piece(root, "belly_frame_left", 250, 30, 5F, -1F, -9F, 1, 11, 1, PartPose.ZERO);
        piece(root, "belly_frame_right", 250, 30, -6F, -1F, -9F, 1, 11, 1, PartPose.ZERO);

        // Right ankle chain
        piece(rightLeg, "right_ankle", 168, 45, -4.5F, 3F, -4.5F, 9, 5, 9, PartPose.ZERO);

        // Left ankle chain
        piece(leftLeg, "left_ankle", 168, 45, -4.5F, 3F, -4.5F, 9, 5, 9, PartPose.ZERO);

        // Loincloth, rebuilt in place (wider, stone) so it keeps the walk sway
        piece(root, "loin_cloth", 168, 59, -6F, 0F, -2F, 12, 8, 2, PartPose.offset(0F, 8F, -4F));
        piece(root, "butt_cover", 168, 59, -6F, 0F, 0F, 12, 8, 2, PartPose.offset(0F, 8F, 6F));

        return LayerDefinition.create(mesh, TEXTURE_SIZE, TEXTURE_SIZE);
    }

    /** Obsidian cap, gold bands and a framed gem shaft, centred on the hand so it hangs like the forearm armour. */
    /** A wooden handle gripped by the hand, entering the pillar at its upper gold band; the pillar hangs well in front of the arm. */
    /** A thick wooden handle gripped by the hand, entering the pillar at its upper gold band; the pillar hangs well in front of the arm. */
    private static void addHammer(PartDefinition weaponRoot, String side) {
        piece(weaponRoot, side + "_hammer_handle", 128, 222, -1.5F, 4.5F, -14F, 4, 4, 24, PartPose.ZERO);
        piece(weaponRoot, side + "_hammer_cap", 194, 31, -4.5F, -5.5F, -18F, 10, 4, 10, PartPose.ZERO);
        piece(weaponRoot, side + "_hammer_upper", 128, 38, -4.5F, -1.5F, -18F, 10, 4, 10, PartPose.ZERO);
        piece(weaponRoot, side + "_hammer_shaft", 128, 175, -4F, 2.5F, -17.5F, 9, 8, 9, PartPose.ZERO);
        piece(weaponRoot, side + "_hammer_lower", 128, 23, -4.5F, 10.5F, -18F, 10, 5, 10, PartPose.ZERO);
        piece(weaponRoot, side + "_hammer_base", 128, 52, -4.5F, 15.5F, -18F, 10, 3, 10, PartPose.ZERO);
    }

    /** The crown replaces the horns and the hair tail replaces the base hair. The parts stay (empty) because MoCOgreModel looks them up by name. */
    private static void removeBaseHornsAndHair(PartDefinition root) {
        for (String name : new String[] {"diamond_horn", "right_horn", "right_horn_tip", "left_horn", "left_horn_tip",
                "hair_rope", "hair_1", "hair_2", "hair_3"}) {
            root.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
        }
    }

    private static void piece(PartDefinition parent, String name, int u, int v, float x, float y, float z,
                              int width, int height, int depth, PartPose pose) {
        parent.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, width, height, depth), pose);
    }
}