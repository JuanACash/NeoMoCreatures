package com.example.neomocreatures.worldgen.lair;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Classifies blocks for lair placement: what may be removed freely and what counts as solid ground. */
public final class LairTerrain {

    private LairTerrain() {
    }

    /** Air and vegetation (trees, huge mushrooms, plants). A lair may clear these without being rejected. */
    public static boolean isPassable(BlockState state) {
        if (state.isAir()) {
            return true;
        }
        if (state.getFluidState().is(FluidTags.WATER)) {
            return true;
        }
        if (!state.getFluidState().isEmpty()) {
            return false;
        }
        return state.canBeReplaced()
                || state.is(BlockTags.LOGS)
                || state.is(BlockTags.LEAVES)
                || state.getBlock() instanceof HugeMushroomBlock
                || state.getBlock() instanceof BushBlock;
    }

    /** A full solid block that is not a fluid. */
    public static boolean isGround(BlockState state) {
        return state.canOcclude() && state.getFluidState().isEmpty();
    }
}