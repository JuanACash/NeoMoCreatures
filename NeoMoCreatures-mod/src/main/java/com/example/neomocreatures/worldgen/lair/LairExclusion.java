package com.example.neomocreatures.worldgen.lair;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

/** Keeps player-facing spots, such as the arrival platform, out of the lairs of the ogre princes. */
public final class LairExclusion {

    /** Chunks generated around the site: enough for any lair that could still reach it to be registered. */
    private static final int WARM_UP_CHUNK_RADIUS = 2;
    /** Free space kept between the site and any lair, in blocks. */
    private static final int MARGIN = 8;

    private LairExclusion() {
    }

    /** True if a square of the given half size around the site stays clear of every lair, with a margin. */
    public static boolean isClear(ServerLevel level, BlockPos site, int halfSize) {
        warmUp(level, site);
        int reach = halfSize + MARGIN;
        return !LairAreas.intersectsColumns(level.dimension(),
                site.getX() - reach, site.getZ() - reach, site.getX() + reach, site.getZ() + reach);
    }

    private static void warmUp(ServerLevel level, BlockPos site) {
        ChunkPos center = new ChunkPos(site);
        for (int dx = -WARM_UP_CHUNK_RADIUS; dx <= WARM_UP_CHUNK_RADIUS; dx++) {
            for (int dz = -WARM_UP_CHUNK_RADIUS; dz <= WARM_UP_CHUNK_RADIUS; dz++) {
                level.getChunk(center.x + dx, center.z + dz);
            }
        }
    }
}