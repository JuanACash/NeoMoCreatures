package com.example.neomocreatures.client;

import org.joml.Vector3f;

import com.example.neomocreatures.init.ModFluids;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** How the crystal water looks: vanilla water textures tinted with the colour of the cave crystals. */
public final class CrystalWaterClientExtensions implements IClientFluidTypeExtensions {

    /** Bright, glowing cyan (RGB 64, 212, 255). */
    private static final int CRYSTAL_BLUE = 0xFF40D4FF;
    private static final Vector3f FOG_COLOR = new Vector3f(0.25F, 0.83F, 1.0F);

    private static final ResourceLocation STILL = ResourceLocation.withDefaultNamespace("block/water_still");
    private static final ResourceLocation FLOWING = ResourceLocation.withDefaultNamespace("block/water_flow");
    private static final ResourceLocation OVERLAY = ResourceLocation.withDefaultNamespace("block/water_overlay");

    private CrystalWaterClientExtensions() {
    }

    public static void register(RegisterClientExtensionsEvent event) {
        event.registerFluidType(new CrystalWaterClientExtensions(), ModFluids.CRYSTAL_WATER_TYPE.get());
    }

    @Override
    public ResourceLocation getStillTexture() {
        return STILL;
    }

    @Override
    public ResourceLocation getFlowingTexture() {
        return FLOWING;
    }

    @Override
    public ResourceLocation getOverlayTexture() {
        return OVERLAY;
    }

    @Override
    public int getTintColor() {
        return CRYSTAL_BLUE;
    }

    @Override
    public Vector3f modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance,
                                   float darkenWorldAmount, Vector3f fluidFogColor) {
        return FOG_COLOR;
    }
}