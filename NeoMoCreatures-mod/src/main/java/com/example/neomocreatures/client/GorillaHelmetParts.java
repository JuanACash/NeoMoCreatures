package com.example.neomocreatures.client;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import com.example.neomocreatures.entity.gorilla.GorillaHelmet;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Helmet cubes of the gorilla head, textured from the gorilla sheet like the ostrich helmets. */
final class GorillaHelmetParts {

    private static final String PREFIX = "helmet_";
    private static final int COLUMNS = 5;
    private static final int CELL_WIDTH = 40;
    private static final int CELL_HEIGHT = 20;
    private static final int FIRST_ROW_V = 128;
    private static final int EXTRAS_V = 192;
    private static final float FIN_ANGLE = 0.61F;

    private final Map<GorillaHelmet, ModelPart> parts = new EnumMap<>(GorillaHelmet.class);

    GorillaHelmetParts(ModelPart head) {
        for (GorillaHelmet helmet : GorillaHelmet.values()) {
            this.parts.put(helmet, head.getChild(PREFIX + helmet.textureName()));
        }
    }

    static void create(PartDefinition head) {
        for (GorillaHelmet helmet : GorillaHelmet.values()) {
            int u = helmet.ordinal() % COLUMNS * CELL_WIDTH;
            int v = FIRST_ROW_V + helmet.ordinal() / COLUMNS * CELL_HEIGHT;
            PartDefinition part = head.addOrReplaceChild(PREFIX + helmet.textureName(),
                    CubeListBuilder.create()
                            .texOffs(u, v).addBox(-5F, -8F, -8F, 10F, 10F, 10F, new CubeDeformation(0.6F)),
                    PartPose.ZERO);
            addExtras(part, helmet);
        }
    }

    private static void addExtras(PartDefinition part, GorillaHelmet helmet) {
        switch (helmet) {
            case HIDE -> addEarsAndNeck(part, 0, 20);
            case FUR -> addEarsAndNeck(part, 8, 48);
            case REPTILE -> addFins(part);
            default -> {
            }
        }
    }

    private static void addEarsAndNeck(PartDefinition part, int earU, int neckU) {
        part.addOrReplaceChild("extras",
                CubeListBuilder.create()
                        .texOffs(earU, EXTRAS_V).addBox(-4.5F, -10.5F, -3F, 2F, 2F, 1F)
                        .texOffs(earU, EXTRAS_V).addBox(2.5F, -10.5F, -3F, 2F, 2F, 1F)
                        .texOffs(neckU, EXTRAS_V).addBox(-4F, 2.4F, -3F, 8F, 1F, 5F),
                PartPose.ZERO);
    }

    private static void addFins(PartDefinition part) {
        part.addOrReplaceChild("right_fin",
                CubeListBuilder.create().texOffs(80, EXTRAS_V).addBox(0F, -3F, 0F, 0F, 5F, 5F),
                PartPose.offsetAndRotation(-5.6F, -5F, -1F, 0F, -FIN_ANGLE, 0F));
        part.addOrReplaceChild("left_fin",
                CubeListBuilder.create().texOffs(92, EXTRAS_V).addBox(0F, -3F, 0F, 0F, 5F, 5F),
                PartPose.offsetAndRotation(5.6F, -5F, -1F, 0F, FIN_ANGLE, 0F));
    }

    /** Shows only the worn helmet, or none. */
    void show(Optional<GorillaHelmet> worn) {
        this.parts.forEach((helmet, part) -> part.visible = worn.filter(helmet::equals).isPresent());
    }
}