package com.example.neomocreatures.entity.meerkat;

import java.util.EnumSet;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;

/** Makes an idle meerkat stand on its hind legs and watch its surroundings for a while. */
public class MeerkatSentinelGoal extends Goal {

    private static final int START_CHANCE = 120;
    private static final int MIN_TICKS = 60;
    private static final int EXTRA_TICKS = 80;
    private static final int LOOK_PERIOD = 25;
    private static final float LOOK_YAW_RANGE = 70.0F;

    private final MoCMeerkatEntity meerkat;
    private int ticksLeft;
    private float lookYaw;

    public MeerkatSentinelGoal(MoCMeerkatEntity meerkat) {
        this.meerkat = meerkat;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        return canStand() && this.meerkat.getRandom().nextInt(reducedTickDelay(START_CHANCE)) == 0;
    }

    @Override
    public boolean canContinueToUse() {
        return this.ticksLeft > 0 && canStand() && this.meerkat.hurtTime == 0;
    }

    private boolean canStand() {
        return this.meerkat.onGround() && !this.meerkat.isInWater();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.ticksLeft = MIN_TICKS + this.meerkat.getRandom().nextInt(EXTRA_TICKS);
        this.meerkat.getNavigation().stop();
        this.lookYaw = this.meerkat.yBodyRot;
        this.meerkat.setStanding(true);
    }

    @Override
    public void tick() {
        if (this.ticksLeft-- % LOOK_PERIOD == 0) {
            float offset = (this.meerkat.getRandom().nextFloat() * 2.0F - 1.0F) * LOOK_YAW_RANGE;
            this.lookYaw = this.meerkat.yBodyRot + offset;
        }
        // The look control pulls the head back every tick, so the target must be refreshed
        float radians = this.lookYaw * Mth.DEG_TO_RAD;
        this.meerkat.getLookControl().setLookAt(this.meerkat.getX() - Mth.sin(radians),
                this.meerkat.getEyeY(), this.meerkat.getZ() + Mth.cos(radians));
    }

    @Override
    public void stop() {
        this.meerkat.setStanding(false);
    }
}