package com.example.neomocreatures.entity.gorilla;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;

/** Wild adults attack players who invade their space or get close to a baby. */
final class TerritorialTargetGoal extends NearestAttackableTargetGoal<Player> {

    private static final double ATTACK_RANGE = 4.0D;
    private static final double BABY_GUARD_RANGE = 5.0D;
    private static final double BABY_WATCH_RANGE = 16.0D;
    private static final int CHECK_INTERVAL_TICKS = 10;

    private final MoCGorillaEntity gorilla;

    TerritorialTargetGoal(MoCGorillaEntity gorilla) {
        super(gorilla, Player.class, CHECK_INTERVAL_TICKS, true, false,
                intruder -> isIntruder(gorilla, intruder));
        this.gorilla = gorilla;
    }

    @Override
    public boolean canUse() {
        return !this.gorilla.isBaby() && !this.gorilla.isTame() && super.canUse();
    }

    private static boolean isIntruder(MoCGorillaEntity gorilla, LivingEntity intruder) {
        boolean invadesTerritory = gorilla.guardsTerritory()
                && gorilla.distanceToSqr(intruder) <= ATTACK_RANGE * ATTACK_RANGE;
        return invadesTerritory || isNearBaby(gorilla, intruder);
    }

    private static boolean isNearBaby(MoCGorillaEntity gorilla, LivingEntity intruder) {
        return !gorilla.level().getEntitiesOfClass(MoCGorillaEntity.class,
                intruder.getBoundingBox().inflate(BABY_GUARD_RANGE),
                baby -> baby.isBaby() && !baby.isTame()
                        && baby.distanceToSqr(gorilla) <= BABY_WATCH_RANGE * BABY_WATCH_RANGE).isEmpty();
    }
}