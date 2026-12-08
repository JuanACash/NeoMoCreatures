package com.example.neomocreatures.entity.ogre;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** Enderman-style teleporting for a prince. Every destination is checked to be inside its own lair. */
public final class PrinceTeleporter {

    private static final int ATTEMPTS = 16;
    private static final double MIN_DISTANCE_FROM_TARGET = 3.0D;
    private static final double MAX_DISTANCE_FROM_TARGET = 6.0D;
    /** Blocks above and below the target's height searched for a floor to land on. */
    private static final int SEARCH_UP = 2;
    private static final int SEARCH_DOWN = 3;

    private final MoCOgrePrinceEntity prince;

    public PrinceTeleporter(MoCOgrePrinceEntity prince) {
        this.prince = prince;
    }

    /** Lands near the target, on solid ground inside the lair. Returns false if no valid spot was found. */
    public boolean teleportNear(LivingEntity target) {
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            double angle = this.prince.getRandom().nextDouble() * Math.PI * 2.0D;
            double distance = Mth.lerp(this.prince.getRandom().nextDouble(),
                    MIN_DISTANCE_FROM_TARGET, MAX_DISTANCE_FROM_TARGET);
            double x = target.getX() + Math.cos(angle) * distance;
            double z = target.getZ() + Math.sin(angle) * distance;
            int baseY = BlockPos.containing(x, target.getY(), z).getY();
            for (int offset = SEARCH_UP; offset >= -SEARCH_DOWN; offset--) {
                double y = baseY + offset;
                if (this.canStandAt(x, y, z) && this.blinkTo(x, y, z)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Fallback when no spot near the target is valid: the middle of the lair, where the prince was created. */
    public boolean teleportToLairCenter() {
        BlockPos center = this.prince.getLair().center();
        return this.blinkTo(center.getX() + 0.5D, center.getY(), center.getZ() + 0.5D);
    }

    private boolean canStandAt(double x, double y, double z) {
        if (!this.prince.getLair().contains(x, y, z)) {
            return false;
        }
        Level level = this.prince.level();
        AABB box = this.prince.getBoundingBox()
                .move(x - this.prince.getX(), y - this.prince.getY(), z - this.prince.getZ());
        return level.getBlockState(BlockPos.containing(x, y - 0.5D, z)).blocksMotion()
                && level.noCollision(this.prince, box)
                && !level.containsAnyLiquid(box);
    }

    private boolean blinkTo(double x, double y, double z) {
        double fromX = this.prince.getX();
        double fromY = this.prince.getY();
        double fromZ = this.prince.getZ();
        if (!this.prince.randomTeleport(x, y, z, true)) {
            return false;
        }
        this.prince.level().playSound(null, fromX, fromY, fromZ, SoundEvents.ENDERMAN_TELEPORT,
                this.prince.getSoundSource(), 1.0F, 1.0F);
        this.prince.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
        return true;
    }
}