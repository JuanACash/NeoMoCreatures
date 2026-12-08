package com.example.neomocreatures.worldgen.lair;

import com.example.neomocreatures.entity.ogre.MoCOgrePrinceEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.WorldGenLevel;

/** Creates the prince of a lair; shared by the feature-based lairs and the structure-based temple. */
public final class LairPrinceSpawner {

    private LairPrinceSpawner() {
    }

    public static void spawn(WorldGenLevel level, RandomSource random, LairCanvas canvas, LairBlueprint blueprint) {
        MoCOgrePrinceEntity prince = blueprint.princeType().create(level.getLevel());
        if (prince == null) {
            return;
        }
        BlockPos spot = canvas.toWorld(blueprint.princeSpot());
        prince.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, random.nextFloat() * 360.0F, 0.0F);
        prince.assignLair(spot, blueprint.arenaRadius());
        prince.assignGate(blueprint.gateCells().stream().map(canvas::toWorld).toList());
        prince.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), MobSpawnType.STRUCTURE, null);
        prince.setPersistenceRequired();
        level.addFreshEntity(prince);
    }
}