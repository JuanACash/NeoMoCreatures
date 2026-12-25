package com.example.neomocreatures.entity.vulture;

import java.util.EnumSet;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;

/** Keeps the vulture circling high above the ground, with short rests in between. */
class VultureSoarGoal extends Goal {

    private static final int MIN_SOAR_TICKS = 600;
    private static final int MAX_SOAR_TICKS = 1200;
    private static final int MIN_REST_TICKS = 160;
    private static final int MAX_REST_TICKS = 300;
    private static final int MIN_ALTITUDE = 10;
    private static final int MAX_ALTITUDE = 18;
    private static final double CIRCLE_RADIUS = 12.0D;

    private final MoCVultureEntity vulture;
    private double centerX;
    private double centerZ;
    private double soarY;
    private int direction;
    private int soarEndTick;
    private int nextSoarTick;

    VultureSoarGoal(MoCVultureEntity vulture) {
        this.vulture = vulture;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        boolean rested = this.vulture.tickCount >= this.nextSoarTick || this.vulture.hurtTime > 0;
        return rested && this.vulture.getTarget() == null && !this.vulture.isPassenger()
                && VultureFlight.hasOpenSky(this.vulture);
    }

    @Override
    public boolean canContinueToUse() {
        return this.vulture.tickCount < this.soarEndTick
                && this.vulture.getTarget() == null
                && !this.vulture.isPassenger();
    }

    @Override
    public void start() {
        this.vulture.getNavigation().stop();
        this.centerX = this.vulture.getX();
        this.centerZ = this.vulture.getZ();
        this.soarY = VultureFlight.groundHeight(this.vulture.level(), this.centerX, this.centerZ)
                + randomBetween(MIN_ALTITUDE, MAX_ALTITUDE);
        this.direction = this.vulture.getRandom().nextBoolean() ? 1 : -1;
        this.soarEndTick = this.vulture.tickCount + randomBetween(MIN_SOAR_TICKS, MAX_SOAR_TICKS);
    }

    @Override
    public void stop() {
        // Only rest after a full flight, not when combat interrupts it
        if (this.vulture.tickCount >= this.soarEndTick) {
            this.nextSoarTick = this.vulture.tickCount + randomBetween(MIN_REST_TICKS, MAX_REST_TICKS);
        }
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        VultureFlight.orbit(this.vulture, this.centerX, this.centerZ, this.soarY, CIRCLE_RADIUS, this.direction);
    }

    private int randomBetween(int min, int max) {
        return Mth.nextInt(this.vulture.getRandom(), min, max);
    }
}