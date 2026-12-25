package com.example.neomocreatures.entity.manticore;

import java.util.UUID;

import javax.annotation.Nullable;

import com.example.neomocreatures.entity.AgeGrowthScaler;
import com.example.neomocreatures.entity.AscendingMount;
import com.example.neomocreatures.entity.DescendingMount;
import com.example.neomocreatures.entity.EquippedPet;
import com.example.neomocreatures.entity.FireproofMount;
import com.example.neomocreatures.entity.GrowthScaled;
import com.example.neomocreatures.entity.SaddledMount;
import com.example.neomocreatures.entity.StorablePet;
import com.example.neomocreatures.entity.ai.ConditionalTargetGoal;
import com.example.neomocreatures.entity.ai.OwnerDefense;
import com.example.neomocreatures.entity.egg.EggHatchable;
import com.example.neomocreatures.init.ModItems;
import com.example.neomocreatures.init.ModSounds;
import com.example.neomocreatures.init.ModTags;
import com.example.neomocreatures.network.OpenPlayerInventoryPayload;
import com.example.neomocreatures.util.MoCExperienceUtil;
import com.example.neomocreatures.util.MoCInventoryUtil;
import com.example.neomocreatures.util.MoCLootUtil;
import com.example.neomocreatures.util.MountChestContainer;
import com.example.neomocreatures.util.MountInteractionUtil;
import com.example.neomocreatures.util.MountedRiderSpawner;
import com.example.neomocreatures.util.NamingHelper;
import com.example.neomocreatures.util.PetInteractionUtil;
import com.example.neomocreatures.util.PetStorageTags;

import net.minecraft.core.BlockPos;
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
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public class MoCManticoreEntity extends TamableAnimal implements GrowthScaled, EggHatchable,
        HasCustomInventoryScreen, Enemy, StorablePet, AscendingMount, DescendingMount, EquippedPet, FireproofMount,
        SaddledMount {

    private static final int STING_CHANCE = 5;
    private static final int STING_ANIM_TICKS = 50;
    private static final int GROWTH_TICKS = 72000;
    private static final float BABY_SCALE = 0.5F;
    private static final float ADULT_SCALE = 1.35F;
    private final AgeGrowthScaler growth = new AgeGrowthScaler(GROWTH_TICKS, BABY_SCALE, ADULT_SCALE);

    private static final float RIDER_HEIGHT = 0.6F;
    private static final float RIDER_FORWARD = 0.1F;
    private static final float RIDDEN_FLYER_FRICTION = 0.93F;
    private static final double RIDDEN_ASCEND_THRUST = 0.15D;
    private static final double RIDDEN_DESCEND_THRUST = 0.3D;
    private static final double RIDDEN_FLYER_FALL_SPEED = 0.6D;
    private static final double RIDDEN_FLYER_GRAVITY_PULL = 0.02D;
    private static final float RIDDEN_FLYER_MOVE_SPEED = RIDDEN_FLYER_FRICTION / 10F;

    private static final int CHEST_SLOTS = 9;
    private static final double BASE_FOLLOW_RANGE = 24.0D;
    private static final double BASE_MAX_HEALTH = 40.0D;
    private static final float MAX_LIGHT_LEVEL = 15.0F;
    /** Ticks between wing-flap sounds while flying with a rider. */
    private static final int RIDE_WING_FLAP_TICKS = 20;

    // Idle animation timers (read client-side by MoCManticoreModel).
    /** 1 in N chance per tick that the tail animation starts. */
    private static final int IDLE_ANIMATION_ODDS = 200;
    private static final int TAIL_ANIMATION_TICKS = 10;
    private static final int MOUTH_ANIMATION_TICKS = 30;

    private boolean huntingFlying;
    private int rideWingFlapCounter;

    private static final EntityDataAccessor<Integer> DATA_VARIANT =
            SynchedEntityData.defineId(MoCManticoreEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_MOUTH_TICKS =
            SynchedEntityData.defineId(MoCManticoreEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_TAIL_TICKS =
            SynchedEntityData.defineId(MoCManticoreEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_STING_TICKS =
            SynchedEntityData.defineId(MoCManticoreEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_SITTING_SYNCED =
            SynchedEntityData.defineId(MoCManticoreEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_SADDLED =
            SynchedEntityData.defineId(MoCManticoreEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_HAS_CHEST =
            SynchedEntityData.defineId(MoCManticoreEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_ASCEND_HELD =
            SynchedEntityData.defineId(MoCManticoreEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_DESCEND_HELD =
            SynchedEntityData.defineId(MoCManticoreEntity.class, EntityDataSerializers.BOOLEAN);

    private final SimpleContainer chestInventory = new MountChestContainer(this, CHEST_SLOTS);
    @Nullable
    private ResourceLocation saddleItemId;

    public MoCManticoreEntity(EntityType<? extends MoCManticoreEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public float maxUpStep() {
        return 1.0F;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        OwnerDefense.addGoals(this.targetSelector, this);
        this.targetSelector.addGoal(2, new ConditionalTargetGoal<>(this, Player.class, true, this::canHuntPlayers));
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        return OwnerDefense.wantsToAttack(target, owner);
    }

    private static float getBrightness(MoCManticoreEntity manticore) {
        return manticore.level().getMaxLocalRawBrightness(manticore.blockPosition()) / MAX_LIGHT_LEVEL;
    }

    /** Hunts players only while wild and not sitting: anywhere in the Nether, otherwise in darkness. */
    private boolean canHuntPlayers() {
        if (this.isTame() || this.isOrderedToSit()) {
            return false;
        }
        boolean inNether = this.level().dimension() == Level.NETHER;
        return inNether || getBrightness(this) <= 0.5F;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.FOLLOW_RANGE, BASE_FOLLOW_RANGE)
                .add(Attributes.MAX_HEALTH, BASE_MAX_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.FLYING_SPEED, 0.35D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.SCALE, 1.0D);
    }

    /**
     * Animal's own spawn check only accepts grass, or spots bright enough to walk on — which is why wild
     * manticores never spawned at night on sand (deserts) or stone. Its darkness and ground rules already
     * live in its spawn placement (ModEntities), so nothing else is needed here.
     */
    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType spawnReason) {
        return true;
    }

    /** Animal never despawns; a wild manticore should, like any other monster, once no player is near. */
    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !this.isTame() && !this.isPersistenceRequired();
    }

    /** Wild ones vanish on Peaceful like other monsters; tamed ones stay. */
    @Override
    protected boolean shouldDespawnInPeaceful() {
        return !this.isTame();
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnReason,
                                         @Nullable SpawnGroupData spawnGroupData) {
        if (spawnReason == MobSpawnType.NATURAL || spawnReason == MobSpawnType.CHUNK_GENERATION) {
            if (level.getLevel().dimension() == Level.NETHER) {
                setVariant(ManticoreVariant.FIRE);
                if (this.random.nextFloat() < 0.15F) {
                    EntityType<?> riderType = this.random.nextBoolean() ? EntityType.ZOMBIFIED_PIGLIN : EntityType.PIGLIN;
                    spawnRider(level, riderType);
                }
            } else {
                var biome = level.getBiome(this.blockPosition());
                if (biome.is(ModTags.FIRE_VARIANT_BIOMES)) {
                    // Volcanic overworld biomes (from biome mods) get the Nether's fire variant.
                    setVariant(ManticoreVariant.FIRE);
                } else if (biome.is(ModTags.FROST_VARIANT_BIOMES)) {
                    setVariant(ManticoreVariant.FROST);
                } else {
                    int roll = this.random.nextInt(3);
                    setVariant(roll == 0 ? ManticoreVariant.PLAIN : roll == 1 ? ManticoreVariant.TOXIC : ManticoreVariant.DARK);
                }
                if (this.random.nextFloat() < 0.15F) {
                    EntityType<?> riderType = this.random.nextBoolean() ? EntityType.ZOMBIE : EntityType.SKELETON;
                    spawnRider(level, riderType);
                }
            }
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }

    private void spawnRider(ServerLevelAccessor level, EntityType<?> riderType) {
        MountedRiderSpawner.spawn(level, this, riderType);
    }

    @Override
    public void onHatchedFromEgg(@Nullable Player tamer, @Nullable String variantId) {
        if (variantId != null) {
            try {
                setVariant(ManticoreVariant.valueOf(variantId));
            } catch (IllegalArgumentException ignored) {
            }
        }
        this.setBaby(true);
        this.setAge(-GROWTH_TICKS);
        this.setHealth(this.getMaxHealth());
        if (tamer != null) {
            this.tame(tamer);
            NamingHelper.promptRename(this, tamer.getUUID());
        }
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    private boolean isHealingFood(ItemStack stack) {
        return stack.is(ModTags.MANTICORE_FOOD);
    }

    public ManticoreVariant getVariant() {
        return ManticoreVariant.byId(this.entityData.get(DATA_VARIANT));
    }

    public void setVariant(ManticoreVariant variant) {
        this.entityData.set(DATA_VARIANT, variant.getId());
    }

    @Override
    public boolean fireImmune() {
        return getVariant().isFireImmune() || super.fireImmune();
    }

    public boolean isSittingSynced() {
        return this.entityData.get(DATA_SITTING_SYNCED);
    }

    private void setSitting(boolean sitting) {
        this.setOrderedToSit(sitting);
        this.entityData.set(DATA_SITTING_SYNCED, sitting);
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

    @Override
    public void setAscendHeld(boolean held) {
        this.entityData.set(DATA_ASCEND_HELD, held);
    }

    @Override
    public void setDescendHeld(boolean held) {
        this.entityData.set(DATA_DESCEND_HELD, held);
    }

    public boolean isAscendHeld() {
        return this.entityData.get(DATA_ASCEND_HELD);
    }

    private boolean isDescendHeld() {
        return this.entityData.get(DATA_DESCEND_HELD);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, ManticoreVariant.PLAIN.getId());
        builder.define(DATA_MOUTH_TICKS, 0);
        builder.define(DATA_TAIL_TICKS, 0);
        builder.define(DATA_STING_TICKS, 0);
        builder.define(DATA_SITTING_SYNCED, false);
        builder.define(DATA_SADDLED, false);
        builder.define(DATA_HAS_CHEST, false);
        builder.define(DATA_ASCEND_HELD, false);
        builder.define(DATA_DESCEND_HELD, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("ManticoreVariant", getVariant().name());
        tag.putBoolean("ManticoreSittingSynced", isSittingSynced());
        tag.putBoolean("ManticoreSaddled", isSaddled());
        if (this.saddleItemId != null) {
            tag.putString("ManticoreSaddleItem", this.saddleItemId.toString());
        }
        tag.putBoolean("ManticoreHasChest", hasChest());
        if (hasChest()) {
            tag.put("ManticoreChestItems", MoCInventoryUtil.saveSlots(chestInventory, this.registryAccess()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("ManticoreVariant", Tag.TAG_STRING)) {
            try {
                setVariant(ManticoreVariant.valueOf(tag.getString("ManticoreVariant")));
            } catch (IllegalArgumentException ignored) {
            }
        }
        if (tag.contains("ManticoreSittingSynced")) {
            setSitting(tag.getBoolean("ManticoreSittingSynced"));
        }
        if (tag.contains("ManticoreSaddled")) {
            setSaddled(tag.getBoolean("ManticoreSaddled"));
        }
        if (tag.contains("ManticoreSaddleItem", Tag.TAG_STRING)) {
            this.saddleItemId = ResourceLocation.parse(tag.getString("ManticoreSaddleItem"));
        }
        if (tag.contains("ManticoreHasChest")) {
            setHasChest(tag.getBoolean("ManticoreHasChest"));
        }
        if (tag.contains("ManticoreChestItems", Tag.TAG_LIST)) {
            MoCInventoryUtil.loadSlots(chestInventory, tag.getList("ManticoreChestItems", Tag.TAG_COMPOUND), this.registryAccess());
        }
    }

    public int getMouthTicks() {
        return this.entityData.get(DATA_MOUTH_TICKS);
    }

    private void openMouth() {
        if (this.entityData.get(DATA_MOUTH_TICKS) == 0) {
            this.entityData.set(DATA_MOUTH_TICKS, 1);
        }
    }

    public int getTailTicks() {
        return this.entityData.get(DATA_TAIL_TICKS);
    }

    public int getStingTicks() {
        return this.entityData.get(DATA_STING_TICKS);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        openMouth();
        return this.isBaby() ? ModSounds.BIG_CAT_AMBIENT_BABY.get()
                : ModSounds.BIG_CAT_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        openMouth();
        return this.isBaby() ? ModSounds.BIG_CAT_HURT_BABY.get()
                : ModSounds.BIG_CAT_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.isBaby() ? ModSounds.BIG_CAT_DEATH_BABY.get()
                : ModSounds.BIG_CAT_DEATH.get();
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
                setSitting(!this.isSittingSynced());
                this.setTarget(null);
                this.getNavigation().stop();
                PetInteractionUtil.useWhip(this, player, stack);
            }
            return InteractionResult.SUCCESS;
        }

        if (this.isTame() && isHealingFood(stack) && this.getHealth() < this.getMaxHealth()) {
            if (!this.level().isClientSide) {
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

        if (this.isTame() && this.isOwnedBy(player) && !this.isBaby() && !hasChest()
                && stack.is(Items.CHEST)) {
            if (!this.level().isClientSide) {
                setHasChest(true);
                this.playSound(SoundEvents.DONKEY_CHEST, 1.0F, 1.0F);
                MoCInventoryUtil.shrinkUnlessCreative(player, stack);
            }
            return InteractionResult.SUCCESS;
        }

        // Shears remove the saddle (owner only).
        InteractionResult unsaddle = MountInteractionUtil.tryRemoveSaddle(this, player, stack, false);
        if (unsaddle != null) {
            return unsaddle;
        }

        if (this.isSaddled() && !this.isBaby() && !this.isVehicle() && !player.isSecondaryUseActive()) {
            if (!this.level().isClientSide) {
                setSitting(false);
                player.startRiding(this);
            }
            return InteractionResult.SUCCESS;
        }

        // Only the owner can open the chest, so nobody can steal the contents.
        if (!this.level().isClientSide && this.isTame() && this.isOwnedBy(player)
                && hasChest() && player.isSecondaryUseActive()) {
            openChestMenu(player);
            return InteractionResult.SUCCESS;
        }

        return super.mobInteract(player, hand);
    }

    private void openChestMenu(Player player) {
        if (player instanceof ServerPlayer serverPlayer && this.chestInventory.stillValid(player)) {
            Component title = this.hasCustomName()
                    ? this.getDisplayName().copy().append(" Storage")
                    : Component.literal("Manticore Storage");
            serverPlayer.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new ChestMenu(
                            MenuType.GENERIC_9x1, id, inv, this.chestInventory, 1),
                    title));
        }
    }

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
        // Wild mounts are steered by their mob rider, like vanilla jockeys; tamed ones are not
        return this.isTame() ? null : super.getControllingPassenger();
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction moveFunction) {
        if (!this.hasPassenger(passenger)) {
            return;
        }
        float yaw = this.getYRot() * Mth.DEG_TO_RAD;
        double x = this.getX() - Math.sin(yaw) * RIDER_FORWARD;
        double z = this.getZ() + Math.cos(yaw) * RIDER_FORWARD;
        double y = this.getY() + RIDER_HEIGHT * this.getScale();
        moveFunction.accept(passenger, x, y, z);

        // Players keep free look; mob riders must face the same way as the mount
        if (passenger instanceof LivingEntity rider && !(rider instanceof Player)) {
            this.alignMobRider(rider);
        }
    }

    /** Runs after the rider's AI each tick, so its look goals cannot spin it. */
    private void alignMobRider(LivingEntity rider) {
        rider.setYRot(this.yBodyRot);
        rider.yBodyRot = this.yBodyRot;
        rider.yHeadRot = this.yBodyRot;
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        double vertical = isAscendHeld() ? 1.0D : (isDescendHeld() ? -1.0D : 0.0D);
        return new Vec3(player.xxa, vertical, player.zza);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        return this.onGround()
                ? (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED)
                : (float) this.getAttributeValue(Attributes.FLYING_SPEED);
    }

    @Override
    protected void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        MountInteractionUtil.alignWithRider(this, player, MountInteractionUtil.PITCH_HALF);

        if (isAscendHeld()) {
            this.setNoGravity(true);
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, RIDDEN_ASCEND_THRUST, 0.0D));
            if (!this.level().isClientSide) {
                if (++rideWingFlapCounter >= RIDE_WING_FLAP_TICKS) {
                    rideWingFlapCounter = 0;
                    this.playSound(ModSounds.HORSE_WING_FLAP.get(), 0.4F, 1.0F);
                }
            }
        } else if (isDescendHeld()) {
            this.setNoGravity(true);
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -RIDDEN_DESCEND_THRUST, 0.0D));
        } else if (this.onGround()) {
            this.setNoGravity(false);
        } else {
            this.setNoGravity(true);
        }
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isVehicle() && this.getControllingPassenger() instanceof Player && !this.onGround()) {
            this.moveRelative(RIDDEN_FLYER_MOVE_SPEED, travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            Vec3 delta = this.getDeltaMovement()
                    .multiply(RIDDEN_FLYER_FRICTION, RIDDEN_FLYER_FALL_SPEED, RIDDEN_FLYER_FRICTION)
                    .subtract(0.0D, RIDDEN_FLYER_GRAVITY_PULL, 0.0D);
            if (this.isInWater() && delta.y < 0.0D) {
                delta = delta.multiply(1.0D, 0.0D, 1.0D);
            }
            this.setDeltaMovement(delta);
            this.fallDistance = 0.0F;
            // Vanilla updates the walk animation at the end of LivingEntity.travel(), which this branch
            // skips — without it the legs freeze in whatever pose they had on take-off. Horizontal speed
            // only, so the legs keep "walking" while it flies forward and settle while it just rises.
            this.calculateEntityAnimation(false);
            return;
        }
        super.travel(travelVector);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (!hurt) {
            return false;
        }
        boolean stinging = this.entityData.get(DATA_STING_TICKS) == 0 && this.random.nextInt(STING_CHANCE) == 0;
        if (stinging && target instanceof LivingEntity living) {
            this.entityData.set(DATA_STING_TICKS, 1);
            this.playSound(ModSounds.SCORPION_STING.get(), 1.0F, 1.0F);
            getVariant().applySting(living, this.level().dimension() == Level.NETHER);
        } else {
            openMouth();
        }
        return true;
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHitByPlayer) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHitByPlayer);
        dropAllEquipment();
        dropCombatLoot(level, recentlyHitByPlayer);
    }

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
                this.spawnAtLocation(chestInventory.getItem(slot));
            }
            setHasChest(false);
        }
    }

    private CompoundTag buildAmuletTag(UUID owner) {
        CompoundTag tag = new CompoundTag();
        tag.putString("ManticoreVariant", getVariant().name());
        PetStorageTags.writeCommon(tag, this, owner);
        return tag;
    }

    private void dropCombatLoot(ServerLevel level, boolean recentlyHitByPlayer) {
        LivingEntity killer = this.getLastHurtByMob();
        if (!MoCLootUtil.isKilledByPlayerOrTamedWolf(recentlyHitByPlayer, killer)) {
            return;
        }

        MoCExperienceUtil.dropExperienceOrb(level, this, 5);

        int lootingLevel = MoCLootUtil.getLootingLevel(killer);

        MoCLootUtil.dropItems(this, ModItems.BIG_CAT_CLAW.get(), MoCLootUtil.rollWithLootingBonus(this.random, 3, lootingLevel));

        MoCLootUtil.dropItems(this, chitinItemFor(getVariant()), MoCLootUtil.rollWithLootingBonus(this.random, 3, lootingLevel));

        MoCLootUtil.dropItems(this, stingItemFor(getVariant()), MoCLootUtil.rollWithLootingBonus(this.random, 3, lootingLevel));

        if (MoCLootUtil.rollChance(this.random, 0.25F, 0.05F, lootingLevel)) {
            this.spawnAtLocation(new ItemStack(eggItemFor(getVariant())));
        }
    }

    private static Item chitinItemFor(ManticoreVariant variant) {
        return switch (variant) {
            case PLAIN -> ModItems.CHITIN.get();
            case DARK -> ModItems.CHITIN_BLACK.get();
            case FROST -> ModItems.CHITIN_FROST.get();
            case FIRE -> ModItems.CHITIN_NETHER.get();
            case TOXIC -> ModItems.CHITIN_UNDEAD.get();
        };
    }

    private static Item stingItemFor(ManticoreVariant variant) {
        return switch (variant) {
            case PLAIN -> ModItems.SCORP_STING_DIRT.get();
            case DARK -> ModItems.SCORP_STING_CAVE.get();
            case FROST -> ModItems.SCORP_STING_FROST.get();
            case FIRE -> ModItems.SCORP_STING_NETHER.get();
            case TOXIC -> ModItems.SCORP_STING_UNDEAD.get();
        };
    }

    private static Item eggItemFor(ManticoreVariant variant) {
        return switch (variant) {
            case PLAIN -> ModItems.PLAIN_MANTICORE_EGG.get();
            case DARK -> ModItems.DARK_MANTICORE_EGG.get();
            case FROST -> ModItems.FROST_MANTICORE_EGG.get();
            case FIRE -> ModItems.FIRE_MANTICORE_EGG.get();
            case TOXIC -> ModItems.TOXIC_MANTICORE_EGG.get();
        };
    }

    public boolean isSoaring() {
        BlockPos pos = BlockPos.containing(this.getX(), this.getY() - 0.2D, this.getZ());
        return this.level().getBlockState(pos).isAir();
    }

    private void updateFlight() {
        if (this.getControllingPassenger() instanceof Player || this.isOrderedToSit()) {
            huntingFlying = false;
            return;
        }

        LivingEntity target = this.getTarget();
        boolean wantsToHunt = target != null && target.getY() > this.getY() + 1.5D;

        if (!huntingFlying && wantsToHunt) {
            huntingFlying = true;
        } else if (huntingFlying && (target == null || target.getY() <= this.getY() + 0.5D)) {
            huntingFlying = false;
        }

        this.setNoGravity(huntingFlying);

        if (huntingFlying && target != null) {
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            float yaw = (float) (Mth.atan2(dz, dx) * (180D / Math.PI)) - 90.0F;
            this.setYRot(yaw);
            this.yBodyRot = yaw;
            this.yHeadRot = yaw;

            Vec3 toTarget = new Vec3(dx,
                    (target.getY() + target.getBbHeight() * 0.5D) - this.getY(),
                    dz);
            double dist = toTarget.length();
            if (dist > 0.5D) {
                Vec3 dir = toTarget.normalize().scale(0.06D);
                Vec3 newMotion = this.getDeltaMovement().scale(0.9D).add(dir);
                double maxSpeed = 0.35D;
                double speedSqr = newMotion.horizontalDistanceSqr();
                if (speedSqr > maxSpeed * maxSpeed) {
                    double scale = maxSpeed / Math.sqrt(speedSqr);
                    newMotion = new Vec3(newMotion.x * scale, newMotion.y, newMotion.z * scale);
                }
                this.setDeltaMovement(newMotion);
            }
        } else if (!this.onGround()) {
            if (this.getDeltaMovement().y < 0) {
                this.setDeltaMovement(this.getDeltaMovement().multiply(1D, 0.6D, 1D));
            }
        }
    }

    private void applyWaterBuoyancy() {
        if (this.isInWater() && !this.isVehicle()) {
            double submergedFraction = this.getFluidHeight(FluidTags.WATER);
            if (this.getDeltaMovement().y < 0 && !this.onGround() && submergedFraction >= 0.5) {
                this.setDeltaMovement(this.getDeltaMovement().multiply(1, 0.0, 1));
            }
        }
    }

    private void applyLavaBuoyancy() {
        if (this.isInLava() && !this.isVehicle()) {
            double submergedFraction = this.getFluidHeight(FluidTags.LAVA);
            if (this.getDeltaMovement().y < 0 && !this.onGround() && submergedFraction >= 0.5) {
                this.setDeltaMovement(this.getDeltaMovement().multiply(1, 0.0, 1));
            }
        }
    }

    @Override
    public float getAgeScale() {
        return 1.0F; // Growth is fully handled by the SCALE attribute
    }

    @Override
    public void updateGrowthScale() {
        this.growth.tick(this);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.growth.tick(this);
        if (!this.level().isClientSide) {
            if (!this.isTame() && this.level().getDifficulty() == Difficulty.PEACEFUL) {
                this.discard();
                return;
            }

            tickIdleCounters();
            updateFlight();
            applyWaterBuoyancy();
            applyLavaBuoyancy();
        }
    }

    private void tickIdleCounters() {
        int tail = this.entityData.get(DATA_TAIL_TICKS);
        if (tail > 0 && ++tail > TAIL_ANIMATION_TICKS) {
            tail = 0;
        }
        if (tail == 0 && this.random.nextInt(IDLE_ANIMATION_ODDS) == 0) {
            tail = 1;
        }
        this.entityData.set(DATA_TAIL_TICKS, tail);

        int mouth = this.entityData.get(DATA_MOUTH_TICKS);
        if (mouth > 0 && ++mouth > MOUTH_ANIMATION_TICKS) {
            mouth = 0;
        }
        this.entityData.set(DATA_MOUTH_TICKS, mouth);

        int sting = this.entityData.get(DATA_STING_TICKS);
        if (sting > 0 && ++sting > STING_ANIM_TICKS) {
            sting = 0;
        }
        this.entityData.set(DATA_STING_TICKS, sting);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return null;
    }

    // ---------------------------------------------------------------------
    // Pet Amulet / Fish Net storage
    // ---------------------------------------------------------------------

    /** Restores the data saved by {@link #buildAmuletTag} when a Pet Amulet releases this pet. */
    @Override
    public void restoreFromStorage(CompoundTag tag) {
        this.setVariant(ManticoreVariant.valueOf(tag.getString("ManticoreVariant")));
        PetStorageTags.restoreCommon(tag, this);
    }

    /** The fire manticore shields its rider from fire. */
    @Override
    public boolean protectsRiderFromFire() {
        return getVariant() == ManticoreVariant.FIRE;
    }
}
