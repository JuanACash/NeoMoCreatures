package com.example.neomocreatures.worldgen;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Direction;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * Settings of a crystal cluster: one main spike plus smaller satellite spikes around it.
 * Each spike is rolled as clear, gradient (opaque base fading into a clear tip) or opaque.
 *
 * @param opaque         block used for the opaque parts
 * @param clear          block used for the clear parts
 * @param growth         up for crystals growing from the floor, down for crystals hanging from the ceiling
 * @param baseRadius     radius of the main spike where it meets the surface
 * @param length         how many blocks the main spike grows
 * @param lean           maximum horizontal drift per block of length (0 grows straight)
 * @param satellites     how many smaller spikes grow around the main one
 * @param clearChance    chance that a spike is fully clear
 * @param gradientChance chance that a spike fades from opaque to clear; the rest is fully opaque
 * @param minSpacing     minimum horizontal distance to any other crystal; a cluster closer than this is not grown
 * @param mound          big rock mound the cluster is born from, used by giant crystals
 * @param base           how deep spikes are buried in the ground and how narrow their buried tip is; without it
 *                       they start at ground level
 * @param maxReach       horizontal reach of the whole formation; origins too close to the generation border are
 *                       skipped so it is never cut off (0 disables the check, for small clusters)
 */
public record CrystalSpikeConfiguration(BlockState opaque, BlockState clear, Direction growth, IntProvider baseRadius,
                                        IntProvider length, float lean, IntProvider satellites, float clearChance,
float gradientChance, int minSpacing, Optional<CrystalMound> mound,
                                        Optional<CrystalBase> base, int maxReach) implements FeatureConfiguration {

    public static final Codec<CrystalSpikeConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockState.CODEC.fieldOf("opaque").forGetter(CrystalSpikeConfiguration::opaque),
            BlockState.CODEC.fieldOf("clear").forGetter(CrystalSpikeConfiguration::clear),
            VerticalDirection.CODEC.fieldOf("growth").forGetter(CrystalSpikeConfiguration::growth),
            IntProvider.codec(1, 6).fieldOf("base_radius").forGetter(CrystalSpikeConfiguration::baseRadius),
            IntProvider.codec(2, 48).fieldOf("length").forGetter(CrystalSpikeConfiguration::length),
            Codec.floatRange(0.0F, 0.6F).fieldOf("lean").forGetter(CrystalSpikeConfiguration::lean),
            IntProvider.codec(0, 8).fieldOf("satellites").forGetter(CrystalSpikeConfiguration::satellites),
            Codec.floatRange(0.0F, 1.0F).fieldOf("clear_chance").forGetter(CrystalSpikeConfiguration::clearChance),
            Codec.floatRange(0.0F, 1.0F).fieldOf("gradient_chance")
                    .forGetter(CrystalSpikeConfiguration::gradientChance),
            Codec.intRange(0, 16).optionalFieldOf("min_spacing", 0).forGetter(CrystalSpikeConfiguration::minSpacing),
            CrystalMound.CODEC.optionalFieldOf("mound").forGetter(CrystalSpikeConfiguration::mound),
            CrystalBase.CODEC.optionalFieldOf("base").forGetter(CrystalSpikeConfiguration::base),
            Codec.intRange(0, 24).optionalFieldOf("max_reach", 0).forGetter(CrystalSpikeConfiguration::maxReach)
    ).apply(instance, CrystalSpikeConfiguration::new));
}