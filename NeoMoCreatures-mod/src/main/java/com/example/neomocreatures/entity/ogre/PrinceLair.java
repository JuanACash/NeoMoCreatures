package com.example.neomocreatures.entity.ogre;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

/** Arena guarded by a prince: a cylinder around the spot where the prince was created. */
public record PrinceLair(BlockPos center, int radius) {

    private static final String TAG_X = "LairX";
    private static final String TAG_Y = "LairY";
    private static final String TAG_Z = "LairZ";
    private static final String TAG_RADIUS = "LairRadius";

    public boolean contains(Entity entity) {
        return this.contains(entity.getX(), entity.getY(), entity.getZ());
    }

    public boolean contains(double x, double y, double z) {
        return this.horizontalDistanceSqr(x, z) <= (double) this.radius * this.radius
                && Math.abs(y - this.center.getY()) <= this.radius;
    }

    /** Squared distance to the lair's centre, ignoring height. */
    public double horizontalDistanceSqr(double x, double z) {
        double dx = x - (this.center.getX() + 0.5D);
        double dz = z - (this.center.getZ() + 0.5D);
        return dx * dx + dz * dz;
    }

    public void save(CompoundTag tag) {
        tag.putInt(TAG_X, this.center.getX());
        tag.putInt(TAG_Y, this.center.getY());
        tag.putInt(TAG_Z, this.center.getZ());
        tag.putInt(TAG_RADIUS, this.radius);
    }

    /** Returns null for princes saved before lairs existed; they get one lazily. */
    @Nullable
    public static PrinceLair load(CompoundTag tag) {
        if (!tag.contains(TAG_RADIUS)) {
            return null;
        }
        return new PrinceLair(new BlockPos(tag.getInt(TAG_X), tag.getInt(TAG_Y), tag.getInt(TAG_Z)),
                tag.getInt(TAG_RADIUS));
    }
}