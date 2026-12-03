package com.example.neomocreatures.worldgen;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.OptionalInt;

import com.example.neomocreatures.worldgen.lair.LairAreas;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Digs a body of water into uneven cave ground. Everything is measured against one water level:
 * lower ground is filled up to it, higher ground is cut down to it, and any column that would let the
 * water spill over an edge is dropped.
 */
public final class WaterBasinCarver {

    private static final float EDGE_JITTER = 1.2F;
    private static final int MAX_LEAK_PASSES = 40;

    private WaterBasinCarver() {
    }

    private record Column(int floorY, int bottomY) {
    }

    /** Carves one round basin; returns true if at least one column was filled. */
    public static boolean carve(WorldGenLevel level, RandomSource random, int centerX, int centerZ,
                                int waterLevel, int radius, int maxDepth, SwampPoolConfiguration config,
                                BlockState fluid) {
        Map<BlockPos, Column> columns = collectColumns(level, random, centerX, centerZ, waterLevel, radius,
                maxDepth, config);
        removeLeakingColumns(level, columns);
        columns.forEach((pos, column) -> fillColumn(level, pos, column, fluid));
        return !columns.isEmpty();
    }

    /** Finds the top of the ground in a column, within the allowed distance of the water level. */
    public static OptionalInt findFloorY(WorldGenLevel level, int x, int z, int waterLevel,
                                         int floorTolerance, int carveHeight) {
        for (int y = waterLevel + carveHeight; y >= waterLevel - floorTolerance; y--) {
            if (isSolid(level, x, y, z) && !isSolid(level, x, y + 1, z)) {
                return OptionalInt.of(y);
            }
        }
        return OptionalInt.empty();
    }

    private static Map<BlockPos, Column> collectColumns(WorldGenLevel level, RandomSource random, int centerX,
                                                        int centerZ, int waterLevel, int radius, int maxDepth,
                                                        SwampPoolConfiguration config) {
        Map<BlockPos, Column> columns = new HashMap<>();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double distance = Math.sqrt(dx * dx + dz * dz);
                if (distance > radius - random.nextFloat() * EDGE_JITTER) {
                    continue;
                }
                int x = centerX + dx;
                int z = centerZ + dz;
                if (LairAreas.coversColumn(level.getLevel().dimension(), x, z)) {
                    continue;
                }
                OptionalInt floor = findFloorY(level, x, z, waterLevel, config.floorTolerance(), config.carveHeight());
                if (floor.isEmpty()) {
                    continue;
                }
                int extraDepth = Math.max(1, (int) Math.round(maxDepth * (1.0D - distance / (radius + 1))));
                int bottomY = Math.min(floor.getAsInt(), waterLevel) - (extraDepth - 1);
                BlockPos key = new BlockPos(x, waterLevel, z);
                if (level.ensureCanWrite(key) && isSolid(level, x, bottomY - 1, z)) {
                    columns.put(key, new Column(floor.getAsInt(), bottomY));
                }
            }
        }
        return columns;
    }

    /** Repeatedly drops columns that touch a non-solid, fluid-free block at water level outside the basin. */
    private static void removeLeakingColumns(WorldGenLevel level, Map<BlockPos, Column> columns) {
        for (int pass = 0; pass < MAX_LEAK_PASSES; pass++) {
            boolean removedAny = false;
            Iterator<BlockPos> iterator = columns.keySet().iterator();
            while (iterator.hasNext()) {
                if (leaks(level, columns, iterator.next())) {
                    iterator.remove();
                    removedAny = true;
                }
            }
            if (!removedAny) {
                return;
            }
        }
    }

    private static boolean leaks(WorldGenLevel level, Map<BlockPos, Column> columns, BlockPos column) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos neighbour = column.relative(side);
            if (columns.containsKey(neighbour)) {
                continue;
            }
            BlockState state = level.getBlockState(neighbour);
            if (!state.canOcclude() && state.getFluidState().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static void fillColumn(WorldGenLevel level, BlockPos waterPos, Column column, BlockState fluid) {
        for (int y = waterPos.getY() + 1; y <= column.floorY(); y++) {
            level.setBlock(new BlockPos(waterPos.getX(), y, waterPos.getZ()), Blocks.AIR.defaultBlockState(),
                    Block.UPDATE_CLIENTS);
        }
        for (int y = waterPos.getY(); y >= column.bottomY(); y--) {
            level.setBlock(new BlockPos(waterPos.getX(), y, waterPos.getZ()), fluid, Block.UPDATE_CLIENTS);
        }
        level.scheduleTick(waterPos, fluid.getFluidState().getType(), 0);
    }

    private static boolean isSolid(WorldGenLevel level, int x, int y, int z) {
        return level.getBlockState(new BlockPos(x, y, z)).canOcclude();
    }
}