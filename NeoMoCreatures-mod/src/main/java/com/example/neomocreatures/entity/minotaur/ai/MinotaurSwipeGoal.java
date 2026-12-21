package com.example.neomocreatures.entity.minotaur.ai;

import com.example.neomocreatures.entity.minotaur.MoCMinotaurEntity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

/**
 * Chases the target like a vanilla melee mob, but starts the Minotaur's arm swipe instead of an
 * instant hit. The damage lands later, inside the entity, when the swing reaches its strike tick.
 * This goal only decides WHEN a swipe begins (single responsibility).
 */
public class MinotaurSwipeGoal extends MeleeAttackGoal {

    private final MoCMinotaurEntity minotaur;

    public MinotaurSwipeGoal(MoCMinotaurEntity minotaur, double speedModifier) {
        super(minotaur, speedModifier, false);
        this.minotaur = minotaur;
    }

    @Override
    protected void checkAndPerformAttack(LivingEntity target) {
        if (this.minotaur.isSwiping()) {
            return;
        }
        if (this.canPerformAttack(target)) {
            this.resetAttackCooldown();
            this.minotaur.startSwipe();
        }
    }
}