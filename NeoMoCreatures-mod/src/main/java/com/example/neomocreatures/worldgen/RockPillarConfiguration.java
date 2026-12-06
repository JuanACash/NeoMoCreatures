package com.example.neomocreatures.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * Settings of a pillar that joins the floor and the ceiling, wide at both ends and narrow in the middle.
 *
 * @param block       what the pillar is made of
 * @param anchor      blocks the pillar is allowed to stand on and to touch at the top
 * @param endRadius   radius where the pillar meets the floor and the ceiling
 * @param waistRadius radius at the middle of the pillar
 * @param maxHeight   largest gap between floor and ceiling that is still bridged
 * @param lowerCrystal    crystal grown from the ledges of the lower half of the pillar (growing up)
 * @param upperCrystal    crystal grown from the ledges of the upper half of the pillar (hanging down)
 * @param crystalAttempts how many crystals are tried around each pillar; spacing rules may reject some
 */
public record RockPillarConfiguration(BlockStateProvider block, BlockPredicate anchor, IntProvider endRadius,
                                      IntProvider waistRadius, int maxHeight, Holder<PlacedFeature> lowerCrystal,
                                      Holder<PlacedFeature> upperCrystal, IntProvider crystalAttempts)
        implements FeatureConfiguration {

    public static final Codec<RockPillarConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockStateProvider.CODEC.fieldOf("block").forGetter(RockPillarConfiguration::block),
            BlockPredicate.CODEC.fieldOf("anchor").forGetter(RockPillarConfiguration::anchor),
            IntProvider.codec(2, 8).fieldOf("end_radius").forGetter(RockPillarConfiguration::endRadius),
            IntProvider.codec(1, 5).fieldOf("waist_radius").forGetter(RockPillarConfiguration::waistRadius),
            Codec.intRange(8, 96).fieldOf("max_height").forGetter(RockPillarConfiguration::maxHeight),
            PlacedFeature.CODEC.fieldOf("lower_crystal").forGetter(RockPillarConfiguration::lowerCrystal),
            PlacedFeature.CODEC.fieldOf("upper_crystal").forGetter(RockPillarConfiguration::upperCrystal),
            IntProvider.codec(0, 16).fieldOf("crystal_attempts").forGetter(RockPillarConfiguration::crystalAttempts)
    ).apply(instance, RockPillarConfiguration::new));
}