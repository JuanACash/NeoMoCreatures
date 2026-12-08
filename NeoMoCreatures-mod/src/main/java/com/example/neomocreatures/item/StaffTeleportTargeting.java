package com.example.neomocreatures.item;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Works out where a Teleport Staff sends the player: the solid block under the crosshair, up to a maximum range. */
final class StaffTeleportTargeting {

    private StaffTeleportTargeting() {
    }

    static Optional<Vec3> findDestination(Player player, double range) {
        Level level = player.level();
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(range));
        BlockHitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.BLOCK) {
            return Optional.empty();
        }

        BlockPos seen = hit.getBlockPos();
        BlockPos beside = seen.relative(hit.getDirection());
        // Preferred spot first: standing on the cube that was seen, then beside the face that was hit.
        for (BlockPos feet : new BlockPos[] {seen.above(), beside, beside.above()}) {
            Vec3 destination = Vec3.atBottomCenterOf(feet);
            if (canFit(player, destination)) {
                return Optional.of(destination);
            }
        }
        return Optional.empty();
    }

    private static boolean canFit(Player player, Vec3 destination) {
        Level level = player.level();
        AABB box = player.getBoundingBox().move(destination.subtract(player.position()));
        return level.getWorldBorder().isWithinBounds(box) && level.noCollision(player, box);
    }
}