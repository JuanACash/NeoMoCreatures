package com.example.neomocreatures.util;

import java.util.List;

import com.example.neomocreatures.entity.CarriedPet;
import com.example.neomocreatures.entity.HeldByPlayer;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class PetCarryUtil {

    private PetCarryUtil() {
    }

    private static final double HELD_SEARCH_RADIUS = 5.0D;

    /** Every entity this player is currently carrying (head, shoulder or hand). */
    public static List<Entity> findHeldBy(Player player) {
        return player.level().getEntitiesOfClass(Entity.class,
                player.getBoundingBox().inflate(HELD_SEARCH_RADIUS),
                entity -> entity instanceof HeldByPlayer held && held.isHeld() && held.getHolder() == player);
    }

    /** Copies the holder's current and previous-tick rotation onto a carried pet so it turns smoothly with the player. */
    public static void mirrorHolderRotation(LivingEntity pet, Player holder) {
        pet.yRotO = holder.yRotO;
        pet.yBodyRot = holder.getYRot();
        pet.yBodyRotO = holder.yRotO;
        pet.setYHeadRot(holder.getYRot());
        pet.yHeadRotO = holder.yRotO;
    }

    /** True if this player is already carrying any CarriedPet (Kitty, Bunny, etc). */
    public static boolean isAlreadyCarryingAPet(Player player) {
        for (LivingEntity nearby : player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(5.0D))) {
            if (nearby instanceof CarriedPet pet && pet.isHeld() && pet.getHolder() == player) {
                return true;
            }
        }
        return false;
    }
}