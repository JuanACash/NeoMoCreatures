package com.example.neomocreatures.event;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.entity.ogre.MoCOgreEntity;
import com.example.neomocreatures.worldgen.lair.LairRegistry;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;

/** Keeps wild ogres from spawning inside the ogre prince lairs. */
@EventBusSubscriber(modid = NeoMoCreatures.MODID)
public final class LairSpawnGuard {

    private LairSpawnGuard() {
    }

    @SubscribeEvent
    public static void onPositionCheck(MobSpawnEvent.PositionCheck event) {
        Mob mob = event.getEntity();
        if (!(mob instanceof MoCOgreEntity) || !isWildSpawn(event.getSpawnType())) {
            return;
        }
        if (event.getLevel().getLevel() instanceof ServerLevel level
                && LairRegistry.get(level).isInsideLair(mob.blockPosition())) {
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
        }
    }

    /** Only natural spawning is blocked; spawn eggs, commands, spawners and structures are left alone. */
    private static boolean isWildSpawn(MobSpawnType spawnType) {
        return spawnType == MobSpawnType.NATURAL || spawnType == MobSpawnType.CHUNK_GENERATION;
    }
}