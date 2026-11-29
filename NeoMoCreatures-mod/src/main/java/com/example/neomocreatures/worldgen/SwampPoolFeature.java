package com.example.neomocreatures.worldgen;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/** A pond or lake: one round basin whose water level is the height of the floor it starts on. */
public class SwampPoolFeature extends Feature<SwampPoolConfiguration> {

    public SwampPoolFeature(Codec<SwampPoolConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<SwampPoolConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        SwampPoolConfiguration config = context.config();

        BlockPos surface = context.origin().below();
        if (!level.isEmptyBlock(context.origin()) || !level.getBlockState(surface).canOcclude()) {
            return false;
        }

        BlockState fluid = config.fluid().getState(random, surface);
        return WaterBasinCarver.carve(level, random, surface.getX(), surface.getZ(), surface.getY(),
                config.radius().sample(random), config.depth().sample(random), config, fluid);
    }
}