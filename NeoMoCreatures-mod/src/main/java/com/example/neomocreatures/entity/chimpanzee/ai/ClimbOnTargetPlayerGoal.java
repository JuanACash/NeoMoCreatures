package com.example.neomocreatures.entity.chimpanzee.ai;

import com.example.neomocreatures.entity.chimpanzee.ChimpanzeeBackCarry;
import com.example.neomocreatures.entity.chimpanzee.MoCChimpanzeeEntity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

/** An angry wild adult chimpanzee that reaches its player target jumps onto the player's back. */
public class ClimbOnTargetPlayerGoal extends Goal {

    private static final double CLIMB_REACH_SQR = 4.0D;

    private final MoCChimpanzeeEntity chimpanzee;

    public ClimbOnTargetPlayerGoal(MoCChimpanzeeEntity chimpanzee) {
        this.chimpanzee = chimpanzee;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.chimpanzee.getTarget();
        return !this.chimpanzee.isTame()
                && !this.chimpanzee.isBaby()
                && !this.chimpanzee.isPassenger()
                && this.chimpanzee.canClimbOnPlayer()
                && target instanceof Player player
                && !player.isSpectator()
                && player.getPassengers().isEmpty()
                && this.chimpanzee.distanceToSqr(player) <= CLIMB_REACH_SQR;
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }

    @Override
    public void start() {
        if (this.chimpanzee.getTarget() instanceof Player player) {
            ChimpanzeeBackCarry.mount(this.chimpanzee, player);
        }
    }
}