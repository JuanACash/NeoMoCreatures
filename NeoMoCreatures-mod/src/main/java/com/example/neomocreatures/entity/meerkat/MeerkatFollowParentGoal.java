package com.example.neomocreatures.entity.meerkat;

import java.util.EnumSet;

import net.minecraft.world.entity.ai.goal.FollowParentGoal;

/** Vanilla parent following that claims movement, so it never overrides fleeing or burrowing. */
public class MeerkatFollowParentGoal extends FollowParentGoal {

    private static final double SPEED = 1.1D;

    public MeerkatFollowParentGoal(MoCMeerkatEntity meerkat) {
        super(meerkat, SPEED);
        this.setFlags(EnumSet.of(Flag.MOVE));
    }
}