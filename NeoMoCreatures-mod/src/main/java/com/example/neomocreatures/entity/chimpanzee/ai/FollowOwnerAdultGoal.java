package com.example.neomocreatures.entity.chimpanzee.ai;

import com.example.neomocreatures.entity.chimpanzee.MoCChimpanzeeEntity;

import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;

/** Only tamed adult chimpanzees follow their owner; babies keep following their parent. */
public class FollowOwnerAdultGoal extends FollowOwnerGoal {

    private final MoCChimpanzeeEntity chimpanzee;

    public FollowOwnerAdultGoal(MoCChimpanzeeEntity chimpanzee, double speedModifier,
                                float startDistance, float stopDistance) {
        super(chimpanzee, speedModifier, startDistance, stopDistance);
        this.chimpanzee = chimpanzee;
    }

    @Override
    public boolean canUse() {
        return !this.chimpanzee.isBaby() && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return !this.chimpanzee.isBaby() && super.canContinueToUse();
    }
}