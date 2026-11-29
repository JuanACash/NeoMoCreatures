package com.example.neomocreatures.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * Settings of a winding river.
 *
 * @param basin  shape of every segment of the river (its width, depth and how it follows the ground)
 * @param length how many segments the river has; each segment advances two blocks
 */
public record SwampRiverConfiguration(SwampPoolConfiguration basin, IntProvider length)
        implements FeatureConfiguration {

    public static final Codec<SwampRiverConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            SwampPoolConfiguration.CODEC.fieldOf("basin").forGetter(SwampRiverConfiguration::basin),
            IntProvider.codec(8, 160).fieldOf("length").forGetter(SwampRiverConfiguration::length)
    ).apply(instance, SwampRiverConfiguration::new));
}