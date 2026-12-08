package com.example.neomocreatures.entity.ogre;

import com.example.neomocreatures.entity.CarriedBlockEntity;
import com.example.neomocreatures.init.ModEntities;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;

/** Dynamite fired by the Fire Ogre Prince's cannon: explodes the instant it touches a block or a living entity. */
public class OgreDynamiteEntity extends ThrowableProjectile implements CarriedBlockEntity {

    private static final float EXPLOSION_POWER = 3.0F;
    /** Safety net: explodes after 10 s even if it never hits anything. */
    private static final int MAX_LIFE_TICKS = 200;
    private static final OgreExplosionDamageCalculator DAMAGE_CALCULATOR = new OgreExplosionDamageCalculator();

    private int life;

    public OgreDynamiteEntity(EntityType<? extends OgreDynamiteEntity> type, Level level) {
        super(type, level);
    }

    /** Spawns at the shooter's eyes, owned by it; the caller sets the position and velocity. */
    public OgreDynamiteEntity(Level level, LivingEntity shooter) {
        super(ModEntities.MOC_OGRE_DYNAMITE.get(), shooter, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public BlockState getBlockState() {
        return Blocks.TNT.defaultBlockState();
    }

    /** Ogres never hit each other, but a player's dynamite hits them like anything else. */
    @Override
    protected boolean canHitEntity(Entity target) {
        boolean ogreFriendlyFire = this.getOwner() instanceof MoCOgreEntity && target instanceof MoCOgreEntity;
        return super.canHitEntity(target) && !ogreFriendlyFire;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && !this.isRemoved() && ++this.life >= MAX_LIFE_TICKS) {
            this.explode();
        }
    }

    /** Any hit (ground, wall or entity) detonates it. */
    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide && !this.isRemoved()) {
            this.explode();
        }
    }

    private void explode() {
        this.level().explode(this, this.damageSources().explosion(this, this.getOwner()), DAMAGE_CALCULATOR,
                this.getX(), this.getY(0.5D), this.getZ(), EXPLOSION_POWER, false, Level.ExplosionInteraction.MOB);
        this.discard();
    }
}