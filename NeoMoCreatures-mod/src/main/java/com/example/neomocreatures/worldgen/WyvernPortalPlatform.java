package com.example.neomocreatures.worldgen;

import com.example.neomocreatures.init.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;

/**
 * Builds the small quartz arrival platform that marks the fixed entry point
 * of the Wyvern Lair dimension.
 * <p>
 * This is a direct port of the original Mo' Creatures {@code MoCWorldGenPortal}
 * structure (stairs ring, inner wall, center platform, four corner pillars),
 * kept as a stateless, single-responsibility helper so it can later be reused
 * by other fixed-point teleporters without duplicating the layout.
 */
public final class WyvernPortalPlatform {

    private static final BlockState PILLAR_BLOCK = Blocks.QUARTZ_PILLAR.defaultBlockState();
    private static final BlockState STAIR_BLOCK = Blocks.QUARTZ_STAIRS.defaultBlockState();
    private static final BlockState WALL_BLOCK = Blocks.QUARTZ_BLOCK.defaultBlockState();
    private static final BlockState CENTER_BLOCK = Blocks.QUARTZ_BLOCK.defaultBlockState();

    /** Flag 2: send the change to clients. Matches the original generator's update flags. */
    private static final int UPDATE_FLAGS = 2;

    private WyvernPortalPlatform() {
    }


    private static final int FOOTPRINT_HALF = 5;
    private static final int SEARCH_STEP = 16;
    private static final int MAX_SEARCH_RADIUS = 8;
    private static final int FALLBACK_Y = 80;

    /**
     * Finds the arrival position using the generator's noise height, which never
     * generates or loads chunks. Probing blocks directly would force synchronous
     * chunk generation on the server thread and freeze the game.
     */
    public static BlockPos findSolidGround(ServerLevel level, int centerX, int centerZ) {
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        RandomState randomState = level.getChunkSource().randomState();
        int minY = level.getMinBuildHeight();

        for (int radius = 0; radius <= MAX_SEARCH_RADIUS; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) {
                        continue;
                    }
                    int x = centerX + dx * SEARCH_STEP;
                    int z = centerZ + dz * SEARCH_STEP;
                    int surfaceY = generator.getFirstOccupiedHeight(
                            x, z, Heightmap.Types.WORLD_SURFACE_WG, level, randomState);
                    if (surfaceY > minY + 1) {
                        return new BlockPos(x, surfaceY, z);
                    }
                }
            }
        }
        return new BlockPos(centerX, FALLBACK_Y, centerZ);
    }
    
    /**
     * Generates the platform below {@code arrivalPos} unless it has already been built.
     *
     * @param level      the destination level (the Wyvern Lair)
     * @param arrivalPos the block the player is teleported onto
     */
    public static void generateIfMissing(ServerLevel level, BlockPos arrivalPos) {
        // Check for the actual completion marker (the quartz block the platform
        // itself places at arrivalPos) instead of "is this air" — a stray tall
        // grass or mushroom decoration at that spot would make isEmptyBlock()
        // false even before anything is built, silently skipping generation.
        if (level.getBlockState(arrivalPos).is(Blocks.QUARTZ_BLOCK)) {
            return;
        }
        terraformFootprint(level, arrivalPos);
        carveBase(level, arrivalPos);
        generate(level, arrivalPos);
    }

    private static void carveBase(ServerLevel level, BlockPos arrivalPos) {
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                for (int dy = 1; dy <= 8; dy++) {
                    level.setBlock(arrivalPos.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), UPDATE_FLAGS);
                }
            }
        }
    }

    private static final int TERRAFORM_HALF = 3;

    private static void terraformFootprint(ServerLevel level, BlockPos arrivalPos) {
        BlockState ground = ModBlocks.WYVGRASS.get().defaultBlockState();
        for (int dx = -TERRAFORM_HALF; dx <= TERRAFORM_HALF; dx++) {
            for (int dz = -TERRAFORM_HALF; dz <= TERRAFORM_HALF; dz++) {
                BlockPos base = arrivalPos.offset(dx, -1, dz);
                level.setBlock(base, ground, UPDATE_FLAGS);
                for (int dy = 0; dy <= 8; dy++) {
                    level.setBlock(base.above(1 + dy), Blocks.AIR.defaultBlockState(), UPDATE_FLAGS);
                }
            }
        }
    }

    private static void generate(ServerLevel level, BlockPos arrivalPos) {
        int x = arrivalPos.getX();
        int y = arrivalPos.getY() - 1;
        int z = arrivalPos.getZ();

        placeStairRing(level, x, y, z);
        placeInnerWall(level, x, y, z);
        placeCenterPlatform(level, x, y, z);
        placeTopBlocks(level, x, y, z);

        generatePillar(level, new BlockPos(x - 3, y, z - 3));
        generatePillar(level, new BlockPos(x - 3, y, z + 2));
        generatePillar(level, new BlockPos(x + 2, y, z - 3));
        generatePillar(level, new BlockPos(x + 2, y, z + 2));
    }

    private static void placeStairRing(ServerLevel level, int x, int y, int z) {
        for (int stairZ = z - 3; stairZ <= z + 2; stairZ += 5) {
            Direction facing = stairZ < z ? Direction.SOUTH : Direction.NORTH;
            BlockState facingStairs = STAIR_BLOCK.setValue(StairBlock.FACING, facing);
            for (int stairX = x - 2; stairX < x + 2; stairX++) {
                level.setBlock(new BlockPos(stairX, y + 1, stairZ), facingStairs, UPDATE_FLAGS);
            }
        }
    }

    private static void placeInnerWall(ServerLevel level, int x, int y, int z) {
        for (int wallX = x - 2; wallX < x + 2; wallX++) {
            for (int wallZ = z - 2; wallZ < z + 2; wallZ++) {
                level.setBlock(new BlockPos(wallX, y + 1, wallZ), WALL_BLOCK, UPDATE_FLAGS);
            }
        }
    }

    private static void placeCenterPlatform(ServerLevel level, int x, int y, int z) {
        for (int centerX = x - 1; centerX < x + 1; centerX++) {
            for (int centerZ = z - 1; centerZ < z + 1; centerZ++) {
                level.setBlock(new BlockPos(centerX, y + 1, centerZ), CENTER_BLOCK, UPDATE_FLAGS);
            }
        }
    }

    private static void placeTopBlocks(ServerLevel level, int x, int y, int z) {
        for (int topX = x - 3; topX < x + 3; topX += 5) {
            for (int topZ = z - 3; topZ < z + 3; topZ++) {
                level.setBlock(new BlockPos(topX, y + 6, topZ), WALL_BLOCK, UPDATE_FLAGS);
            }
        }
    }

    private static void generatePillar(ServerLevel level, BlockPos base) {
        for (int step = 0; step < 6; step++) {
            level.setBlock(base.above(step), PILLAR_BLOCK, UPDATE_FLAGS);
        }
    }
}