package com.example.neomocreatures.util;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Chest inventory carried by a creature. Its menu is only valid while the creature
 * is alive, loaded and within reach, which prevents item duplication through stale menus.
 */
public class MountChestContainer extends SimpleContainer {

    /** Extra reach added to the player's own entity interaction range. */
    private static final double EXTRA_REACH = 4.0D;

    private final LivingEntity carrier;

    public MountChestContainer(LivingEntity carrier, int size) {
        super(size);
        this.carrier = carrier;
    }

    /** Only the owner may open the chest or keep it open. */
    @Override
    public boolean stillValid(Player player) {
        return this.carrier.isAlive()
                && PetOwnershipUtil.isOwnedBy(this.carrier, player.getUUID())
                && player.canInteractWithEntity(this.carrier, EXTRA_REACH);
    }
}