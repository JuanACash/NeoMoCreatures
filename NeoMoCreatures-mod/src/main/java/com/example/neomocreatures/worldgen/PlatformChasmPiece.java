package com.example.neomocreatures.worldgen;

import com.example.neomocreatures.init.ModFluids;
import com.example.neomocreatures.init.ModStructures;
import com.example.neomocreatures.worldgen.lair.LairTerrain;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/**
 * Carves a platform, its pillar and its bridge out of the floor. Every chunk the piece touches carves only its own
 * columns, so the chasm can be far wider than a single chunk.
 */
public class PlatformChasmPiece extends StructurePiece {

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    /** Layers of crystal water resting on the stone floor of the pit. */
    private static final int WATER_DEPTH = 3;

    /** How far above and below the platform level the real ground is looked for in each column. */
    public static final int SURFACE_SCAN_UP = 4;
    public static final int SURFACE_SCAN_DOWN = 6;
    private static final int NO_SURFACE = Integer.MIN_VALUE;

    private final int centerX;
    private final int centerZ;
    private final int topY;
    private final int pitFloorY;
    private final PlatformChasmShape shape;

    public PlatformChasmPiece(int centerX, int centerZ, int topY, int pitFloorY, PlatformChasmShape shape) {
        super(ModStructures.PLATFORM_CHASM_PIECE.get(), 0, boundsOf(centerX, centerZ, topY, pitFloorY, shape));
        this.centerX = centerX;
        this.centerZ = centerZ;
        this.topY = topY;
        this.pitFloorY = pitFloorY;
        this.shape = shape;
    }

    public PlatformChasmPiece(CompoundTag tag) {
        super(ModStructures.PLATFORM_CHASM_PIECE.get(), tag);
        this.centerX = tag.getInt("CenterX");
        this.centerZ = tag.getInt("CenterZ");
        this.topY = tag.getInt("TopY");
        this.pitFloorY = tag.getInt("PitFloorY");
        this.shape = new PlatformChasmShape(tag.getInt("PlatformRadius"), tag.getInt("PitRadius"),
                tag.getInt("PillarRadius"), tag.getInt("PitDepth"), tag.getInt("BridgeWidth"),
                tag.getInt("BridgeThickness"), tag.getLong("Seed"));
    }

    private static BoundingBox boundsOf(int centerX, int centerZ, int topY, int pitFloorY, PlatformChasmShape shape) {
        int reach = shape.reach();
        return new BoundingBox(centerX - reach, pitFloorY, centerZ - reach, centerX + reach,
                topY + SURFACE_SCAN_UP, centerZ + reach);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("CenterX", this.centerX);
        tag.putInt("CenterZ", this.centerZ);
        tag.putInt("TopY", this.topY);
        tag.putInt("PitFloorY", this.pitFloorY);
        tag.putInt("PlatformRadius", this.shape.platformRadius());
        tag.putInt("PitRadius", this.shape.pitRadius());
        tag.putInt("PillarRadius", this.shape.pillarRadius());
        tag.putInt("PitDepth", this.shape.pitDepth());
        tag.putInt("BridgeWidth", this.shape.bridgeWidth());
        tag.putInt("BridgeThickness", this.shape.bridgeThickness());
        tag.putLong("Seed", this.shape.seed());
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        int minX = Math.max(this.boundingBox.minX(), chunkBox.minX());
        int maxX = Math.min(this.boundingBox.maxX(), chunkBox.maxX());
        int minZ = Math.max(this.boundingBox.minZ(), chunkBox.minZ());
        int maxZ = Math.min(this.boundingBox.maxZ(), chunkBox.maxZ());
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                int dx = x - this.centerX;
                int dz = z - this.centerZ;
                if (this.shape.isInsidePit(dx, dz)) {
                    this.carveColumn(level, x, z, this.shape.keepDepth(dx, dz));
                    this.fillWater(level, x, z);
                }
            }
        }
    }

    /**
     * Cuts one column of the chasm.
     *
     * @param keepDepth how many blocks below the platform level stay solid; 0 leaves the column open to the bottom
     */
    private void carveColumn(WorldGenLevel level, int x, int z, int keepDepth) {
        int surface = this.findSurface(level, x, z);
        if (surface == NO_SURFACE) {
            return;
        }
        if (keepDepth == 0) {
            this.clear(level, x, z, this.pitFloorY + 1, surface);
            return;
        }
        // Platform, bridge and pillar: flatten the top to the platform level, then hollow out the underside.
        BlockState ground = level.getBlockState(new BlockPos(x, surface, z));
        this.clear(level, x, z, this.topY + 1, surface);
        this.fill(level, ground, x, z, surface + 1, this.topY);
        this.clear(level, x, z, this.pitFloorY + 1, this.topY - keepDepth);
    }

    /** Height of the highest ground block close to the platform level, or NO_SURFACE. */
    private int findSurface(WorldGenLevel level, int x, int z) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = this.topY + SURFACE_SCAN_UP; y >= this.topY - SURFACE_SCAN_DOWN; y--) {
            if (LairTerrain.isGround(level.getBlockState(cursor.set(x, y, z)))) {
                return y;
            }
        }
        return NO_SURFACE;
    }

    private void clear(WorldGenLevel level, int x, int z, int fromY, int toY) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = fromY; y <= toY; y++) {
            cursor.set(x, y, z);
            if (!level.isEmptyBlock(cursor)) {
                level.setBlock(cursor, AIR, Block.UPDATE_CLIENTS);
            }
        }
    }

    /** Dips in the floor are filled with the same stone, so the top of the platform is flat. */
    private void fill(WorldGenLevel level, BlockState ground, int x, int z, int fromY, int toY) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = fromY; y <= toY; y++) {
            cursor.set(x, y, z);
            if (level.isEmptyBlock(cursor)) {
                level.setBlock(cursor, ground, Block.UPDATE_CLIENTS);
            }
        }
    }

    /** Covers the pit floor with crystal water; only empty blocks are filled, so pillar and platform stay dry. */
    private void fillWater(WorldGenLevel level, int x, int z) {
        BlockState water = ModFluids.CRYSTAL_WATER_BLOCK.get().defaultBlockState();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = this.pitFloorY + 1; y <= this.pitFloorY + WATER_DEPTH; y++) {
            cursor.set(x, y, z);
            if (level.isEmptyBlock(cursor)) {
                level.setBlock(cursor, water, Block.UPDATE_CLIENTS);
            }
        }
    }

}