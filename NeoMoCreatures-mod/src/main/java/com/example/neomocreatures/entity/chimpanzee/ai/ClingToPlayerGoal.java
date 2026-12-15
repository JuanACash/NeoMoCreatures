package com.example.neomocreatures.entity.chimpanzee.ai;

import java.util.EnumSet;

import com.example.neomocreatures.entity.chimpanzee.MoCChimpanzeeEntity;

import net.minecraft.world.entity.ai.goal.Goal;

/** Holds the movement flags while the chimpanzee clings to a player's back, so no other goal makes it walk. */
public class ClingToPlayerGoal extends Goal {

    private final MoCChimpanzeeEntity chimpanzee;

    public ClingToPlayerGoal(MoCChimpanzeeEntity chimpanzee) {
        this.chimpanzee = chimpanzee;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        return this.chimpanzee.isOnPlayerBack();
    }

    @Override
    public boolean canContinueToUse() {
        return this.chimpanzee.isOnPlayerBack();
    }
}