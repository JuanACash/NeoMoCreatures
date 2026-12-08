package com.example.neomocreatures.entity.ogre;

import java.util.EnumSet;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/**
 * Fires dynamite from the left-arm cannon at a target that is out of melee reach. Has no movement
 * or look flags, so the prince keeps chasing with its melee goal while it shoots.
 */
public class FireOgrePrinceCannonGoal extends Goal {

    private static final double MIN_RANGE = 3.0D;
    private static final double MAX_RANGE = 20.0D;
    private static final int COOLDOWN_TICKS = 60;
    private static final int COOLDOWN_VARIATION = 20;
    private static final float PROJECTILE_SPEED = 1.3F;
    private static final float INACCURACY = 1.0F;
    /** Extra upward aim per block of horizontal distance, to compensate for gravity. */
    private static final double ARC_COMPENSATION = 0.2D;

    private final MoCFireOgrePrinceEntity prince;
    private long nextShotTime;

    public FireOgrePrinceCannonGoal(MoCFireOgrePrinceEntity prince) {
        this.prince = prince;
        this.setFlags(EnumSet.noneOf(Goal.Flag.class));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.prince.getTarget();
        if (target == null || !target.isAlive() || this.prince.level().getGameTime() < this.nextShotTime) {
            return false;
        }
        double distance = this.prince.distanceTo(target);
        return distance > MIN_RANGE && distance <= MAX_RANGE
                && !this.prince.isWithinMeleeAttackRange(target) && this.prince.hasLineOfSight(target);
    }

    /** One shot per activation: the work is done in start() and the goal ends right away. */
    @Override
    public boolean canContinueToUse() {
        return false;
    }

    @Override
    public void start() {
        LivingEntity target = this.prince.getTarget();
        if (target != null) {
            this.fire(target);
        }
        this.nextShotTime = this.prince.level().getGameTime() + COOLDOWN_TICKS
                + this.prince.getRandom().nextInt(COOLDOWN_VARIATION);
    }

    private void fire(LivingEntity target) {
        Vec3 muzzle = this.prince.getCannonMuzzle();
        OgreDynamiteEntity dynamite = new OgreDynamiteEntity(this.prince.level(), this.prince);
        dynamite.setPos(muzzle);

        double dx = target.getX() - muzzle.x;
        double dy = target.getY(0.5D) - muzzle.y;
        double dz = target.getZ() - muzzle.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        dynamite.shoot(dx, dy + horizontal * ARC_COMPENSATION, dz, PROJECTILE_SPEED, INACCURACY);
        this.prince.level().addFreshEntity(dynamite);

        this.prince.playSound(SoundEvents.FIRECHARGE_USE, 2.0F, 0.8F);
        if (this.prince.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.FLAME, muzzle.x, muzzle.y, muzzle.z, 8, 0.1D, 0.1D, 0.1D, 0.02D);
            server.sendParticles(ParticleTypes.SMOKE, muzzle.x, muzzle.y, muzzle.z, 6, 0.15D, 0.15D, 0.15D, 0.01D);
        }
    }
}