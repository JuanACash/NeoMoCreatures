package com.example.neomocreatures.entity.ogre;

import java.util.ArrayList;
import java.util.List;

import com.example.neomocreatures.init.OgreStoneBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The doorway of a lair: sealed with ogre stone bricks while a player is fighting the prince inside. */
public final class LairGate {

    private static final String TAG_CELLS = "GateCells";
    private static final String TAG_SEALED = "GateSealed";
    private static final SoundEvent SEAL_SOUND = SoundEvents.ANVIL_LAND;
    private static final SoundEvent OPEN_SOUND = SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR;
    private static final float SEAL_PITCH = 0.5F;
    private static final float OPEN_PITCH = 0.7F;
    private static final float SOUND_VOLUME = 2.0F;

    private final List<BlockPos> cells;
    private boolean sealed;

    public LairGate(List<BlockPos> cells) {
        this.cells = List.copyOf(cells);
    }

    /** A lair with no doorway to seal. */
    public static LairGate none() {
        return new LairGate(List.of());
    }

    /** Does nothing if the gate is already in the requested state. */
    public void setSealed(ServerLevel level, boolean sealed) {
        if (this.sealed == sealed) {
            return;
        }
        this.sealed = sealed;
        Block gateBlock = OgreStoneBlocks.BRICKS.get();
        for (BlockPos pos : this.cells) {
            if (sealed && level.getBlockState(pos).isAir()) {
                level.setBlockAndUpdate(pos, gateBlock.defaultBlockState());
            } else if (!sealed && level.getBlockState(pos).is(gateBlock)) {
                level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            }
        }
        this.playSound(level, sealed ? SEAL_SOUND : OPEN_SOUND, sealed ? SEAL_PITCH : OPEN_PITCH);
    }

    /** Plays at the middle of the doorway, so everyone near the gate hears it. */
    private void playSound(ServerLevel level, SoundEvent sound, float pitch) {
        if (this.cells.isEmpty()) {
            return;
        }
        double x = 0.0D;
        double y = 0.0D;
        double z = 0.0D;
        for (BlockPos pos : this.cells) {
            x += pos.getX() + 0.5D;
            y += pos.getY() + 0.5D;
            z += pos.getZ() + 0.5D;
        }
        int count = this.cells.size();
        level.playSound(null, x / count, y / count, z / count, sound, SoundSource.BLOCKS, SOUND_VOLUME, pitch);
    }

    public void save(CompoundTag tag) {
        tag.putLongArray(TAG_CELLS, this.cells.stream().mapToLong(BlockPos::asLong).toArray());
        tag.putBoolean(TAG_SEALED, this.sealed);
    }

    public static LairGate load(CompoundTag tag) {
        List<BlockPos> cells = new ArrayList<>();
        for (long packed : tag.getLongArray(TAG_CELLS)) {
            cells.add(BlockPos.of(packed));
        }
        LairGate gate = new LairGate(cells);
        gate.sealed = tag.getBoolean(TAG_SEALED);
        return gate;
    }
}