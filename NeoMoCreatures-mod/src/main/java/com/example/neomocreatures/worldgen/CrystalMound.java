package com.example.neomocreatures.worldgen;

import java.util.function.Predicate;

import com.example.neomocreatures.worldgen.lair.LairTerrain;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

/**
 * The rock a crystal cluster is born from. It is raised after the crystals, filling only the air around
 * them, so the bases of the crystals end up buried in the stone.
 *
 * @param block  what the mound is made of
 * @param radius radius of the mound where it meets the ground
 * @param height height of the mound at its centre
 */
public record CrystalMound(BlockStateProvider block, IntProvider radius, IntProvider height) {

    public static final Codec<CrystalMound> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockStateProvider.CODEC.fieldOf("block").forGetter(CrystalMound::block),
            IntProvider.codec(2, 14).fieldOf("radius").forGetter(CrystalMound::radius),
            IntProvider.codec(1, 12).fieldOf("height").forGetter(CrystalMound::height)
    ).apply(instance, CrystalMound::new));

    private static final int NO_GROUND = Integer.MIN_VALUE;
    /** How far below the root the mound reaches for ground, so it also covers dips in the terrain. */
    private static final int SKIRT_DEPTH = 5;
    /** How far above the root the ground may rise before the column is left alone. */
    private static final int SURFACE_SCAN = 4;
    private static final double HEIGHT_CURVE = 0.8D;
    /** Below this slope value the mound edge is roughened with a random height offset. */
    private static final double ROUGH_EDGE_SLOPE = 0.35D;
    private static final int EDGE_JITTER = 1;

    /**
     * Raises the mound around the root of a cluster.
     *
     * @param growth    direction the crystals grow in (up from the floor, down from the ceiling)
     * @param isCrystal tells crystal blocks apart from terrain, so they are never taken for ground
     */
    public void raise(WorldGenLevel level, RandomSource random, BlockPos root, Direction growth,
                      Predicate<BlockState> isCrystal) {
        int moundRadius = this.radius.sample(random);
        int moundHeight = this.height.sample(random);
        for (int dx = -moundRadius; dx <= moundRadius; dx++) {
            for (int dz = -moundRadius; dz <= moundRadius; dz++) {
                double distance = Math.sqrt(dx * dx + dz * dz);
                if (distance > moundRadius) {
                    continue;
                }
                int top = heightAt(random, distance, moundRadius, moundHeight);
                if (top > 0) {
                    this.fillColumn(level, random, root.offset(dx, 0, dz), growth, top, isCrystal);
                }
            }
        }
    }

    private static int heightAt(RandomSource random, double distance, int radius, int height) {
        double slope = 1.0D - distance / radius;
        int top = (int) Math.round(height * Math.pow(slope, HEIGHT_CURVE));
        return slope < ROUGH_EDGE_SLOPE ? top + random.nextInt(2 * EDGE_JITTER + 1) - EDGE_JITTER : top;
    }

    /** Fills one column from the ground up to the mound surface; blocks that are already there are kept. */
    private void fillColumn(WorldGenLevel level, RandomSource random, BlockPos column, Direction growth, int top,
                            Predicate<BlockState> isCrystal) {
        int surface = findSurface(level, column, growth, isCrystal);
        if (surface == NO_GROUND) {
            return;
        }
        for (int step = surface; step < top; step++) {
            BlockPos pos = column.relative(growth, step);
            if (level.ensureCanWrite(pos) && level.isEmptyBlock(pos)) {
                level.setBlock(pos, this.block.getState(random, pos), Block.UPDATE_CLIENTS);
            }
        }
    }

    /** Index along the growth axis of the first block above the ground (crystals do not count as ground). */
    private static int findSurface(WorldGenLevel level, BlockPos column, Direction growth,
                                   Predicate<BlockState> isCrystal) {
        for (int step = SURFACE_SCAN; step >= -SKIRT_DEPTH; step--) {
            BlockState state = level.getBlockState(column.relative(growth, step));
            if (LairTerrain.isGround(state) && !isCrystal.test(state)) {
                return step + 1;
            }
        }
        return NO_GROUND;
    }
}