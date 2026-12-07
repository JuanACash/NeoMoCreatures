package com.example.neomocreatures.worldgen.lair;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * Drawing surface of a lair blueprint. Coordinates are local: (0, 0, 0) is the centre of the
 * floor layer, +y is up. The canvas applies the structure's rotation and position.
 */
public final class LairCanvas {

    private final WorldGenLevel level;
    private final BlockPos origin;
    private final Rotation rotation;
    private final int radius;
    /** Blocks outside this box are never written; null means no limit. */
    @Nullable
    private final BoundingBox clip;

    public LairCanvas(WorldGenLevel level, BlockPos origin, Rotation rotation, int radius) {
        this(level, origin, rotation, radius, null);
    }

    public LairCanvas(WorldGenLevel level, BlockPos origin, Rotation rotation, int radius,
                      @Nullable BoundingBox clip) {
        this.level = level;
        this.origin = origin;
        this.rotation = rotation;
        this.radius = radius;
        this.clip = clip;
    }

    /** Local y of the lowest block of the world, for shapes that must reach the bottom. */
    public int bottom() {
        return this.level.getMinBuildHeight() - this.origin.getY();
    }

    /** False when the column lies outside the clip box, so callers can skip it without visiting every block. */
    public boolean isColumnVisible(int x, int z) {
        if (this.clip == null) {
            return true;
        }
        BlockPos pos = this.toWorld(new BlockPos(x, 0, z));
        return pos.getX() >= this.clip.minX() && pos.getX() <= this.clip.maxX()
                && pos.getZ() >= this.clip.minZ() && pos.getZ() <= this.clip.maxZ();
    }

    public BlockPos toWorld(BlockPos local) {
        return this.origin.offset(local.rotate(this.rotation));
    }

    public void set(int x, int y, int z, BlockState state) {
        BlockPos pos = this.toWorld(new BlockPos(x, y, z));
        if (this.clip != null && !this.clip.isInside(pos)) {
            return;
        }
        this.level.setBlock(pos, state.rotate(this.rotation), Block.UPDATE_CLIENTS);
        if (this.clip != null && !this.clip.isInside(pos)) {
            return;
        }
        this.level.setBlock(pos, state.rotate(this.rotation), Block.UPDATE_CLIENTS);
    }

    public void fill(int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
                for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) {
                    this.set(x, y, z, state);
                }
            }
        }
    }

    /** Places only the outer shell of the box; the inside is left untouched. */
    public void hollowBox(int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
        int minX = Math.min(x1, x2);
        int maxX = Math.max(x1, x2);
        int minY = Math.min(y1, y2);
        int maxY = Math.max(y1, y2);
        int minZ = Math.min(z1, z2);
        int maxZ = Math.max(z1, z2);
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    boolean onShell = x == minX || x == maxX || y == minY || y == maxY || z == minZ || z == maxZ;
                    if (onShell) {
                        this.set(x, y, z, state);
                    }
                }
            }
        }
    }

    /** Fills every column of the shape between the two heights (inclusive). */
    public void fillColumns(int minY, int maxY, ColumnShape shape, BlockState state) {
        for (int x = -this.radius; x <= this.radius; x++) {
            for (int z = -this.radius; z <= this.radius; z++) {
                if (shape.contains(x, z) && this.isColumnVisible(x, z)) {
                    for (int y = minY; y <= maxY; y++) {
                        this.set(x, y, z, state);
                    }
                }
            }
        }
    }
}