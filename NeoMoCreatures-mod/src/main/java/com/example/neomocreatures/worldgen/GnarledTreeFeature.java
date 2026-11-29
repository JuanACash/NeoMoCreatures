package com.example.neomocreatures.worldgen;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * A giant swamp tree: a thick 2x2 trunk that leans and twists as it rises, buttress roots spreading over
 * the ground, twisting branches ending in wide flat canopies, and vines hanging from the leaves.
 * The origin is the north-west block of the 2x2 base, which matches how 2x2 saplings grow.
 */
public class GnarledTreeFeature extends Feature<GnarledTreeConfiguration> {

    private static final int MIN_FREE_HEIGHT = 8;
    private static final int NO_GROUND = Integer.MIN_VALUE;

    private static final double THICK_TRUNK_FRACTION = 0.6D;
    private static final float LEAN_CHANCE = 0.25F;
    private static final float LEAN_TURN_CHANCE = 0.3F;
    private static final int MAX_LEAN = 3;

    private static final double BRANCH_START_MIN = 0.55D;
    private static final double BRANCH_START_MAX = 0.9D;
    private static final double EARLY_BRANCH_PORTION = 0.6D;
    private static final float RISE_CHANCE_EARLY = 0.45F;
    private static final float RISE_CHANCE_LATE = 0.1F;
    private static final float BRANCH_TURN_CHANCE = 0.3F;

    private static final int ROOT_BUTTRESS_HEIGHT = 2;
    private static final int ROOT_SEARCH_UP = 3;
    private static final int ROOT_SEARCH_DOWN = 4;

    private static final double CANOPY_EDGE_ZONE = 0.75D;
    private static final float CANOPY_EDGE_SKIP_CHANCE = 0.12F;
    private static final int MIN_VINE_LENGTH = 2;
    private static final int MAX_VINE_LENGTH = 6;

    public GnarledTreeFeature(Codec<GnarledTreeConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<GnarledTreeConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        GnarledTreeConfiguration config = context.config();
        BlockPos origin = context.origin();

        if (!hasSolidGround(level, origin)) {
            return false;
        }
        int height = Math.min(config.height().sample(random),
                freeHeight(level, origin, config.height().getMaxValue()));
        if (height < MIN_FREE_HEIGHT) {
            return false;
        }

        placeGround(level, random, config, origin);
        List<BlockPos> spine = growTrunk(level, random, config, origin, height);
        growRoots(level, random, config, origin);

        List<BlockPos> canopyCenters = new ArrayList<>();
        canopyCenters.add(spine.get(spine.size() - 1).above());
        Direction firstHeading = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int branchCount = config.branches().sample(random);
        for (int i = 0; i < branchCount; i++) {
            Direction heading = Direction.from2DDataValue((firstHeading.get2DDataValue() + i) % 4);
            canopyCenters.add(growBranch(level, random, config, spine, height, heading));
        }

        Set<BlockPos> leaves = new HashSet<>();
        int mainRadius = config.canopyRadius().sample(random);
        for (int i = 0; i < canopyCenters.size(); i++) {
            int radius = i == 0 ? mainRadius : Math.max(2, mainRadius - 1);
            growCanopy(level, random, config, canopyCenters.get(i), radius, leaves);
        }
        hangVines(level, random, config, leaves);
        return true;
    }

    private boolean hasSolidGround(WorldGenLevel level, BlockPos origin) {
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                BlockPos column = origin.offset(dx, 0, dz);
                if (!level.getBlockState(column.below()).canOcclude() || !isReplaceable(level, column)) {
                    return false;
                }
            }
        }
        return true;
    }

    /** How many layers above the origin are free for the 2x2 trunk, up to the given maximum. */
    private int freeHeight(WorldGenLevel level, BlockPos origin, int max) {
        for (int layer = 0; layer < max; layer++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    if (!isReplaceable(level, origin.offset(dx, layer, dz))) {
                        return layer;
                    }
                }
            }
        }
        return max;
    }

    private void placeGround(WorldGenLevel level, RandomSource random, GnarledTreeConfiguration config,
                             BlockPos origin) {
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                BlockPos pos = origin.offset(dx, -1, dz);
                if (level.ensureCanWrite(pos)) {
                    level.setBlock(pos, config.ground().getState(random, pos), Block.UPDATE_CLIENTS);
                }
            }
        }
    }

    /** Builds the trunk and returns the north-west corner of every layer, from the bottom up. */
    private List<BlockPos> growTrunk(WorldGenLevel level, RandomSource random, GnarledTreeConfiguration config,
                                     BlockPos origin, int height) {
        List<BlockPos> spine = new ArrayList<>();
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos corner = origin;
        int thickLayers = (int) (height * THICK_TRUNK_FRACTION);
        for (int layer = 0; layer < height; layer++) {
            if (layer > 2 && random.nextFloat() < LEAN_CHANCE) {
                BlockPos shifted = corner.relative(lean);
                if (Math.abs(shifted.getX() - origin.getX()) <= MAX_LEAN
                        && Math.abs(shifted.getZ() - origin.getZ()) <= MAX_LEAN) {
                    corner = shifted;
                }
                if (random.nextFloat() < LEAN_TURN_CHANCE) {
                    lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                }
            }
            int width = layer < thickLayers ? 2 : 1;
            for (int dx = 0; dx < width; dx++) {
                for (int dz = 0; dz < width; dz++) {
                    placeLog(level, random, config, corner.offset(dx, layer, dz), Direction.Axis.Y);
                }
            }
            spine.add(corner.above(layer));
        }
        return spine;
    }

    /** Spreads buttress roots outwards; each one is tall next to the trunk and sinks into the ground. */
    private void growRoots(WorldGenLevel level, RandomSource random, GnarledTreeConfiguration config,
                           BlockPos origin) {
        int count = config.roots().sample(random);
        double centerX = origin.getX() + 1.0D;
        double centerZ = origin.getZ() + 1.0D;
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2.0D * i / count + (random.nextDouble() - 0.5D) * 0.6D;
            int length = config.rootLength().sample(random);
            for (int step = 1; step <= length; step++) {
                angle += (random.nextDouble() - 0.5D) * 0.35D;
                int x = Mth.floor(centerX + Math.cos(angle) * (1 + step));
                int z = Mth.floor(centerZ + Math.sin(angle) * (1 + step));
                int groundY = findGroundY(level, x, z, origin.getY() + ROOT_SEARCH_UP, origin.getY() - ROOT_SEARCH_DOWN);
                if (groundY == NO_GROUND) {
                    break;
                }
                int rise = (int) Math.round(ROOT_BUTTRESS_HEIGHT * (1.0D - (double) step / length));
                for (int y = groundY + 1; y <= groundY + 1 + rise; y++) {
                    placeLog(level, random, config, new BlockPos(x, y, z), Direction.Axis.Y);
                }
            }
        }
    }

    private int findGroundY(WorldGenLevel level, int x, int z, int startY, int minY) {
        for (int y = startY; y >= minY; y--) {
            BlockPos pos = new BlockPos(x, y, z);
            if (level.getBlockState(pos).canOcclude() && isReplaceable(level, pos.above())) {
                return y;
            }
        }
        return NO_GROUND;
    }

    /** Grows one twisting branch from the upper trunk and returns where it ends. */
    private BlockPos growBranch(WorldGenLevel level, RandomSource random, GnarledTreeConfiguration config,
                                List<BlockPos> spine, int height, Direction firstHeading) {
        double startFraction = BRANCH_START_MIN + random.nextDouble() * (BRANCH_START_MAX - BRANCH_START_MIN);
        BlockPos cursor = spine.get(Mth.clamp((int) (height * startFraction), 0, spine.size() - 1));
        Direction heading = firstHeading;
        int length = config.branchLength().sample(random);
        for (int step = 0; step < length; step++) {
            boolean early = step < length * EARLY_BRANCH_PORTION;
            if (random.nextFloat() < (early ? RISE_CHANCE_EARLY : RISE_CHANCE_LATE)) {
                cursor = cursor.above();
                placeLog(level, random, config, cursor, Direction.Axis.Y);
            } else {
                if (random.nextFloat() < BRANCH_TURN_CHANCE) {
                    heading = random.nextBoolean() ? heading.getClockWise() : heading.getCounterClockWise();
                }
                cursor = cursor.relative(heading);
                placeLog(level, random, config, cursor, heading.getAxis());
            }
        }
        return cursor;
    }

    /** A wide, flattened ellipsoid of leaves with a slightly ragged edge. */
    private void growCanopy(WorldGenLevel level, RandomSource random, GnarledTreeConfiguration config,
                            BlockPos center, int radius, Set<BlockPos> leaves) {
        int halfHeight = Math.max(2, radius / 2);
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -halfHeight; dy <= halfHeight; dy++) {
                    double distance = (dx * dx + dz * dz) / (double) (radius * radius)
                            + (dy * dy) / (double) (halfHeight * halfHeight);
                    if (distance > 1.0D
                            || (distance > CANOPY_EDGE_ZONE && random.nextFloat() < CANOPY_EDGE_SKIP_CHANCE)) {
                        continue;
                    }
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (level.ensureCanWrite(pos) && isReplaceable(level, pos)) {
                        level.setBlock(pos, config.leaves().getState(random, pos), Block.UPDATE_CLIENTS);
                        leaves.add(pos);
                    }
                }
            }
        }
    }

    /** Lets vines hang from the side of some leaves, the same way the vanilla leaf-vine decorator does. */
    private void hangVines(WorldGenLevel level, RandomSource random, GnarledTreeConfiguration config,
                           Set<BlockPos> leaves) {
        for (BlockPos leaf : leaves) {
            if (random.nextFloat() >= config.vineChance()) {
                continue;
            }
            Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            BlockPos hanging = leaf.relative(side);
            if (!level.isEmptyBlock(hanging)) {
                continue;
            }
            BlockState vine = Blocks.VINE.defaultBlockState()
                    .setValue(VineBlock.getPropertyForFace(side.getOpposite()), true);
            int length = MIN_VINE_LENGTH + random.nextInt(MAX_VINE_LENGTH - MIN_VINE_LENGTH + 1);
            for (int i = 0; i < length && level.ensureCanWrite(hanging) && level.isEmptyBlock(hanging); i++) {
                level.setBlock(hanging, vine, Block.UPDATE_CLIENTS);
                hanging = hanging.below();
            }
        }
    }

    private void placeLog(WorldGenLevel level, RandomSource random, GnarledTreeConfiguration config, BlockPos pos,
                          Direction.Axis axis) {
        if (!level.ensureCanWrite(pos) || !isReplaceable(level, pos)) {
            return;
        }
        BlockState state = config.trunk().getState(random, pos);
        if (state.hasProperty(RotatedPillarBlock.AXIS)) {
            state = state.setValue(RotatedPillarBlock.AXIS, axis);
        }
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
    }

    /** Air, leaves, small plants and water can be replaced by the tree; logs and ground cannot. */
    private boolean isReplaceable(WorldGenLevel level, BlockPos pos) {
        return level.isStateAtPosition(pos, state -> state.isAir()
                || state.is(BlockTags.REPLACEABLE_BY_TREES)
                || state.is(BlockTags.LEAVES)
                || state.is(Blocks.WATER));
    }
}