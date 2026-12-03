package com.example.neomocreatures.worldgen.lair;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.example.neomocreatures.init.ModTags;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Checks and prepares the ground for a lair: floor scan, overlap check, clearing and foundations. */
public final class LairSite {

    private LairSite() {
    }

    public static BoundingBox footprint(BlockPos floorCenter, int radius, int height) {
        return new BoundingBox(
                floorCenter.getX() - radius, floorCenter.getY(), floorCenter.getZ() - radius,
                floorCenter.getX() + radius, floorCenter.getY() + height, floorCenter.getZ() + radius);
    }

    private static final int MIN_BIOME_SAMPLES = 5;

    /** Blocks around the generating chunk that a feature may still write to (one chunk on each side). */
    private static final int WRITABLE_MARGIN = 16;

    /**
     * True when the centre of the footprint and at least {@link #MIN_BIOME_SAMPLES} of nine sample points
     * (centre, corners, edge midpoints) are in the biome tag, so a lair may overlap the edge of a small biome.
     * Uses the uncached noise biome, which asks the biome source directly: the regular lookup can reach a
     * chunk outside the generation region at the edges of the footprint and crash.
     */
    public static boolean isMostlyInsideBiome(WorldGenLevel level, BoundingBox box, int floorY,
                                              TagKey<Biome> biomes) {
        BlockPos center = box.getCenter();
        if (!isInBiome(level, center.getX(), floorY, center.getZ(), biomes)) {
            return false;
        }
        int matches = 0;
        for (int x : new int[] {box.minX(), center.getX(), box.maxX()}) {
            for (int z : new int[] {box.minZ(), center.getZ(), box.maxZ()}) {
                if (isInBiome(level, x, floorY, z, biomes)) {
                    matches++;
                }
            }
        }
        return matches >= MIN_BIOME_SAMPLES;
    }

    private static boolean isInBiome(WorldGenLevel level, int x, int y, int z, TagKey<Biome> biomes) {
        return level.getUncachedNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z))
                .is(biomes);
    }

    /**
     * A random open spot on a floor inside the given chunk: the sampled column is searched downwards from
     * a random height, so every cave layer can be picked. Empty if that column has no usable floor.
     */
    /** Every dry floor spot with open space above it, in every cave layer, for each column of the chunk. */
    public static List<BlockPos> floorOrigins(WorldGenLevel level, ChunkPos chunk, int structureRadius,
                                              int structureHeight) {
        List<BlockPos> origins = new ArrayList<>();
        int bottom = level.getMinBuildHeight() + 1;
        int top = level.getMaxBuildHeight() - structureHeight - 1;
        // Keep the whole footprint inside the writable region; only matters for lairs wider than a chunk.
        int inset = Math.max(0, structureRadius - WRITABLE_MARGIN);
        for (int x = chunk.getMinBlockX() + inset; x <= chunk.getMaxBlockX() - inset; x++) {
            for (int z = chunk.getMinBlockZ() + inset; z <= chunk.getMaxBlockZ() - inset; z++) {
                for (int y = top; y >= bottom; y--) {
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    if (LairTerrain.isPassable(state) && state.getFluidState().isEmpty()
                            && LairTerrain.isGround(level.getBlockState(pos.below()))) {
                        origins.add(pos);
                    }
                }
            }
        }
        return origins;
    }

    /** How far below the floor level a lake or pool bottom may lie; the water is removed and filled up. */
    private static final int MAX_WATER_DEPTH = 10;

    /** Why a footprint was rejected; the names are mirrored by the feature's attempt results. */
    public enum Rejection {
        OUTSIDE_REGION, GROUND_TOO_HIGH, GROUND_TOO_LOW, NOT_SOLID
    }

    /** Outcome of scanning a footprint: the ground height of every column, or the reason it was rejected. */
    public record SurfaceScan(Map<BlockPos, Integer> surfaces, Rejection rejection) {

        public boolean accepted() {
            return this.rejection == null;
        }
    }

    private record ColumnSurface(int y, Rejection rejection) {

        static ColumnSurface rejected(Rejection rejection) {
            return new ColumnSurface(0, rejection);
        }
    }

    public static SurfaceScan scanSurfaces(WorldGenLevel level, BoundingBox box, int floorY, int variation) {
        Map<BlockPos, Integer> surfaces = new HashMap<>();
        for (int x = box.minX(); x <= box.maxX(); x++) {
            for (int z = box.minZ(); z <= box.maxZ(); z++) {
                BlockPos column = new BlockPos(x, floorY, z);
                if (!level.ensureCanWrite(column)) {
                    return new SurfaceScan(null, Rejection.OUTSIDE_REGION);
                }
                ColumnSurface surface = findSurface(level, x, z, box, floorY, variation);
                if (surface.rejection() != null) {
                    return new SurfaceScan(null, surface.rejection());
                }
                surfaces.put(column, surface.y());
            }
        }
        return new SurfaceScan(surfaces, null);
    }

    private static ColumnSurface findSurface(WorldGenLevel level, int x, int z, BoundingBox box, int floorY,
                                             int variation) {
        boolean underwater = false;
        for (int y = box.maxY(); y >= floorY - MAX_WATER_DEPTH; y--) {
            BlockState state = level.getBlockState(new BlockPos(x, y, z));
            underwater |= state.getFluidState().is(FluidTags.WATER);
            if (!LairTerrain.isPassable(state)) {
                return classifySurface(level, x, y, z, state, floorY, variation, underwater);
            }
        }
        return ColumnSurface.rejected(Rejection.GROUND_TOO_LOW);
    }

    private static ColumnSurface classifySurface(WorldGenLevel level, int x, int y, int z, BlockState state,
                                                 int floorY, int variation, boolean underwater) {
        if (y > floorY + variation) {
            return ColumnSurface.rejected(Rejection.GROUND_TOO_HIGH);
        }
        int lowest = underwater ? floorY - MAX_WATER_DEPTH : floorY - variation;
        if (y < lowest) {
            return ColumnSurface.rejected(Rejection.GROUND_TOO_LOW);
        }
        boolean solid = LairTerrain.isGround(state) && LairTerrain.isGround(level.getBlockState(new BlockPos(x, y - 1, z)));
        return solid ? new ColumnSurface(y, null) : ColumnSurface.rejected(Rejection.NOT_SOLID);
    }

    /** True if an earlier structure (camp, hut, another lair) already stands inside the footprint. */
    public static boolean overlapsUnbreakable(WorldGenLevel level, BoundingBox box, int floorY) {
        for (int x = box.minX(); x <= box.maxX(); x++) {
            for (int z = box.minZ(); z <= box.maxZ(); z++) {
                for (int y = floorY; y <= box.maxY(); y++) {
                    if (level.getBlockState(new BlockPos(x, y, z)).is(ModTags.OGRE_UNBREAKABLE)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /** Removes everything above the floor inside the footprint, except unbreakable blocks such as bedrock. */
    public static void clearVolume(WorldGenLevel level, BoundingBox box, int floorY) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int x = box.minX(); x <= box.maxX(); x++) {
            for (int z = box.minZ(); z <= box.maxZ(); z++) {
                for (int y = floorY + 1; y <= box.maxY(); y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    if (!state.isAir() && state.getDestroySpeed(level, pos) >= 0.0F) {
                        level.setBlock(pos, air, Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }

    /** Fills the gap between each column's ground and the floor level, so the structure never floats. */
    public static void fillFoundations(WorldGenLevel level, RandomSource random, BlockStateProvider foundation,
                                       Map<BlockPos, Integer> surfaces, int floorY) {
        surfaces.forEach((column, surfaceY) -> {
            for (int y = surfaceY + 1; y <= floorY; y++) {
                BlockPos pos = new BlockPos(column.getX(), y, column.getZ());
                level.setBlock(pos, foundation.getState(random, pos), Block.UPDATE_CLIENTS);
            }
        });
    }
}