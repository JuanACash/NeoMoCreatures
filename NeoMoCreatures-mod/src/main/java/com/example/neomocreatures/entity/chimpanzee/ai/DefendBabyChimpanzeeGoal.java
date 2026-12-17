package com.example.neomocreatures.entity.chimpanzee.ai;

import java.util.EnumSet;

import com.example.neomocreatures.entity.chimpanzee.MoCChimpanzeeEntity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

/** A wild adult chimpanzee attacks the player who recently hurt a wild baby chimpanzee nearby. */
public class DefendBabyChimpanzeeGoal extends TargetGoal {

    private static final double DEFEND_RANGE = 12.0D;
    private static final int RECENT_HURT_TICKS = 100;
    private static final TargetingConditions ATTACKER_CONDITIONS =
            TargetingConditions.forCombat().ignoreLineOfSight();

    private final MoCChimpanzeeEntity chimpanzee;
    private LivingEntity attacker;

    public DefendBabyChimpanzeeGoal(MoCChimpanzeeEntity chimpanzee) {
        super(chimpanzee, false);
        this.chimpanzee = chimpanzee;
        this.setFlags(EnumSet.of(Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        if (this.chimpanzee.isTame() || this.chimpanzee.isBaby() || this.chimpanzee.getTarget() != null) {
            return false;
        }
        AABB area = this.chimpanzee.getBoundingBox().inflate(DEFEND_RANGE);
        for (MoCChimpanzeeEntity baby : this.chimpanzee.level()
                .getEntitiesOfClass(MoCChimpanzeeEntity.class, area, MoCChimpanzeeEntity::isBaby)) {
            if (baby.isTame()) {
                continue;
            }
            boolean hurtRecently = baby.tickCount - baby.getLastHurtByMobTimestamp() < RECENT_HURT_TICKS;
            if (hurtRecently && baby.getLastHurtByMob() instanceof Player player
                    && this.canAttack(player, ATTACKER_CONDITIONS)) {
                this.attacker = player;
                return true;
            }
        }
        return false;
    }

    @Override
    public void start() {
        this.mob.setTarget(this.attacker);
        this.targetMob = this.attacker;
        super.start();
    }
}