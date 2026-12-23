package com.example.neomocreatures.entity.gorilla;

/** Timer of the ground slam animation, ticked on both sides. */
final class GorillaGroundSlam {

    private static final int DURATION_TICKS = 24;
    private static final int IMPACT_TICK = DURATION_TICKS / 2;

    private int elapsed = DURATION_TICKS;

    void start() {
        this.elapsed = 0;
    }

    boolean isActive() {
        return this.elapsed < DURATION_TICKS;
    }

    /** Advances the timer and returns true on the tick the hands hit the ground. */
    boolean tick() {
        return isActive() && ++this.elapsed == IMPACT_TICK;
    }

    float progress(float partialTick) {
        return isActive() ? (this.elapsed + partialTick) / DURATION_TICKS : 0.0F;
    }
}