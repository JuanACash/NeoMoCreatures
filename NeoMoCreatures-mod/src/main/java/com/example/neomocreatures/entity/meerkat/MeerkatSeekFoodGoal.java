package com.example.neomocreatures.entity.meerkat;

import java.util.Comparator;
import java.util.EnumSet;

import com.example.neomocreatures.util.MoCTickUtil;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

/** Eats a dropped spider eye once no player is near, which calms the meerkat for a while. */
public class MeerkatSeekFoodGoal extends Goal {

    private static final double SEARCH_RADIUS = 10.0D;
    private static final double PLAYER_RADIUS = 8.0D;
    private static final double EAT_DISTANCE_SQR = 1.5D;
    private static final double SPEED = 1.0D;

    private final MoCMeerkatEntity meerkat;
    private ItemEntity target;

    public MeerkatSeekFoodGoal(MoCMeerkatEntity meerkat) {
        this.meerkat = meerkat;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!this.meerkat.isShy()
                || !MoCTickUtil.isScanTick(this.meerkat, MoCTickUtil.GOAL_SCAN_INTERVAL)
                || this.meerkat.findThreat(PLAYER_RADIUS) != null) {
            return false;
        }
        this.target = this.meerkat.level()
                .getEntitiesOfClass(ItemEntity.class, this.meerkat.getBoundingBox().inflate(SEARCH_RADIUS),
                        item -> item.isAlive() && MoCMeerkatEntity.isTamingFood(item.getItem()))
                .stream()
                .min(Comparator.comparingDouble(this.meerkat::distanceToSqr))
                .orElse(null);
        return this.target != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.target.isAlive() && this.meerkat.isShy();
    }

    @Override
    public void tick() {
        this.meerkat.getLookControl().setLookAt(this.target);
        if (this.meerkat.distanceToSqr(this.target) <= EAT_DISTANCE_SQR) {
            eat();
        } else if (this.meerkat.getNavigation().isDone()) {
            this.meerkat.getNavigation().moveTo(this.target, SPEED);
        }
    }

    private void eat() {
        ItemStack stack = this.target.getItem().copy();
        stack.shrink(1);
        if (stack.isEmpty()) {
            this.target.discard();
        } else {
            this.target.setItem(stack);
        }
        this.meerkat.playSound(SoundEvents.FOX_EAT, 1.0F, 1.2F);
        this.meerkat.calmDown();
    }

    @Override
    public void stop() {
        this.target = null;
        this.meerkat.getNavigation().stop();
    }
}