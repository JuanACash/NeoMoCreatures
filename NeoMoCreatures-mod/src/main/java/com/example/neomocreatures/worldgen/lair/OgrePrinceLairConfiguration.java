package com.example.neomocreatures.worldgen.lair;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

/**
 * Settings of an ogre prince lair. Where lairs may appear and how far apart they are is decided by
 * {@link OgreLairKind} and {@link LairSpacing}.
 *
 * @param kind              which lair to build
 * @param maxFloorVariation how many blocks the ground may differ from the starting floor level; lower
 *                          ground is filled up and higher ground is levelled down
 * @param foundation        block used to fill the gaps under the structure where the ground is lower
 */
public record OgrePrinceLairConfiguration(OgreLairKind kind, int maxFloorVariation,
                                          BlockStateProvider foundation) implements FeatureConfiguration {

    public static final Codec<OgrePrinceLairConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            OgreLairKind.CODEC.fieldOf("kind").forGetter(OgrePrinceLairConfiguration::kind),
            Codec.intRange(0, 12).fieldOf("max_floor_variation").forGetter(OgrePrinceLairConfiguration::maxFloorVariation),
            BlockStateProvider.CODEC.fieldOf("foundation").forGetter(OgrePrinceLairConfiguration::foundation)
    ).apply(instance, OgrePrinceLairConfiguration::new));
}