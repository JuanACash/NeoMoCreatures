package com.example.neomocreatures.entity.vulture;

import java.util.Comparator;
import java.util.Optional;

import com.example.neomocreatures.event.DeathDropMarker;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;

/** Items left behind by a dead player. */
class DeathDropsInterest implements VultureInterest {

    private static final double RANGE = 48.0D;
    private static final double VERTICAL_RANGE = 32.0D;

    @Override
    public Optional<Vec3> locate(MoCVultureEntity vulture) {
        return vulture.level()
                .getEntitiesOfClass(ItemEntity.class,
                        vulture.getBoundingBox().inflate(RANGE, VERTICAL_RANGE, RANGE),
                        DeathDropMarker::isDeathDrop)
                .stream()
                .min(Comparator.comparingDouble(vulture::distanceToSqr))
                .map(Entity::position);
    }
}