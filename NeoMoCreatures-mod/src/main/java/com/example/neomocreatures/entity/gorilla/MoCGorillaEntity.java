package com.example.neomocreatures.entity.gorilla;

import java.util.UUID;

import javax.annotation.Nullable;

import com.example.neomocreatures.entity.AgeGrowthScaler;
import com.example.neomocreatures.entity.AscendingMount;
import com.example.neomocreatures.entity.EquippedPet;
import com.example.neomocreatures.entity.GrowthScaled;
import com.example.neomocreatures.entity.StorablePet;
import com.example.neomocreatures.entity.ai.DefendYoungGoal;
import com.example.neomocreatures.entity.ai.OwnerDefense;
import com.example.neomocreatures.entity.ai.YoungDefender;
import com.example.neomocreatures.entity.ai.YoungDefense;
import com.example.neomocreatures.init.ModEntities;
import com.example.neomocreatures.init.ModItems;
import com.example.neomocreatures.init.ModSounds;
import com.example.neomocreatures.init.ModTags;
import com.example.neomocreatures.util.MoCInventoryUtil;
import com.example.neomocreatures.util.MoCLootUtil;
import com.example.neomocreatures.util.MountInteractionUtil;
import com.example.neomocreatures.util.NamingHelper;
import com.example.neomocreatures.util.PetInteractionUtil;
import com.example.neomocreatures.util.PetStorageTags;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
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
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class MoCGorillaEntity extends TamableAnimal
        implements GorillaAppearance, YoungDefender, GrowthScaled, StorablePet, AscendingMount, EquippedPet {

    private static final float FEMALE_SCALE = 0.85F;
    private static final float BIRTH_SCALE = 0.425F;
    private static final int GROWTH_TICKS = 24000;
    private static final byte GROUND_SLAM_EVENT = 100;

    public static final String AMULET_KEY = "Gorilla";

    private static final EntityDataAccessor<Boolean> FEMALE =
            SynchedEntityData.defineId(MoCGorillaEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> VARIANT =
            SynchedEntityData.defineId(MoCGorillaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> JUMP_HELD =
            SynchedEntityData.defineId(MoCGorillaEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> UPRIGHT =
            SynchedEntityData.defineId(MoCGorillaEntity.class, EntityDataSerializers.BOOLEAN);

    private final GorillaGroundSlam groundSlam = new GorillaGroundSlam();
    private final GorillaTaming taming = new GorillaTaming();
    private final GorillaBipedalWalk bipedalWalk = new GorillaBipedalWalk();
    private DefendYoungGoal defendYoungGoal;

    private final AgeGrowthScaler growth =
            new AgeGrowthScaler(GROWTH_TICKS, BIRTH_SCALE, 1.0F);
    private boolean punchingLeft;

    public MoCGorillaEntity(EntityType<? extends MoCGorillaEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2D, true));
        this.goalSelector.addGoal(2, new GroundSlamWarningGoal(this));
        this.goalSelector.addGoal(4, new GorillaFollowAdultGoal(this, 1.1D));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.defendYoungGoal = new DefendYoungGoal(this);
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(1, this.defendYoungGoal);
        this.targetSelector.addGoal(2, new TerritorialTargetGoal(this));
        OwnerDefense.addGoals(this.targetSelector, this);
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        return OwnerDefense.wantsToAttack(target, owner);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FEMALE, false);
        builder.define(VARIANT, GorillaVariant.SILVERBACK.ordinal());
        builder.define(JUMP_HELD, false);
        builder.define(UPRIGHT, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (VARIANT.equals(key) && !level().isClientSide) {
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(getVariant().maxHealth());
            getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(getVariant().attackDamage());
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData spawnData) {
        setFemale(this.random.nextBoolean());
        this.entityData.set(VARIANT, GorillaVariant.forLocation(level, blockPosition()).ordinal());
        setHealth(getMaxHealth());
        if (spawnData == null) {
            spawnData = new AgeableMob.AgeableMobGroupData(getVariant().babyChance());
        }
        return super.finalizeSpawn(level, difficulty, spawnType, spawnData);
    }

    @Override
    public void aiStep() {
        updateSwingTime();
        super.aiStep();
        updateGrowthScale();
        updateBipedalWalk();
        if (this.groundSlam.tick() && level() instanceof ServerLevel serverLevel) {
            GroundImpactEffect.spawn(serverLevel, this);
        }
    }

    private void updateBipedalWalk() {
        if (level().isClientSide) {
            this.bipedalWalk.tickClient(this.entityData.get(UPRIGHT), isVehicle());
            return;
        }
        boolean allowed = !isVehicle() && !isInSittingPose() && !isInWater()
                && !isSlamming() && getTarget() == null;
        this.entityData.set(UPRIGHT,
                this.bipedalWalk.tickServer(allowed, !getNavigation().isDone(), this.random));
    }

    @Override
    public float getBipedalProgress(float partialTick) {
        return isVehicle() ? 0.0F : this.bipedalWalk.progress(partialTick);
    }

    /** Males of both variants and female yetis warn and attack intruders. */
    boolean guardsTerritory() {
        return !isFemale() || getVariant() == GorillaVariant.ALBINO;
    }

    void startGroundSlam() {
        this.groundSlam.start();
        level().broadcastEntityEvent(this, GROUND_SLAM_EVENT);
        playSound(ModSounds.GORILLA_ROAR.get(), getSoundVolume(), getVoicePitch());
    }

    boolean isSlamming() {
        return this.groundSlam.isActive();
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == GROUND_SLAM_EVENT) {
            this.groundSlam.start();
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public float getGroundSlamProgress(float partialTick) {
        return this.groundSlam.progress(partialTick);
    }

    @Override
    public boolean isFemale() {
        return this.entityData.get(FEMALE);
    }

    private void setFemale(boolean female) {
        this.entityData.set(FEMALE, female);
    }

    public GorillaVariant getVariant() {
        return GorillaVariant.byOrdinal(this.entityData.get(VARIANT));
    }

    @Override
    public boolean canFreeze() {
        return getVariant() != GorillaVariant.ALBINO && super.canFreeze();
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vec3 motionMultiplier) {
        if (getVariant() == GorillaVariant.ALBINO && state.is(Blocks.POWDER_SNOW)) {
            return;
        }
        super.makeStuckInBlock(state, motionMultiplier);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.GORILLA_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.GORILLA_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.GORILLA_DEATH.get();
    }

    /** Babies look like females until they grow up. */
    public boolean hasFemaleLook() {
        return isFemale() || isBaby();
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        super.setTarget(isBaby() ? null : target);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && isBaby() && !level().isClientSide && source.getEntity() instanceof LivingEntity attacker) {
            YoungDefense.alertAdults(this, attacker);
        }
        return hurt;
    }

    @Override
    public void defendYoung(LivingEntity attacker) {
        this.defendYoungGoal.alert(attacker);
    }

    @Override
    public void updateGrowthScale() {
        float adultScale = isFemale() ? FEMALE_SCALE : 1.0F;
        this.growth.tick(this, GROWTH_TICKS, BIRTH_SCALE / adultScale, adultScale);
    }

    /** SCALE alone drives the size, so the vanilla half-size babies are disabled. */
    @Override
    public float getAgeScale() {
        return 1.0F;
    }

    @Override
    public boolean punchesWithLeftArm() {
        return this.punchingLeft;
    }

    @Override
    public void swing(InteractionHand hand, boolean updateSelf) {
        this.punchingLeft = !this.punchingLeft;
        super.swing(hand, updateSelf);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult shared =
                PetInteractionUtil.tryOwnerBookOrAmulet(this, player, hand, this::buildAmuletTag);
        if (shared != InteractionResult.PASS) {
            return shared;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (tryToggleSitWithWhip(player, stack)) {
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        InteractionResult armor = GorillaArmor.tryInteract(this, player, stack);
        if (armor != null) {
            return armor;
        }
        int foodPoints = GorillaTaming.pointsFor(stack);
        boolean canHeal = isTame() && getHealth() < getMaxHealth();
        boolean canTame = !isTame() && isBaby();

        if (foodPoints > 0 && (canHeal || canTame)) {
            if (!level().isClientSide) {
                eat(player, stack, foodPoints);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }

        if (GorillaRiding.canMount(this, player)) {
            InteractionResult itemResult = stack.interactLivingEntity(player, this, hand);
            if (itemResult.consumesAction()) {
                return itemResult;
            }
            if (!level().isClientSide) {
                getNavigation().stop();
                player.startRiding(this);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }

        return super.mobInteract(player, hand);
    }

    /** The owner's whip toggles sitting on a tamed gorilla. */
    private boolean tryToggleSitWithWhip(Player player, ItemStack stack) {
        if (!isTame() || !isOwnedBy(player) || !stack.is(ModTags.WHIPS)) {
            return false;
        }
        if (!level().isClientSide) {
            setOrderedToSit(!isOrderedToSit());
            setTarget(null);
            getNavigation().stop();
            PetInteractionUtil.useWhip(this, player, stack);
        }
        return true;
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        if (GorillaRiding.canCarryRider(this) && getFirstPassenger() instanceof Player player) {
            return player;
        }
        return super.getControllingPassenger();
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        return GorillaRiding.input(player);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        return (float) getAttributeValue(Attributes.MOVEMENT_SPEED);
    }

    @Override
    protected void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        MountInteractionUtil.alignWithRider(this, player, MountInteractionUtil.PITCH_HALF);
        if (isControlledByLocalInstance() && this.entityData.get(JUMP_HELD)) {
            GorillaRiding.jump(this);
        }
    }

    @Override
    public void setAscendHeld(boolean held) {
        this.entityData.set(JUMP_HELD, held);
    }

    /** Prevents a stale jump input after the rider dismounts. */
    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!isVehicle()) {
            setAscendHeld(false);
        }
    }

    @Override
    public void dropAllEquipment() {
        GorillaArmor.drop(this);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);

        int lootingLevel = MoCLootUtil.getLootingLevel(level, damageSource);
        Item pelt = getVariant() == GorillaVariant.ALBINO ? ModItems.FUR.get() : ModItems.HIDE.get();
        MoCLootUtil.dropItems(this, pelt, MoCLootUtil.rollWithFlatLooting(this.random, 3, lootingLevel, 5));
    }

    /** Heals a tamed gorilla, or advances the taming of a wild baby. */
    private void eat(Player player, ItemStack stack, int foodPoints) {
        float healing = GorillaTaming.healingFor(stack);
        playSound(ModSounds.HORSE_EATING.get(), 1.0F, getVoicePitch());
        MoCInventoryUtil.shrinkUnlessCreative(player, stack);

        if (isTame()) {
            heal(healing);
        } else if (this.taming.feed(foodPoints)) {
            completeTaming(player);
        }
    }

    private void completeTaming(Player player) {
        tame(player);
        this.taming.reset();
        getNavigation().stop();
        setTarget(null);
        setHealth(getMaxHealth());
        NamingHelper.promptRename(this, player.getUUID());
    }

    /** Snapshot used to restore this gorilla from a filled Pet Amulet. */
    private CompoundTag buildAmuletTag(UUID owner) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean(AMULET_KEY, true);
        tag.putBoolean("Female", isFemale());
        tag.putInt("Variant", getVariant().ordinal());
        PetStorageTags.writeCommon(tag, this, owner);
        return tag;
    }

    @Override
    public void restoreFromStorage(CompoundTag tag) {
        setFemale(tag.getBoolean("Female"));
        this.entityData.set(VARIANT, tag.getInt("Variant"));
        PetStorageTags.restoreCommon(tag, this);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        MoCGorillaEntity baby = ModEntities.MOC_GORILLA.get().create(level);
        if (baby != null) {
            baby.setFemale(this.random.nextBoolean());
            baby.entityData.set(VARIANT, this.entityData.get(VARIANT));
            baby.setHealth(baby.getMaxHealth());
        }
        return baby;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Female", isFemale());
        tag.putInt("Variant", getVariant().ordinal());
        this.taming.save(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setFemale(tag.getBoolean("Female"));
        this.entityData.set(VARIANT, tag.getInt("Variant"));
        this.taming.load(tag);
    }
}