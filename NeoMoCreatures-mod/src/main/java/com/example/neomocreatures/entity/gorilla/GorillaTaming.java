package com.example.neomocreatures.entity.gorilla;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Food progress needed to tame a baby gorilla. */
final class GorillaTaming {

    private static final String PROGRESS_KEY = "TamingProgress";
    private static final int REQUIRED_POINTS = 30;
    private static final int MELON_POINTS = 1;
    private static final int APPLE_POINTS = 2;
    private static final float HEALTH_PER_POINT = 4.0F;

    private int points;

    static int pointsFor(ItemStack stack) {
        if (stack.is(Items.MELON_SLICE)) {
            return MELON_POINTS;
        }
        return stack.is(Items.APPLE) ? APPLE_POINTS : 0;
    }

    static float healingFor(ItemStack stack) {
        return pointsFor(stack) * HEALTH_PER_POINT;
    }

    void reset() {
        this.points = 0;
    }

    /** Adds food points and returns true once the gorilla is ready to be tamed. */
    boolean feed(int foodPoints) {
        this.points = Math.min(REQUIRED_POINTS, this.points + foodPoints);
        return this.points >= REQUIRED_POINTS;
    }

    void save(CompoundTag tag) {
        tag.putInt(PROGRESS_KEY, this.points);
    }

    void load(CompoundTag tag) {
        this.points = tag.getInt(PROGRESS_KEY);
    }
}