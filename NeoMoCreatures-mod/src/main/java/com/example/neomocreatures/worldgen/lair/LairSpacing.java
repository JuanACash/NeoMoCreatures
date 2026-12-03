package com.example.neomocreatures.worldgen.lair;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.core.QuartPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;

/**
 * Spreads ogre prince lairs over the world. The world is split into square cells of
 * {@link #SPACING_CHUNKS} chunks and each cell holds at most one lair of any kind, so lairs are always
 * more than {@link #SEPARATION_CHUNKS} chunks apart.
 *
 * <p>For every kind, a cell draws candidate chunks from the world seed and keeps the first ones whose biome
 * matches the kind. When several kinds fit the same cell, one is picked by weight. Up to
 * {@value #HOST_CHUNKS_PER_CELL} chunks of the chosen kind may try to host the lair; the first with a valid
 * site claims the cell (see {@link LairAreas}). Everything is derived from the seed and the biome source,
 * so any worldgen thread gets the same answer.
 */
public final class LairSpacing {

    /** Size of a grid cell, in chunks. */
    public static final int SPACING_CHUNKS = 12;

    /** Minimum distance between lairs of neighbouring cells, in chunks. Must be smaller than the spacing. */
    public static final int SEPARATION_CHUNKS = 7;

    private static final int HOST_CHUNKS_PER_CELL = 4;
    private static final int CANDIDATES_PER_KIND = 24;
    private static final int CANDIDATE_SALT = 51_731_927;
    private static final int CHOICE_SALT = 51_731_911;

    private record CellPlan(OgreLairKind kind, List<ChunkPos> hostChunks) {
    }

    private LairSpacing() {
    }

    /** The grid cell a chunk belongs to, in cell coordinates. */
    public static ChunkPos cellOf(ChunkPos chunk) {
        return new ChunkPos(Math.floorDiv(chunk.x, SPACING_CHUNKS), Math.floorDiv(chunk.z, SPACING_CHUNKS));
    }

    /** True if this chunk may try to host the lair of its cell for the given kind. */
    public static boolean isHostChunk(WorldGenLevel level, OgreLairKind kind, ChunkPos chunk) {
        ChunkPos cell = cellOf(chunk);
        if (!candidateChunks(level.getSeed(), cell, kind).contains(chunk)) {
            return false;
        }
        return planOf(level, cell)
                .filter(plan -> plan.kind() == kind && plan.hostChunks().contains(chunk))
                .isPresent();
    }

    private static Optional<CellPlan> planOf(WorldGenLevel level, ChunkPos cell) {
        long seed = level.getSeed();
        List<CellPlan> options = new ArrayList<>();
        for (OgreLairKind kind : OgreLairKind.values()) {
            List<ChunkPos> hosts = hostChunksInBiome(level, kind, candidateChunks(seed, cell, kind));
            if (!hosts.isEmpty()) {
                options.add(new CellPlan(kind, hosts));
            }
        }
        return pickByWeight(seed, cell, options);
    }

    private static List<ChunkPos> candidateChunks(long seed, ChunkPos cell, OgreLairKind kind) {
        WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(0L));
        random.setLargeFeatureWithSalt(seed, cell.x, cell.z, CANDIDATE_SALT + kind.ordinal());
        int range = SPACING_CHUNKS - SEPARATION_CHUNKS;
        List<ChunkPos> candidates = new ArrayList<>(CANDIDATES_PER_KIND);
        for (int i = 0; i < CANDIDATES_PER_KIND; i++) {
            candidates.add(new ChunkPos(cell.x * SPACING_CHUNKS + random.nextInt(range),
                    cell.z * SPACING_CHUNKS + random.nextInt(range)));
        }
        return candidates;
    }

    /** Asks the biome source directly, so it works for chunks that are not loaded or generated yet. */
    private static List<ChunkPos> hostChunksInBiome(WorldGenLevel level, OgreLairKind kind,
                                                    List<ChunkPos> candidates) {
        int quartY = QuartPos.fromBlock((level.getMinBuildHeight() + level.getMaxBuildHeight()) / 2);
        List<ChunkPos> hosts = new ArrayList<>(HOST_CHUNKS_PER_CELL);
        for (ChunkPos candidate : candidates) {
            if (hosts.size() >= HOST_CHUNKS_PER_CELL) {
                break;
            }
            int quartX = QuartPos.fromBlock(candidate.getMiddleBlockX());
            int quartZ = QuartPos.fromBlock(candidate.getMiddleBlockZ());
            if (!hosts.contains(candidate) && level.getUncachedNoiseBiome(quartX, quartY, quartZ).is(kind.biomeTag())) {
                hosts.add(candidate);
            }
        }
        return hosts;
    }

    private static Optional<CellPlan> pickByWeight(long seed, ChunkPos cell, List<CellPlan> options) {
        if (options.isEmpty()) {
            return Optional.empty();
        }
        WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(0L));
        random.setLargeFeatureWithSalt(seed, cell.x, cell.z, CHOICE_SALT);
        int totalWeight = options.stream().mapToInt(plan -> plan.kind().weight()).sum();
        int roll = random.nextInt(totalWeight);
        for (CellPlan plan : options) {
            roll -= plan.kind().weight();
            if (roll < 0) {
                return Optional.of(plan);
            }
        }
        return Optional.empty();
    }
}