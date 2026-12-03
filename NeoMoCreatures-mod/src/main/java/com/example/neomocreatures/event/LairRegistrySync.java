package com.example.neomocreatures.event;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.worldgen.lair.LairAreas;
import com.example.neomocreatures.worldgen.lair.PendingLairs;

import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Stores the lair areas queued by world generation, so they are saved with the world. */
@EventBusSubscriber(modid = NeoMoCreatures.MODID)
public final class LairRegistrySync {

    private LairRegistrySync() {
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) {
            PendingLairs.drainInto(level);
        }
    }

    /** Rebuilds the in-memory lair index from the saved registry as each dimension loads. */
    @SubscribeEvent
    public static void onLevelLoad(LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level) {
            LairAreas.load(level);
        }
    }

    /** Saves what is still queued and drops the queue, so nothing leaks into the next world. */
    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        for (ServerLevel level : event.getServer().getAllLevels()) {
            PendingLairs.drainInto(level);
        }
        PendingLairs.clear();
        LairAreas.clear();
    }
}