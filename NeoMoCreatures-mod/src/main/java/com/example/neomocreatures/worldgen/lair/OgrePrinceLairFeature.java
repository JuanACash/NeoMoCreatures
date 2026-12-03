package com.example.neomocreatures.worldgen.lair;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.entity.ogre.MoCOgrePrinceEntity;
import com.mojang.serialization.Codec;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * Builds an ogre prince lair on a cave floor and creates its prince inside. This is the only
 * place princes are ever spawned: no biome spawn entry exists for them.
 */
public class OgrePrinceLairFeature extends Feature<OgrePrinceLairConfiguration> {

    public OgrePrinceLairFeature(Codec<OgrePrinceLairConfiguration> codec) {
        super(codec);
    }

    private static final int MAX_ATTEMPTS = 600;

    /** Result of one attempt to build; anything but BUILT is the reason the attempt was rejected. */
    private enum Attempt {
        BUILT, WRONG_BIOME, OUTSIDE_REGION, GROUND_TOO_HIGH, GROUND_TOO_LOW, NOT_SOLID, OVERLAP, CELL_TAKEN;

        /** The scan rejections share their names with the matching attempts. */
        static Attempt of(LairSite.Rejection rejection) {
            return valueOf(rejection.name());
        }
    }

    @Override
    public boolean place(FeaturePlaceContext<OgrePrinceLairConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        OgrePrinceLairConfiguration config = context.config();
        ChunkPos chunk = new ChunkPos(context.origin());
        ResourceKey<Level> dimension = level.getLevel().dimension();

        if (LairAreas.isCellClaimed(dimension, LairSpacing.cellOf(chunk))
                || !LairSpacing.isHostChunk(level, config.kind(), chunk)) {
            return false;
        }

        List<BlockPos> origins = LairSite.floorOrigins(level, chunk, config.kind().blueprint().height());
        Util.shuffle(origins, random);
        int attempts = Math.min(origins.size(), MAX_ATTEMPTS);
        for (int number = 0; number < attempts; number++) {
            Attempt result = this.attempt(level, random, config, chunk, origins.get(number));
            if (result == Attempt.BUILT) {
                return true;
            }
            if (result == Attempt.CELL_TAKEN) {
                return false;
            }
        }
        return false;
    }

    private Attempt attempt(WorldGenLevel level, RandomSource random, OgrePrinceLairConfiguration config,
                            ChunkPos chunk, BlockPos origin) {
        LairBlueprint blueprint = config.kind().blueprint();
        BlockPos floorPos = origin.below();
        BoundingBox footprint = LairSite.footprint(floorPos, blueprint.radius(), blueprint.height());
        if (!LairSite.isMostlyInsideBiome(level, footprint, floorPos.getY(), config.kind().biomeTag())) {
            return Attempt.WRONG_BIOME;
        }

        LairSite.SurfaceScan scan = LairSite.scanSurfaces(level, footprint, floorPos.getY(), config.maxFloorVariation());
        if (!scan.accepted()) {
            return Attempt.of(scan.rejection());
        }
        if (LairSite.overlapsUnbreakable(level, footprint, floorPos.getY())) {
            return Attempt.OVERLAP;
        }
        if (!LairAreas.tryClaimCell(level.getLevel().dimension(), LairSpacing.cellOf(chunk))) {
            return Attempt.CELL_TAKEN;
        }

        this.build(level, random, config, floorPos, footprint, scan.surfaces());
        return Attempt.BUILT;
    }

    private void build(WorldGenLevel level, RandomSource random, OgrePrinceLairConfiguration config,
                       BlockPos floorPos, BoundingBox footprint, Map<BlockPos, Integer> surfaces) {
        LairBlueprint blueprint = config.kind().blueprint();
        LairSite.clearVolume(level, footprint, floorPos.getY());
        LairSite.fillFoundations(level, random, config.foundation(), surfaces, floorPos.getY());

        LairCanvas canvas = new LairCanvas(level, floorPos, Rotation.getRandom(random), blueprint.radius());
        blueprint.build(canvas);
        LairAreas.register(level.getLevel().dimension(), footprint);
        this.spawnPrince(level, random, canvas, blueprint);
    }

    private void spawnPrince(WorldGenLevel level, RandomSource random, LairCanvas canvas, LairBlueprint blueprint) {
        MoCOgrePrinceEntity prince = blueprint.princeType().create(level.getLevel());
        if (prince == null) {
            return;
        }
        BlockPos spot = canvas.toWorld(blueprint.princeSpot());
        prince.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, random.nextFloat() * 360.0F, 0.0F);
        prince.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), MobSpawnType.STRUCTURE, null);
        prince.setPersistenceRequired();
        level.addFreshEntity(prince);
    }
}