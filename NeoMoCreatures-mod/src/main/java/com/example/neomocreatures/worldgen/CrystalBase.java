package com.example.neomocreatures.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * How a crystal starts inside the stone: its first layers are buried in the ground, and the deepest one is
 * narrower than the rest (the neck), so the crystal widens as it comes out of the rock.
 *
 * @param neckRatio radius of the deepest buried layer relative to the full radius of the crystal
 * @param depth     how many layers of the crystal are buried in the ground
 */
public record CrystalBase(float neckRatio, int depth) {

    public static final Codec<CrystalBase> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.floatRange(0.2F, 1.0F).fieldOf("neck_ratio").forGetter(CrystalBase::neckRatio),
            Codec.intRange(1, 4).fieldOf("depth").forGetter(CrystalBase::depth)
    ).apply(instance, CrystalBase::new));
}