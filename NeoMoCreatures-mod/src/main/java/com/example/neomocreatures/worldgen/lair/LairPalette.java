package com.example.neomocreatures.worldgen.lair;

import com.example.neomocreatures.init.OgreStoneBlocks;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Materials of the ogre lairs. Every solid block here is either in OGRE_UNBREAKABLE or obsidian. */
public final class LairPalette {

    private LairPalette() {
    }

    public static BlockState stone() {
        return OgreStoneBlocks.STONE.get().defaultBlockState();
    }

    public static BlockState bricks() {
        return OgreStoneBlocks.BRICKS.get().defaultBlockState();
    }

    public static BlockState chiseled() {
        return OgreStoneBlocks.CHISELED.get().defaultBlockState();
    }

    public static BlockState pillar() {
        return OgreStoneBlocks.PILLAR.get().defaultBlockState();
    }

    public static BlockState obsidian() {
        return Blocks.OBSIDIAN.defaultBlockState();
    }

    /** Unbreakable floor that also gives off light. */
    public static BlockState cryingObsidian() {
        return Blocks.CRYING_OBSIDIAN.defaultBlockState();
    }

    public static BlockState hangingLantern() {
        return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
    }

    public static BlockState chain() {
        return Blocks.CHAIN.defaultBlockState();
    }

    public static BlockState air() {
        return Blocks.AIR.defaultBlockState();
    }
}