package com.example.neomocreatures.entity.minotaur;

import javax.annotation.Nullable;

import com.example.neomocreatures.entity.minotaur.ai.MinotaurChargeGoal;
import com.example.neomocreatures.entity.minotaur.ai.MinotaurSwipeGoal;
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
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

/**
 * Minotaur: planned in the original Mo' Creatures but never released, so there is no original code
 * to port. Hostile like a zombie. Attack 1: an arm swipe (arms go from hanging down to straight
 * forward) that launches the target upwards. Attack 2 (charge) comes in a later step.
 */
public class MoCMinotaurEntity extends Monster {

    /** Same as the transformed Werewolf. */
    private static final float MAX_HEALTH = 40.0F;
    private static final double MOVEMENT_SPEED = 0.30D;
    private static final double ATTACK_DAMAGE = 6.5D;
    private static final double FOLLOW_RANGE = 24.0D;
    private static final double KNOCKBACK_RESISTANCE = 0.4D;
    private static final double WANDER_SPEED = 1.0D;
    private static final float LOOK_DISTANCE = 8.0F;

    private static final double CHASE_SPEED = 1.0D;

    // ---- Arm swipe ----
    /** Total length of the swipe animation, in ticks. */
    public static final int SWIPE_DURATION_TICKS = 16;
    /** Tick at which the arms are fully forward and the hit lands. */
    public static final int SWIPE_STRIKE_TICK = 10;
    /** Vertical speed given to the target (a normal jump is about 0.42). */
    private static final double SWIPE_LAUNCH_SPEED = 0.9D;

    /** Experience dropped on death (a regular Monster gives 5). */
    private static final int EXPERIENCE_REWARD = 10;

    /** Ticks the all-fours pose takes to fully lower or raise. */
    private static final float CHARGE_POSE_TICKS = 12.0F;

    /** Minimum gap between idle sounds while it has a target (the default is 80 ticks). */
    private static final int COMBAT_AMBIENT_SOUND_INTERVAL = 320;
    private static final float SUN_BURN_SECONDS = 8.0F;

    /** Leather: 1-3, raw beef: 2-4; each Looting level adds a random 0..level bonus. */
    private static final int LEATHER_MIN = 1;
    private static final int LEATHER_RANGE = 3;
    private static final int BEEF_MIN = 2;
    private static final int BEEF_RANGE = 3;

    private static final String TAG_VARIANT = "MinotaurVariant";

    private static final EntityDataAccessor<Integer> DATA_VARIANT =
            SynchedEntityData.defineId(MoCMinotaurEntity.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Boolean> DATA_SWIPING =
            SynchedEntityData.defineId(MoCMinotaurEntity.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<Boolean> DATA_CHARGE_POSE =
            SynchedEntityData.defineId(MoCMinotaurEntity.class, EntityDataSerializers.BOOLEAN);

    private int swipeTicks;
    private float chargePose;
    private float chargePoseO;

    public MoCMinotaurEntity(EntityType<? extends MoCMinotaurEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, MAX_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED)
                .add(Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, FOLLOW_RANGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_RESISTANCE);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MinotaurChargeGoal(this));
        this.goalSelector.addGoal(2, new MinotaurSwipeGoal(this, CHASE_SPEED));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, WANDER_SPEED));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, LOOK_DISTANCE));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, MinotaurVariant.BROWN.getId());
        builder.define(DATA_SWIPING, false);
        builder.define(DATA_CHARGE_POSE, false);
    }

    public MinotaurVariant getVariant() {
        return MinotaurVariant.byId(this.entityData.get(DATA_VARIANT));
    }

    public void setVariant(MinotaurVariant variant) {
        this.entityData.set(DATA_VARIANT, variant.getId());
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

    /** Placeholder roll: even odds between the three coats until the spawn rules are defined. */
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        MinotaurVariant[] variants = MinotaurVariant.values();
        this.setVariant(variants[this.random.nextInt(variants.length)]);
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    // ---------------------------------------------------------------------
    // Arm swipe attack
    // ---------------------------------------------------------------------

    public boolean isSwiping() {
        return this.entityData.get(DATA_SWIPING);
    }

    /** Server side: begins the swipe. The synched flag also starts the animation on clients. */
    public void startSwipe() {
        this.swipeTicks = 0;
        this.entityData.set(DATA_SWIPING, true);
    }

    /** Animation progress from 0.0 (rest) to 1.0 (end of the swipe). */
    public float getSwipeProgress(float partialTick) {
        if (!this.isSwiping()) {
            return 0.0F;
        }
        return Mth.clamp((this.swipeTicks + partialTick) / SWIPE_DURATION_TICKS, 0.0F, 1.0F);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_SWIPING.equals(key) && this.isSwiping()) {
            this.swipeTicks = 0;
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.tickChargePose();
        if (this.isSwiping()) {
            this.tickSwipe();
        }
    }

    /** Burns in daylight under open sky, same rule as the Zombie. */
    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide && this.isAlive() && this.isSunBurnTick()) {
            this.igniteForSeconds(SUN_BURN_SECONDS);
        }
    }

    private void tickSwipe() {
        boolean serverSide = !this.level().isClientSide;
        if (serverSide && this.swipeTicks == SWIPE_STRIKE_TICK) {
            this.strikeSwipeTarget();
        }
        this.swipeTicks++;
        if (serverSide && this.swipeTicks >= SWIPE_DURATION_TICKS) {
            this.entityData.set(DATA_SWIPING, false);
        }
    }

    /** Hits only if the target is still alive and in reach when the arms land. */
    private void strikeSwipeTarget() {
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || !this.isWithinMeleeAttackRange(target)) {
            return;
        }
        if (this.doHurtTarget(target)) {
            this.launchUpwards(target);
        }
    }

    private void launchUpwards(Entity target) {
        Vec3 motion = target.getDeltaMovement();
        target.setDeltaMovement(motion.x, SWIPE_LAUNCH_SPEED, motion.z);
        // Forces the new velocity to be sent to the client (needed for players)
        target.hurtMarked = true;
    }

    // ---------------------------------------------------------------------
    // Charge pose (all fours, head down)
    // ---------------------------------------------------------------------

    /** Server side: turned on by the charge goal while it winds up and charges. */
    public void setChargePose(boolean active) {
        this.entityData.set(DATA_CHARGE_POSE, active);
    }

    /** Smoothed 0..1 amount of the all-fours pose, read by the model. */
    public float getChargePoseAmount(float partialTick) {
        return Mth.lerp(partialTick, this.chargePoseO, this.chargePose);
    }

    private void tickChargePose() {
        this.chargePoseO = this.chargePose;
        float step = this.entityData.get(DATA_CHARGE_POSE) ? 1.0F : -1.0F;
        this.chargePose = Mth.clamp(this.chargePose + step / CHARGE_POSE_TICKS, 0.0F, 1.0F);
    }

    // ---------------------------------------------------------------------
    // Sounds
    // ---------------------------------------------------------------------

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.COW_AMBIENT;
    }

    /** Idle sounds become much rarer while the Minotaur is hunting a target. */
    @Override
    public int getAmbientSoundInterval() {
        return this.getTarget() != null ? COMBAT_AMBIENT_SOUND_INTERVAL : super.getAmbientSoundInterval();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.COW_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MINOTAUR_DEATH.get();
    }

    // ---------------------------------------------------------------------
    // Drops and experience
    // ---------------------------------------------------------------------

    @Override
    protected int getBaseExperienceReward() {
        return EXPERIENCE_REWARD;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        int lootingLevel = MoCLootUtil.getLootingLevel(level, damageSource);
        MoCLootUtil.dropItems(this, Items.LEATHER,
                LEATHER_MIN + MoCLootUtil.rollWithLootingBonus(this.random, LEATHER_RANGE, lootingLevel));
        MoCLootUtil.dropItems(this, Items.BEEF,
                BEEF_MIN + MoCLootUtil.rollWithLootingBonus(this.random, BEEF_RANGE, lootingLevel));
    }

}