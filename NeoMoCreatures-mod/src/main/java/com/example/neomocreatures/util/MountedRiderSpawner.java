package com.example.neomocreatures.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ServerLevelAccessor;

/**
 * Creates a fully initialised vanilla mob (equipment, AI goals) riding the given mount.
 * Call it from the mount's {@code finalizeSpawn}: the rider is not added to the level here, the
 * spawner adds it together with the mount. That is safe during world generation.
 */
public final class MountedRiderSpawner {

    private MountedRiderSpawner() {
    }

    public static void spawn(ServerLevelAccessor level, Mob mount, EntityType<?> riderType) {
        Entity rider = riderType.create(level.getLevel());
        if (!(rider instanceof Mob mob)) {
            return;
        }
        mob.moveTo(mount.getX(), mount.getY(), mount.getZ(), mount.getYRot(), 0F);
        // finalizeSpawn gives the rider its default gear (e.g. a skeleton's bow) and
        // picks its attack goal; skipping it leaves skeletons unarmed and melee-only.
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mount.blockPosition()), MobSpawnType.JOCKEY, null);
        mob.startRiding(mount);
    }
}