package com.example.neomocreatures.worldgen;

import java.util.Optional;
import java.util.OptionalInt;

import com.example.neomocreatures.init.ModStructures;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/**
 * A round platform on a single pillar in the middle of a wide chasm, reached by a long stone bridge. It is a
 * structure instead of a feature because it is far wider than the area a feature may write to.
 */
public class PlatformChasmStructure extends Structure {

    public static final MapCodec<PlatformChasmStructure> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    settingsCodec(instance),
                    IntProvider.codec(4, 32).fieldOf("platform_radius").forGetter(s -> s.platformRadius),
                    IntProvider.codec(4, 40).fieldOf("moat_width").forGetter(s -> s.moatWidth),
                    IntProvider.codec(6, 32).fieldOf("pit_depth").forGetter(s -> s.pitDepth),
                    IntProvider.codec(1, 8).fieldOf("pillar_radius").forGetter(s -> s.pillarRadius),
                    IntProvider.codec(2, 8).fieldOf("bridge_width").forGetter(s -> s.bridgeWidth),
                    Codec.intRange(2, 8).fieldOf("bridge_thickness").forGetter(s -> s.bridgeThickness)
            ).apply(instance, PlatformChasmStructure::new));

    /** Height inside the cavern from which the floor is searched downwards. */
    private static final int SEARCH_START_Y = 60;
    /** The bottom of the chasm stays this far above the bottom of the world. */
    private static final int MIN_PIT_FLOOR_OFFSET = 5;
    private static final int MIN_PIT_DEPTH = 6;
    /** How far the floor around the platform may differ from the floor at its centre. */
    private static final int FLAT_TOLERANCE = 4;
    private static final int SAMPLE_DIRECTIONS = 8;
    private static final double[] SAMPLE_FRACTIONS = {0.5D, 1.0D};

    private final IntProvider platformRadius;
    private final IntProvider moatWidth;
    private final IntProvider pitDepth;
    private final IntProvider pillarRadius;
    private final IntProvider bridgeWidth;
    private final int bridgeThickness;

    public PlatformChasmStructure(StructureSettings settings, IntProvider platformRadius, IntProvider moatWidth,
                                  IntProvider pitDepth, IntProvider pillarRadius, IntProvider bridgeWidth,
                                  int bridgeThickness) {
        super(settings);
        this.platformRadius = platformRadius;
        this.moatWidth = moatWidth;
        this.pitDepth = pitDepth;
        this.pillarRadius = pillarRadius;
        this.bridgeWidth = bridgeWidth;
        this.bridgeThickness = bridgeThickness;
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunk = context.chunkPos();
        int centerX = chunk.getMiddleBlockX();
        int centerZ = chunk.getMiddleBlockZ();
        OptionalInt floor = floorY(context, centerX, centerZ);
        if (floor.isEmpty()) {
            return Optional.empty();
        }

        RandomSource random = context.random();
        int topY = floor.getAsInt();
        int pitFloorY = Math.max(topY - this.pitDepth.sample(random),
                context.heightAccessor().getMinBuildHeight() + MIN_PIT_FLOOR_OFFSET);
        if (topY - pitFloorY < MIN_PIT_DEPTH) {
            return Optional.empty();
        }

        PlatformChasmShape shape = this.rollShape(random, topY - pitFloorY);
        if (!isFlat(context, centerX, centerZ, topY, shape)) {
            return Optional.empty();
        }
        PlatformChasmPiece piece = new PlatformChasmPiece(centerX, centerZ, topY, pitFloorY, shape);
        return Optional.of(new GenerationStub(new BlockPos(centerX, topY, centerZ), builder -> builder.addPiece(piece)));
    }

    private PlatformChasmShape rollShape(RandomSource random, int depth) {
        int platform = this.platformRadius.sample(random);
        return new PlatformChasmShape(platform, platform + this.moatWidth.sample(random),
                this.pillarRadius.sample(random), depth, this.bridgeWidth.sample(random), this.bridgeThickness,
                random.nextLong());
    }

    /** Highest floor under the open air of the cavern, read from the terrain noise before anything is built. */
    private static OptionalInt floorY(GenerationContext context, int x, int z) {
        NoiseColumn column = context.chunkGenerator().getBaseColumn(x, z, context.heightAccessor(),
                context.randomState());
        if (!column.getBlock(SEARCH_START_Y).isAir()) {
            return OptionalInt.empty();
        }
        for (int y = SEARCH_START_Y; y > context.heightAccessor().getMinBuildHeight(); y--) {
            if (!column.getBlock(y).isAir()) {
                return OptionalInt.of(y);
            }
        }
        return OptionalInt.empty();
    }

    /** The floor around the centre must be level, so platforms never dig into hills or the cavern walls. */
    private static boolean isFlat(GenerationContext context, int centerX, int centerZ, int topY,
                                  PlatformChasmShape shape) {
        for (int i = 0; i < SAMPLE_DIRECTIONS; i++) {
            double angle = Math.TAU * i / SAMPLE_DIRECTIONS;
            for (double fraction : SAMPLE_FRACTIONS) {
                double radius = shape.pitRadius() * fraction;
                int x = centerX + (int) Math.round(Math.cos(angle) * radius);
                int z = centerZ + (int) Math.round(Math.sin(angle) * radius);
                OptionalInt floor = floorY(context, x, z);
                if (floor.isEmpty() || Math.abs(floor.getAsInt() - topY) > FLAT_TOLERANCE) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.PLATFORM_CHASM.get();
    }
}