package com.example.neomocreatures.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Arrangement of stone fragments covering a petrified player. Each zone scatters fragments of
 * varied size around one body part; a fixed seed keeps the result identical on every frame and client.
 */
public final class PetrifiedStoneLayout {

    private static final long SEED = 7_219L;
    private static final float MAX_TILT_DEGREES = 35.0F;
    /** How much of each angular slot is randomised, so fragments do not form a perfect ring. */
    private static final float ANGLE_JITTER = 0.6F;

    /** Ellipse of fragments around one body part. All values are in blocks, measured from the feet. */
    private record Zone(float centerX, float centerZ, float radiusX, float radiusZ,
                        float minY, float maxY, int count, float minSize, float maxSize) {
    }

    private static final List<Zone> ZONES = List.of(
            // Legs and feet
            new Zone(0.125F, 0.0F, 0.15F, 0.15F, 0.04F, 0.70F, 7, 0.12F, 0.24F),
            new Zone(-0.125F, 0.0F, 0.15F, 0.15F, 0.04F, 0.70F, 7, 0.12F, 0.24F),
            // Torso
            new Zone(0.0F, 0.0F, 0.27F, 0.15F, 0.78F, 1.45F, 14, 0.16F, 0.34F),
            // Arms
            new Zone(0.375F, 0.0F, 0.15F, 0.15F, 0.80F, 1.40F, 6, 0.12F, 0.26F),
            new Zone(-0.375F, 0.0F, 0.15F, 0.15F, 0.80F, 1.40F, 6, 0.12F, 0.26F),
            // Shoulders
            new Zone(0.375F, 0.0F, 0.14F, 0.14F, 1.38F, 1.52F, 3, 0.22F, 0.34F),
            new Zone(-0.375F, 0.0F, 0.14F, 0.14F, 1.38F, 1.52F, 3, 0.22F, 0.34F),
            // Head
            new Zone(0.0F, 0.0F, 0.26F, 0.26F, 1.55F, 1.95F, 10, 0.12F, 0.26F)
    );

    public static final List<PetrifiedStoneChunk> CHUNKS = build();

    private PetrifiedStoneLayout() {
    }

    private static List<PetrifiedStoneChunk> build() {
        RandomSource random = RandomSource.create(SEED);
        BlockState stone = Blocks.STONE.defaultBlockState();
        List<PetrifiedStoneChunk> chunks = new ArrayList<>();
        for (Zone zone : ZONES) {
            for (int i = 0; i < zone.count(); i++) {
                float angle = Mth.TWO_PI * (i + random.nextFloat() * ANGLE_JITTER) / zone.count();
                chunks.add(new PetrifiedStoneChunk(
                        zone.centerX() + Mth.cos(angle) * zone.radiusX(),
                        Mth.lerp(random.nextFloat(), zone.minY(), zone.maxY()),
                        zone.centerZ() + Mth.sin(angle) * zone.radiusZ(),
                        Mth.lerp(random.nextFloat(), zone.minSize(), zone.maxSize()),
                        random.nextFloat() * 360.0F,
                        (random.nextFloat() - 0.5F) * 2.0F * MAX_TILT_DEGREES,
                        (random.nextFloat() - 0.5F) * 2.0F * MAX_TILT_DEGREES,
                        stone));
            }
        }
        return List.copyOf(chunks);
    }
}