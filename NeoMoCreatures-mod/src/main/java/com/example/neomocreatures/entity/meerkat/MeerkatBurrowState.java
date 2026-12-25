package com.example.neomocreatures.entity.meerkat;

/** Burrowing phases and how far the model sinks in each one (in blocks). */
public enum MeerkatBurrowState {
    NONE(0.0F, 0.0F),
    DIVING(0.15F, 75.0F),
    HIDDEN(1.0F, 0.0F),
    PEEKING(0.78F, 0.0F);

    private final float sinkOffset;
    private final float tiltDegrees;

    MeerkatBurrowState(float sinkOffset, float tiltDegrees) {
        this.sinkOffset = sinkOffset;
        this.tiltDegrees = tiltDegrees;
    }

    public float sinkOffset() {
        return this.sinkOffset;
    }

    /** Nose-down pitch: only the rear and the tail stay above ground. */
    public float tiltDegrees() {
        return this.tiltDegrees;
    }
}