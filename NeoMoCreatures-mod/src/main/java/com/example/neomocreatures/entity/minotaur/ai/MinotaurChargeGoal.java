package com.example.neomocreatures.entity.minotaur.ai;

import java.util.EnumSet;
import java.util.List;

import com.example.neomocreatures.entity.minotaur.MoCMinotaurEntity;
import com.example.neomocreatures.init.ModSounds;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Bull-style charge: warns (sound + lowers its head on all fours), locks the direction of the
 * target, then runs straight in that direction until it hits a player, a wall or runs out of time.
 * The pose itself is synched by the entity; this goal only drives the sequence.
 */
public class MinotaurChargeGoal extends Goal {

    private static final double MIN_DISTANCE_SQR = 36.0D;
    private static final double MAX_DISTANCE_SQR = 256.0D;
    /** One in N chance per check to start once the cooldown is over (much rarer than the swipe). */
    private static final int START_CHANCE = 40;
    private static final int COOLDOWN_TICKS = 200;
    private static final int WINDUP_TICKS = 25;
    private static final int MAX_CHARGE_TICKS = 20;
    /** Blocks per tick while charging (1.0 is about 20 blocks per second). */
    private static final double CHARGE_SPEED = 2.0D;
    private static final double HIT_AREA_INFLATE = 0.4D;
    /** Charge damage relative to the normal attack damage. */
    private static final float DAMAGE_MULTIPLIER = 2.0F;
    private static final float KNOCKBACK_STRENGTH = 5.0F;
    /** Shield cooldown applied when the charge hits a blocking player (an axe uses 100). */
    private static final int SHIELD_DISABLE_TICKS = 100;
    private static final float WARNING_VOLUME = 1.5F;

    private final MoCMinotaurEntity minotaur;

    private Vec3 direction = Vec3.ZERO;
    private boolean charging;
    private boolean finished;
    private int phaseTicks;
    private int nextChargeTick;

    public MinotaurChargeGoal(MoCMinotaurEntity minotaur) {
        this.minotaur = minotaur;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.minotaur.tickCount < this.nextChargeTick || this.minotaur.isSwiping()) {
            return false;
        }
        LivingEntity target = this.minotaur.getTarget();
        if (target == null || !target.isAlive() || !this.minotaur.onGround()) {
            return false;
        }
        double distanceSqr = this.minotaur.distanceToSqr(target);
        return distanceSqr >= MIN_DISTANCE_SQR
                && distanceSqr <= MAX_DISTANCE_SQR
                && this.minotaur.getSensing().hasLineOfSight(target)
                && this.minotaur.getRandom().nextInt(START_CHANCE) == 0;
    }

    @Override
    public boolean canContinueToUse() {
        return !this.finished && this.minotaur.isAlive();
    }

    @Override
    public void start() {
        this.charging = false;
        this.finished = false;
        this.phaseTicks = 0;
        this.minotaur.getNavigation().stop();
        this.minotaur.setChargePose(true);
        this.minotaur.playSound(ModSounds.MINOTAUR_CHARGE.get(), WARNING_VOLUME, 1.0F);
    }

    @Override
    public void stop() {
        this.minotaur.setChargePose(false);
        this.nextChargeTick = this.minotaur.tickCount + COOLDOWN_TICKS;
        this.charging = false;
        this.finished = false;
        this.phaseTicks = 0;
        this.direction = Vec3.ZERO;
    }

    @Override
    public void tick() {
        if (this.charging) {
            this.tickCharge();
        } else {
            this.tickWindup();
        }
    }

    private void tickWindup() {
        LivingEntity target = this.minotaur.getTarget();
        if (target == null || !target.isAlive()) {
            this.finished = true;
            return;
        }
        this.minotaur.getNavigation().stop();
        this.minotaur.getLookControl().setLookAt(target, 30.0F, 30.0F);
        this.phaseTicks++;
        if (this.phaseTicks >= WINDUP_TICKS) {
            this.beginCharge(target);
        }
    }

    /** Locks the horizontal direction toward the target; the charge never turns afterwards. */
    private void beginCharge(LivingEntity target) {
        double dx = target.getX() - this.minotaur.getX();
        double dz = target.getZ() - this.minotaur.getZ();
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length < 1.0E-4D) {
            this.finished = true;
            return;
        }
        this.direction = new Vec3(dx / length, 0.0D, dz / length);
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        this.minotaur.setYRot(yaw);
        this.minotaur.setYBodyRot(yaw);
        this.minotaur.setYHeadRot(yaw);
        this.charging = true;
        this.phaseTicks = 0;
    }

    private void tickCharge() {
        Vec3 motion = this.minotaur.getDeltaMovement();
        this.minotaur.setDeltaMovement(this.direction.x * CHARGE_SPEED, motion.y, this.direction.z * CHARGE_SPEED);
        this.phaseTicks++;

        boolean hitSomeone = this.hitPlayersInPath();
        if (hitSomeone || this.minotaur.horizontalCollision || this.phaseTicks >= MAX_CHARGE_TICKS) {
            this.finished = true;
        }
    }

    /** Damages and throws every player touched by the Minotaur along the charge direction. */
    private boolean hitPlayersInPath() {
        AABB area = this.minotaur.getBoundingBox().inflate(HIT_AREA_INFLATE);
        List<Player> players = this.minotaur.level().getEntitiesOfClass(Player.class, area, this.minotaur::canAttack);
        float damage = (float) this.minotaur.getAttributeValue(Attributes.ATTACK_DAMAGE) * DAMAGE_MULTIPLIER;
        for (Player player : players) {
            boolean wasBlocking = player.isBlocking();
            player.hurt(this.minotaur.damageSources().mobAttack(this.minotaur), damage);
            if (wasBlocking) {
                this.breakShield(player);
            }
            // Applied even if a shield blocked the damage, so the charge always pushes
            player.knockback(KNOCKBACK_STRENGTH, -this.direction.x, -this.direction.z);
            player.hurtMarked = true;
        }
        return !players.isEmpty();
    }

    /** Puts the shield on cooldown and stops the block, like an axe hit does. */
    private void breakShield(Player player) {
        player.getCooldowns().addCooldown(Items.SHIELD, SHIELD_DISABLE_TICKS);
        player.stopUsingItem();
        // Event 30 plays the shield break sound and animation
        this.minotaur.level().broadcastEntityEvent(player, (byte) 30);
    }
}