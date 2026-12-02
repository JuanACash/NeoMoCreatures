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
 * Model layer of the Fire Ogre Prince, built from the reference renders.
 * <p>
 * It extends the base ogre geometry ({@link MoCOgreModel#createBodyMesh(boolean)}, without the stock
 * hammers): the prince's own pieces are attached as children of the existing parts, so they animate
 * with them and {@link MoCOgreModel} needs no changes. The texture is a 256x256 atlas whose top-left
 * 128x128 quarter is the regular ogre layout.
 */
public final class MoCFireOgrePrinceLayer {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID, "moc_fire_ogre_prince"), "main");

    private static final int TEXTURE_SIZE = 256;

    private static final float[] CROWN_SPIKE_X = {-6F, -3F, 0F, 3F, 5F};
    private static final boolean[] CROWN_SPIKE_TALL = {true, false, true, false, true};
    private static final float[] CROWN_SIDE_SPIKE_Z = {-3F, 0F, 3F};
    private static final float[] CLEAVER_TOOTH_Z = {-23F, -19F, -15F, -11F, -7F};
    private static final float[] CANNON_BAND_Z = {-8F, -11F};

    /** Stock face parts of both heads. MoCOgreModel looks them up by name, so they stay (empty) and the face is rebuilt as children. */
    private static final String[] STOCK_FACE_PARTS = {
            "head2_chin", "head2_lip", "head2_left_tusk", "head2_right_tusk", "head2_nose", "head2_nose_bridge",
            "head2_brow", "head2_right_horn", "head2_left_horn", "head2_diamond_horn",
            "head3_right_ear", "head3_left_ear", "head3_eyelid", "head3_nose", "head3_brow", "head3_hair",
            "head3_lip", "head3_right_tusk", "head3_right_tooth", "head3_left_tooth", "head3_left_tusk",
            "head3_ring_hole", "head3_ring"};

    private MoCFireOgrePrinceLayer() {
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = MoCOgreModel.createBodyMesh(false);
        PartDefinition root = mesh.getRoot();

        PartDefinition rightShoulder = root.getChild("right_shoulder");
        PartDefinition rightArm = rightShoulder.getChild("right_arm");
        PartDefinition rightHand = rightArm.getChild("right_hand");

        prepareTwinHeads(root);
        addHeadArmor(root.getChild("head2"), "head2");
        addHeadArmor(root.getChild("head3"), "head3");

        // Shoulder caps and arm guards (black on the right side, dark red cap on the left shoulder)
        piece(rightShoulder, "right_pad", 176, 128, -1F, -7F, -5F, 10, 4, 10, PartPose.ZERO);
        piece(rightArm, "right_arm_guard", 84, 128, -1.5F, 1F, -5F, 9, 6, 10, PartPose.ZERO);

        addBandolier(root, rightShoulder);

        // Belt, same offset as the stomach
        piece(root, "belt", 8, 128, -11.5F, -0.5F, -6.5F, 23, 3, 15, PartPose.offset(0F, 5F, 0F));

        addWaistCloth(root);
        addDecoratedPanels(root);

        addCleaver(rightHand);
        addCannon(root);
        addCannonArm(root);

        return LayerDefinition.create(mesh, TEXTURE_SIZE, TEXTURE_SIZE);
    }

    /** Both heads get the same cube UV and an identical face, so the two heads look exactly alike. */
    private static void prepareTwinHeads(PartDefinition root) {
        for (String name : STOCK_FACE_PARTS) {
            root.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
        }
        root.addOrReplaceChild("head3",
                CubeListBuilder.create().texOffs(0, 0).addBox(-5F, -12F, -6F, 10, 12, 12),
                PartPose.offset(7F, -13F, 0F));
    }

    /** Spiked iron crown and two black horns, children of the head so they turn with it. */
    private static void addHeadArmor(PartDefinition head, String name) {
        piece(head, name + "_crown_front", 84, 147, -6F, -13F, -7F, 12, 2, 1, PartPose.ZERO);
        piece(head, name + "_crown_back", 84, 147, -6F, -13F, 6F, 12, 2, 1, PartPose.ZERO);
        piece(head, name + "_crown_left", 150, 128, 5F, -13F, -6F, 1, 2, 12, PartPose.ZERO);
        piece(head, name + "_crown_right", 150, 128, -6F, -13F, -6F, 1, 2, 12, PartPose.ZERO);

        for (int i = 0; i < CROWN_SPIKE_X.length; i++) {
            spike(head, name + "_spike_front_" + i, CROWN_SPIKE_X[i], -7F, CROWN_SPIKE_TALL[i]);
            spike(head, name + "_spike_back_" + i, CROWN_SPIKE_X[i], 6F, CROWN_SPIKE_TALL[i]);
        }
        for (int i = 0; i < CROWN_SIDE_SPIKE_Z.length; i++) {
            boolean tall = CROWN_SIDE_SPIKE_Z[i] == 0F;
            spike(head, name + "_spike_left_" + i, 5F, CROWN_SIDE_SPIKE_Z[i], tall);
            spike(head, name + "_spike_right_" + i, -6F, CROWN_SIDE_SPIKE_Z[i], tall);
        }

        addFace(head, name);
        horn(head, name + "_horn_left", -1F);
        horn(head, name + "_horn_right", 1F);
    }

    private static void spike(PartDefinition head, String name, float x, float z, boolean tall) {
        if (tall) {
            piece(head, name, 72, 147, x, -17F, z, 1, 4, 1, PartPose.ZERO);
        } else {
            piece(head, name, 76, 147, x, -16F, z, 1, 3, 1, PartPose.ZERO);
        }
    }

    /** Forehead horn like the single-headed ogres: it juts forward from the brow, then rises and curves back and inwards. {@code side} is -1 for the left horn, 1 for the right. */
    private static void horn(PartDefinition head, String name, float side) {
        float x = side * 3.5F - 1F;
        piece(head, name + "_forward", 136, 200, x, -11F, -11F, 2, 2, 5, PartPose.ZERO);
        piece(head, name + "_rise", 204, 170, x, -15F, -11F, 2, 4, 2, PartPose.ZERO);
        piece(head, name + "_curve", 204, 170, x - side * 0.5F, -19F, -10.5F, 2, 4, 2, PartPose.ZERO);
        piece(head, name + "_tip", 80, 147, x + 0.5F - side, -22F, -10F, 1, 3, 1, PartPose.ZERO);
    }

    /** Shared face of both heads, as children of the head so it follows every head rotation. Tusks are twice as long as the stock ones. */
    private static void addFace(PartDefinition head, String name) {
        piece(head, name + "_chin", 21, 24, -3F, -5F, -8F, 6, 3, 3, PartPose.rotation(0.2617994F, 0F, 0F));
        piece(head, name + "_lip", 0, 24, -4F, -5F, -8F, 8, 2, 2, PartPose.ZERO);
        piece(head, name + "_nose", 116, 0, -2F, -7F, -7F, 4, 2, 2, PartPose.rotation(0.0872665F, 0F, 0F));
        piece(head, name + "_nose_bridge", 116, 4, -1F, -7F, -8F, 2, 2, 1, PartPose.rotation(-0.1745329F, 0F, 0F));
        piece(head, name + "_brow", 80, 24, -4F, -10.5F, -8F, 8, 3, 2, PartPose.rotation(-0.0872665F, 0F, 0F));
        piece(head, name + "_tusk_left", 224, 170, 2.5F, -7F, -6.5F, 1, 2, 1, PartPose.rotation(0.1745329F, 0F, 0F));
        piece(head, name + "_tusk_right", 224, 170, -3.5F, -7F, -6.5F, 1, 2, 1, PartPose.rotation(0.1745329F, 0F, 0F));
    }

    /** Serrated cleaver held by the right hand, pointing forwards. */
    private static void addCleaver(PartDefinition hand) {
        piece(hand, "cleaver_blade", 12, 170, -0.5F, 5F, -24F, 1, 7, 20, PartPose.ZERO);
        piece(hand, "cleaver_guard", 166, 170, -1.5F, 3F, -6F, 3, 6, 2, PartPose.ZERO);
        for (int i = 0; i < CLEAVER_TOOTH_Z.length; i++) {
            piece(hand, "cleaver_tooth_" + i, 228, 170, -0.5F, 12F, CLEAVER_TOOTH_Z[i], 1, 1, 2, PartPose.ZERO);
        }
    }

    /** Plain waist cloth, hanging from the belt. Rebuilt in place so it keeps the walk sway. */
    private static void addWaistCloth(PartDefinition root) {
        piece(root, "loin_cloth", 76, 200, -9F, 0F, -2F, 18, 9, 2, PartPose.offset(0F, 8F, -4F));
        piece(root, "butt_cover", 76, 200, -9F, 0F, 0F, 18, 9, 2, PartPose.offset(0F, 8F, 6F));
    }

    /** Decorated panels worn higher than the waist cloth, over the belt. */
    private static void addDecoratedPanels(PartDefinition root) {
        piece(root, "belly_panel_front", 48, 200, -6F, 4F, -8.5F, 12, 14, 2, PartPose.ZERO);
        piece(root, "belly_panel_back", 48, 200, -6F, 4F, 8.5F, 12, 14, 2, PartPose.ZERO);
    }

    /** Bandolier over the right shoulder: diagonal straps on the chest and the back, joined across the shoulder; it ends at the cannon. */
    private static void addBandolier(PartDefinition root, PartDefinition rightShoulder) {
        PartDefinition chest = root.getChild("chest");
        PartPose tilt = PartPose.offsetAndRotation(0.85F, -12F, 0F, 0F, 0F, -1.07F);
        chest.addOrReplaceChild("strap_back",
                CubeListBuilder.create().texOffs(0, 170).addBox(-1.5F, -13F, 5.7F, 3, 26, 3), tilt);
        chest.addOrReplaceChild("strap_front",
                CubeListBuilder.create().texOffs(0, 200).addBox(-1.5F, -13F, -8.3F, 3, 26, 1), tilt);
        piece(rightShoulder, "strap_bridge", 8, 200, 3F, -8F, -1.3F, 3, 1, 8, PartPose.ZERO);
        piece(rightShoulder, "strap_drop_back", 116, 200, 3F, -8F, 3.7F, 3, 7, 3, PartPose.ZERO);
    }

    /**
     * The cannon arm never moves. MoCOgreModel animates the stock left limb chain, so that chain is emptied
     * and an identical static copy, raised and opened outwards, is built directly under the root.
     */
    private static void addCannonArm(PartDefinition root) {
        PartDefinition stockShoulder = root.addOrReplaceChild("left_shoulder",
                CubeListBuilder.create(), PartPose.offset(7F, -10F, 2F));
        PartDefinition stockArm = stockShoulder.addOrReplaceChild("left_arm",
                CubeListBuilder.create(), PartPose.offset(6F, -1F, 1F));
        PartDefinition stockHand = stockArm.addOrReplaceChild("left_hand",
                CubeListBuilder.create(), PartPose.offset(3F, 8F, -1F));
        stockHand.addOrReplaceChild("left_elbow", CubeListBuilder.create(), PartPose.offset(0F, 2.5F, 4F));

        PartDefinition shoulder = root.addOrReplaceChild("cannon_shoulder",
                CubeListBuilder.create().texOffs(96, 31).addBox(0F, -3F, -4F, 8, 7, 8),
                PartPose.offset(7F, -10F, 2F));
        PartDefinition arm = shoulder.addOrReplaceChild("cannon_arm",
                CubeListBuilder.create().texOffs(100, 66).addBox(0F, 0F, -4F, 6, 9, 8),
                PartPose.offsetAndRotation(6F, -2F, 1F, 0F, 0F, -0.5F));
        PartDefinition hand = arm.addOrReplaceChild("cannon_hand",
                CubeListBuilder.create().texOffs(96, 46).addBox(-4F, 0F, -4F, 8, 12, 8),
                PartPose.offset(3F, 8F, -1F));
        hand.addOrReplaceChild("cannon_elbow",
                CubeListBuilder.create().texOffs(86, 64).addBox(-2F, -1.5F, -0.5F, 4, 3, 1),
                PartPose.offset(0F, 2.5F, 4F));

        piece(shoulder, "left_pad", 216, 128, -1F, -7F, -5F, 10, 4, 10, PartPose.ZERO);
        piece(arm, "left_arm_guard", 84, 128, -1.5F, 1F, -5F, 9, 6, 10, PartPose.ZERO);
    }

    /** Black cannon on the left flank, in the gap under the raised arm, pointing forwards. The bandolier ends on its barrel and a flank strap links both sides. */
    private static void addCannon(PartDefinition root) {
        piece(root, "cannon_breech", 140, 170, 9.5F, -5F, -3F, 7, 7, 6, PartPose.ZERO);
        piece(root, "cannon_barrel", 88, 170, 11F, -3.5F, -13F, 4, 4, 10, PartPose.ZERO);
        piece(root, "cannon_muzzle", 176, 170, 10F, -4.5F, -15F, 6, 6, 2, PartPose.ZERO);
        for (int i = 0; i < CANNON_BAND_Z.length; i++) {
            piece(root, "cannon_band_" + i, 212, 170, 10.5F, -4F, CANNON_BAND_Z[i], 5, 5, 1, PartPose.ZERO);
        }
        piece(root, "cannon_flank_strap", 54, 170, 11F, -2F, -8F, 1, 3, 16, PartPose.ZERO);
    }

    private static void piece(PartDefinition parent, String name, int u, int v, float x, float y, float z,
                              int width, int height, int depth, PartPose pose) {
        parent.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, width, height, depth), pose);
    }
}