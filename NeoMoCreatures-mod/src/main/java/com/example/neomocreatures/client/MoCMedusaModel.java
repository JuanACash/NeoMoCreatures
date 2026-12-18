package com.example.neomocreatures.client;

import com.example.neomocreatures.entity.medusa.MoCMedusaEntity;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Medusa model (never released in the original Mo' Creatures; built from the wiki renders):
 * a staircase of four coils with a long tail, a humanoid upper body with armour, two
 * switchable faces (calm / monstrous) and hair made of articulated snakes.
 * Texture layout is 128x128.
 */
public class MoCMedusaModel<T extends MoCMedusaEntity> extends HierarchicalModel<T> {

    /** One hair snake: anchor on the head, base rotation, length and the curve of its joints. */
    private record SnakeSpec(String id, float x, float y, float z, float rx, float ry, float rz,
                             int segments, float bendX, float bendZ, float phase) {
    }

    private static final SnakeSpec[] SNAKES = {
            // Crown: rearing snakes curling in different directions
            new SnakeSpec("cr1", 0F, -8F, 1F, 0.1F, 0F, 0F, 6, 0.3F, 0.1F, 0F),
            new SnakeSpec("cr2", 2.8F, -8F, -1.2F, 0F, 0F, 0.28F, 5, 0.15F, 0.35F, 0.8F),
            new SnakeSpec("cr3", -2.8F, -8F, -1.2F, 0F, 0F, -0.28F, 5, 0.15F, -0.35F, 2.2F),
            new SnakeSpec("cr4", 2F, -8F, 2.2F, -0.35F, 0F, 0.4F, 5, -0.25F, 0.25F, 2F),
            new SnakeSpec("cr5", -2F, -8F, 2.2F, -0.35F, 0F, -0.4F, 5, -0.25F, -0.25F, 0.4F),
            new SnakeSpec("cr6", 0F, -8F, -3F, 0.7F, 0F, 0F, 4, 0.3F, 0F, 1F),
            // Sides: hanging down over the shoulders
            new SnakeSpec("sl1", 4.2F, -6.5F, -1F, 0.2F, 0F, 2.6F, 6, 0.1F, 0.45F, 0F),
            new SnakeSpec("sl2", 4.4F, -4.5F, 1F, 0F, 0F, 2.9F, 6, 0.1F, 0.4F, 1.5F),
            new SnakeSpec("sl3", 4.3F, -2.5F, 2F, -0.2F, 0F, 2.7F, 5, 0.1F, 0.35F, 3F),
            new SnakeSpec("sr1", -4.2F, -6.5F, -1F, 0.25F, 0F, -2.5F, 6, 0.1F, -0.45F, 2.4F),
            new SnakeSpec("sr2", -4.4F, -4.5F, 1F, 0F, 0F, -3F, 6, 0.1F, -0.4F, 0.6F),
            new SnakeSpec("sr3", -4.3F, -2.5F, 2F, -0.2F, 0F, -2.65F, 5, 0.1F, -0.35F, 4.1F),
            // Back: long snakes hanging down the back
            new SnakeSpec("bk1", -2.8F, -6F, 4F, -0.3F, 0F, 3.14F, 7, 0.35F, 0.15F, 0F),
            new SnakeSpec("bk2", -1F, -6.5F, 4.2F, -0.5F, 0F, 3F, 7, 0.4F, 0.1F, 1.2F),
            new SnakeSpec("bk3", 1.2F, -6F, 4.2F, -0.4F, 0F, -3.1F, 7, 0.4F, 0.1F, 2.4F),
            new SnakeSpec("bk4", 2.9F, -5.5F, 4F, -0.25F, 0F, 3.3F, 6, 0.35F, 0.2F, 3.6F),
            // Front: falling over the chest
            new SnakeSpec("fr1", 3.8F, -3F, -2.5F, 0.45F, 0F, 2.5F, 5, 0.1F, 0.4F, 0.5F),
            new SnakeSpec("fr2", -3.8F, -4F, -2.2F, 0.35F, 0F, -2.7F, 5, 0.1F, -0.4F, 2.2F)
    };

    private static final String[] COIL_NAMES = {"coil1", "coil2", "coil3", "coil4"};

    private static final float SNAKE_SEGMENT_LENGTH = 2F;
    private static final float SNAKE_BEND_FREQUENCY = 1.2F;
    private static final int SNAKE_TAPERED_SEGMENTS = 2;

    // Bust cups: small armour cups pitched so that, seen from the side, they form a "/" shape
    private static final float BUST_PITCH = -0.75F; // Negative X rotation: top towards the body, bottom forward
    private static final float BUST_OFFSET_X = 2.2F;
    private static final float BUST_OFFSET_Y = -4F;
    private static final float BUST_OFFSET_Z = -2.3F; // Pushed into the torso: only ~1 unit protrudes
    private static final CubeDeformation BUST_DEFORMATION = new CubeDeformation(0.1F);

    private static final float SLITHER_SPEED = 0.08F;
    private static final float SLITHER_PHASE_STEP = 0.7F;
    private static final float IDLE_SLITHER_AMPLITUDE = 0.5F;
    private static final float MOVING_SLITHER_AMPLITUDE = 1.0F;

    private static final float ARM_SWING_SPEED = 0.6662F;
    private static final float SNAKE_CALM_SPEED = 0.09F;
    private static final float SNAKE_AGGRESSIVE_SPEED = 0.18F;

    private final ModelPart root;
    private final ModelPart torso;
    private final ModelPart head;
    private final ModelPart faceCalm;
    private final ModelPart faceAngry;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart tail1;
    private final ModelPart tail2;
    private final ModelPart tail3;
    private final ModelPart[] coils = new ModelPart[COIL_NAMES.length];
    private final ModelPart[][] snakeChains = new ModelPart[SNAKES.length][];
    private final ModelPart[] snakeHeads = new ModelPart[SNAKES.length];
    private final ModelPart[] snakeTongues = new ModelPart[SNAKES.length];

    public MoCMedusaModel(ModelPart root) {
        this.root = root;
        this.torso = root.getChild("torso");
        this.head = this.torso.getChild("head");
        this.faceCalm = this.head.getChild("face_calm");
        this.faceAngry = this.head.getChild("face_angry");
        this.rightArm = this.torso.getChild("r_arm");
        this.leftArm = this.torso.getChild("l_arm");
        this.tail1 = root.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
        for (int i = 0; i < COIL_NAMES.length; i++) {
            this.coils[i] = root.getChild(COIL_NAMES[i]);
        }
        for (int k = 0; k < SNAKES.length; k++) {
            SnakeSpec spec = SNAKES[k];
            this.snakeChains[k] = new ModelPart[spec.segments()];
            ModelPart cursor = this.head;
            for (int i = 0; i < spec.segments(); i++) {
                cursor = cursor.getChild(segmentName(spec.id(), i));
                this.snakeChains[k][i] = cursor;
            }
            this.snakeHeads[k] = cursor.getChild(spec.id() + "_head");
            this.snakeTongues[k] = this.snakeHeads[k].getChild(spec.id() + "_tongue");
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        addCoil(root, "coil1", 3F, 24F, 1.5F, 12, 5, 12, 0, 0, 48, 0, 68, 0);
        addCoil(root, "coil2", 1F, 19F, 0.5F, 11, 5, 11, 74, 0, 0, 17, 68, 0);
        addCoil(root, "coil3", -1F, 14F, -0.5F, 10, 4, 10, 18, 17, 58, 17, 74, 17);
        addCoil(root, "coil4", -3F, 10F, -1.5F, 9, 4, 9, 80, 17, 0, 31, 74, 17);
        addTail(root);

        PartDefinition torso = root.addOrReplaceChild("torso", CubeListBuilder.create(),
                PartPose.offset(-3F, 6F, -1.5F));
        torso.addOrReplaceChild("waist",
                CubeListBuilder.create().texOffs(42, 48).addBox(-3.5F, -5F, -2F, 7, 5, 4),
                PartPose.ZERO);
        addChest(torso);
        addHead(torso);
        addArm(torso, "r", -1F, false);
        addArm(torso, "l", 1F, true);

        return LayerDefinition.create(mesh, 128, 128);
    }

    /** A body coil with a lighter belly plate in front and a ridge on its back. */
    private static void addCoil(PartDefinition root, String name, float x, float y, float z,
                                int w, int h, int d, int u, int v, int bellyU, int bellyV,
                                int ridgeU, int ridgeV) {
        PartDefinition coil = root.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(u, v).addBox(-w / 2F, -h, -d / 2F, w, h, d),
                PartPose.offset(x, y, z));
        coil.addOrReplaceChild(name + "_belly",
                CubeListBuilder.create().texOffs(bellyU, bellyV)
                        .addBox(-(w - 3) / 2F, -h + 0.5F, -d / 2F - 1F, w - 3, h - 1, 1),
                PartPose.ZERO);
        coil.addOrReplaceChild(name + "_ridge",
                CubeListBuilder.create().texOffs(ridgeU, ridgeV)
                        .addBox(-1F, -h + 0.5F, d / 2F, 2, h - 1, 1),
                PartPose.ZERO);
    }

    /** Long horizontal tail in three tapering sections that rises at the tip. */
    private static void addTail(PartDefinition root) {
        PartDefinition tail1 = root.addOrReplaceChild("tail1",
                CubeListBuilder.create().texOffs(14, 31).addBox(-3.5F, -5F, 0F, 7, 5, 12),
                PartPose.offset(3F, 24F, 5.5F));
        tail1.addOrReplaceChild("tail1_ridge",
                CubeListBuilder.create().texOffs(0, 48).addBox(-0.5F, -6F, 1F, 1, 1, 10),
                PartPose.ZERO);
        PartDefinition tail2 = tail1.addOrReplaceChild("tail2",
                CubeListBuilder.create().texOffs(52, 31).addBox(-2.5F, -4F, 0F, 5, 4, 11),
                PartPose.offsetAndRotation(0F, 0F, 12F, 0.05F, 0F, 0F));
        tail2.addOrReplaceChild("tail2_ridge",
                CubeListBuilder.create().texOffs(22, 48).addBox(-0.5F, -5F, 1F, 1, 1, 9),
                PartPose.ZERO);
        tail2.addOrReplaceChild("tail3",
                CubeListBuilder.create().texOffs(84, 31).addBox(-1.5F, -3F, 0F, 3, 3, 10),
                PartPose.offsetAndRotation(0F, -0.5F, 11F, 0.2F, 0F, 0F));
    }

    /** Chest with separated, outward-angled armour cups (cleavage), an under-bust band and straps. */
    private static void addChest(PartDefinition torso) {
        PartDefinition chest = torso.addOrReplaceChild("chest",
                CubeListBuilder.create().texOffs(64, 48).addBox(-4F, -7F, -2.5F, 8, 7, 5),
                PartPose.offset(0F, -5F, 0F));
        // Right cup (viewer's left): pitched on X only, facing straight ahead
        chest.addOrReplaceChild("bust_r",
                CubeListBuilder.create().texOffs(90, 48)
                        .addBox(-1.5F, -1.5F, -1F, 3, 3, 2, BUST_DEFORMATION),
                PartPose.offsetAndRotation(-BUST_OFFSET_X, BUST_OFFSET_Y, BUST_OFFSET_Z,
                        BUST_PITCH, 0F, 0F));
        // Left cup (viewer's right): same pose, mirrored texture only
        chest.addOrReplaceChild("bust_l",
                CubeListBuilder.create().texOffs(90, 48).mirror()
                        .addBox(-1.5F, -1.5F, -1F, 3, 3, 2, BUST_DEFORMATION),
                PartPose.offsetAndRotation(BUST_OFFSET_X, BUST_OFFSET_Y, BUST_OFFSET_Z,
                        BUST_PITCH, 0F, 0F));
        chest.addOrReplaceChild("bra_band",
                CubeListBuilder.create().texOffs(100, 48)
                        .addBox(-4F, -2F, -2.5F, 8, 1, 5, new CubeDeformation(0.35F)),
                PartPose.ZERO);
        chest.addOrReplaceChild("strap_r",
                CubeListBuilder.create().texOffs(0, 60).addBox(-0.5F, 0F, -0.5F, 1, 2, 1),
                PartPose.offset(-3.3F, -7F, -2.2F));
        chest.addOrReplaceChild("strap_l",
                CubeListBuilder.create().texOffs(4, 60).addBox(-0.5F, 0F, -0.5F, 1, 2, 1),
                PartPose.offset(3.3F, -7F, -2.2F));
    }

    /**
     * Head pivot holding two interchangeable faces (only one is visible at a time),
     * the hair cap, the hair curtain and every hair snake.
     */
    private static void addHead(PartDefinition torso) {
        PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create(),
                PartPose.offset(0F, -12F, 0F));
        head.addOrReplaceChild("face_calm",
                CubeListBuilder.create().texOffs(8, 60).addBox(-4F, -8F, -4F, 8, 8, 8),
                PartPose.ZERO);
        head.addOrReplaceChild("face_angry",
                CubeListBuilder.create().texOffs(40, 60).addBox(-4F, -8F, -4F, 8, 8, 8),
                PartPose.ZERO);
        head.addOrReplaceChild("hair_cap",
                CubeListBuilder.create().texOffs(72, 60)
                        .addBox(-4F, -8F, -4F, 8, 8, 8, new CubeDeformation(0.6F)),
                PartPose.ZERO);
        head.addOrReplaceChild("hair_back",
                CubeListBuilder.create().texOffs(104, 60).addBox(-4.5F, -6F, 3.6F, 9, 8, 2),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0.05F, 0F, 0F));
        for (SnakeSpec spec : SNAKES) {
            addSnake(head, spec);
        }
    }

    /** Player-style arm: a single block with a plain hand, plus a two-plate pauldron. */
    private static void addArm(PartDefinition torso, String side, float sign, boolean mirrored) {
        PartDefinition arm = torso.addOrReplaceChild(side + "_arm",
                mirrored(CubeListBuilder.create().texOffs(0, 76), mirrored)
                        .addBox(-2F, -2F, -2F, 4, 12, 4),
                PartPose.offsetAndRotation(6F * sign, -11F, 0F, 0F, 0F, -0.08F * sign));
        arm.addOrReplaceChild(side + "_pauldron_a",
                mirrored(CubeListBuilder.create().texOffs(16, 76), mirrored)
                        .addBox(-3F, -3.5F, -3F, 6, 3, 6),
                PartPose.offset(0.8F * sign, 0F, 0F));
        arm.addOrReplaceChild(side + "_pauldron_b",
                mirrored(CubeListBuilder.create().texOffs(40, 76), mirrored)
                        .addBox(-2.5F, -0.5F, -2.5F, 5, 2, 5),
                PartPose.offset(0.8F * sign, 0F, 0F));
    }

    private static CubeListBuilder mirrored(CubeListBuilder builder, boolean mirrored) {
        return mirrored ? builder.mirror() : builder;
    }

    /** Hair snake: a chain of small segments that bend in a wave, ending in a head with a tongue. */
    private static void addSnake(PartDefinition parent, SnakeSpec spec) {
        PartDefinition current = parent;
        int count = spec.segments();
        for (int i = 0; i < count; i++) {
            CubeDeformation deformation = i >= count - SNAKE_TAPERED_SEGMENTS
                    ? new CubeDeformation(-0.25F) : CubeDeformation.NONE;
            PartPose pose = i == 0
                    ? PartPose.offsetAndRotation(spec.x(), spec.y(), spec.z(), spec.rx(), spec.ry(), spec.rz())
                    : PartPose.offsetAndRotation(0F, -SNAKE_SEGMENT_LENGTH, 0F, bendX(spec, i - 1), 0F, bendZ(spec, i - 1));
            current = current.addOrReplaceChild(segmentName(spec.id(), i),
                    CubeListBuilder.create().texOffs(60, 76).addBox(-1F, -2F, -1F, 2, 2, 2, deformation),
                    pose);
        }
        PartDefinition snakeHead = current.addOrReplaceChild(spec.id() + "_head",
                CubeListBuilder.create().texOffs(68, 76).addBox(-1F, -2F, -2F, 2, 2, 3),
                PartPose.offsetAndRotation(0F, -SNAKE_SEGMENT_LENGTH, 0F,
                        bendX(spec, count - 1), 0F, bendZ(spec, count - 1)));
        snakeHead.addOrReplaceChild(spec.id() + "_nose",
                CubeListBuilder.create().texOffs(78, 76).addBox(-0.5F, -1.5F, -3F, 1, 1, 1),
                PartPose.ZERO);
        snakeHead.addOrReplaceChild(spec.id() + "_tongue",
                CubeListBuilder.create().texOffs(82, 76).addBox(-0.5F, -0.75F, -5F, 1F, 0F, 2F),
                PartPose.ZERO);
    }

    private static String segmentName(String id, int index) {
        return id + "_" + index;
    }

    private static float bendX(SnakeSpec spec, int joint) {
        return spec.bendX() * Mth.cos(joint * SNAKE_BEND_FREQUENCY + spec.phase());
    }

    private static float bendZ(SnakeSpec spec, int joint) {
        return spec.bendZ() * Mth.sin(joint * SNAKE_BEND_FREQUENCY + spec.phase());
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);

        boolean aggressive = entity.isAngry();
        this.faceCalm.visible = !aggressive;
        this.faceAngry.visible = aggressive;

        this.animateBody(limbSwing, limbSwingAmount, ageInTicks);
        this.animateHead(netHeadYaw, headPitch);
        this.animateArms(limbSwing, limbSwingAmount, ageInTicks);
        this.animateSnakes(ageInTicks, aggressive);
    }

    /** Slithering: every coil swings sideways with a phase delay and the tail whips behind. */
    private void animateBody(float limbSwing, float limbSwingAmount, float ageInTicks) {
        float moving = Mth.clamp(limbSwingAmount, 0.0F, 1.0F);
        float amplitude = IDLE_SLITHER_AMPLITUDE + moving * MOVING_SLITHER_AMPLITUDE;
        float time = ageInTicks * SLITHER_SPEED + limbSwing * 0.6F;

        for (int i = 0; i < this.coils.length; i++) {
            this.coils[i].x += Mth.sin(time - i * SLITHER_PHASE_STEP) * amplitude;
        }
        this.tail1.x += Mth.sin(time) * amplitude;

        float upperPhase = time - this.coils.length * SLITHER_PHASE_STEP;
        this.torso.x += Mth.sin(upperPhase) * amplitude;
        this.torso.zRot += Mth.sin(upperPhase) * 0.02F;

        float whip = 1.0F + moving;
        this.tail1.yRot += Mth.sin(time + 0.8F) * 0.2F * whip;
        this.tail2.yRot += Mth.sin(time + 0.5F) * 0.25F * whip;
        this.tail3.yRot += Mth.sin(time + 0.2F) * 0.3F * whip;
    }

    private void animateHead(float netHeadYaw, float headPitch) {
        this.head.yRot += netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot += headPitch * Mth.DEG_TO_RAD;
    }

    /** Player-style arm swing (opposite arms, forward and back) plus a gentle idle sway. */
    private void animateArms(float limbSwing, float limbSwingAmount, float ageInTicks) {
        float swing = Mth.cos(limbSwing * ARM_SWING_SPEED) * limbSwingAmount;
        this.rightArm.xRot -= swing;
        this.leftArm.xRot += swing;

        float sway = Mth.sin(ageInTicks * 0.067F) * 0.05F;
        float spread = Mth.cos(ageInTicks * 0.09F) * 0.04F;
        this.rightArm.xRot += sway;
        this.leftArm.xRot -= sway;
        this.rightArm.zRot += spread;
        this.leftArm.zRot -= spread;
    }

    /** Each snake sways with a travelling wave; they thrash and flick tongues when aggressive. */
    private void animateSnakes(float ageInTicks, boolean aggressive) {
        float speed = aggressive ? SNAKE_AGGRESSIVE_SPEED : SNAKE_CALM_SPEED;
        for (int k = 0; k < this.snakeChains.length; k++) {
            ModelPart[] chain = this.snakeChains[k];
            for (int j = 0; j < chain.length; j++) {
                float wave = ageInTicks * speed + k * 1.1F - j * 0.6F;
                chain[j].xRot += Mth.sin(wave) * 0.06F;
                chain[j].zRot += Mth.cos(wave) * 0.07F;
            }
            this.snakeHeads[k].xRot += Mth.sin(ageInTicks * 0.11F + k) * 0.1F;
            this.snakeTongues[k].visible = aggressive || ((int) (ageInTicks / 4F) + k * 3) % 9 < 2;
        }
    }
}