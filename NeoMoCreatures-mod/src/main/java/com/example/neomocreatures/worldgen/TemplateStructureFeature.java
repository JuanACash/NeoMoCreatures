package com.example.neomocreatures.worldgen;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;

import com.example.neomocreatures.init.ModTags;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * Places a saved structure template on the floor of a cave. The spot must have a roughly flat, dry floor and
 * must not overlap another structure. The space it occupies is cleared first and lower ground is filled up,
 * so the structure never floats or gets buried.
 */
public class TemplateStructureFeature extends Feature<TemplateStructureConfiguration> {

    public TemplateStructureFeature(Codec<TemplateStructureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<TemplateStructureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        TemplateStructureConfiguration config = context.config();

        Optional<StructureTemplate> found = level.getLevel().getStructureManager().get(config.template());
        BlockPos floorPos = context.origin().below();
        if (found.isEmpty() || !level.isEmptyBlock(context.origin()) || !level.getBlockState(floorPos).canOcclude()) {
            return false;
        }
        StructureTemplate template = found.get();

        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setRotation(Rotation.getRandom(random))
                .setMirror(Mirror.NONE)
                .setRandom(random);
        BlockPos placePos = centeredPlacePos(template, settings, floorPos);
        BoundingBox footprint = template.getBoundingBox(settings, placePos);

        Optional<Map<BlockPos, Integer>> floors = scanFloors(level, footprint, floorPos.getY(), config.maxFloorVariation());
        if (floors.isEmpty() || overlapsAnotherStructure(level, footprint, floorPos.getY())) {
            return false;
        }

        clearVolume(level, footprint, floorPos.getY());
        fillFoundations(level, random, config, floors.get(), floorPos.getY());
        return template.placeInWorld(level, placePos, placePos, settings, random, Block.UPDATE_CLIENTS);
    }

    /** Position that puts the template, with its rotation applied, centred on the given floor position. */
    private BlockPos centeredPlacePos(StructureTemplate template, StructurePlaceSettings settings, BlockPos floorPos) {
        BoundingBox zero = template.getBoundingBox(settings, BlockPos.ZERO);
        return new BlockPos(
                floorPos.getX() - zero.minX() - zero.getXSpan() / 2,
                floorPos.getY(),
                floorPos.getZ() - zero.minZ() - zero.getZSpan() / 2);
    }

    /** The floor height of every column under the footprint, or empty if any column is unusable. */
    private Optional<Map<BlockPos, Integer>> scanFloors(WorldGenLevel level, BoundingBox box, int floorY, int variation) {
        Map<BlockPos, Integer> floors = new HashMap<>();
        for (int x = box.minX(); x <= box.maxX(); x++) {
            for (int z = box.minZ(); z <= box.maxZ(); z++) {
                BlockPos column = new BlockPos(x, floorY, z);
                if (!level.ensureCanWrite(column)) {
                    return Optional.empty();
                }
                OptionalInt floor = findFloor(level, x, z, floorY, variation);
                if (floor.isEmpty()) {
                    return Optional.empty();
                }
                floors.put(column, floor.getAsInt());
            }
        }
        return Optional.of(floors);
    }

    /** Top of the ground with open air above it; water-covered ground does not count. */
    private OptionalInt findFloor(WorldGenLevel level, int x, int z, int floorY, int variation) {
        for (int y = floorY + variation; y >= floorY - variation; y--) {
            BlockPos pos = new BlockPos(x, y, z);
            if (level.getBlockState(pos).canOcclude() && level.isEmptyBlock(pos.above())) {
                return OptionalInt.of(y);
            }
        }
        return OptionalInt.empty();
    }

    private boolean overlapsAnotherStructure(WorldGenLevel level, BoundingBox box, int floorY) {
        for (int x = box.minX(); x <= box.maxX(); x++) {
            for (int z = box.minZ(); z <= box.maxZ(); z++) {
                for (int y = floorY; y <= box.maxY(); y++) {
                    if (level.getBlockState(new BlockPos(x, y, z)).is(ModTags.OGRE_UNBREAKABLE)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /** Removes everything above the floor inside the footprint, except unbreakable blocks such as bedrock. */
    private void clearVolume(WorldGenLevel level, BoundingBox box, int floorY) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int x = box.minX(); x <= box.maxX(); x++) {
            for (int z = box.minZ(); z <= box.maxZ(); z++) {
                for (int y = floorY + 1; y <= box.maxY(); y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    if (!state.isAir() && state.getDestroySpeed(level, pos) >= 0.0F) {
                        level.setBlock(pos, air, Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }

    private void fillFoundations(WorldGenLevel level, RandomSource random, TemplateStructureConfiguration config,
                                 Map<BlockPos, Integer> floors, int floorY) {
        floors.forEach((column, columnFloor) -> {
            for (int y = columnFloor + 1; y <= floorY; y++) {
                BlockPos pos = new BlockPos(column.getX(), y, column.getZ());
                level.setBlock(pos, config.foundation().getState(random, pos), Block.UPDATE_CLIENTS);
            }
        });
    }
}