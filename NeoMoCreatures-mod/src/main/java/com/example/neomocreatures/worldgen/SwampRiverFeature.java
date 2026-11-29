package com.example.neomocreatures.worldgen;

import java.util.OptionalInt;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * A winding river made of overlapping basins. The water level can only go down along the way, so water
 * always flows downhill; the river ends where the ground drops away or rises too much to be cut through.
 */
public class SwampRiverFeature extends Feature<SwampRiverConfiguration> {

    /** Blocks the river advances per segment. */
    private static final double STEP_LENGTH = 2.0D;
    /** Maximum turn, in radians, applied at each segment. */
    private static final double MEANDER = 0.7D;

    public SwampRiverFeature(Codec<SwampRiverConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<SwampRiverConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        SwampPoolConfiguration basin = context.config().basin();

        BlockPos start = context.origin().below();
        if (!level.isEmptyBlock(context.origin()) || !level.getBlockState(start).canOcclude()) {
            return false;
        }

        BlockState fluid = basin.fluid().getState(random, start);
        int segments = context.config().length().sample(random);
        double angle = random.nextDouble() * Math.PI * 2.0D;
        double x = start.getX() + 0.5D;
        double z = start.getZ() + 0.5D;
        int waterLevel = start.getY();
        boolean carvedAny = false;

        for (int segment = 0; segment < segments; segment++) {
            int blockX = (int) Math.floor(x);
            int blockZ = (int) Math.floor(z);
            OptionalInt floor = WaterBasinCarver.findFloorY(level, blockX, blockZ, waterLevel,
                    basin.floorTolerance(), basin.carveHeight());
            if (floor.isEmpty()) {
                break;
            }
            waterLevel = Math.min(waterLevel, floor.getAsInt());
            carvedAny |= WaterBasinCarver.carve(level, random, blockX, blockZ, waterLevel,
                    basin.radius().sample(random), basin.depth().sample(random), basin, fluid);

            angle += (random.nextDouble() - 0.5D) * MEANDER;
            x += Math.cos(angle) * STEP_LENGTH;
            z += Math.sin(angle) * STEP_LENGTH;
        }
        return carvedAny;
    }
}