package com.example.neomocreatures.entity.gorilla;

/** Visual state the client needs to draw a gorilla. */
public interface GorillaAppearance {

    boolean isFemale();

    /** Ground slam progress from 0 to 1; 0 while idle. */
    float getGroundSlamProgress(float partialTick);

    /** Arm used by the current punch. */
    boolean punchesWithLeftArm();

    boolean isInSittingPose();

    /** Two-legged stance from 0 (all fours) to 1 (upright). */
    float getBipedalProgress(float partialTick);

}