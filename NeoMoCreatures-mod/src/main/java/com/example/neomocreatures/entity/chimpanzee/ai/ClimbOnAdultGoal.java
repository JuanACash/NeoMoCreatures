package com.example.neomocreatures.entity.chimpanzee.ai;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

import com.example.neomocreatures.entity.chimpanzee.MoCChimpanzeeEntity;

import net.minecraft.world.entity.ai.goal.Goal;

/** A baby chimpanzee walks up to a free adult nearby and climbs onto its back. */
public class ClimbOnAdultGoal extends Goal {

    private static final int START_CHANCE = 100;
    private static final int REPATH_INTERVAL = 10;
    private static final int GIVE_UP_TICKS = 200;
    private static final double CLIMB_DISTANCE_SQR = 2.25D;

    private final MoCChimpanzeeEntity baby;
    private final double speed;
    private final double searchRange;
    private MoCChimpanzeeEntity adult;
    private int ticksRunning;

    public ClimbOnAdultGoal(MoCChimpanzeeEntity baby, double speed, double searchRange) {
        this.baby = baby;
        this.speed = speed;
        this.searchRange = searchRange;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!this.baby.canClimbOnBack() || this.baby.getRandom().nextInt(reducedTickDelay(START_CHANCE)) != 0) {
            return false;
        }
        this.adult = findNearestFreeAdult();
        return this.adult != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.adult != null
                && this.baby.canClimbOnBack()
                && this.adult.canCarry(this.baby)
                && this.ticksRunning < GIVE_UP_TICKS;
    }

    @Override
    public void start() {
        this.ticksRunning = 0;
    }

    @Override
    public void tick() {
        this.ticksRunning++;
        this.baby.getLookControl().setLookAt(this.adult, 30.0F, 30.0F);
        if (this.baby.distanceToSqr(this.adult) <= CLIMB_DISTANCE_SQR) {
            this.baby.startRiding(this.adult, true);
            return;
        }
        if (this.ticksRunning % REPATH_INTERVAL == 0) {
            this.baby.getNavigation().moveTo(this.adult, this.speed);
        }
    }

    @Override
    public void stop() {
        this.baby.getNavigation().stop();
        this.adult = null;
        // Failed or timed out: wait before trying again.
        if (!this.baby.isPassenger()) {
            this.baby.startClimbCooldown();
        }
    }

    private MoCChimpanzeeEntity findNearestFreeAdult() {
        List<MoCChimpanzeeEntity> candidates = this.baby.level().getEntitiesOfClass(
                MoCChimpanzeeEntity.class,
                this.baby.getBoundingBox().inflate(this.searchRange),
                adult -> adult.canCarry(this.baby));
        return candidates.stream()
                .min(Comparator.comparingDouble(this.baby::distanceToSqr))
                .orElse(null);
    }
}