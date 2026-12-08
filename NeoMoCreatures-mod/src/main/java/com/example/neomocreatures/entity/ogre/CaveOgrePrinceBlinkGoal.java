package com.example.neomocreatures.entity.ogre;

import java.util.EnumSet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

/** Teleports the Cave prince next to a target that is too far to reach on foot. No movement flags. */
public class CaveOgrePrinceBlinkGoal extends Goal {

    private static final double MIN_DISTANCE = 8.0D;
    private static final int COOLDOWN_TICKS = 40;

    private final MoCCaveOgrePrinceEntity prince;
    private long nextBlinkTime;

    public CaveOgrePrinceBlinkGoal(MoCCaveOgrePrinceEntity prince) {
        this.prince = prince;
        this.setFlags(EnumSet.noneOf(Goal.Flag.class));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.prince.getTarget();
        return target != null && target.isAlive()
                && this.prince.level().getGameTime() >= this.nextBlinkTime
                && this.prince.distanceTo(target) > MIN_DISTANCE;
    }

    /** One teleport per activation: the work is done in start() and the goal ends right away. */
    @Override
    public boolean canContinueToUse() {
        return false;
    }

    @Override
    public void start() {
        LivingEntity target = this.prince.getTarget();
        if (target != null) {
            this.prince.getTeleporter().teleportNear(target);
        }
        this.nextBlinkTime = this.prince.level().getGameTime() + COOLDOWN_TICKS;
    }
}