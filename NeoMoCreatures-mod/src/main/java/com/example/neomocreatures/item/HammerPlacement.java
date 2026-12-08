package com.example.neomocreatures.item;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/** A validated Builder Hammer placement: where to put the block, its state and the hotbar slot it comes from. */
record HammerPlacement(BlockPos pos, BlockState state, int hotbarSlot) {

    /**
     * Looks along the player's view for the first block or fluid and plans a placement in the free cell
     * next to the face that was seen. Returns empty when nothing valid can be placed.
     */
    static Optional<HammerPlacement> plan(Player player, InteractionHand hand, double range) {
        int slot = findBlockSlot(player);
        if (slot < 0) {
            return Optional.empty();
        }
        ItemStack blockStack = player.getInventory().getItem(slot);
        Block block = ((BlockItem) blockStack.getItem()).getBlock();

        Level level = player.level();
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(range));
        // Fluids count as something seen, so aiming at water places the block on top of it.
        BlockHitResult seen = level.clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE,
                ClipContext.Fluid.ANY, player));
        if (seen.getType() != HitResult.Type.BLOCK) {
            return Optional.empty();
        }

        BlockPos pos = seen.getBlockPos().relative(seen.getDirection());
        // Air only: a block is never placed inside a fluid (so not while underwater or in lava) or a plant.
        if (!level.isInWorldBounds(pos) || !level.getBlockState(pos).isAir()
                || !level.getWorldBorder().isWithinBounds(pos) || !level.mayInteract(player, pos)
                || !block.isEnabled(level.enabledFeatures())) {
            return Optional.empty();
        }

        BlockHitResult placeHit = new BlockHitResult(Vec3.atCenterOf(pos), seen.getDirection(), pos, false);
        BlockState state = block.getStateForPlacement(new BlockPlaceContext(player, hand, blockStack, placeHit));
        if (state == null || !level.isUnobstructed(state, pos, CollisionContext.of(player))) {
            return Optional.empty();
        }
        return Optional.of(new HammerPlacement(pos, state, slot));
    }

    /**
     * Sets the block directly instead of going through BlockItem, so plants and mushrooms are placed at any
     * light level. Server side only.
     */
    void place(Player player) {
        Level level = player.level();
        level.setBlock(this.pos, this.state, Block.UPDATE_ALL);

        SoundType sound = this.state.getSoundType();
        level.playSound(null, this.pos, sound.getPlaceSound(), SoundSource.BLOCKS,
                (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
        level.gameEvent(GameEvent.BLOCK_PLACE, this.pos, GameEvent.Context.of(player, this.state));

        if (!player.hasInfiniteMaterials()) {
            player.getInventory().getItem(this.hotbarSlot).shrink(1);
        }
    }

    /** The first hotbar slot that holds a block item, or -1. */
    private static int findBlockSlot(Player player) {
        for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!stack.isEmpty() && stack.getItem() instanceof BlockItem) {
                return slot;
            }
        }
        return -1;
    }
}