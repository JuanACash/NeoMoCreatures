package com.example.neomocreatures.init;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.worldgen.CrystalSpikeConfiguration;
import com.example.neomocreatures.worldgen.CrystalSpikeFeature;
import com.example.neomocreatures.worldgen.FirestoneClusterFeature;
import com.example.neomocreatures.worldgen.GnarledTreeConfiguration;
import com.example.neomocreatures.worldgen.GnarledTreeFeature;
import com.example.neomocreatures.worldgen.RockPillarConfiguration;
import com.example.neomocreatures.worldgen.RockPillarFeature;
import com.example.neomocreatures.worldgen.StalactiteConfiguration;
import com.example.neomocreatures.worldgen.StalactiteFeature;
import com.example.neomocreatures.worldgen.SwampPoolConfiguration;
import com.example.neomocreatures.worldgen.SwampPoolFeature;
import com.example.neomocreatures.worldgen.SwampRiverConfiguration;
import com.example.neomocreatures.worldgen.SwampRiverFeature;
import com.example.neomocreatures.worldgen.TemplateStructureConfiguration;
import com.example.neomocreatures.worldgen.TemplateStructureFeature;
import com.example.neomocreatures.worldgen.WyvernIslandFeature;
import com.example.neomocreatures.worldgen.WyvernNestFeature;
import com.example.neomocreatures.worldgen.lair.OgrePrinceLairConfiguration;
import com.example.neomocreatures.worldgen.lair.OgrePrinceLairFeature;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModFeatures {

    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, NeoMoCreatures.MODID);

    public static final DeferredHolder<Feature<?>, FirestoneClusterFeature> FIRESTONE_CLUSTER =
            FEATURES.register("firestone_cluster",
                    () -> new FirestoneClusterFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, WyvernNestFeature> WYVERN_NEST =
            FEATURES.register("wyvern_nest",
                    () -> new WyvernNestFeature(NoneFeatureConfiguration.CODEC));

   public static final DeferredHolder<Feature<?>, WyvernIslandFeature> WYVERN_ISLAND =
        FEATURES.register("wyvern_island",
                () -> new WyvernIslandFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, StalactiteFeature> STALACTITE =
            FEATURES.register("stalactite",
                    () -> new StalactiteFeature(StalactiteConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, CrystalSpikeFeature> CRYSTAL_SPIKE =
            FEATURES.register("crystal_spike",
                    () -> new CrystalSpikeFeature(CrystalSpikeConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, RockPillarFeature> ROCK_PILLAR =
            FEATURES.register("rock_pillar",
                    () -> new RockPillarFeature(RockPillarConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, SwampPoolFeature> SWAMP_POOL =
            FEATURES.register("swamp_pool",
                    () -> new SwampPoolFeature(SwampPoolConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, SwampRiverFeature> SWAMP_RIVER =
            FEATURES.register("swamp_river",
                    () -> new SwampRiverFeature(SwampRiverConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, GnarledTreeFeature> GNARLED_TREE =
            FEATURES.register("gnarled_tree",
                    () -> new GnarledTreeFeature(GnarledTreeConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, TemplateStructureFeature> TEMPLATE_STRUCTURE =
            FEATURES.register("template_structure",
                    () -> new TemplateStructureFeature(TemplateStructureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, OgrePrinceLairFeature> OGRE_PRINCE_LAIR =
            FEATURES.register("ogre_prince_lair",
                    () -> new OgrePrinceLairFeature(OgrePrinceLairConfiguration.CODEC));

}