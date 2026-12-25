package com.example.neomocreatures.entity.vulture;

import java.util.Comparator;
import java.util.Optional;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Badly hurt players and animals out in the open. */
class WoundedPreyInterest implements VultureInterest {

    private static final double RANGE = 32.0D;
    private static final double VERTICAL_RANGE = 24.0D;
    private static final float WOUNDED_HEALTH_RATIO = 0.35F;

    @Override
    public Optional<Vec3> locate(MoCVultureEntity vulture) {
        return vulture.level()
                .getEntitiesOfClass(LivingEntity.class,
                        vulture.getBoundingBox().inflate(RANGE, VERTICAL_RANGE, RANGE),
                        WoundedPreyInterest::isWoundedPrey)
                .stream()
                .min(Comparator.comparingDouble(vulture::distanceToSqr))
                .map(Entity::position);
    }

    private static boolean isWoundedPrey(LivingEntity entity) {
        boolean isPrey = entity instanceof Player player
                ? !player.isCreative() && !player.isSpectator()
                : entity instanceof Animal && !(entity instanceof MoCVultureEntity);
        return isPrey
                && entity.isAlive()
                && entity.getHealth() <= entity.getMaxHealth() * WOUNDED_HEALTH_RATIO
                && VultureFlight.hasOpenSky(entity);
    }
}