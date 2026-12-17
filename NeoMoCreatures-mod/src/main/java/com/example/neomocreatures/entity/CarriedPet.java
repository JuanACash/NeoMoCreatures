package com.example.neomocreatures.entity;

import javax.annotation.Nullable;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Marks an entity that can be picked up and carried on the player's head/shoulders
 *  (Kitty now, Bunny later) — used to stop a player from carrying more than one at once. */
public interface CarriedPet extends HeldByPlayer {

    /** Height above the holder's eye position at which this pet sits. */
    double getHeldHeightOffset();

    /** Where the pet must be drawn this frame (holder's interpolated head), or null if not held. */
    @Nullable
    default Vec3 getHeldRenderPosition(float partialTick) {
        Player holder = this.isHeld() ? this.getHolder() : null;
        if (holder == null) {
            return null;
        }
        return holder.getEyePosition(partialTick).add(0.0D, this.getHeldHeightOffset(), 0.0D);
    }

}