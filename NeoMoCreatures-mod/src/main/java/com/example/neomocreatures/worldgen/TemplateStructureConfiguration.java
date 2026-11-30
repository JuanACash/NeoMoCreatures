package com.example.neomocreatures.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

/**
 * Settings of a structure placed from a saved template.
 *
 * @param template          id of the structure template to place
 * @param maxFloorVariation how many blocks the ground may differ from the starting floor level
 * @param foundation        block used to fill the gaps under the structure where the ground is lower
 */
public record TemplateStructureConfiguration(ResourceLocation template, int maxFloorVariation,
                                             BlockStateProvider foundation) implements FeatureConfiguration {

    public static final Codec<TemplateStructureConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("template").forGetter(TemplateStructureConfiguration::template),
            Codec.intRange(0, 4).fieldOf("max_floor_variation").forGetter(TemplateStructureConfiguration::maxFloorVariation),
            BlockStateProvider.CODEC.fieldOf("foundation").forGetter(TemplateStructureConfiguration::foundation)
    ).apply(instance, TemplateStructureConfiguration::new));
}