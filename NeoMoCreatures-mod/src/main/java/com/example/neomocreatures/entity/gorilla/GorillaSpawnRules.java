package com.example.neomocreatures.entity.gorilla;

import com.example.neomocreatures.NeoMoCreatures;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Where gorillas can spawn; yetis also accept snowy and rocky ground. */
public final class GorillaSpawnRules {

    static final TagKey<Biome> YETI_BIOMES = TagKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID, "spawns/gorilla_yeti"));

    private static final int MIN_BRIGHTNESS = 9;

    private GorillaSpawnRules() {
        // Utility class, no instances
    }

    public static boolean canSpawn(EntityType<MoCGorillaEntity> type, ServerLevelAccessor level,
                                   MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (level.getRawBrightness(pos, 0) < MIN_BRIGHTNESS) {
            return false;
        }
        BlockState ground = level.getBlockState(pos.below());
        return ground.is(BlockTags.ANIMALS_SPAWNABLE_ON)
                || level.getBiome(pos).is(YETI_BIOMES) && isMountainGround(ground);
    }

    private static boolean isMountainGround(BlockState ground) {
        return ground.is(BlockTags.SNOW)
                || ground.is(BlockTags.BASE_STONE_OVERWORLD)
                || ground.is(Blocks.PACKED_ICE);
    }
}