package com.example.neomocreatures.entity.meerkat;

import java.util.Comparator;
import java.util.Optional;
import java.util.UUID;

import javax.annotation.Nullable;

import com.example.neomocreatures.entity.AgeGrowthScaler;
import com.example.neomocreatures.entity.CarriedPet;
import com.example.neomocreatures.entity.StorablePet;
import com.example.neomocreatures.entity.ai.ConditionalMeleeAttackGoal;
import com.example.neomocreatures.entity.ai.ConditionalTargetGoal;
import com.example.neomocreatures.entity.ai.HuntingRules;
import com.example.neomocreatures.init.ModEntities;
import com.example.neomocreatures.init.ModItems;
import com.example.neomocreatures.init.ModSounds;
import com.example.neomocreatures.init.ModTags;
import com.example.neomocreatures.util.MoCInventoryUtil;
import com.example.neomocreatures.util.MoCLootUtil;
import com.example.neomocreatures.util.NamingHelper;
import com.example.neomocreatures.util.PetCarryUtil;
import com.example.neomocreatures.util.PetInteractionUtil;
import com.example.neomocreatures.util.PetStorageTags;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class MoCMeerkatEntity extends TamableAnimal implements MeerkatPose, CarriedPet, StorablePet {

    private static final int GROWTH_TICKS = 24000;
    private static final float BABY_SCALE = 0.4F;
    private static final float ADULT_SCALE = 0.7F;
    private static final int CALM_TICKS = 600;
    private static final int AMBIENT_SOUND_INTERVAL = 400;
    private static final float BABY_SPAWN_CHANCE = 0.25F;

    private static final EntityDataAccessor<Integer> BURROW_STATE =
            SynchedEntityData.defineId(MoCMeerkatEntity.class, EntityDataSerializers.INT);

    private int calmTicks;
    private int huntedTicks;
    private int predatorIgnoreTicks;

    private static final int INTEREST_CHECK_PERIOD = 20;
    private static final int INTEREST_TICKS = 400;
    private static final int IGNORE_TICKS = 1200;
    private static final double PREDATOR_RADIUS = 10.0D;
    private boolean burrowRequested;

    private static final String AMULET_KEY = "Meerkat";
    private static final double SHOULDER_HEIGHT_OFFSET = -0.25D;
    private static final double SHOULDER_SIDE_OFFSET = 0.35D;
    private static final double RIDING_HEIGHT_OFFSET = -0.25D;
    private static final double RIDING_FORWARD_OFFSET = 0.1D;
    private static final int HUNT_INTERVAL = 10;

    private static final EntityDataAccessor<Optional<UUID>> HELD_BY =
            SynchedEntityData.defineId(MoCMeerkatEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    private static final EntityDataAccessor<Boolean> STANDING =
            SynchedEntityData.defineId(MoCMeerkatEntity.class, EntityDataSerializers.BOOLEAN);

    private final AgeGrowthScaler growth =
            new AgeGrowthScaler(GROWTH_TICKS, BABY_SCALE / ADULT_SCALE, ADULT_SCALE);

    public MoCMeerkatEntity(EntityType<? extends MoCMeerkatEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FOLLOW_RANGE, 16.0D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STANDING, false);
        builder.define(BURROW_STATE, MeerkatBurrowState.NONE.ordinal());
        builder.define(HELD_BY, Optional.empty());
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.5D));
        this.goalSelector.addGoal(2, new MeerkatBurrowGoal(this));
        this.goalSelector.addGoal(3, new MeerkatFleeGoal(this));
        this.goalSelector.addGoal(4, new MeerkatSeekFoodGoal(this));
        this.goalSelector.addGoal(4, new ConditionalMeleeAttackGoal(this, 1.2D, false, this::canHunt));
        this.targetSelector.addGoal(1, new ConditionalTargetGoal<>(this, LivingEntity.class, HUNT_INTERVAL,
                true, false, target -> HuntingRules.isPrey(ModTags.MEERKAT_PREY, target), this::canHunt));
        this.goalSelector.addGoal(5, new MeerkatFollowParentGoal(this));
        this.goalSelector.addGoal(5, new MeerkatHerdGoal(this));
        this.goalSelector.addGoal(6, new MeerkatSentinelGoal(this));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.growth.tick(this);
        this.tickHeld();
        this.tickPredatorInterest();
        if (!this.level().isClientSide && this.calmTicks > 0) {
            this.calmTicks--;
        }
    }

    /** Growth is fully handled by the SCALE attribute. */
    @Override
    public float getAgeScale() {
        return 1.0F;
    }

    @Override
    public boolean isStanding() {
        return this.entityData.get(STANDING);
    }

    void setStanding(boolean standing) {
        this.entityData.set(STANDING, standing);
    }

    private boolean canHunt() {
        return !this.isTame() && !this.isBaby() && this.getBurrowState() == MeerkatBurrowState.NONE;
    }

    @Override
    public boolean isHeld() {
        return this.entityData.get(HELD_BY).isPresent();
    }

    @Nullable
    @Override
    public Player getHolder() {
        return this.entityData.get(HELD_BY).map(uuid -> this.level().getPlayerByUUID(uuid)).orElse(null);
    }

    @Override
    public double getHeldHeightOffset() {
        return SHOULDER_HEIGHT_OFFSET;
    }

    /** The shoulder is beside the eyes, so the position also follows the holder's body yaw. */
    @Nullable
    @Override
    public Vec3 getHeldRenderPosition(float partialTick) {
        Player holder = this.isHeld() ? this.getHolder() : null;
        if (holder == null) {
            return null;
        }
        boolean riding = holder.isPassenger();
        double height = riding ? RIDING_HEIGHT_OFFSET : this.getHeldHeightOffset();
        double forward = riding ? RIDING_FORWARD_OFFSET : 0.0D;
        float yaw = torsoYaw(holder, partialTick) * Mth.DEG_TO_RAD;
        float sin = Mth.sin(yaw);
        float cos = Mth.cos(yaw);
        return holder.getEyePosition(partialTick).add(
                -cos * SHOULDER_SIDE_OFFSET - sin * forward,
                height,
                -sin * SHOULDER_SIDE_OFFSET + cos * forward);
    }

    /** Mirrors how the player renderer turns the torso of a rider on a living mount. */
    private static float torsoYaw(Player holder, float partialTick) {
        if (!(holder.getVehicle() instanceof LivingEntity mount)) {
            return Mth.rotLerp(partialTick, holder.yBodyRotO, holder.yBodyRot);
        }
        float headYaw = Mth.rotLerp(partialTick, holder.yHeadRotO, holder.yHeadRot);
        float mountYaw = Mth.rotLerp(partialTick, mount.yBodyRotO, mount.yBodyRot);
        float turn = Mth.clamp(Mth.wrapDegrees(headYaw - mountYaw), -85.0F, 85.0F);
        float torso = headYaw - turn;
        return Math.abs(turn) > 50.0F ? torso + turn * 0.2F : torso;
    }

    @Override
    public void resumeHeldBy(Player player) {
        this.entityData.set(HELD_BY, Optional.of(player.getUUID()));
        this.setBurrowState(MeerkatBurrowState.NONE);
        this.setStanding(true);
        this.setCarriedPhysics(true);
    }

    private void stopHolding() {
        this.entityData.set(HELD_BY, Optional.empty());
        this.setStanding(false);
        this.setCarriedPhysics(false);
    }

    private void setCarriedPhysics(boolean carried) {
        this.setNoAi(carried);
        this.setNoGravity(carried);
        this.noPhysics = carried;
        this.setDeltaMovement(Vec3.ZERO);
    }

    private void tickHeld() {
        if (!this.isHeld()) {
            return;
        }
        Player holder = this.getHolder();
        if (holder == null || holder.isRemoved() || holder.isShiftKeyDown()) {
            if (!this.level().isClientSide) {
                this.stopHolding();
            }
            return;
        }
        Vec3 shoulder = this.getHeldRenderPosition(1.0F);
        this.moveTo(shoulder.x, shoulder.y, shoulder.z, holder.getYRot(), 0.0F);
        this.xo = shoulder.x;
        this.yo = shoulder.y;
        this.zo = shoulder.z;
        PetCarryUtil.mirrorHolderRotation(this, holder);
        this.setDeltaMovement(Vec3.ZERO);
    }

    @Override
    protected float tickHeadTurn(float yRot, float animStep) {
        return this.isHeld() ? 0.0F : super.tickHeadTurn(yRot, animStep);
    }

    /** The carried state is not saved, so its physics flags must not survive a reload. */
    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setNoAi(false);
        this.setNoGravity(false);
    }

    private CompoundTag buildAmuletTag(UUID owner) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean(AMULET_KEY, true);
        PetStorageTags.writeCommon(tag, this, owner);
        return tag;
    }

    @Override
    public void restoreFromStorage(CompoundTag tag) {
        PetStorageTags.restoreCommon(tag, this);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        int lootingLevel = MoCLootUtil.getLootingLevel(level, damageSource);
        MoCLootUtil.dropItems(this, ModItems.FUR.get(), MoCLootUtil.rollWithLootingBonus(this.random, 2, lootingLevel));
    }

    @Nullable
    private LivingEntity findPredator(double radius) {
        return this.level()
                .getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(radius),
                        MoCMeerkatEntity::isPredator)
                .stream()
                .min(Comparator.comparingDouble(this::distanceToSqr))
                .orElse(null);
    }

    boolean isStillThreat(LivingEntity threat) {
        return threat instanceof Player ? this.isShy() : this.predatorIgnoreTicks == 0;
    }

    /** After a long chase predators give up, so the meerkat can come out again. */
    private void tickPredatorInterest() {
        if (this.level().isClientSide) {
            return;
        }
        if (this.predatorIgnoreTicks > 0) {
            this.predatorIgnoreTicks--;
        } else if (this.tickCount % INTEREST_CHECK_PERIOD == 0) {
            this.huntedTicks = this.findPredator(PREDATOR_RADIUS) != null
                    ? this.huntedTicks + INTEREST_CHECK_PERIOD : 0;
            if (this.huntedTicks >= INTEREST_TICKS) {
                this.predatorIgnoreTicks = IGNORE_TICKS;
                this.huntedTicks = 0;
            }
        }
    }

    /** Buried meerkats, and those predators gave up on, are dropped as targets. */
    @Override
    public boolean canBeSeenAsEnemy() {
        return this.predatorIgnoreTicks == 0 && this.getBurrowState() == MeerkatBurrowState.NONE
                && super.canBeSeenAsEnemy();
    }

    public static boolean isTamingFood(ItemStack stack) {
        return stack.is(ModTags.MEERKAT_FOOD);
    }

    boolean isCalm() {
        return this.calmTicks > 0;
    }

    /** Only wild meerkats that have not just eaten are afraid of players. */
    boolean isShy() {
        return !this.isTame() && !this.isCalm();
    }

    void calmDown() {
        this.calmTicks = CALM_TICKS;
    }

    /** Nearest predator, or nearest player while the meerkat is shy. */
    @Nullable
    LivingEntity findThreat(double radius) {
        Player player = this.isShy() ? this.level().getNearestPlayer(this.getX(), this.getY(), this.getZ(), radius,
                EntitySelector.NO_CREATIVE_OR_SPECTATOR) : null;
        LivingEntity predator = this.predatorIgnoreTicks > 0 ? null : this.findPredator(radius);
        if (predator == null) {
            return player;
        }
        return player != null && this.distanceToSqr(player) < this.distanceToSqr(predator) ? player : predator;
    }

    /** Tamed predators and cubs never hunt, so they are not feared. */
    private static boolean isPredator(LivingEntity entity) {
        return entity.getType().is(ModTags.MEERKAT_PREDATORS)
                && entity.isAlive()
                && !entity.isBaby()
                && !(entity instanceof TamableAnimal tamable && tamable.isTame());
    }

    boolean canBurrowHere() {
        BlockState ground = this.level().getBlockState(BlockPos.containing(this.getX(), this.getY() - 0.5D, this.getZ()));
        return this.onGround() && (ground.is(BlockTags.SAND) || ground.is(BlockTags.DIRT));
    }

    /** Kicks up particles of the block the meerkat is digging into. */
    void spawnBurrowParticles() {
        if (this.level() instanceof ServerLevel serverLevel) {
            BlockState ground = serverLevel.getBlockState(
                    BlockPos.containing(this.getX(), this.getY() - 0.5D, this.getZ()));
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground),
                    this.getX(), this.getY() + 0.1D, this.getZ(), 8, 0.2D, 0.1D, 0.2D, 0.0D);
        }
    }

    void requestBurrow() {
        this.burrowRequested = true;
    }

    boolean consumeBurrowRequest() {
        boolean requested = this.burrowRequested;
        this.burrowRequested = false;
        return requested;
    }

    public MeerkatBurrowState getBurrowState() {
        return MeerkatBurrowState.values()[this.entityData.get(BURROW_STATE)];
    }

    void setBurrowState(MeerkatBurrowState state) {
        this.entityData.set(BURROW_STATE, state.ordinal());
        this.setInvisible(state == MeerkatBurrowState.HIDDEN);
        this.setStanding(state == MeerkatBurrowState.PEEKING);
    }

    private boolean isHidden() {
        return this.getBurrowState() == MeerkatBurrowState.HIDDEN;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult shared = PetInteractionUtil.tryOwnerBookOrAmulet(this, player, hand, this::buildAmuletTag);
        if (shared != InteractionResult.PASS) {
            return shared;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (this.isTame() && isTamingFood(stack) && this.getHealth() < this.getMaxHealth()) {
            if (!this.level().isClientSide) {
                this.playSound(SoundEvents.FOX_EAT, 1.0F, 1.2F);
                this.heal(this.getMaxHealth());
                MoCInventoryUtil.shrinkUnlessCreative(player, stack);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        // Main hand only: the off-hand packet of the taming click must not pick the meerkat up
        if (hand == InteractionHand.MAIN_HAND) {
            if (!this.isTame() && this.isCalm() && stack.isEmpty()) {
                if (!this.level().isClientSide) {
                    this.tame(player);
                    NamingHelper.promptRename(this, player.getUUID());
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
            if (this.isTame() && this.isOwnedBy(player) && !this.isHeld() && !stack.is(ModTags.MEERKAT_NO_PICKUP)
                    && !PetCarryUtil.isAlreadyCarryingAPet(player)) {
                if (!this.level().isClientSide) {
                    this.resumeHeldBy(player);
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isHidden() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt) {
            this.calmTicks = 0;
        }
        return hurt;
    }

    @Override
    public boolean isPushable() {
        return !this.isHidden() && !this.isHeld() && super.isPushable();
    }

    @Override
    protected void doPush(Entity entity) {
        if (!this.isHeld()) {
            super.doPush(entity);
        }
    }

    @Override
    public boolean isPickable() {
        return !this.isHidden() && super.isPickable();
    }

    @Override
    public boolean isSilent() {
        return this.isHidden() || super.isSilent();
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
        SpawnGroupData data = groupData != null ? groupData
                : new AgeableMob.AgeableMobGroupData(BABY_SPAWN_CHANCE);
        return super.finalizeSpawn(level, difficulty, spawnType, data);
    }

    @Override
    public int getAmbientSoundInterval() {
        return AMBIENT_SOUND_INTERVAL;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.MEERKAT_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.MEERKAT_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MEERKAT_DEATH.get();
    }

    /** Taming and breeding food arrive in a later step. */
    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return ModEntities.MOC_MEERKAT.get().create(level);
    }
}