package com.example.neomocreatures.worldgen.lair;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.example.neomocreatures.init.ModStructures;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/**
 * Decides where a castle or coliseum lair stands: on a cavern floor that is level enough, has room above it,
 * and lies mostly inside the biomes the structure allows. Uneven ground is levelled by the piece.
 */
public class OgreLairStructure extends Structure {

    public static final MapCodec<OgreLairStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            OgreLairKind.CODEC.fieldOf("kind").forGetter(structure -> structure.kind)
    ).apply(instance, OgreLairStructure::new));

    /** Candidate centres tried per placement chunk. Most fail on the first column, so this stays cheap. */
    private static final int ATTEMPTS = 48;
    /** How far a candidate centre may lie from the middle of the placement chunk; keeps lairs apart. */
    private static final int CENTER_SPREAD = 8;
    /** Floors are searched downwards from a random height below this one, so every cave layer can be picked. */
    private static final int SEARCH_TOP_Y = 100;
    private static final int SEARCH_BOTTOM_MARGIN = 16;
    private static final int SAMPLE_DIRECTIONS = 8;
    private static final double[] SAMPLE_FRACTIONS = {0.5D, 0.95D};
    private static final int BIOME_SAMPLE_HEIGHT = 8;
    /** The centre plus at least this many of nine points over the footprint must be in an allowed biome. */
    private static final int MIN_BIOME_MATCHES = 5;

    private record FloorSample(int floorY, boolean hasRoom) {
    }

    private final OgreLairKind kind;
    /** Centre first, then two rings around it. */
    private final List<int[]> sampleOffsets;

    public OgreLairStructure(StructureSettings settings, OgreLairKind kind) {
        super(settings);
        this.kind = kind;
        this.sampleOffsets = sampleOffsets(kind.blueprint().radius());
    }

    private static List<int[]> sampleOffsets(int radius) {
        List<int[]> offsets = new ArrayList<>();
        offsets.add(new int[] {0, 0});
        for (double fraction : SAMPLE_FRACTIONS) {
            for (int i = 0; i < SAMPLE_DIRECTIONS; i++) {
                double angle = Math.TAU * i / SAMPLE_DIRECTIONS;
                double reach = radius * fraction;
                offsets.add(new int[] {(int) Math.round(Math.cos(angle) * reach), (int) Math.round(Math.sin(angle) * reach)});
            }
        }
        return offsets;
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunk = context.chunkPos();
        RandomSource random = context.random();
        int minBuildY = context.heightAccessor().getMinBuildHeight();
        int lowestStart = minBuildY + SEARCH_BOTTOM_MARGIN;

        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            int centerX = chunk.getMiddleBlockX() + random.nextInt(2 * CENTER_SPREAD + 1) - CENTER_SPREAD;
            int centerZ = chunk.getMiddleBlockZ() + random.nextInt(2 * CENTER_SPREAD + 1) - CENTER_SPREAD;
            int startY = lowestStart + random.nextInt(Math.max(1, SEARCH_TOP_Y - lowestStart));

            Optional<Integer> floorY = this.findFloor(context, centerX, centerZ, startY);
            if (floorY.isPresent()) {
                OgreLairPiece piece = new OgreLairPiece(this.kind, centerX, centerZ, floorY.get(), minBuildY,
                        Rotation.getRandom(random));
                return Optional.of(new GenerationStub(new BlockPos(centerX, floorY.get(), centerZ),
                        builder -> builder.addPiece(piece)));
            }
        }
        return Optional.empty();
    }

    /** The level to build at, or empty if the ground around the centre does not suit this lair. */
    private Optional<Integer> findFloor(GenerationContext context, int centerX, int centerZ, int startY) {
        FloorSample[] samples = new FloorSample[this.sampleOffsets.size()];
        double total = 0.0D;
        for (int i = 0; i < samples.length; i++) {
            int[] offset = this.sampleOffsets.get(i);
            Optional<FloorSample> sample = this.sampleFloor(context, centerX + offset[0], centerZ + offset[1], startY);
            if (sample.isEmpty() || !sample.get().hasRoom()) {
                return Optional.empty();
            }
            samples[i] = sample.get();
            total += sample.get().floorY();
            // The biome is checked as soon as the centre floor is known, before the costlier ring samples.
            if (i == 0 && !this.isMostlyInValidBiome(context, centerX, centerZ,
                    samples[0].floorY() + BIOME_SAMPLE_HEIGHT)) {
                return Optional.empty();
            }
        }

        int floorY = (int) Math.round(total / samples.length);
        for (FloorSample sample : samples) {
            if (Math.abs(sample.floorY() - floorY) > this.kind.maxFloorVariation()) {
                return Optional.empty();
            }
        }
        return Optional.of(floorY);
    }

    /** Highest floor under open air below startY, read from the terrain noise before anything is built. */
    private Optional<FloorSample> sampleFloor(GenerationContext context, int x, int z, int startY) {
        NoiseColumn column = context.chunkGenerator().getBaseColumn(x, z, context.heightAccessor(),
                context.randomState());
        if (!column.getBlock(startY).isAir()) {
            return Optional.empty();
        }
        int height = this.kind.blueprint().height();
        for (int y = startY; y > context.heightAccessor().getMinBuildHeight(); y--) {
            if (!column.getBlock(y).isAir()) {
                return Optional.of(new FloorSample(y, column.getBlock(y + height + 1).isAir()));
            }
        }
        return Optional.empty();
    }

    private boolean isMostlyInValidBiome(GenerationContext context, int centerX, int centerZ, int y) {
        if (!this.isValidBiome(context, centerX, y, centerZ)) {
            return false;
        }
        int radius = this.kind.blueprint().radius();
        int matches = 0;
        for (int x : new int[] {centerX - radius, centerX, centerX + radius}) {
            for (int z : new int[] {centerZ - radius, centerZ, centerZ + radius}) {
                if (this.isValidBiome(context, x, y, z)) {
                    matches++;
                }
            }
        }
        return matches >= MIN_BIOME_MATCHES;
    }

    private boolean isValidBiome(GenerationContext context, int x, int y, int z) {
        Holder<Biome> biome = context.biomeSource().getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y),
                QuartPos.fromBlock(z), context.randomState().sampler());
        return context.validBiome().test(biome);
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.OGRE_LAIR.get();
    }
}