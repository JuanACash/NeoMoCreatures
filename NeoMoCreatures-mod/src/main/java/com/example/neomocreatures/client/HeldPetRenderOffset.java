package com.example.neomocreatures.client;

import com.example.neomocreatures.entity.CarriedPet;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Shifts a carried pet from its per-tick position to the holder's interpolated
 * head position at render time, so it never stutters while the player moves or rides.
 */
public final class HeldPetRenderOffset {

    private HeldPetRenderOffset() {
    }

    /**
     * Pushes a pose translated to the holder's interpolated head if the pet is held.
     *
     * @return true if a pose was pushed; the caller must then call {@code poseStack.popPose()}
     */
    public static <T extends Entity & CarriedPet> boolean push(T pet, float partialTick, PoseStack poseStack) {
        Vec3 target = pet.getHeldRenderPosition(partialTick);
        if (target == null) {
            return false;
        }
        Vec3 rendered = pet.getPosition(partialTick);
        poseStack.pushPose();
        poseStack.translate(target.x - rendered.x, target.y - rendered.y, target.z - rendered.z);
        return true;
    }

    /**
     * Aligns body and head yaw with the holder's per-frame view yaw, so the pet turns
     * as smoothly as the camera instead of stepping once per tick.
     */
    public static <T extends LivingEntity & CarriedPet> void alignYaw(T pet, float partialTick) {
        Player holder = pet.isHeld() ? pet.getHolder() : null;
        if (holder == null) {
            return;
        }
        float yaw = holder.getViewYRot(partialTick);
        pet.yBodyRotO = yaw;
        pet.yBodyRot = yaw;
        pet.yHeadRotO = yaw;
        pet.yHeadRot = yaw;
    }

}