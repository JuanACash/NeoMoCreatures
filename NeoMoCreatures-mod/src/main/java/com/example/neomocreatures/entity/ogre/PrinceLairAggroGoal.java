package com.example.neomocreatures.entity.ogre;

import java.util.EnumSet;

import javax.annotation.Nullable;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

/**
 * Makes a prince hunt the first player that enters its lair. The hunt only ends when that player
 * dies or leaves the dimension (or the prince dies); leaving the lair does not end it.
 */
public class PrinceLairAggroGoal extends Goal {

    private final MoCOgrePrinceEntity prince;
    @Nullable
    private Player hunted;

    public PrinceLairAggroGoal(MoCOgrePrinceEntity prince) {
        this.prince = prince;
        this.setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        if (!this.isHuntable(this.hunted)) {
            this.hunted = this.findIntruder();
        }
        // The doorway stays sealed while someone is hunted and reopens as soon as nobody is.
        this.prince.setLairSealed(this.hunted != null);
        return this.hunted != null;
    }

    @Override
    public void start() {
        this.prince.setTarget(this.hunted);
    }

    @Override
    public boolean canContinueToUse() {
        return this.isHuntable(this.hunted);
    }

    /** Re-applies the target if something else cleared it while the hunt is still on. */
    @Override
    public void tick() {
        if (this.prince.getTarget() == null) {
            this.prince.setTarget(this.hunted);
        }
    }

    @Override
    public void stop() {
        if (this.prince.getTarget() == this.hunted) {
            this.prince.setTarget(null);
        }
    }

    private boolean isHuntable(@Nullable Player player) {
        return player != null && player.isAlive() && player.level() == this.prince.level()
                && this.prince.canAttack(player);
    }

    @Nullable
    private Player findIntruder() {
        Player closest = null;
        double closestDistance = Double.MAX_VALUE;
        for (Player player : this.prince.level().players()) {
            double distance = this.prince.distanceToSqr(player);
            if (distance < closestDistance && this.prince.isInsideLair(player) && this.prince.canAttack(player)) {
                closest = player;
                closestDistance = distance;
            }
        }
        return closest;
    }
}