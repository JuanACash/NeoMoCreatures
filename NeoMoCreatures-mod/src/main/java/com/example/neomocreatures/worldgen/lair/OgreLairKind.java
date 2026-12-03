package com.example.neomocreatures.worldgen.lair;

import com.example.neomocreatures.NeoMoCreatures;
import com.mojang.serialization.Codec;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.biome.Biome;

/** Lair types selectable from a configured feature. Add a constant here for each new blueprint. */
public enum OgreLairKind implements StringRepresentable {

    CASTLE("castle", "has_ogre_castle", 10, new OgreCastleBlueprint()),
    COLISEUM("coliseum", "has_ogre_coliseum", 10, new OgreColiseumBlueprint());

    public static final Codec<OgreLairKind> CODEC = StringRepresentable.fromEnum(OgreLairKind::values);

    private final String serializedName;
    private final TagKey<Biome> biomeTag;
    private final int weight;
    private final LairBlueprint blueprint;

    OgreLairKind(String serializedName, String biomeTagName, int weight, LairBlueprint blueprint) {
        this.serializedName = serializedName;
        this.biomeTag = TagKey.create(Registries.BIOME,
                ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID, biomeTagName));
        this.weight = weight;
        this.blueprint = blueprint;
    }

    public LairBlueprint blueprint() {
        return this.blueprint;
    }

    /** Biomes where this lair may be built. */
    public TagKey<Biome> biomeTag() {
        return this.biomeTag;
    }

    /** Relative chance of being the lair built in a grid cell where several kinds fit; higher is more common. */
    public int weight() {
        return this.weight;
    }

    @Override
    public String getSerializedName() {
        return this.serializedName;
    }
}