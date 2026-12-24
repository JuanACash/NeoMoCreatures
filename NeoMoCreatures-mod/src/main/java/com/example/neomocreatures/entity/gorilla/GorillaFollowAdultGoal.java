package com.example.neomocreatures.entity.gorilla;

import java.util.Comparator;
import java.util.EnumSet;

import javax.annotation.Nullable;

import net.minecraft.world.entity.ai.goal.Goal;

/** Babies follow the closest adult that is wild or tamed like themselves. */
final class GorillaFollowAdultGoal extends Goal {

    private static final double SEARCH_RADIUS = 12.0D;
    private static final double SEARCH_HEIGHT = 4.0D;
    private static final double STOP_DISTANCE_SQR = 9.0D;
    private static final double LOSE_DISTANCE_SQR = 256.0D;
    private static final int REPATH_TICKS = 10;

    private final MoCGorillaEntity baby;
    private final double speed;
    @Nullable
    private MoCGorillaEntity adult;
    private int repathDelay;

    GorillaFollowAdultGoal(MoCGorillaEntity baby, double speed) {
        this.baby = baby;
        this.speed = speed;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!this.baby.isBaby()) {
            return false;
        }
        this.adult = this.baby.level()
                .getEntitiesOfClass(MoCGorillaEntity.class,
                        this.baby.getBoundingBox().inflate(SEARCH_RADIUS, SEARCH_HEIGHT, SEARCH_RADIUS),
                        this::isFollowable)
                .stream()
                .min(Comparator.comparingDouble(this.baby::distanceToSqr))
                .orElse(null);
        return this.adult != null && this.baby.distanceToSqr(this.adult) > STOP_DISTANCE_SQR;
    }

    @Override
    public boolean canContinueToUse() {
        if (!this.baby.isBaby() || this.adult == null || !this.adult.isAlive() || !isFollowable(this.adult)) {
            return false;
        }
        double distance = this.baby.distanceToSqr(this.adult);
        return distance > STOP_DISTANCE_SQR && distance <= LOSE_DISTANCE_SQR;
    }

    @Override
    public void start() {
        this.repathDelay = 0;
    }

    @Override
    public void stop() {
        this.adult = null;
        this.baby.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (--this.repathDelay <= 0) {
            this.repathDelay = adjustedTickDelay(REPATH_TICKS);
            this.baby.getNavigation().moveTo(this.adult, this.speed);
        }
    }

    private boolean isFollowable(MoCGorillaEntity other) {
        return !other.isBaby() && other.isTame() == this.baby.isTame();
    }
}