package com.example.neomocreatures.entity.chimpanzee.ai;

import java.util.EnumSet;

import com.example.neomocreatures.entity.chimpanzee.ChimpanzeeBackCarry;
import com.example.neomocreatures.entity.chimpanzee.MoCChimpanzeeEntity;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

/**
 * A wild chimpanzee clinging to a player's back keeps attacking them. It holds no movement flags,
 * because {@link ClingToPlayerGoal} already keeps it still. If it loses its target it lets go.
 */
public class ClingAttackGoal extends Goal {

    private static final int ATTACK_INTERVAL_TICKS = 20;

    private final MoCChimpanzeeEntity chimpanzee;
    private int attackCooldown;

    public ClingAttackGoal(MoCChimpanzeeEntity chimpanzee) {
        this.chimpanzee = chimpanzee;
        this.setFlags(EnumSet.noneOf(Flag.class));
    }

    @Override
    public boolean canUse() {
        return !this.chimpanzee.isTame() && this.chimpanzee.isOnPlayerBack();
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.attackCooldown = ATTACK_INTERVAL_TICKS;
    }

    @Override
    public void tick() {
        if (!(this.chimpanzee.getVehicle() instanceof Player player)) {
            return;
        }
        if (this.chimpanzee.getTarget() != player) {
            ChimpanzeeBackCarry.dropFromBack(this.chimpanzee, player);
            return;
        }
        if (--this.attackCooldown <= 0) {
            this.attackCooldown = ATTACK_INTERVAL_TICKS;
            this.chimpanzee.doHurtTarget(player);
        }
    }
}