package com.example.neomocreatures.entity.meerkat;

import java.util.Comparator;
import java.util.EnumSet;

import com.example.neomocreatures.util.MoCTickUtil;

import net.minecraft.world.entity.ai.goal.Goal;

/** Keeps wild meerkats together by walking back to the nearest one. */
public class MeerkatHerdGoal extends Goal {

    private static final double SEARCH_RADIUS = 24.0D;
    private static final double TOO_FAR_SQR = 64.0D;
    private static final double CLOSE_ENOUGH_SQR = 16.0D;
    private static final double SPEED = 1.0D;

    private final MoCMeerkatEntity meerkat;
    private MoCMeerkatEntity companion;

    public MeerkatHerdGoal(MoCMeerkatEntity meerkat) {
        this.meerkat = meerkat;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.meerkat.isTame() || this.meerkat.isBaby() || !MoCTickUtil.isScanTick(this.meerkat, MoCTickUtil.GOAL_SCAN_INTERVAL)) {
            return false;
        }
        this.companion = this.meerkat.level()
                .getEntitiesOfClass(MoCMeerkatEntity.class, this.meerkat.getBoundingBox().inflate(SEARCH_RADIUS),
                        other -> other != this.meerkat && !other.isTame())
                .stream()
                .min(Comparator.comparingDouble(this.meerkat::distanceToSqr))
                .orElse(null);
        return this.companion != null && this.meerkat.distanceToSqr(this.companion) > TOO_FAR_SQR;
    }

    @Override
    public boolean canContinueToUse() {
        return this.companion.isAlive() && !this.meerkat.getNavigation().isDone()
                && this.meerkat.distanceToSqr(this.companion) > CLOSE_ENOUGH_SQR;
    }

    @Override
    public void start() {
        this.meerkat.getNavigation().moveTo(this.companion, SPEED);
    }
}