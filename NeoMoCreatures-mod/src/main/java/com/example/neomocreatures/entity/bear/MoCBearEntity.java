package com.example.neomocreatures.entity.bear;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

import javax.annotation.Nullable;

import com.example.neomocreatures.entity.AgeGrowthScaler;
import com.example.neomocreatures.entity.EquippedPet;
import com.example.neomocreatures.entity.GrowthScaled;
import com.example.neomocreatures.entity.SaddledMount;
import com.example.neomocreatures.entity.StorablePet;
import com.example.neomocreatures.entity.VariantGroupData;
import com.example.neomocreatures.entity.ai.ConditionalPanicGoal;
import com.example.neomocreatures.entity.ai.HuntingRules;
import com.example.neomocreatures.entity.ai.OwnerDefense;
import com.example.neomocreatures.init.ModEntities;
import com.example.neomocreatures.init.ModItems;
import com.example.neomocreatures.init.ModSounds;
import com.example.neomocreatures.init.ModTags;
import com.example.neomocreatures.network.OpenPlayerInventoryPayload;
import com.example.neomocreatures.util.MoCExperienceUtil;
import com.example.neomocreatures.util.MoCInventoryUtil;
import com.example.neomocreatures.util.MoCLootUtil;
import com.example.neomocreatures.util.MoCTickUtil;
import com.example.neomocreatures.util.MountChestContainer;
import com.example.neomocreatures.util.MountInteractionUtil;
import com.example.neomocreatures.util.NamingHelper;
import com.example.neomocreatures.util.PetInteractionUtil;
import com.example.neomocreatures.util.PetStorageTags;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public class MoCBearEntity extends TamableAnimal implements GrowthScaled, HasCustomInventoryScreen,
        PlayerRideableJumping, StorablePet, EquippedPet, SaddledMount {

    private static final EntityDataAccessor<Integer> DATA_VARIANT =
            SynchedEntityData.defineId(MoCBearEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_BEAR_STATE =
            SynchedEntityData.defineId(MoCBearEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_MOUTH_TICKS =
            SynchedEntityData.defineId(MoCBearEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ATTACK_TICKS =
            SynchedEntityData.defineId(MoCBearEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_SADDLED =
            SynchedEntityData.defineId(MoCBearEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_HAS_CHEST =
            SynchedEntityData.defineId(MoCBearEntity.class, EntityDataSerializers.BOOLEAN);

    private final SimpleContainer chestInventory = new MountChestContainer(this, CHEST_SLOTS);
    @Nullable
    private ResourceLocation saddleItemId;
    
       
    private static final int MOUTH_TICKS_MAX = 20;
    private static final int ATTACK_TICKS_MAX = 8;
    public static final int STANDING_ATTACK_TICKS = 16; // Long enough to raise, hold and lower the arms
    private static final int SWIPE_REAR_UP_ODDS = 3; // 1 in 3 hits on all fours makes the bear stand up
    public static final int FOURS_STATE = 0;
    public static final int STANDING_STATE = 1;
    public static final int SITTING_STATE = 2;
    private static final float RIDER_FORWARD = -0.1F;

    private static final float BABY_SCALE = 0.5F;
    private static final double BREED_ISOLATION_RADIUS = 8.0D;

    private static final int CHEST_SLOTS = 18;
    private static final double BASE_FOLLOW_RANGE = 20.0D;
    private static final double BASE_MAX_HEALTH = 30.0D;

    /** Parents get this positive age after birth, which works as the breeding cooldown. */
    private static final int BREEDING_COOLDOWN_TICKS = 6000;
    /** Squared distance (~31 blocks) within which the owner receives the newborn cub. */
    private static final double OWNER_HANDOVER_DISTANCE_SQR = 1000.0D;
    /** Vanilla entity event that spawns love hearts. */
    private static final byte LOVE_HEARTS_EVENT_ID = 18;

    /** Standing and sitting end after this many ticks. */
    private static final int STANDING_EXPIRY_TICKS = 100;
    private static final int SWIPE_REAR_UP_TICKS = 19;
    private static final int SWIPE_STANDING_START_TICKS = STANDING_EXPIRY_TICKS - SWIPE_REAR_UP_TICKS;
    /** 1 in N chance per tick that an idle adult rears up when a player is close. */
    private static final int REAR_UP_ODDS = 200;
    private static final double PLAYER_NOTICE_RADIUS = 6.0D;

    private static final double FOLLOW_MIN_DISTANCE_SQR = 9.0D;
    private static final double FOLLOW_MAX_DISTANCE_SQR = 256.0D;
    private static final int PATH_RECALC_TICKS = 10;
    private static final double DEFEND_CUB_MAX_DISTANCE_SQR = 400.0D;

    private static final int JUMP_POWER_MAX = 90;
    private static final float JUMP_SCALE_MIN = 0.4F;
    private static final float JUMP_SCALE_RANGE = 0.4F;

    private int standingTicks;
    private final AgeGrowthScaler growth = new AgeGrowthScaler();
    private float playerJumpPendingScale;

    public MoCBearEntity(EntityType<? extends MoCBearEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public float maxUpStep() {
        return 1.0F;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, BearVariant.BLACK.getId());
        builder.define(DATA_BEAR_STATE, FOURS_STATE);
        builder.define(DATA_MOUTH_TICKS, 0);
        builder.define(DATA_ATTACK_TICKS, 0);
        builder.define(DATA_SADDLED, false);
        builder.define(DATA_HAS_CHEST, false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.FOLLOW_RANGE, BASE_FOLLOW_RANGE)
                .add(Attributes.MAX_HEALTH, BASE_MAX_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.SCALE, 1.0D)
                .add(Attributes.JUMP_STRENGTH, 0.5D);
    }


    public BearVariant getVariant() {
        return BearVariant.byId(this.entityData.get(DATA_VARIANT));
    }

    /** All bears share one entity type, so the egg must be resolved from the variant. */
    @Override
    public ItemStack getPickResult() {
        Item egg = switch (getVariant()) {
            case BLACK -> ModItems.BLACK_BEAR_SPAWN_EGG.get();
            case GRIZZLY -> ModItems.GRIZZLY_BEAR_SPAWN_EGG.get();
            case POLAR -> ModItems.POLAR_BEAR_SPAWN_EGG.get();
            case PANDA -> ModItems.PANDA_BEAR_SPAWN_EGG.get();
        };
        return new ItemStack(egg);
    }

    public void setVariant(BearVariant variant) {
        this.entityData.set(DATA_VARIANT, variant.getId());
    }

    public int getBearState() {
        return this.entityData.get(DATA_BEAR_STATE);
    }

    private void setBearState(int state) {
        this.entityData.set(DATA_BEAR_STATE, state);
    }

    public boolean isSaddled() {
        return this.entityData.get(DATA_SADDLED);
    }

    @Override
    public void setSaddled(boolean saddled) {
        this.entityData.set(DATA_SADDLED, saddled);
    }

    @Override
    @Nullable
    public ResourceLocation getSaddleItemId() {
        return this.saddleItemId;
    }

    @Override
    public void setSaddleItemId(@Nullable ResourceLocation saddleItemId) {
        this.saddleItemId = saddleItemId;
    }

    public boolean hasChest() {
        return this.entityData.get(DATA_HAS_CHEST);
    }

    private void setHasChest(boolean hasChest) {
        this.entityData.set(DATA_HAS_CHEST, hasChest);
    }

    public int getMouthTicks() {
        return this.entityData.get(DATA_MOUTH_TICKS);
    }

    public int getAttackTicks() {
        return this.entityData.get(DATA_ATTACK_TICKS);
    }

    private void startTalking() {
        if (this.entityData.get(DATA_MOUTH_TICKS) == 0) {
            this.entityData.set(DATA_MOUTH_TICKS, 1);
        }
    }

    // ---------------------------------------------------------------
    // Temperament: this is the single choke point for "does this bear
    // ever fight back". Cubs and pandas simply can never have a target,
    // no matter which goal tries to set one.
    // ---------------------------------------------------------------
    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && (this.isBaby() || getVariant().getTemperament() == BearVariant.Temperament.PASSIVE)) {
            return;
        }
        super.setTarget(target);
    }

    private static boolean isBlackGrizzlyTamingMeat(ItemStack stack) {
        return stack.is(ModTags.BEAR_TAMING_MEAT);
    }

    private static boolean isPolarTamingMeat(ItemStack stack) {
        return stack.is(ModTags.POLAR_BEAR_TAMING_MEAT);
    }

    private boolean isTamingMeatForVariant(ItemStack stack) {
        return getVariant() == BearVariant.POLAR ? isPolarTamingMeat(stack) : isBlackGrizzlyTamingMeat(stack);
    }

    /** Healing accepts any meat, cooked or raw, either species' list — more lenient than taming on purpose. */
    private static boolean isAnyMeat(ItemStack stack) {
        return stack.is(ModTags.BEAR_HEALING_MEAT);
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (getBearState() == SITTING_STATE) {
            this.getNavigation().stop();
            super.travel(Vec3.ZERO);
            return;
        }
        if (this.isVehicle() && this.getControllingPassenger() instanceof Player
                && this.playerJumpPendingScale > 0.0F
                && (this.onGround() || this.isInWater() || this.isInLava())) {
            executeRidersJump(this.playerJumpPendingScale);
            this.playerJumpPendingScale = 0.0F;
        }
        super.travel(travelVector);
        if (this.isVehicle() && (this.isInWater() || this.isInLava())) {
            applyFluidBuoyancy();
        }
    }

    private void executeRidersJump(float scale) {
        double jumpY = this.getJumpPower() * scale;
        Vec3 motion = this.getDeltaMovement();
        this.setDeltaMovement(motion.x, jumpY, motion.z);
        this.hasImpulse = true;
    }

    /**
     * Applied AFTER super.travel() on purpose: LivingEntity's water/lava physics has already run and
     * applied its own gravity/drag, so pushing before it would get damped by that logic. Pushing after
     * guarantees the bear really floats instead of sinking.
     */
    private void applyFluidBuoyancy() {
        double fluidTop = this.blockPosition().getY()
                + this.level().getFluidState(this.blockPosition()).getHeight(this.level(), this.blockPosition());
        double bodyTop = this.getY() + this.getBbHeight();
        double submersion = fluidTop - bodyTop;
        Vec3 motion = this.getDeltaMovement();
        if (submersion > 0.1D) {
            double push = Mth.clamp(submersion * 0.15D, 0.04D, 0.2D);
            this.setDeltaMovement(motion.x, Math.max(motion.y, push), motion.z);
        } else if (motion.y < 0.0D) {
            this.setDeltaMovement(motion.x, motion.y * 0.3D, motion.z);
        }
    }

    private boolean shouldTargetPlayers(@Nullable LivingEntity target) {
        if (this.isTame()) {
            return false; // A tamed bear never picks fights on its own.
        }
        BearVariant.Temperament temperament = getVariant().getTemperament();
        if (temperament == BearVariant.Temperament.HOSTILE) {
            return true;
        }
        return temperament == BearVariant.Temperament.NEUTRAL && hasNearbyCubOfSameSpecies(8.0D);
    }

    private boolean hasNearbyCubOfSameSpecies(double radius) {
        return !this.level().getEntitiesOfClass(MoCBearEntity.class,
                this.getBoundingBox().inflate(radius, 4.0D, radius),
                b -> b.isBaby() && b.getVariant() == this.getVariant()).isEmpty();
    }

    private boolean canHuntAnimal(@Nullable LivingEntity target) {
        // A tamed bear never hunts other animals on its own
        return !this.isTame() && HuntingRules.isPrey(ModTags.BEAR_PREY, target);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isBaby() && source.is(DamageTypes.IN_WALL)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new ConditionalPanicGoal(this, 1.4D,
                () -> this.getVariant().getTemperament() == BearVariant.Temperament.PASSIVE));
        this.goalSelector.addGoal(2, new FollowSameVariantAdultGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        OwnerDefense.addGoals(this.targetSelector, this);
        this.targetSelector.addGoal(2, new ProtectCubGoal(this));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, true, this::shouldTargetPlayers));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, LivingEntity.class, true, this::canHuntAnimal));
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        return OwnerDefense.wantsToAttack(target, owner);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return isTame() && isAnyMeat(stack);
    }

    @Override
    public boolean canMate(Animal otherAnimal) {
        if (otherAnimal == this || !(otherAnimal instanceof MoCBearEntity other)) {
            return false;
        }
        if (other.getVariant() != this.getVariant() || !super.canMate(otherAnimal)) {
            return false;
        }
        return !hasNearbyThirdBear(other) && !other.hasNearbyThirdBear(this);
    }

    private boolean hasNearbyThirdBear(MoCBearEntity partner) {
        return !this.level().getEntitiesOfClass(MoCBearEntity.class,
                this.getBoundingBox().inflate(BREED_ISOLATION_RADIUS),
                bear -> bear != this && bear != partner).isEmpty();
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        MoCBearEntity baby = ModEntities.MOC_BEAR.get().create(level);
        if (baby != null) {
            baby.setVariant(this.getVariant());
        }
        return baby;
    }

    @Override
    public void spawnChildFromBreeding(ServerLevel level, Animal partner) {
        MoCBearEntity baby = (MoCBearEntity) this.getBreedOffspring(level, partner);
        if (baby == null) {
            return;
        }
        baby.setBaby(true);
        baby.moveTo(this.getX(), this.getY(), this.getZ(), 0.0F, 0.0F);
        level.addFreshEntity(baby);

        this.setAge(BREEDING_COOLDOWN_TICKS);
        partner.setAge(BREEDING_COOLDOWN_TICKS);
        this.resetLove();
        partner.resetLove();
        level.broadcastEntityEvent(this, LOVE_HEARTS_EVENT_ID);
        if (level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
            MoCExperienceUtil.dropExperienceOrb(level, this, this.getRandom().nextInt(7) + 1);
        }

        UUID ownerUUID = this.getOwnerUUID();
        Player nearbyOwner = ownerUUID != null ? level.getPlayerByUUID(ownerUUID) : null;
        if (nearbyOwner != null && nearbyOwner.distanceToSqr(baby) <= OWNER_HANDOVER_DISTANCE_SQR) {
            baby.setOwnerUUID(nearbyOwner.getUUID());
            baby.setTame(true, true);
            NamingHelper.promptRename(baby, nearbyOwner.getUUID());
        }
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                         MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        SpawnGroupData resultGroupData = spawnGroupData;

        if (spawnType == MobSpawnType.NATURAL || spawnType == MobSpawnType.CHUNK_GENERATION) {
            VariantGroupData<BearVariant> group = VariantGroupData.of(spawnGroupData, BearVariant.class,
                    () -> BearVariant.forBiome(level.getBiome(this.blockPosition()), this.random));
            resultGroupData = group;
            setVariant(BearVariant.forMember(level.getBiome(this.blockPosition()), group.variant()));

            // Wiki: "Bear cubs will occasionally spawn with adults." Same 1-in-4
            // roll MoCBigCatEntity uses for its own wild groups.
            if (this.random.nextInt(4) == 0) {
                this.setAge(-getVariant().getGrowthTicks());
            }
        }
        // For SPAWN_EGG / mob spawner / command spawns the variant is left as the
        // default (BLACK) or set explicitly beforehand — see BearSpawnEggItem.

        // Never forward our own custom SpawnGroupData into AgeableMob's finalizeSpawn —
        // same fix as MoCBigCatEntity: it converts the data without checking the type
        // and crashes with anything that isn't its own. We track the group's shared
        // variant ourselves and hand it back separately.
        super.finalizeSpawn(level, difficulty, spawnType, null);
        return resultGroupData;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) {
            this.growth.tick(this, getVariant().getGrowthTicks(), BABY_SCALE, (float) getVariant().getRenderScale());
            tickBearState();
            tickMouthAndAttack();
            if (MoCTickUtil.isScanTick(this, MoCTickUtil.FOOD_SCAN_INTERVAL)) {
                tickEatNearbyFood();
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt) {
            if (getVariant() != BearVariant.PANDA && getBearState() == FOURS_STATE
                    && this.random.nextInt(SWIPE_REAR_UP_ODDS) == 0) {
                // Reuses tickBearState's existing 100-tick expiry for a short rear-up swipe,
                // instead of adding a second timer.
                setBearState(STANDING_STATE);
                this.standingTicks = SWIPE_STANDING_START_TICKS;
            }
            // Set after the pose is decided, because each pose has its own animation length.
            this.entityData.set(DATA_ATTACK_TICKS,
                    getBearState() == STANDING_STATE ? STANDING_ATTACK_TICKS : ATTACK_TICKS_MAX);
        }
        return hurt;
    }

    @Override
    public void updateGrowthScale() {
        this.growth.tick(this, getVariant().getGrowthTicks(), BABY_SCALE, (float) getVariant().getRenderScale());
    }

    // ---------------------------------------------------------------
    // Standing on hind legs (black/grizzly/polar) / sitting (panda),
    // occasionally, especially near a player.
    // ---------------------------------------------------------------
    private void tickBearState() {
        if (this.isVehicle()) {
            // Being ridden always overrides any stand/sit pose — no rearing up or sitting mid-ride.
            if (getBearState() != FOURS_STATE) {
                setBearState(FOURS_STATE);
            }
            this.standingTicks = 0;
            return;
        }
        if (this.standingTicks > 0 && ++this.standingTicks > STANDING_EXPIRY_TICKS) {
            this.standingTicks = 0;
            setBearState(FOURS_STATE);
        }
        if (!this.isBaby() && getBearState() == FOURS_STATE && this.standingTicks == 0 && this.random.nextInt(REAR_UP_ODDS) == 0) {
            Player nearby = this.level().getNearestPlayer(this, PLAYER_NOTICE_RADIUS);
            if (nearby != null && this.hasLineOfSight(nearby)) {
                this.standingTicks = 1;
                setBearState(getVariant() == BearVariant.PANDA ? SITTING_STATE : STANDING_STATE);
            }
        }
    }

    private static final double EAT_NEARBY_ITEM_RANGE = 8.0D;

    private void tickEatNearbyFood() {
        if (this.isTame() || !this.isBaby() || getVariant() == BearVariant.PANDA) {
            return;
        }
        ItemEntity nearestFood = null;
        double nearestDistSqr = EAT_NEARBY_ITEM_RANGE * EAT_NEARBY_ITEM_RANGE;
        for (ItemEntity itemEntity : this.level().getEntitiesOfClass(
                ItemEntity.class, this.getBoundingBox().inflate(EAT_NEARBY_ITEM_RANGE))) {
            if (itemEntity.getOwner() == null || !isTamingMeatForVariant(itemEntity.getItem())) {
                continue;
            }
            double distSqr = itemEntity.distanceToSqr(this);
            if (distSqr < nearestDistSqr) {
                nearestDistSqr = distSqr;
                nearestFood = itemEntity;
            }
        }
        if (nearestFood == null) {
            return;
        }
        if (nearestDistSqr > 4.0D) {
            this.getNavigation().moveTo(nearestFood, 1.0D);
            return;
        }
        nearestFood.getItem().shrink(1);
        if (nearestFood.getItem().isEmpty()) {
            nearestFood.discard();
        }
        startTalking();
        this.playSound(ModSounds.HORSE_EATING.get(), 1.0F, 1.0F);
        UUID thrower = nearestFood.getOwner().getUUID();
        this.setOwnerUUID(thrower);
        this.setTame(true, true);
        NamingHelper.promptRename(this, thrower);
    }

    private void tickMouthAndAttack() {
        int mouth = this.entityData.get(DATA_MOUTH_TICKS);
        if (mouth > 0 && ++mouth > MOUTH_TICKS_MAX) {
            mouth = 0;
        }
        this.entityData.set(DATA_MOUTH_TICKS, mouth);

        int attack = this.entityData.get(DATA_ATTACK_TICKS);
        if (attack > 0) {
            this.entityData.set(DATA_ATTACK_TICKS, attack - 1);
        }
}

    // ---------------------------------------------------------------
    // Sounds — all 4 species share the same set, matching the original.
    // ---------------------------------------------------------------
    @Override
    protected SoundEvent getAmbientSound() {
        startTalking();
        return ModSounds.BEAR_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        startTalking();
        return ModSounds.BEAR_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.BEAR_DEATH.get();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("BearVariant", getVariant().getId());
        tag.putBoolean("BearSitting", getBearState() == SITTING_STATE);
        tag.putBoolean("BearSaddled", isSaddled());
        if (this.saddleItemId != null) {
            tag.putString("BearSaddleItem", this.saddleItemId.toString());
        }
        tag.putBoolean("BearHasChest", hasChest());
        if (hasChest()) {
            tag.put("BearChestItems", MoCInventoryUtil.saveSlots(chestInventory, this.registryAccess()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("BearVariant")) {
            setVariant(BearVariant.byId(tag.getInt("BearVariant")));
        }
        if (tag.getBoolean("BearSitting")) {
            setBearState(SITTING_STATE);
            this.standingTicks = 0;
        }
        setSaddled(tag.getBoolean("BearSaddled"));
        if (tag.contains("BearSaddleItem")) {
            this.saddleItemId = ResourceLocation.parse(tag.getString("BearSaddleItem"));
        }
        if (tag.getBoolean("BearHasChest")) {
            setHasChest(true);
            MoCInventoryUtil.loadSlots(chestInventory, tag.getList("BearChestItems", Tag.TAG_COMPOUND), this.registryAccess());
        }
    }

    // ---------------------------------------------------------------
    // Drops: 0-2 hide (+1 per Looting level, capped at 5), the exact saddle
    // it was wearing, and its chest plus contents if it had one. XP (1-3) is
    // granted through shouldDropExperience()/lastHurtByPlayerTime, which
    // vanilla already triggers for both players and tamed wolves.
    // ---------------------------------------------------------------
    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);

        int lootingLevel = MoCLootUtil.getLootingLevel(level, damageSource);

        MoCLootUtil.dropItems(this, ModItems.HIDE.get(), MoCLootUtil.rollWithFlatLooting(this.random, 3, lootingLevel, 5));

        dropAllEquipment();
    }

    /**
     * Drops the saddle and chest (with its contents) and clears the
     * saddled/chest flags. Shared by {@link #dropCustomDeathLoot} and by
     * the Scroll of Freedom / Pet Amulet items, which need the bear to
     * stay alive afterward.
     */
    @Override
    public void dropAllEquipment() {
        if (isSaddled()) {
            Item saddleItem = MoCInventoryUtil.saddleItemOrDefault(this.saddleItemId);
            this.spawnAtLocation(new ItemStack(saddleItem));
            this.saddleItemId = null;
            setSaddled(false);
        }
        if (hasChest()) {
            this.spawnAtLocation(new ItemStack(Items.CHEST));
            for (int slot = 0; slot < chestInventory.getContainerSize(); slot++) {
                ItemStack chestStack = chestInventory.getItem(slot);
                if (!chestStack.isEmpty()) {
                    this.spawnAtLocation(chestStack);
                }
            }
            setHasChest(false);
        }
    }

    /** Builds the NBT payload stored inside a filled Pet Amulet for this bear. */
    private CompoundTag buildAmuletTag(UUID owner) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("BearVariant", getVariant().getId());
        PetStorageTags.writeCommon(tag, this, owner);
        return tag;
    }

    @Override
    protected int getBaseExperienceReward() {
        return MoCExperienceUtil.rollStandardXp(this.random);
    }

    // ---------------------------------------------------------------
    // A cub only follows an ADULT of its own species — never a
    // different species, tamed or not. It loses this once it itself
    // is tamed (no-op for now since taming doesn't exist yet).
    // ---------------------------------------------------------------
    private static class FollowSameVariantAdultGoal extends Goal {
        private final MoCBearEntity cub;
        private final double speedModifier;
        private MoCBearEntity adult;
        private int timeToRecalcPath;

        FollowSameVariantAdultGoal(MoCBearEntity cub, double speedModifier) {
            this.cub = cub;
            this.speedModifier = speedModifier;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!this.cub.isBaby() || this.cub.isTame()) {
                return false;
            }
            if (!MoCTickUtil.isScanTick(this.cub, MoCTickUtil.GOAL_SCAN_INTERVAL)) {
                return false;
            }
            List<MoCBearEntity> nearby = this.cub.level().getEntitiesOfClass(MoCBearEntity.class,
                    this.cub.getBoundingBox().inflate(8.0D, 4.0D, 8.0D),
                    bear -> !bear.isBaby() && bear.getVariant() == this.cub.getVariant());
            if (nearby.isEmpty()) {
                return false;
            }
            this.adult = nearby.get(0);
            return this.cub.distanceToSqr(this.adult) > FOLLOW_MIN_DISTANCE_SQR;
        }

        @Override
        public boolean canContinueToUse() {
            return this.cub.isBaby() && !this.cub.isTame() && this.adult != null && this.adult.isAlive()
                    && this.cub.distanceToSqr(this.adult) > FOLLOW_MIN_DISTANCE_SQR
                                    && this.cub.distanceToSqr(this.adult) < FOLLOW_MAX_DISTANCE_SQR;
        }

        @Override
        public void start() {
            this.timeToRecalcPath = 0;
        }

        @Override
        public void stop() {
            this.adult = null;
        }

        @Override
        public void tick() {
            if (--this.timeToRecalcPath <= 0) {
                this.timeToRecalcPath = PATH_RECALC_TICKS;
                this.cub.getNavigation().moveTo(this.adult, this.speedModifier);
            }
        }
    }

    /**
     * Reactive check, not a real ongoing goal: every so often, if a nearby
     * cub of the same species currently has an attacker, the adult (if
     * neutral) picks up that same target. Polar bears don't need this
     * (already always hostile) and pandas can never get a target anyway
     * (blocked in setTarget()).
     */
    private static class ProtectCubGoal extends Goal {
        private final MoCBearEntity bear;

        ProtectCubGoal(MoCBearEntity bear) {
            this.bear = bear;
            this.setFlags(EnumSet.of(Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            if (this.bear.isTame() || this.bear.isBaby()
                    || this.bear.getVariant().getTemperament() != BearVariant.Temperament.NEUTRAL
                    || this.bear.getTarget() != null) {
                return false;
            }
            if (!MoCTickUtil.isScanTick(this.bear, MoCTickUtil.GOAL_SCAN_INTERVAL)) {
                return false;
            }
            for (MoCBearEntity cub : this.bear.level().getEntitiesOfClass(MoCBearEntity.class,
                    this.bear.getBoundingBox().inflate(10.0D, 6.0D, 10.0D),
                    b -> b.isBaby() && b.getVariant() == this.bear.getVariant())) {
                LivingEntity threat = cub.getLastHurtByMob();
                if (threat != null && threat.isAlive() && this.bear.distanceToSqr(threat) < DEFEND_CUB_MAX_DISTANCE_SQR) {
                    this.bear.setTarget(threat);
                    break;
                }
            }
            return false;
        }
    }

    private void openChestMenu(Player player) {
        if (player instanceof ServerPlayer serverPlayer && this.chestInventory.stillValid(player)) {
            Component title = this.hasCustomName()
                    ? this.getDisplayName().copy().append(" Storage")
                    : Component.literal("Bear Storage");
            serverPlayer.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new ChestMenu(
                            MenuType.GENERIC_9x2, id, inv, this.chestInventory, 2),
                    title));
        }
    }

    /** E while riding opens the chest instead of the player's own inventory. */
    @Override
    public void openCustomInventoryScreen(Player player) {
        if (this.level().isClientSide || !this.isTame()) {
            return;
        }
        if (hasChest()) {
            openChestMenu(player);
            return;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            PacketDistributor.sendToPlayer(serverPlayer,
                    new OpenPlayerInventoryPayload());
        }
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        if (isSaddled() && this.getFirstPassenger() instanceof Player player && this.hasPassenger(player)) {
            return player;
        }
        return null;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction moveFunction) {
        if (!this.hasPassenger(passenger)) {
            return;
        }
        float yaw = this.getYRot() * Mth.DEG_TO_RAD;
        double x = this.getX() - Math.sin(yaw) * RIDER_FORWARD;
        double z = this.getZ() + Math.cos(yaw) * RIDER_FORWARD;
        double y = this.getY() + (float) getVariant().getRiderHeight() * this.getScale();
        moveFunction.accept(passenger, x, y, z);
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        return new Vec3(player.xxa, 0.0D, player.zza);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        // Noticeably slower than BigCat/Manticore on purpose — combine with speed potions if needed.
        return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED);
    }

    @Override
    protected void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        MountInteractionUtil.alignWithRider(this, player, MountInteractionUtil.PITCH_HALF);
    }

    @Override
    public boolean canJump() {
        return isSaddled() && this.isVehicle();
    }

    @Override
    public void onPlayerJump(int jumpPower) {
        if (jumpPower < 0) {
            jumpPower = 0;
        }
        this.playerJumpPendingScale = jumpPower >= JUMP_POWER_MAX
                                                ? 1.0F
                                                : JUMP_SCALE_MIN + JUMP_SCALE_RANGE * jumpPower / (float) JUMP_POWER_MAX;
    }

    @Override
    public void handleStartJump(int jumpPower) {
    }

    @Override
    public void handleStopJump() {
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Shared owner interactions: rename with a book and capture with a Pet Amulet.
        // Any equipment is dropped on the ground by the helper, never stored in the amulet.
        InteractionResult shared = PetInteractionUtil.tryOwnerBookOrAmulet(this, player, hand, this::buildAmuletTag);
        if (shared != InteractionResult.PASS) {
            return shared;
        }

        // Only the owner can order the pet to sit or stand.
        if (this.isTame() && this.isOwnedBy(player) && stack.is(ModTags.WHIPS)) {
            if (!this.level().isClientSide) {
                setBearState(getBearState() == SITTING_STATE ? FOURS_STATE : SITTING_STATE);
                this.standingTicks = 0; // whip-sit is permanent, not the timed wild stand/sit
                this.setTarget(null);
                this.getNavigation().stop();
                PetInteractionUtil.useWhip(this, player, stack);
            }
            return InteractionResult.SUCCESS;
        }

        if (!this.isTame() && getVariant() == BearVariant.PANDA && stack.is(Items.BAMBOO)) {
            if (!this.level().isClientSide) {
                startTalking();
                this.playSound(ModSounds.HORSE_EATING.get(), 1.0F, 1.0F);
                MoCInventoryUtil.shrinkUnlessCreative(player, stack);
                this.tame(player);
                NamingHelper.promptRename(this, player.getUUID());
            }
            return InteractionResult.SUCCESS;
        }

        if (this.isTame() && isAnyMeat(stack) && this.getHealth() < this.getMaxHealth()) {
            if (!this.level().isClientSide) {
                startTalking();
                this.playSound(ModSounds.HORSE_EATING.get(), 1.0F, 1.0F);
                this.heal(this.getMaxHealth());
                MoCInventoryUtil.shrinkUnlessCreative(player, stack);
            }
            return InteractionResult.SUCCESS;
        }

        InteractionResult saddle = MountInteractionUtil.tryEquipSaddle(this, player, stack);
        if (saddle != null) {
            return saddle;
        }

        // Shears remove the saddle (owner only).
        InteractionResult unsaddle = MountInteractionUtil.tryRemoveSaddle(this, player, stack, false);
        if (unsaddle != null) {
            return unsaddle;
        }

        if (this.isTame() && this.isOwnedBy(player) && !this.isBaby() && !hasChest()
                && stack.is(Items.CHEST)) {
            if (!this.level().isClientSide) {
                setHasChest(true);
                this.playSound(SoundEvents.DONKEY_CHEST, 1.0F, 1.0F);
                MoCInventoryUtil.shrinkUnlessCreative(player, stack);
            }
            return InteractionResult.SUCCESS;
        }

        if (isSaddled() && !this.isBaby() && !this.isVehicle() && !player.isSecondaryUseActive()) {
            if (!this.level().isClientSide) {
                setBearState(FOURS_STATE); // interrumpe cualquier pose de pie/sentado al montarlo
                this.standingTicks = 0;
                player.startRiding(this);
            }
            return InteractionResult.SUCCESS;
        }

        // Only the owner can open the chest, so nobody can steal the contents.
        if (!this.level().isClientSide && this.isTame() && this.isOwnedBy(player)
                && hasChest() && player.isSecondaryUseActive()
                && !stack.is(ModItems.SCROLL_OF_FREEDOM.get())) {
            openChestMenu(player);
            return InteractionResult.SUCCESS;
        }

        return super.mobInteract(player, hand);
    }

    // ---------------------------------------------------------------------
    // Pet Amulet / Fish Net storage
    // ---------------------------------------------------------------------

    /** Restores the data saved by {@link #buildAmuletTag} when a Pet Amulet releases this pet. */
    @Override
    public void restoreFromStorage(CompoundTag tag) {
        this.setVariant(BearVariant.byId(tag.getInt("BearVariant")));
        PetStorageTags.restoreCommon(tag, this);
    }
}
