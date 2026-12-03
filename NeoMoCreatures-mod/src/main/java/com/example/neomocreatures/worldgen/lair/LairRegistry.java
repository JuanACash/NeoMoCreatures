package com.example.neomocreatures.worldgen.lair;

import java.util.ArrayList;
import java.util.List;

import com.example.neomocreatures.NeoMoCreatures;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.saveddata.SavedData;

/** Remembers, per dimension, the area of every ogre prince lair that has been built. */
public final class LairRegistry extends SavedData {

    private static final String DATA_NAME = NeoMoCreatures.MODID + "_ogre_lairs";
    private static final String BOXES_KEY = "boxes";
    private static final int BOX_VALUES = 6;

    private final List<BoundingBox> boxes = new ArrayList<>();

    public static LairRegistry get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(LairRegistry::new, LairRegistry::load, null), DATA_NAME);
    }

    public void add(BoundingBox box) {
        this.boxes.add(box);
        this.setDirty();
    }

    public List<BoundingBox> areas() {
        return List.copyOf(this.boxes);
    }

    public boolean isInsideLair(BlockPos pos) {
        for (BoundingBox box : this.boxes) {
            if (box.isInside(pos)) {
                return true;
            }
        }
        return false;
    }

    private static LairRegistry load(CompoundTag tag, HolderLookup.Provider registries) {
        LairRegistry registry = new LairRegistry();
        for (Tag entry : tag.getList(BOXES_KEY, Tag.TAG_INT_ARRAY)) {
            int[] v = ((IntArrayTag) entry).getAsIntArray();
            if (v.length == BOX_VALUES) {
                registry.boxes.add(new BoundingBox(v[0], v[1], v[2], v[3], v[4], v[5]));
            }
        }
        return registry;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (BoundingBox box : this.boxes) {
            list.add(new IntArrayTag(new int[] {box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ()}));
        }
        tag.put(BOXES_KEY, list);
        return tag;
    }
}