package com.example.neomocreatures.worldgen.lair;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * Thread-safe, in-memory view of the built lairs, usable from world generation threads. It lets other
 * features keep out of a lair, and lets a grid cell be claimed by exactly one lair. The saved copy lives in
 * {@link LairRegistry}; this index is rebuilt from it when a level loads.
 */
public final class LairAreas {

    private static final Map<ResourceKey<Level>, List<BoundingBox>> AREAS = new ConcurrentHashMap<>();
    private static final Map<ResourceKey<Level>, Set<ChunkPos>> CLAIMED_CELLS = new ConcurrentHashMap<>();

    private LairAreas() {
    }

    /** Indexes a new lair and queues it to be saved. */
    public static void register(ResourceKey<Level> dimension, BoundingBox area) {
        AREAS.computeIfAbsent(dimension, key -> new CopyOnWriteArrayList<>()).add(area);
        PendingLairs.record(dimension, area);
    }

    /** True if the column lies inside the footprint of a lair, at any height. */
    public static boolean coversColumn(ResourceKey<Level> dimension, int x, int z) {
        List<BoundingBox> areas = AREAS.get(dimension);
        if (areas == null) {
            return false;
        }
        for (BoundingBox area : areas) {
            if (x >= area.minX() && x <= area.maxX() && z >= area.minZ() && z <= area.maxZ()) {
                return true;
            }
        }
        return false;
    }

    public static boolean isCellClaimed(ResourceKey<Level> dimension, ChunkPos cell) {
        Set<ChunkPos> cells = CLAIMED_CELLS.get(dimension);
        return cells != null && cells.contains(cell);
    }

    /** Atomically claims a grid cell; only the first caller gets true. */
    public static boolean tryClaimCell(ResourceKey<Level> dimension, ChunkPos cell) {
        return CLAIMED_CELLS.computeIfAbsent(dimension, key -> ConcurrentHashMap.newKeySet()).add(cell);
    }

    /** Rebuilds the index of one dimension from its saved registry. Call on the server thread. */
    public static void load(ServerLevel level) {
        List<BoundingBox> saved = LairRegistry.get(level).areas();
        Set<ChunkPos> cells = ConcurrentHashMap.newKeySet();
        for (BoundingBox area : saved) {
            cells.add(LairSpacing.cellOf(new ChunkPos(area.getCenter())));
        }
        AREAS.put(level.dimension(), new CopyOnWriteArrayList<>(saved));
        CLAIMED_CELLS.put(level.dimension(), cells);
    }

    public static void clear() {
        AREAS.clear();
        CLAIMED_CELLS.clear();
    }
}