package com.example.neomocreatures.worldgen;

import java.util.ArrayList;
import java.util.List;

import com.example.neomocreatures.worldgen.lair.LairAreas;
import com.example.neomocreatures.worldgen.lair.LairTerrain;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * Grows a cluster of pointed crystals from the floor or the ceiling: a main spike with a few smaller
 * satellites leaning outwards, like the crystal formations of Area Zero.
 */
public class CrystalSpikeFeature extends Feature<CrystalSpikeConfiguration> {

    /** Fraction of the length that keeps its full width before the point starts. */
    private static final double PRISM_FRACTION = 0.55D;
    /** Progress range over which a gradient spike turns from opaque into clear. */
    private static final double GRADIENT_START = 0.2D;
    private static final double GRADIENT_END = 0.85D;

    private static final double SATELLITE_MIN_LENGTH = 0.35D;
    private static final double SATELLITE_MAX_LENGTH = 0.7D;
    private static final int MIN_SATELLITE_LENGTH = 3;
    private static final int SATELLITE_DISTANCE_VARIATION = 3;
    private static final double SATELLITE_EXTRA_LEAN = 0.2D;
    private static final int ROOT_SEARCH_RANGE = 4;
    /** Blocks around the generating chunk that a feature may still write to. */
    private static final int WRITABLE_MARGIN = 16;
    /** Vertical range checked around the root when looking for neighbouring crystals. */
    private static final int SPACING_CHECK_HEIGHT = 4;

    /** Cuts the corners of the square cross-section so spikes look like faceted prisms. */
    private static final double OCTAGON_CORNER_CUT = 0.75D;
    private static final double RADIUS_TOLERANCE = 0.25D;

    private enum Style {
        OPAQUE,
        CLEAR,
        GRADIENT
    }

    /** Horizontal drift per block of length. */
    private record Lean(double x, double z) {
    }

    public CrystalSpikeFeature(Codec<CrystalSpikeConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<CrystalSpikeConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        CrystalSpikeConfiguration config = context.config();
        BlockPos root = context.origin();
        if (LairAreas.coversColumn(level.getLevel().dimension(), root.getX(), root.getZ())) {
            return false;
        }
        if (!fitsWritableRegion(root, config.maxReach()) || !isRoot(level, root, config.growth())
                || hasCrystalNearby(level, root, config)) {
            return false;
        }
        if (!growCluster(level, random, config, root)) {
            return false;
        }
        config.mound().ifPresent(mound -> mound.raise(level, random, root, config.growth(),
                state -> state.is(config.opaque().getBlock()) || state.is(config.clear().getBlock())));
        return true;
    }

    /** Skips origins whose formation would be cut off by the border of the generation region. */
    private static boolean fitsWritableRegion(BlockPos origin, int reach) {
        if (reach == 0) {
            return true;
        }
        ChunkPos chunk = new ChunkPos(origin);
        return origin.getX() - reach >= chunk.getMinBlockX() - WRITABLE_MARGIN
                && origin.getX() + reach <= chunk.getMaxBlockX() + WRITABLE_MARGIN
                && origin.getZ() - reach >= chunk.getMinBlockZ() - WRITABLE_MARGIN
                && origin.getZ() + reach <= chunk.getMaxBlockZ() + WRITABLE_MARGIN;
    }

    /** Grows the main spike and its satellites from a root that has already been validated. */
    static boolean growCluster(WorldGenLevel level, RandomSource random, CrystalSpikeConfiguration config,
                               BlockPos root) {
        int baseRadius = config.baseRadius().sample(random);
        int length = config.length().sample(random);
        double angle = random.nextDouble() * Math.TAU;
        double drift = random.nextDouble() * config.lean();
        Lean lean = new Lean(Math.cos(angle) * drift, Math.sin(angle) * drift);

        boolean placed = growSpike(level, random, config, root, baseRadius, length, lean);
        int satellites = config.satellites().sample(random);
        for (int i = 0; i < satellites; i++) {
            placed |= growSatellite(level, random, config, root, baseRadius, length);
        }
        return placed;
    }

    /** A root is an air block that touches solid ground on the side the crystal grows from. */
    static boolean isRoot(WorldGenLevel level, BlockPos pos, Direction growth) {
        return level.isEmptyBlock(pos) && LairTerrain.isGround(level.getBlockState(pos.relative(growth.getOpposite())));
    }

    /** True when another crystal block lies within the configured spacing, so crystals never crowd each other. */
    static boolean hasCrystalNearby(WorldGenLevel level, BlockPos root, CrystalSpikeConfiguration config) {
        int spacing = config.minSpacing();
        if (spacing == 0) {
            return false;
        }
        for (BlockPos pos : BlockPos.betweenClosed(root.offset(-spacing, -SPACING_CHECK_HEIGHT, -spacing),
                root.offset(spacing, SPACING_CHECK_HEIGHT, spacing))) {
            BlockState state = level.getBlockState(pos);
            if (state.is(config.opaque().getBlock()) || state.is(config.clear().getBlock())) {
                return true;
            }
        }
        return false;
    }

    private static boolean growSatellite(WorldGenLevel level, RandomSource random, CrystalSpikeConfiguration config,
                                         BlockPos mainRoot, int mainRadius, int mainLength) {
        Direction growth = config.growth();
        double angle = random.nextDouble() * Math.TAU;
        double distance = mainRadius + 1 + random.nextInt(SATELLITE_DISTANCE_VARIATION);
        BlockPos guess = mainRoot.offset((int) Math.round(Math.cos(angle) * distance), 0,
                (int) Math.round(Math.sin(angle) * distance));
        BlockPos root = findRoot(level, guess, growth);
        if (root == null) {
            return false;
        }

        double lengthShare = Mth.lerp(random.nextDouble(), SATELLITE_MIN_LENGTH, SATELLITE_MAX_LENGTH);
        int length = Math.max(MIN_SATELLITE_LENGTH, (int) Math.round(mainLength * lengthShare));
        int radius = Math.max(1, mainRadius - 1);
        double outward = config.lean() + SATELLITE_EXTRA_LEAN;
        Lean lean = new Lean(Math.cos(angle) * outward, Math.sin(angle) * outward);
        return growSpike(level, random, config, root, radius, length, lean);
    }

    /** Looks a few blocks up and down for ground next to air, so satellites follow uneven terrain. */
    static BlockPos findRoot(WorldGenLevel level, BlockPos start, Direction growth) {
        BlockPos.MutableBlockPos cursor = start.mutable();
        for (int step = 0; step < ROOT_SEARCH_RANGE && !level.isEmptyBlock(cursor); step++) {
            cursor.move(growth);
        }
        for (int step = 0; step < ROOT_SEARCH_RANGE && level.isEmptyBlock(cursor); step++) {
            if (isRoot(level, cursor, growth)) {
                return cursor.immutable();
            }
            cursor.move(growth.getOpposite());
        }
        return null;
    }

    private static boolean growSpike(WorldGenLevel level, RandomSource random, CrystalSpikeConfiguration config,
                                     BlockPos root, int baseRadius, int length, Lean lean) {
        Style style = rollStyle(random, config);
        Direction growth = config.growth();
        int buried = config.base().map(CrystalBase::depth).orElse(0);
        float neckRatio = config.base().map(CrystalBase::neckRatio).orElse(1.0F);
        boolean placed = false;
        for (int step = -buried; step < length; step++) {
            int height = Math.max(step, 0);
            double progress = (double) height / (length - 1);
            double radius = radiusAt(progress, baseRadius) * (step == -buried ? neckRatio : 1.0D);
            BlockPos center = root.relative(growth, step)
                    .offset((int) Math.round(lean.x() * height), 0, (int) Math.round(lean.z() * height));
            placed |= step < 0
                    ? buryLayer(level, random, config, style, center, radius)
                    : placeLayer(level, random, config, style, center, radius, progress, step == 0);
        }
        return placed;
    }

    private static Style rollStyle(RandomSource random, CrystalSpikeConfiguration config) {
        float roll = random.nextFloat();
        if (roll < config.clearChance()) {
            return Style.CLEAR;
        }
        return roll < config.clearChance() + config.gradientChance() ? Style.GRADIENT : Style.OPAQUE;
    }

    /** Full width for most of the length, then a straight taper down to a single block at the tip. */
    private static double radiusAt(double progress, int baseRadius) {
        double taper = progress < PRISM_FRACTION ? 1.0D : (1.0D - progress) / (1.0D - PRISM_FRACTION);
        return baseRadius * taper;
    }

    private static boolean placeLayer(WorldGenLevel level, RandomSource random, CrystalSpikeConfiguration config,
                                      Style style, BlockPos center, double radius, double progress,
                                      boolean baseLayer) {
        boolean placed = false;
        for (BlockPos pos : footprint(center, radius)) {
            if (!level.ensureCanWrite(pos) || !level.isEmptyBlock(pos)
                    || !hasSupport(level, pos, config.growth(), baseLayer)) {
                continue;
            }
            level.setBlock(pos, pickBlock(random, config, style, progress), Block.UPDATE_CLIENTS);
            placed = true;
        }
        return placed;
    }

    /** Buried layers replace ground blocks only, so the crystal is carved into the stone. */
    private static boolean buryLayer(WorldGenLevel level, RandomSource random, CrystalSpikeConfiguration config,
                                     Style style, BlockPos center, double radius) {
        boolean placed = false;
        for (BlockPos pos : footprint(center, radius)) {
            if (!level.ensureCanWrite(pos) || !isBuriable(level.getBlockState(pos), config)) {
                continue;
            }
            level.setBlock(pos, pickBlock(random, config, style, 0.0D), Block.UPDATE_CLIENTS);
            placed = true;
        }
        return placed;
    }

    private static boolean isBuriable(BlockState state, CrystalSpikeConfiguration config) {
        return LairTerrain.isGround(state)
                && !state.is(config.opaque().getBlock())
                && !state.is(config.clear().getBlock());
    }

    /** Columns covered by a faceted layer of the given radius around the centre. */
    private static List<BlockPos> footprint(BlockPos center, double radius) {
        int reach = (int) Math.ceil(radius);
        double limit = radius + RADIUS_TOLERANCE;
        List<BlockPos> positions = new ArrayList<>();
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                if (octagonDistance(dx, dz) <= limit) {
                    positions.add(center.offset(dx, 0, dz));
                }
            }
        }
        return positions;
    }

    static double octagonDistance(int dx, int dz) {
        int ax = Math.abs(dx);
        int az = Math.abs(dz);
        return Math.max(Math.max(ax, az), (ax + az) * OCTAGON_CORNER_CUT);
    }

    /** The base layer must sit on the ground; later layers may also lean on a neighbouring crystal block. */
    private static boolean hasSupport(WorldGenLevel level, BlockPos pos, Direction growth, boolean baseLayer) {
        if (!level.isEmptyBlock(pos.relative(growth.getOpposite()))) {
            return true;
        }
        if (baseLayer) {
            return false;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (!level.isEmptyBlock(pos.relative(side))) {
                return true;
            }
        }
        return false;
    }

    private static BlockState pickBlock(RandomSource random, CrystalSpikeConfiguration config, Style style,
                                        double progress) {
        return switch (style) {
            case OPAQUE -> config.opaque();
            case CLEAR -> config.clear();
            case GRADIENT -> random.nextDouble() < clearProbability(progress) ? config.clear() : config.opaque();
        };
    }

    /** Smoothstep from 0 (opaque base) to 1 (clear tip). */
    private static double clearProbability(double progress) {
        double t = Mth.clamp((progress - GRADIENT_START) / (GRADIENT_END - GRADIENT_START), 0.0D, 1.0D);
        return t * t * (3.0D - 2.0D * t);
    }
}