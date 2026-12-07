package com.example.neomocreatures.client;

import com.example.neomocreatures.NeoMoCreatures;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;

/**
 * Nether-like look for the Ogre Lair (no sky, constant fog, constant ambient light), except that the fog keeps
 * the exact colour of each biome instead of being darkened, so every biome can have its own atmosphere.
 */
public final class OgreLairDimensionEffects extends DimensionSpecialEffects {

    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID, "ogrelairworld");

    private OgreLairDimensionEffects() {
        super(Float.NaN, true, SkyType.NONE, false, true);
    }

    public static void register(RegisterDimensionSpecialEffectsEvent event) {
        event.register(ID, new OgreLairDimensionEffects());
    }

    /** The biome fog colour is used as is, whatever the time of day. */
    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
        return fogColor;
    }

    @Override
    public boolean isFoggyAt(int x, int y) {
        return true;
    }
}