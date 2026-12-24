package com.example.neomocreatures.entity.gorilla;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/** Occasional two-legged walk: the server decides it, the client blends the pose. */
final class GorillaBipedalWalk {

    private static final float START_CHANCE = 0.3F;
    private static final int MAX_TICKS = 160;
    private static final float TRANSITION_STEP = 0.125F;

    private boolean wasWalking;
    private int remainingTicks;
    private float progress;
    private float previousProgress;

    /** Rolls the chance each time a walk starts and returns whether to stay upright. */
    boolean tickServer(boolean allowed, boolean walking, RandomSource random) {
        if (!allowed || !walking) {
            this.remainingTicks = 0;
        } else if (!this.wasWalking && random.nextFloat() < START_CHANCE) {
            this.remainingTicks = MAX_TICKS;
        }
        this.wasWalking = walking;
        if (this.remainingTicks <= 0) {
            return false;
        }
        this.remainingTicks--;
        return true;
    }

    /** An interruption snaps back to all fours so the rider sits correctly. */
    void tickClient(boolean upright, boolean interrupted) {
        if (interrupted) {
            this.progress = 0.0F;
            this.previousProgress = 0.0F;
            return;
        }
        this.previousProgress = this.progress;
        float step = upright ? TRANSITION_STEP : -TRANSITION_STEP;
        this.progress = Mth.clamp(this.progress + step, 0.0F, 1.0F);
    }

    float progress(float partialTick) {
        return Mth.lerp(partialTick, this.previousProgress, this.progress);
    }
}