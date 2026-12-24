package com.example.neomocreatures.entity.gorilla;

import java.util.EnumSet;

import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

/** Wild adults slam the ground when a player gets too close. */
final class GroundSlamWarningGoal extends Goal {

    private static final double WARNING_RANGE = 8.0D;
    private static final int COOLDOWN_TICKS = 100;

    private final MoCGorillaEntity gorilla;
    private Player intruder;
    private int readyAtTick;

    GroundSlamWarningGoal(MoCGorillaEntity gorilla) {
        this.gorilla = gorilla;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.gorilla.isBaby() || !this.gorilla.guardsTerritory() || this.gorilla.isTame()
                || this.gorilla.getTarget() != null || this.gorilla.tickCount < this.readyAtTick) {
            return false;
        }
        this.intruder = this.gorilla.level().getNearestPlayer(this.gorilla.getX(), this.gorilla.getY(),
                this.gorilla.getZ(), WARNING_RANGE, EntitySelector.NO_CREATIVE_OR_SPECTATOR);
        return this.intruder != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.gorilla.isSlamming();
    }

    @Override
    public void start() {
        this.gorilla.getNavigation().stop();
        this.gorilla.startGroundSlam();
    }

    @Override
    public void stop() {
        this.readyAtTick = this.gorilla.tickCount + COOLDOWN_TICKS;
        this.intruder = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.gorilla.getLookControl().setLookAt(this.intruder);
    }
}