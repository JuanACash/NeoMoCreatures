package com.example.neomocreatures.worldgen.lair;

import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * Hand-over point between world generation threads and the server thread. Saved data must only be touched
 * on the server thread, so generation just queues the new lair areas here and the server tick stores them.
 */
public final class PendingLairs {

    private static final Map<ResourceKey<Level>, Queue<BoundingBox>> PENDING = new ConcurrentHashMap<>();

    private PendingLairs() {
    }

    public static void record(ResourceKey<Level> dimension, BoundingBox area) {
        PENDING.computeIfAbsent(dimension, key -> new ConcurrentLinkedQueue<>()).add(area);
    }

    /** Moves the queued areas of this dimension into its registry. Call on the server thread only. */
    public static void drainInto(ServerLevel level) {
        Queue<BoundingBox> queue = PENDING.get(level.dimension());
        if (queue == null || queue.isEmpty()) {
            return;
        }
        LairRegistry registry = LairRegistry.get(level);
        BoundingBox area;
        while ((area = queue.poll()) != null) {
            registry.add(area);
        }
    }

    public static void clear() {
        PENDING.clear();
    }
}