package com.example.neomocreatures.worldgen;

import com.example.neomocreatures.worldgen.lair.LairAreas;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/** Builds a pillar from the floor to the ceiling, as a stalagmite and a stalactite that meet in the middle. */
public class RockPillarFeature extends Feature<RockPillarConfiguration> {

    private static final int NO_CEILING = -1;
    private static final int MIN_HEIGHT = 10;
    /** Higher values keep the pillar thin for longer and flare out only close to the ends. */
    private static final double WAIST_SHARPNESS = 3.0D;
    /** How far outside the pillar surface a crystal looks for a ledge to grow from. */
    private static final double CRYSTAL_OFFSET = 0.5D;

    public RockPillarFeature(Codec<RockPillarConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<RockPillarConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        RockPillarConfiguration config = context.config();
        BlockPos floor = context.origin();
        if (LairAreas.coversColumn(level.getLevel().dimension(), floor.getX(), floor.getZ())) {
            return false;
        }
        if (!level.isEmptyBlock(floor) || !config.anchor().test(level, floor.below())) {
            return false;
        }

        int height = measureGap(level, floor, config);
        if (height < MIN_HEIGHT) {
            return false;
        }

        int endRadius = config.endRadius().sample(random);
        int waistRadius = Math.min(config.waistRadius().sample(random), endRadius);
        int half = height / 2;
        boolean placed = false;
        // Each half is built from its own anchor towards the waist, so every layer rests on the previous one.
        for (int step = 0; step < half; step++) {
            placed |= StalactiteFeature.placeLayer(level, random, config.block(), floor.above(step),
                    radiusAt(step, height, endRadius, waistRadius), Direction.UP);
        }
        for (int step = height - 1; step >= half; step--) {
            placed |= StalactiteFeature.placeLayer(level, random, config.block(), floor.above(step),
                    radiusAt(step, height, endRadius, waistRadius), Direction.DOWN);
        }
        growCrystals(context, floor, height, endRadius, waistRadius);
        return placed;
    }

    /** Grows crystals on the ledges of the pillar: upwards on the lower half, hanging down on the upper half. */
    private static void growCrystals(FeaturePlaceContext<RockPillarConfiguration> context, BlockPos floor, int height,
                                     int endRadius, int waistRadius) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        RockPillarConfiguration config = context.config();
        int half = height / 2;
        int attempts = config.crystalAttempts().sample(random);
        for (int attempt = 0; attempt < attempts; attempt++) {
            boolean lowerHalf = random.nextBoolean();
            int step = lowerHalf ? random.nextInt(half) : half + random.nextInt(height - half);
            double angle = random.nextDouble() * Math.TAU;
            double reach = radiusAt(step, height, endRadius, waistRadius) + CRYSTAL_OFFSET;
            BlockPos guess = floor.above(step).offset((int) Math.round(Math.cos(angle) * reach), 0,
                    (int) Math.round(Math.sin(angle) * reach));
            BlockPos root = CrystalSpikeFeature.findRoot(level, guess, lowerHalf ? Direction.UP : Direction.DOWN);
            if (root != null) {
                (lowerHalf ? config.lowerCrystal() : config.upperCrystal()).value()
                        .place(level, context.chunkGenerator(), random, root);
            }
        }
    }

    /** Counts the air blocks above the floor up to an accepted ceiling, or returns NO_CEILING. */
    private static int measureGap(WorldGenLevel level, BlockPos floor, RockPillarConfiguration config) {
        BlockPos.MutableBlockPos cursor = floor.mutable();
        for (int height = 0; height <= config.maxHeight(); height++) {
            if (!level.isEmptyBlock(cursor)) {
                return config.anchor().test(level, cursor) ? height : NO_CEILING;
            }
            cursor.move(Direction.UP);
        }
        return NO_CEILING;
    }

    private static double radiusAt(int step, int height, int endRadius, int waistRadius) {
        double progress = (step + 0.5D) / height;
        double distanceFromMiddle = Math.abs(2.0D * progress - 1.0D);
        return Mth.lerp(Math.pow(distanceFromMiddle, WAIST_SHARPNESS), waistRadius, endRadius);
    }
}