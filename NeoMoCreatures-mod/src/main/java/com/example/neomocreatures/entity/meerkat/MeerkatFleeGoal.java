package com.example.neomocreatures.entity.meerkat;

import java.util.Comparator;
import java.util.EnumSet;

import com.example.neomocreatures.util.MoCTickUtil;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

/** Runs from players, preferably towards other meerkats, and asks to burrow when cornered. */
public class MeerkatFleeGoal extends Goal {

    private static final double SCARE_RADIUS = 8.0D;
    private static final double SAFE_MARGIN = 4.0D;
    private static final double CORNERED_RADIUS = 3.0D;
    private static final double REFUGE_RADIUS = 16.0D;
    private static final double REFUGE_MIN_GAIN_SQR = 16.0D;
    private static final double SPEED = 1.5D;

    private final MoCMeerkatEntity meerkat;
    private LivingEntity threat;

    public MeerkatFleeGoal(MoCMeerkatEntity meerkat) {
        this.meerkat = meerkat;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.meerkat.isHeld() || !MoCTickUtil.isScanTick(this.meerkat, MoCTickUtil.GOAL_SCAN_INTERVAL)) {
            return false;
        }
        this.threat = this.meerkat.findThreat(SCARE_RADIUS);
        return this.threat != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.threat.isAlive() && this.meerkat.isStillThreat(this.threat)
                && this.meerkat.distanceTo(this.threat) < SCARE_RADIUS + SAFE_MARGIN;
    }

    @Override
    public void start() {
        escape();
    }

    @Override
    public void tick() {
        boolean cornered = this.meerkat.distanceTo(this.threat) < CORNERED_RADIUS
                || (this.meerkat.getNavigation().isDone() && !escape());
        if (cornered && this.meerkat.canBurrowHere()) {
            this.meerkat.requestBurrow();
        }
    }

    private boolean escape() {
        double threatDistance = this.meerkat.distanceToSqr(this.threat);
        MoCMeerkatEntity refuge = this.meerkat.level()
                .getEntitiesOfClass(MoCMeerkatEntity.class, this.meerkat.getBoundingBox().inflate(REFUGE_RADIUS),
                        other -> other != this.meerkat
                                && other.distanceToSqr(this.threat) > threatDistance + REFUGE_MIN_GAIN_SQR)
                .stream()
                .min(Comparator.comparingDouble(this.meerkat::distanceToSqr))
                .orElse(null);
        if (refuge != null && this.meerkat.getNavigation().moveTo(refuge, SPEED)) {
            return true;
        }
        Vec3 away = DefaultRandomPos.getPosAway(this.meerkat, 12, 6, this.threat.position());
        return away != null && away.distanceToSqr(this.threat.position()) > threatDistance
                && this.meerkat.getNavigation().moveTo(away.x, away.y, away.z, SPEED);
    }
}