package com.example.neomocreatures.worldgen.lair;

import java.util.List;

import com.example.neomocreatures.entity.ogre.MoCOgrePrinceEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;

/** Describes one ogre prince lair: its size, how it is built and which prince lives in it. */
public interface LairBlueprint {

    /** Half the side of the square footprint, in blocks. */
    int radius();

    /** Layers above the floor that must be cleared for the structure. */
    int height();

    /** Radius inside which the prince turns hostile; defaults to the whole footprint. */
    default int arenaRadius() {
        return this.radius();
    }

    /** Local cells of the doorway that is sealed while a player is fighting the prince. */
    default List<BlockPos> gateCells() {
        return List.of();
    }

    EntityType<? extends MoCOgrePrinceEntity> princeType();

    /** Local position where the prince is created. */
    BlockPos princeSpot();

    void build(LairCanvas canvas);
}