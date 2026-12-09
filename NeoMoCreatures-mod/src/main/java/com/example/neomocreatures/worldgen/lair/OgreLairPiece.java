package com.example.neomocreatures.worldgen.lair;

import com.example.neomocreatures.init.ModStructures;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/**
 * The whole castle or coliseum. Every chunk it touches prepares and builds only its own columns, so the
 * lair can cross chunk borders.
 */
public class OgreLairPiece extends StructurePiece {

    /** How far a gap under the floor level is filled so the lair never floats on uneven ground. */
    private static final int MAX_FOUNDATION_DEPTH = 20;

    private final OgreLairKind kind;
    private final int centerX;
    private final int centerZ;
    private final int floorY;
    private final Rotation rotation;

    public OgreLairPiece(OgreLairKind kind, int centerX, int centerZ, int floorY, int minY, Rotation rotation) {
        super(ModStructures.OGRE_LAIR_PIECE.get(), 0, boundsOf(kind, centerX, centerZ, floorY));
        this.kind = kind;
        this.centerX = centerX;
        this.centerZ = centerZ;
        this.floorY = floorY;
        this.rotation = rotation;
    }

    public OgreLairPiece(CompoundTag tag) {
        super(ModStructures.OGRE_LAIR_PIECE.get(), tag);
        this.kind = kindNamed(tag.getString("Kind"));
        this.centerX = tag.getInt("CenterX");
        this.centerZ = tag.getInt("CenterZ");
        this.floorY = tag.getInt("FloorY");
        this.rotation = Rotation.values()[tag.getInt("Rotation")];
    }

    private static OgreLairKind kindNamed(String name) {
        for (OgreLairKind candidate : OgreLairKind.values()) {
            if (candidate.getSerializedName().equals(name)) {
                return candidate;
            }
        }
        throw new IllegalStateException("Unknown ogre lair kind: " + name);
    }

    private static BoundingBox boundsOf(OgreLairKind kind, int centerX, int centerZ, int floorY) {
        LairBlueprint blueprint = kind.blueprint();
        int radius = blueprint.radius();
        return new BoundingBox(centerX - radius, floorY - MAX_FOUNDATION_DEPTH, centerZ - radius,
                centerX + radius, floorY + blueprint.height(), centerZ + radius);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putString("Kind", this.kind.getSerializedName());
        tag.putInt("CenterX", this.centerX);
        tag.putInt("CenterZ", this.centerZ);
        tag.putInt("FloorY", this.floorY);
        tag.putInt("Rotation", this.rotation.ordinal());
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        LairBlueprint blueprint = this.kind.blueprint();
        LairAreas.registerOnce(level.getLevel().dimension(), this.boundingBox);

        BlockPos floorCenter = new BlockPos(this.centerX, this.floorY, this.centerZ);
        BoundingBox footprint = LairSite.footprint(floorCenter, blueprint.radius(), blueprint.height());
        int minX = Math.max(footprint.minX(), chunkBox.minX());
        int maxX = Math.min(footprint.maxX(), chunkBox.maxX());
        int minZ = Math.max(footprint.minZ(), chunkBox.minZ());
        int maxZ = Math.min(footprint.maxZ(), chunkBox.maxZ());
        if (minX > maxX || minZ > maxZ) {
            return;
        }
        BoundingBox area = new BoundingBox(minX, footprint.minY(), minZ, maxX, footprint.maxY(), maxZ);
        LairSite.clearVolume(level, area, this.floorY);
        this.fillFoundation(level, area);

        BoundingBox clip = new BoundingBox(chunkBox.minX(), level.getMinBuildHeight(), chunkBox.minZ(),
                chunkBox.maxX(), level.getMaxBuildHeight() - 1, chunkBox.maxZ());
        LairCanvas canvas = new LairCanvas(level, floorCenter, this.rotation, blueprint.radius(), clip);
        blueprint.build(canvas);

        if (clip.isInside(canvas.toWorld(blueprint.princeSpot()))) {
            LairPrinceSpawner.spawn(level, random, canvas, blueprint);
        }
    }

    private void fillFoundation(WorldGenLevel level, BoundingBox area) {
        BlockState foundation = LairPalette.stone();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = area.minX(); x <= area.maxX(); x++) {
            for (int z = area.minZ(); z <= area.maxZ(); z++) {
                for (int depth = 0; depth <= MAX_FOUNDATION_DEPTH; depth++) {
                    cursor.set(x, this.floorY - depth, z);
                    if (!LairTerrain.isPassable(level.getBlockState(cursor))) {
                        break;
                    }
                    level.setBlock(cursor, foundation, Block.UPDATE_CLIENTS);
                }
            }
        }
    }
}