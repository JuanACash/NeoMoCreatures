package com.example.neomocreatures.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

/**
 * Settings of the giant gnarled swamp tree.
 *
 * @param trunk        logs used for trunk, roots and branches
 * @param leaves       leaves used for the canopies
 * @param ground       block placed under the trunk
 * @param height       trunk height
 * @param branches     number of twisting branches
 * @param branchLength length of each branch
 * @param roots        number of buttress roots around the base
 * @param rootLength   how far each root spreads
 * @param canopyRadius radius of the main canopy (branch canopies are one smaller)
 * @param vineChance   chance that a leaf lets a vine hang from its side
 */
public record GnarledTreeConfiguration(BlockStateProvider trunk, BlockStateProvider leaves, BlockStateProvider ground,
                                       IntProvider height, IntProvider branches, IntProvider branchLength,
                                       IntProvider roots, IntProvider rootLength, IntProvider canopyRadius,
                                       float vineChance) implements FeatureConfiguration {

    public static final Codec<GnarledTreeConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockStateProvider.CODEC.fieldOf("trunk").forGetter(GnarledTreeConfiguration::trunk),
            BlockStateProvider.CODEC.fieldOf("leaves").forGetter(GnarledTreeConfiguration::leaves),
            BlockStateProvider.CODEC.fieldOf("ground").forGetter(GnarledTreeConfiguration::ground),
            IntProvider.codec(8, 40).fieldOf("height").forGetter(GnarledTreeConfiguration::height),
            IntProvider.codec(2, 10).fieldOf("branches").forGetter(GnarledTreeConfiguration::branches),
            IntProvider.codec(3, 16).fieldOf("branch_length").forGetter(GnarledTreeConfiguration::branchLength),
            IntProvider.codec(3, 12).fieldOf("roots").forGetter(GnarledTreeConfiguration::roots),
            IntProvider.codec(3, 14).fieldOf("root_length").forGetter(GnarledTreeConfiguration::rootLength),
            IntProvider.codec(2, 10).fieldOf("canopy_radius").forGetter(GnarledTreeConfiguration::canopyRadius),
            Codec.floatRange(0.0F, 1.0F).fieldOf("vine_chance").forGetter(GnarledTreeConfiguration::vineChance)
    ).apply(instance, GnarledTreeConfiguration::new));
}