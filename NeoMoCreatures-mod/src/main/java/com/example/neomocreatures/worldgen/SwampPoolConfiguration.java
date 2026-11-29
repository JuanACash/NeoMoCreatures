package com.example.neomocreatures.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

/**
 * Settings of a body of water (pond, lake or one segment of a river).
 *
 * @param fluid          the fluid that fills it
 * @param radius         horizontal radius
 * @param depth          deepest point, in blocks
 * @param floorTolerance how many blocks lower than the water level the ground may be (it gets filled up)
 * @param carveHeight    how many blocks higher than the water level the ground may be (it gets cut away)
 */
public record SwampPoolConfiguration(BlockStateProvider fluid, IntProvider radius, IntProvider depth,
                                     int floorTolerance, int carveHeight) implements FeatureConfiguration {

    public static final Codec<SwampPoolConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockStateProvider.CODEC.fieldOf("fluid").forGetter(SwampPoolConfiguration::fluid),
            IntProvider.codec(1, 16).fieldOf("radius").forGetter(SwampPoolConfiguration::radius),
            IntProvider.codec(1, 8).fieldOf("depth").forGetter(SwampPoolConfiguration::depth),
            Codec.intRange(0, 8).fieldOf("floor_tolerance").forGetter(SwampPoolConfiguration::floorTolerance),
            Codec.intRange(0, 8).fieldOf("carve_height").forGetter(SwampPoolConfiguration::carveHeight)
    ).apply(instance, SwampPoolConfiguration::new));
}