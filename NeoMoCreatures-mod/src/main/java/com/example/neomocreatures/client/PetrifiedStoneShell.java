package com.example.neomocreatures.client;

import com.example.neomocreatures.NeoMoCreatures;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;

/** Model definitions of the inflated stone body that covers a petrified player (one per arm width). */
public final class PetrifiedStoneShell {

    public static final ModelLayerLocation WIDE_LAYER = layer("petrified_shell_wide");
    public static final ModelLayerLocation SLIM_LAYER = layer("petrified_shell_slim");

    /** Vanilla stone block texture; it is tiled over the 64x64 player UV layout (see UV_REPEAT). */
    public static final ResourceLocation TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/block/stone.png");

    /** 64 skin pixels / 16 stone pixels: one stone pixel per model pixel, the same density as the block. */
    public static final float UV_REPEAT = 4.0F;

    /** Pixels the shell grows past the skin; raise it (about 1.1F) to also cover worn armor. */
    private static final float INFLATION = 0.6F;

    private PetrifiedStoneShell() {
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID, name), "main");
    }

    public static LayerDefinition createLayer(boolean slimArms) {
        return LayerDefinition.create(PlayerModel.createMesh(new CubeDeformation(INFLATION), slimArms), 64, 64);
    }

    /** Hides the overlay parts (jacket, sleeves, pants, hat) so only the base body is drawn. */
    public static void showBaseBodyOnly(PlayerModel<AbstractClientPlayer> model) {
        model.setAllVisible(false);
        model.head.visible = true;
        model.body.visible = true;
        model.rightArm.visible = true;
        model.leftArm.visible = true;
        model.rightLeg.visible = true;
        model.leftLeg.visible = true;
    }
}