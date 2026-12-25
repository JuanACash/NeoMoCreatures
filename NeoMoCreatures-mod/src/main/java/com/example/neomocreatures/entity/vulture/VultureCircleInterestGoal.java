package com.example.neomocreatures.entity.vulture;

import java.util.EnumSet;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/** Circles over a point of interest for as long as it exists. */
class VultureCircleInterestGoal extends Goal {

    private static final int SCAN_INTERVAL = 40;

    private final MoCVultureEntity vulture;
    private final VultureInterest interest;
    private final double radius;
    private final double height;
    private Vec3 center;
    private int nextScanTick;
    private int direction;

    VultureCircleInterestGoal(MoCVultureEntity vulture, VultureInterest interest, double radius, double height) {
        this.vulture = vulture;
        this.interest = interest;
        this.radius = radius;
        this.height = height;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.vulture.getTarget() != null || this.vulture.tickCount < this.nextScanTick) {
            return false;
        }
        scan();
        return this.center != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.center != null && this.vulture.getTarget() == null;
    }

    @Override
    public void start() {
        this.vulture.getNavigation().stop();
        this.direction = this.vulture.getRandom().nextBoolean() ? 1 : -1;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (this.vulture.tickCount >= this.nextScanTick) {
            scan();
        }
        if (this.center != null) {
            VultureFlight.orbit(this.vulture, this.center.x, this.center.z,
                    this.center.y + this.height, this.radius, this.direction);
        }
    }

    private void scan() {
        this.nextScanTick = this.vulture.tickCount + SCAN_INTERVAL;
        this.center = this.interest.locate(this.vulture).orElse(null);
    }
}