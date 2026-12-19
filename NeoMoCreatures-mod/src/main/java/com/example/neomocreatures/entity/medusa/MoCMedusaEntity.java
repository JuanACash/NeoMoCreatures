package com.example.neomocreatures.entity.medusa;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import javax.annotation.Nullable;

import com.example.neomocreatures.effect.PetrifiedImmunity;
import com.example.neomocreatures.init.ModItems;
import com.example.neomocreatures.init.ModMobEffects;
import com.example.neomocreatures.init.ModSounds;
import com.example.neomocreatures.util.MoCLootUtil;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

/**
 * Medusa: planned for Mo' Creatures but never released.
 */
public class MoCMedusaEntity extends Monster {

    private static final double MAX_HEALTH = 40.0D;
    private static final double MOVEMENT_SPEED = 0.2D;
    private static final double ATTACK_DAMAGE = 4.0D;
    private static final double WANDER_SPEED = 1.0D;
    private static final double MELEE_SPEED = 1.0D;
    private static final float LOOK_DISTANCE = 8.0F;

    private static final double GAZE_RANGE = 16.0D;
    /** Same angular tolerance the Enderman uses to decide that a player is staring at it. */
    private static final double GAZE_TOLERANCE = 0.025D;
    private static final int GAZE_CHECK_INTERVAL_TICKS = 5;
    private static final int PETRIFY_DURATION_TICKS = 20 * 20;
    private static final float PETRIFY_SOUND_VOLUME = 1.0F;
    private static final float PETRIFY_SOUND_PITCH = 0.6F;
    /** Volume above 1.0 only extends the range, so the sound is layered to make it louder. */
    private static final int PETRIFY_SOUND_LAYERS = 3;
    private static final float SUN_BURN_SECONDS = 8.0F;

    private static final String TAG_VARIANT = "MedusaVariant";

    private static final EntityDataAccessor<Integer> DATA_VARIANT =
            SynchedEntityData.defineId(MoCMedusaEntity.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Boolean> DATA_ANGRY =
            SynchedEntityData.defineId(MoCMedusaEntity.class, EntityDataSerializers.BOOLEAN);

    /** Players who hurt her; riding a Pegasus no longer protects them from her. */
    private final Set<UUID> provokers = new HashSet<>();

    public MoCMedusaEntity(EntityType<? extends MoCMedusaEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, MAX_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED)
                .add(Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, MELEE_SPEED, false));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, WANDER_SPEED));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, LOOK_DISTANCE));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, MedusaVariant.A.getId());
        builder.define(DATA_ANGRY, false);
    }

    public MedusaVariant getVariant() {
        return MedusaVariant.byId(this.entityData.get(DATA_VARIANT));
    }

    public void setVariant(MedusaVariant variant) {
        this.entityData.set(DATA_VARIANT, variant.getId());
    }

    /** While angry (angry face visible), petrifies every player that looks her in the eyes. */
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.entityData.set(DATA_ANGRY, this.getTarget() != null);
        if (!this.isAngry() || this.tickCount % GAZE_CHECK_INTERVAL_TICKS != 0) {
            return;
        }
        List<Player> players = this.level().getEntitiesOfClass(Player.class,
                this.getBoundingBox().inflate(GAZE_RANGE), EntitySelector.NO_CREATIVE_OR_SPECTATOR);
        for (Player player : players) {
            if (this.canPetrify(player) && isLookedAtBy(player)) {
                petrify(player);
            }
        }
    }

    /** Enderman-style gaze check: the player's view vector must point at this entity's eyes. */
    private boolean isLookedAtBy(Player player) {
        Vec3 view = player.getViewVector(1.0F).normalize();
        Vec3 toEyes = new Vec3(this.getX() - player.getX(),
                this.getEyeY() - player.getEyeY(),
                this.getZ() - player.getZ());
        double distance = toEyes.length();
        double alignment = view.dot(toEyes.normalize());
        return alignment > 1.0D - GAZE_TOLERANCE / distance && player.hasLineOfSight(this);
    }

    private void petrify(Player player) {
        player.addEffect(new MobEffectInstance(ModMobEffects.PETRIFIED, PETRIFY_DURATION_TICKS, 0), this);
        // Interrupt whatever the victim was doing when the effect lands.
        player.stopUsingItem();
        player.closeContainer();
        // Broadcast from the server so the victim hears it too.
        for (int layer = 0; layer < PETRIFY_SOUND_LAYERS; layer++) {
            this.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BASALT_BREAK, SoundSource.HOSTILE, PETRIFY_SOUND_VOLUME, PETRIFY_SOUND_PITCH);
        }
    }

    /** True while she has a target; drives the angry face and the gaze attack. */
    public boolean isAngry() {
        return this.entityData.get(DATA_ANGRY);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.MEDUSA_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.MEDUSA_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MEDUSA_DEATH.get();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt(TAG_VARIANT, this.getVariant().getId());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains(TAG_VARIANT, Tag.TAG_INT)) {
            this.entityData.set(DATA_VARIANT, tag.getInt(TAG_VARIANT));
        }
    }

    /** Placeholder: even odds between the three variants until the wiki/you define biomes. */
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        MedusaVariant[] variants = MedusaVariant.values();
        this.setVariant(variants[this.random.nextInt(variants.length)]);
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    /** She never targets a player riding a Pegasus or Dark Pegasus; this also drops an existing target. */
    @Override
    public boolean canAttack(LivingEntity target) {
        return !this.isProtected(target) && super.canAttack(target);
    }

    /** Burns in daylight under open sky, same rule as the Zombie. */
    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide && this.isAlive() && this.isSunBurnTick()) {
            this.igniteForSeconds(SUN_BURN_SECONDS);
        }
    }

    /** 0-2 reptile hide, scaling with Looting (same roll as the Crocodile). */
    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        int lootingLevel = MoCLootUtil.getLootingLevel(level, damageSource);
        MoCLootUtil.dropItems(this, ModItems.REPTILE_HIDE.get(),
                MoCLootUtil.rollWithLootingBonus(this.random, 3, lootingLevel));
    }

    private boolean canPetrify(Player player) {
        return !player.hasEffect(ModMobEffects.PETRIFIED)
                && !PetrifiedImmunity.isImmune(player)
                && !this.isProtected(player);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean wasHurt = super.hurt(source, amount);
        if (wasHurt && source.getEntity() instanceof Player attacker) {
            this.provokers.add(attacker.getUUID());
        }
        return wasHurt;
    }

    /** A rider on a Pegasus is safe from her, unless that player has hurt her. */
    private boolean isProtected(LivingEntity target) {
        return MedusaSafeMounts.isRidingSafeMount(target) && !this.provokers.contains(target.getUUID());
    }

}