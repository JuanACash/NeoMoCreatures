package com.example.neomocreatures.entity.vulture;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/** Shared circling flight math for vulture goals. */
final class VultureFlight {

    private static final int TERRAIN_CLEARANCE = 5;
    private static final double LEAD_ANGLE = 0.6D;
    private static final double FLIGHT_SPEED = 1.0D;

    private VultureFlight() {
    }

    static void orbit(MoCVultureEntity vulture, double centerX, double centerZ,
                      double altitude, double radius, int direction) {
        // Aim slightly ahead on the circle so the flight path stays smooth
        double angle = Mth.atan2(vulture.getZ() - centerZ, vulture.getX() - centerX) + direction * LEAD_ANGLE;
        double x = centerX + Math.cos(angle) * radius;
        double z = centerZ + Math.sin(angle) * radius;
        double y = Math.max(altitude, groundHeight(vulture.level(), x, z) + TERRAIN_CLEARANCE);
        vulture.getMoveControl().setWantedPosition(x, y, z, FLIGHT_SPEED);
    }

    static int groundHeight(Level level, double x, double z) {
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(x), Mth.floor(z));
    }

    static boolean hasOpenSky(Entity entity) {
        return groundHeight(entity.level(), entity.getX(), entity.getZ()) <= entity.getBlockY();
    }
}