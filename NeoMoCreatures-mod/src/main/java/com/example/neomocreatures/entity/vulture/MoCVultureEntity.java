package com.example.neomocreatures.entity.vulture;

import javax.annotation.Nullable;

import com.example.neomocreatures.init.ModSounds;
import com.example.neomocreatures.util.MoCLootUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Wild, non-tameable flying scavenger. */
public class MoCVultureEntity extends Animal {

    private static final double MAX_HEALTH = 10.0D;
    private static final double WALK_SPEED = 0.2D;
    private static final double FLY_SPEED = 0.4D;
    private static final int MAX_FLIGHT_TURN = 10;
    private static final double ATTACK_DAMAGE = 3.0D;
    private static final double ATTACK_SPEED = 1.2D;
    private static final double MAX_GLIDE_FALL_SPEED = -0.15D;
    private static final float LOOK_DISTANCE = 8.0F;
    private static final float SOUND_VOLUME = 1.5F;
    private static final int AMBIENT_SOUND_INTERVAL = 200;
    private static final double DROPS_CIRCLE_RADIUS = 6.0D;
    private static final double DROPS_CIRCLE_HEIGHT = 8.0D;
    private static final double PREY_CIRCLE_RADIUS = 7.0D;
    private static final double PREY_CIRCLE_HEIGHT = 9.0D;

    public MoCVultureEntity(EntityType<? extends MoCVultureEntity> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, MAX_FLIGHT_TURN, false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, MAX_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, WALK_SPEED)
                .add(Attributes.FLYING_SPEED, FLY_SPEED)
                .add(Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);
        return navigation;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, ATTACK_SPEED, true));
        this.goalSelector.addGoal(2, new VultureCircleInterestGoal(
                this, new DeathDropsInterest(), DROPS_CIRCLE_RADIUS, DROPS_CIRCLE_HEIGHT));
        this.goalSelector.addGoal(3, new VultureCircleInterestGoal(
                this, new WoundedPreyInterest(), PREY_CIRCLE_RADIUS, PREY_CIRCLE_HEIGHT));
        this.goalSelector.addGoal(4, new VultureSoarGoal(this));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, LOOK_DISTANCE));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        // Neutral: only fights back when attacked
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
        // Flying mobs never take fall damage
    }

    @Override
    public void travel(Vec3 travelVector) {
        super.travel(travelVector);
        Vec3 motion = this.getDeltaMovement();
        if (!this.onGround() && !this.isNoGravity() && motion.y < MAX_GLIDE_FALL_SPEED) {
            this.setDeltaMovement(motion.x, MAX_GLIDE_FALL_SPEED, motion.z);
        }
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return null;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.VULTURE_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.VULTURE_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.VULTURE_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return SOUND_VOLUME;
    }

    @Override
    public int getAmbientSoundInterval() {
        return AMBIENT_SOUND_INTERVAL;
    }

    @Override
    public boolean isBaby() {
        // Vultures only exist as adults
        return false;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        SpawnGroupData groupData = spawnGroupData != null
                ? spawnGroupData
                : new AgeableMob.AgeableMobGroupData(false);
        return super.finalizeSpawn(level, difficulty, spawnType, groupData);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return source.is(DamageTypes.CACTUS) || super.isInvulnerableTo(source);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        int lootingLevel = MoCLootUtil.getLootingLevel(level, damageSource);
        MoCLootUtil.dropItems(this, Items.FEATHER, MoCLootUtil.rollWithFlatLooting(this.random, 3, lootingLevel, 5));
    }

}