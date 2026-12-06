package com.example.neomocreatures.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Direction;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

/**
 * Settings of a stalactite (hangs from the ceiling) or a stalagmite (grows from the floor).
 *
 * @param block          what the formation is made of
 * @param ceiling        blocks the formation is allowed to grow from: the ceiling for stalactites, the floor for stalagmites
 * @param baseRadius     radius of the cone where it meets the surface it grows from
 * @param length         how many blocks it grows
 * @param maxCeilingScan how far from the origin the surface is searched for
 * @param growth         down for stalactites (default), up for stalagmites
 */
public record StalactiteConfiguration(BlockStateProvider block, BlockPredicate ceiling, IntProvider baseRadius,
                                      IntProvider length, int maxCeilingScan, Direction growth)
        implements FeatureConfiguration {

    public static final Codec<StalactiteConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockStateProvider.CODEC.fieldOf("block").forGetter(StalactiteConfiguration::block),
            BlockPredicate.CODEC.fieldOf("ceiling").forGetter(StalactiteConfiguration::ceiling),
            IntProvider.codec(1, 8).fieldOf("base_radius").forGetter(StalactiteConfiguration::baseRadius),
            IntProvider.codec(2, 64).fieldOf("length").forGetter(StalactiteConfiguration::length),
            Codec.intRange(1, 64).fieldOf("max_ceiling_scan").forGetter(StalactiteConfiguration::maxCeilingScan),
            VerticalDirection.CODEC.optionalFieldOf("growth", Direction.DOWN).forGetter(StalactiteConfiguration::growth)
    ).apply(instance, StalactiteConfiguration::new));
}