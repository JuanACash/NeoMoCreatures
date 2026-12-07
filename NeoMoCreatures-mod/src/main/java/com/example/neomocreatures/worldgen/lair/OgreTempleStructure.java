package com.example.neomocreatures.worldgen.lair;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.example.neomocreatures.init.ModStructures;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/**
 * Decides where the Cave Ogre Prince temple stands: on a cavern floor that is level enough, has room above
 * it, and lies mostly inside the biomes the structure allows. Uneven ground is levelled by the piece.
 */
public class OgreTempleStructure extends Structure {

    public static final MapCodec<OgreTempleStructure> CODEC = simpleCodec(OgreTempleStructure::new);

    private static final LairBlueprint BLUEPRINT = new OgreTempleBlueprint();
    /** Height inside the cavern from which the floor is searched downwards. */
    private static final int SEARCH_START_Y = 60;
    /** How far a sampled floor may differ from the level the temple is built at. */
    private static final int MAX_FLOOR_VARIATION = 8;
    private static final int SAMPLE_DIRECTIONS = 8;
    private static final double[] SAMPLE_FRACTIONS = {0.5D, 0.95D};
    private static final double MIN_BIOME_FRACTION = 0.8D;
    private static final int BIOME_SAMPLE_HEIGHT = 8;
    /** Centre first, then two rings around it. */
    private static final List<int[]> SAMPLE_OFFSETS = sampleOffsets();

    private record FloorSample(int floorY, boolean hasRoom) {
    }

    public OgreTempleStructure(StructureSettings settings) {
        super(settings);
    }

    private static List<int[]> sampleOffsets() {
        List<int[]> offsets = new ArrayList<>();
        offsets.add(new int[] {0, 0});
        for (double fraction : SAMPLE_FRACTIONS) {
            for (int i = 0; i < SAMPLE_DIRECTIONS; i++) {
                double angle = Math.TAU * i / SAMPLE_DIRECTIONS;
                double reach = BLUEPRINT.radius() * fraction;
                offsets.add(new int[] {(int) Math.round(Math.cos(angle) * reach), (int) Math.round(Math.sin(angle) * reach)});
            }
        }
        return offsets;
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunk = context.chunkPos();
        int centerX = chunk.getMiddleBlockX();
        int centerZ = chunk.getMiddleBlockZ();

        FloorSample[] samples = new FloorSample[SAMPLE_OFFSETS.size()];
        double total = 0.0D;
        for (int i = 0; i < samples.length; i++) {
            int[] offset = SAMPLE_OFFSETS.get(i);
            Optional<FloorSample> sample = sampleFloor(context, centerX + offset[0], centerZ + offset[1]);
            if (sample.isEmpty() || !sample.get().hasRoom()) {
                return Optional.empty();
            }
            samples[i] = sample.get();
            total += sample.get().floorY();
        }

        int floorY = (int) Math.round(total / samples.length);
        for (FloorSample sample : samples) {
            if (Math.abs(sample.floorY() - floorY) > MAX_FLOOR_VARIATION) {
                return Optional.empty();
            }
        }
        if (!isMostlyInValidBiome(context, centerX, centerZ, floorY + BIOME_SAMPLE_HEIGHT)) {
            return Optional.empty();
        }

        OgreTemplePiece piece = new OgreTemplePiece(centerX, centerZ, floorY,
                context.heightAccessor().getMinBuildHeight(), Rotation.getRandom(context.random()));
        return Optional.of(new GenerationStub(new BlockPos(centerX, floorY, centerZ), builder -> builder.addPiece(piece)));
    }

    /** Highest floor under the open air of the cavern, read from the terrain noise before anything is built. */
    private static Optional<FloorSample> sampleFloor(GenerationContext context, int x, int z) {
        NoiseColumn column = context.chunkGenerator().getBaseColumn(x, z, context.heightAccessor(),
                context.randomState());
        if (!column.getBlock(SEARCH_START_Y).isAir()) {
            return Optional.empty();
        }
        for (int y = SEARCH_START_Y; y > context.heightAccessor().getMinBuildHeight(); y--) {
            if (!column.getBlock(y).isAir()) {
                return Optional.of(new FloorSample(y, column.getBlock(y + BLUEPRINT.height() + 1).isAir()));
            }
        }
        return Optional.empty();
    }

    /** The centre and at least {@link #MIN_BIOME_FRACTION} of all sample points must be in an allowed biome. */
    private static boolean isMostlyInValidBiome(GenerationContext context, int centerX, int centerZ, int y) {
        int matches = 0;
        for (int i = 0; i < SAMPLE_OFFSETS.size(); i++) {
            int[] offset = SAMPLE_OFFSETS.get(i);
            Holder<Biome> biome = context.biomeSource().getNoiseBiome(QuartPos.fromBlock(centerX + offset[0]),
                    QuartPos.fromBlock(y), QuartPos.fromBlock(centerZ + offset[1]), context.randomState().sampler());
            boolean valid = context.validBiome().test(biome);
            if (i == 0 && !valid) {
                return false;
            }
            if (valid) {
                matches++;
            }
        }
        return matches >= Math.ceil(SAMPLE_OFFSETS.size() * MIN_BIOME_FRACTION);
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.OGRE_TEMPLE.get();
    }
}