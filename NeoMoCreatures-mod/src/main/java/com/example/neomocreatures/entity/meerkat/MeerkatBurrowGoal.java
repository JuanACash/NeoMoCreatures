package com.example.neomocreatures.entity.meerkat;

import java.util.EnumSet;

import net.minecraft.world.entity.ai.goal.Goal;

/** Hides underground, sometimes peeking with its head, until no player is around. */
public class MeerkatBurrowGoal extends Goal {

    private static final int DIVE_TICKS = 20;
    private static final int DIG_PARTICLE_PERIOD = 4;
    private static final int MIN_HIDDEN_TICKS = 60;
    private static final int PEEK_TICKS = 60;
    private static final int PEEK_CHANCE = 100;
    private static final double SAFE_RADIUS = 10.0D;
    private static final double TOO_CLOSE_RADIUS = 4.0D;

    private final MoCMeerkatEntity meerkat;
    private int ticks;
    private boolean finished;

    public MeerkatBurrowGoal(MoCMeerkatEntity meerkat) {
        this.meerkat = meerkat;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        return this.meerkat.consumeBurrowRequest() && this.meerkat.canBurrowHere();
    }

    @Override
    public boolean canContinueToUse() {
        return !this.finished && this.meerkat.canBurrowHere();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.finished = false;
        this.meerkat.getNavigation().stop();
        changeTo(MeerkatBurrowState.DIVING);
    }

    @Override
    public void tick() {
        this.ticks++;
        switch (this.meerkat.getBurrowState()) {
            case DIVING -> {
                if (this.ticks % DIG_PARTICLE_PERIOD == 0) {
                    this.meerkat.spawnBurrowParticles();
                }
                if (this.ticks >= DIVE_TICKS) {
                    changeTo(MeerkatBurrowState.HIDDEN);
                }
            }
            case HIDDEN -> tickHidden();
            case PEEKING -> tickPeeking();
            case NONE -> this.finished = true;
        }
    }

    private void tickHidden() {
        if (this.ticks < MIN_HIDDEN_TICKS) {
            return;
        }
        boolean safe = this.meerkat.findThreat(SAFE_RADIUS) == null;
        boolean curious = this.meerkat.getRandom().nextInt(PEEK_CHANCE) == 0
                && this.meerkat.findThreat(TOO_CLOSE_RADIUS) == null;
        if (safe || curious) {
            changeTo(MeerkatBurrowState.PEEKING);
        }
    }

    private void tickPeeking() {
        if (this.meerkat.findThreat(TOO_CLOSE_RADIUS) != null) {
            changeTo(MeerkatBurrowState.HIDDEN);
        } else if (this.ticks >= PEEK_TICKS) {
            if (this.meerkat.findThreat(SAFE_RADIUS) == null) {
                this.finished = true;
            } else {
                changeTo(MeerkatBurrowState.HIDDEN);
            }
        }
    }

    private void changeTo(MeerkatBurrowState state) {
        this.ticks = 0;
        this.meerkat.setBurrowState(state);
        this.meerkat.spawnBurrowParticles();
    }

    @Override
    public void stop() {
        this.meerkat.setBurrowState(MeerkatBurrowState.NONE);
    }
}