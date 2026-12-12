package com.example.neomocreatures.entity.chimpanzee.ai;

import java.util.EnumSet;

import com.example.neomocreatures.entity.chimpanzee.MoCChimpanzeeEntity;

import net.minecraft.world.entity.ai.goal.Goal;

/**
 * Runs while a baby sits on an adult's back. It holds the movement flags so no other goal
 * (panic, strolling...) makes the baby walk, and it gets the baby off after a while,
 * when it is hurt, or when it grows up.
 */
public class RideAdultGoal extends Goal {

    private static final int MIN_RIDE_TICKS = 600;
    private static final int MAX_RIDE_TICKS = 1800;

    private final MoCChimpanzeeEntity baby;
    private int ticksLeft;

    public RideAdultGoal(MoCChimpanzeeEntity baby) {
        this.baby = baby;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        return this.baby.isCarried();
    }

    @Override
    public boolean canContinueToUse() {
        return this.baby.isCarried() && this.baby.isSmallEnoughToBeCarried()
                && this.ticksLeft > 0 && this.baby.hurtTime == 0;
    }

    @Override
    public void start() {
        this.ticksLeft = MIN_RIDE_TICKS + this.baby.getRandom().nextInt(MAX_RIDE_TICKS - MIN_RIDE_TICKS + 1);
    }

    @Override
    public void tick() {
        this.ticksLeft--;
    }

    @Override
    public void stop() {
        if (this.baby.getVehicle() instanceof MoCChimpanzeeEntity) {
            this.baby.stopRiding();
        }
        this.baby.startClimbCooldown();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}