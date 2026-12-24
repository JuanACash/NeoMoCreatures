package com.example.neomocreatures.entity.gorilla;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Riding rules of the gorilla: tamed adults only, no saddle required. */
final class GorillaRiding {

    private static final float STRAFE_FACTOR = 0.5F;
    private static final float BACKWARD_FACTOR = 0.25F;
    /** Initial vertical speed that peaks at 2.68 blocks under vanilla gravity and drag. */
    private static final double JUMP_VELOCITY = 0.6419D;

    private GorillaRiding() {
        // Utility class, no instances
    }

    static boolean canCarryRider(MoCGorillaEntity gorilla) {
        return gorilla.isTame() && !gorilla.isBaby();
    }

    /** Only the owner mounts; sneaking is reserved for other interactions. */
    static boolean canMount(MoCGorillaEntity gorilla, Player player) {
        return canCarryRider(gorilla)
                && gorilla.isOwnedBy(player)
                && !gorilla.isVehicle()
                && !gorilla.isInSittingPose()
                && !player.isSecondaryUseActive();
    }

    /** Horse-like steering: slower when strafing or walking backwards. */
    static Vec3 input(Player player) {
        float forward = player.zza > 0.0F ? player.zza : player.zza * BACKWARD_FACTOR;
        return new Vec3(player.xxa * STRAFE_FACTOR, 0.0D, forward);
    }

    static void jump(MoCGorillaEntity gorilla) {
        if (!gorilla.onGround()) {
            return;
        }
        Vec3 movement = gorilla.getDeltaMovement();
        gorilla.setDeltaMovement(movement.x, JUMP_VELOCITY + gorilla.getJumpBoostPower(), movement.z);
        gorilla.hasImpulse = true;
    }

}