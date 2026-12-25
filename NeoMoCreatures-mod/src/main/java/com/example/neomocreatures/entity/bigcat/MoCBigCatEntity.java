package com.example.neomocreatures.entity.bigcat;

import static com.example.neomocreatures.util.MoCInventoryUtil.shrinkUnlessCreative;

import java.util.UUID;

import javax.annotation.Nullable;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.entity.AgeGrowthScaler;
import com.example.neomocreatures.entity.AscendingMount;
import com.example.neomocreatures.entity.DescendingMount;
import com.example.neomocreatures.entity.EquippedPet;
import com.example.neomocreatures.entity.GrowthScaled;
import com.example.neomocreatures.entity.SaddledMount;
import com.example.neomocreatures.entity.StorablePet;
import com.example.neomocreatures.entity.VariantGroupData;
import com.example.neomocreatures.entity.ai.DefendYoungGoal;
import com.example.neomocreatures.entity.ai.HuntingRules;
import com.example.neomocreatures.entity.ai.OwnerDefense;
import com.example.neomocreatures.entity.ai.YoungDefender;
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
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Step 2 port of drzhark.mocreatures.entity.hunter.MoCEntity{Lion,Tiger,
 * Leopard,Panther}: the full 8-species roster (with real per-species
 * health/damage from the original source), the lion's mane, and the wiki's
 * hunting behavior — wild adults actively hunt players AND small animals,
 * then go neutral for a while after a kill until hungry again. Taming,
 * saddle, and chest still come in later steps.
 */
public class MoCBigCatEntity extends TamableAnimal implements GrowthScaled, PlayerRideableJumping,
        HasCustomInventoryScreen, StorablePet, AscendingMount, DescendingMount, EquippedPet, SaddledMount, YoungDefender {

    private static final float BABY_SCALE = 0.5F;
    private static final double SPRINT_SPEED_BONUS = 0.15D;
    /** How long it stays "fed" and ignores prey after a kill — 5 minutes. */
    private static final int HUNGER_COOLDOWN_TICKS = 6000;
    /** Independent of BABY_SCALE (which only affects the visual model) — this is purely the collision box size. */
    private static final float BABY_HITBOX_SCALE = 0.75F;
    private static final double EAT_NEARBY_ITEM_RANGE = 12.0D;
    private static final float RIDER_HEIGHT = 0.4F;
    private static final float RIDER_FORWARD = 0F;
    /** Vertical impulse for the fixed 2.7-block jump — winged cats (later step) won't get this at all. */
    private static final float JUMP_VELOCITY = 0.62F;
    private static final int WING_TRANSFORM_DURATION_TICKS = 100;
    private static final int WING_TRANSFORM_SOUND_TICKS = 60;
    private static final float RIDDEN_FLYER_FRICTION = 0.93F;
    private static final float RIDDEN_FLYER_MOVE_SPEED = RIDDEN_FLYER_FRICTION / 10F;
    private static final double RIDDEN_ASCEND_THRUST = 0.15D;
    private static final double RIDDEN_DESCEND_THRUST = 0.3D;
    private static final double RIDDEN_FLYER_FALL_SPEED = 0.6D;
    private static final double RIDDEN_FLYER_GRAVITY_PULL = 0.02D;
    private static final int WING_FLAP_BURST_TICKS = 20;
    private static final int SAFE_FALL_BLOCKS = 3;

    private static final int CHEST_SLOTS = 9;
    private static final double BASE_FOLLOW_RANGE = 24.0D;
    private static final double BASE_MAX_HEALTH = 30.0D;
    private static final double BASE_MOVEMENT_SPEED = 0.25D;
    private static final double BASE_ATTACK_DAMAGE = 6.0D;
    /** Squared horizontal speed under which the hazard check is skipped. */
    private static final double HAZARD_CHECK_MIN_MOTION_SQR = 0.0004D;

    // Idle animation timers (read client-side by MoCBigCatModel).
    private static final int TAIL_ANIMATION_TICKS = 10;
    /** 1 in N chance per tick that the idle tail swish starts. */
    private static final int TAIL_SWISH_ODDS = 250;
    private static final int MOUTH_ANIMATION_TICKS = 30;
    private static final float LIGER_RIDER_HEIGHT_BONUS = 0.2F;


    private static final EntityDataAccessor<Integer> DATA_VARIANT =
            SynchedEntityData.defineId(MoCBigCatEntity.class, EntityDataSerializers.INT);
    /** Mouth-open animation ticks for roaring/hurting — same pattern as the wyvern's bite ticks. */
    private static final EntityDataAccessor<Integer> DATA_MOUTH_TICKS =
            SynchedEntityData.defineId(MoCBigCatEntity.class, EntityDataSerializers.INT);
    /** Idle tail-swish ticks, server-driven and synced. */
    private static final EntityDataAccessor<Integer> DATA_TAIL_TICKS =
            SynchedEntityData.defineId(MoCBigCatEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_HAS_EATEN =
            SynchedEntityData.defineId(MoCBigCatEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_HAS_MEDALLION =
            SynchedEntityData.defineId(MoCBigCatEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_SITTING_SYNCED =
            SynchedEntityData.defineId(MoCBigCatEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_GHOST =
            SynchedEntityData.defineId(MoCBigCatEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_SADDLED =
            SynchedEntityData.defineId(MoCBigCatEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_HAS_CHEST =
            SynchedEntityData.defineId(MoCBigCatEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_HAS_WINGS =
            SynchedEntityData.defineId(MoCBigCatEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_WING_FLAP_TICKS =
            SynchedEntityData.defineId(MoCBigCatEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_TRANSFORM_TICKS =
            SynchedEntityData.defineId(MoCBigCatEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_FLYING =
            SynchedEntityData.defineId(MoCBigCatEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_ASCEND_HELD =
            SynchedEntityData.defineId(MoCBigCatEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_DESCEND_HELD =
            SynchedEntityData.defineId(MoCBigCatEntity.class, EntityDataSerializers.BOOLEAN);


    /** Ticks left before it's hungry again and resumes hunting — 0 means "hungry, will hunt". */
    private int hungerCooldown;

    private DefendYoungGoal defendYoungGoal;

    private final SimpleContainer chestInventory = new MountChestContainer(this, CHEST_SLOTS);
    @Nullable
    private ResourceLocation saddleItemId;

    public MoCBigCatEntity(EntityType<? extends MoCBigCatEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        this.defendYoungGoal = new DefendYoungGoal(this);
        this.targetSelector.addGoal(1, this.defendYoungGoal);
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        OwnerDefense.addGoals(this.targetSelector, this);
        // Wild adult big cats actively hunt players AND smaller animals (per the
        // wiki: "from mobs as small as ants to as large as deer, including the
        // player") until they've made a kill, then go neutral until hungry again.
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true, this::canHunt));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, true, this::canHuntAnimal));
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        return OwnerDefense.wantsToAttack(target, owner);
    }

    @Override
    public void defendYoung(LivingEntity attacker) {
        this.defendYoungGoal.alert(attacker);
    }

    private boolean canHunt(@Nullable LivingEntity target) {
        return !this.isTame() && !this.isBaby() && this.hungerCooldown <= 0;
    }

    private boolean canHuntAnimal(@Nullable LivingEntity target) {
        return canHunt(target) && HuntingRules.isPrey(ModTags.BIG_CAT_PREY, target);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isBaby() && source.is(DamageTypes.IN_WALL)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Shared owner interactions: rename with a book and capture with a Pet Amulet.
        InteractionResult shared = PetInteractionUtil.tryOwnerBookOrAmulet(this, player, hand, this::buildAmuletTag);
        if (shared != InteractionResult.PASS) {
            return shared;
        }

        // Each step returns null when it does not apply, so the next one is tried.
        // Keep the whip first: it also blocks mounting while held, simply because it runs first.
        InteractionResult result = tryWhip(player, stack);
        if (result == null) {
            result = tryFeedingInteractions(player, stack);
        }
        if (result == null) {
            result = tryWingEssence(player, stack);
        }
        if (result == null) {
            result = tryEquip(player, stack);
        }
        if (result == null) {
            // Shears remove the saddle. The chest can't be removed by shears, only by death or a pet amulet.
            result = MountInteractionUtil.tryRemoveSaddle(this, player, stack, false);
        }
        if (result == null) {
            result = tryRideOrOpenChest(player);
        }
        return result != null ? result : super.mobInteract(player, hand);
    }

    /** The whip toggles sitting on a tamed cat. */
    private InteractionResult tryWhip(Player player, ItemStack stack) {
        // Only the owner can order the cat to sit or stand.
        if (this.isTame() && this.isOwnedBy(player) && stack.is(ModTags.WHIPS)) {
            if (!this.level().isClientSide) {
                setSitting(!isSittingSynced());
                this.setTarget(null);
                this.getNavigation().stop();
                PetInteractionUtil.useWhip(this, player, stack);
            }
            return InteractionResult.SUCCESS;
        }
        return null;
    }

    /** Taming a fed cub with the medallion, healing food and breeding food. */
    private InteractionResult tryFeedingInteractions(Player player, ItemStack stack) {
        if (!this.isTame() && this.isBaby() && hasEaten() && stack.is(ModItems.MEDALLION.get())) {
            if (!this.level().isClientSide) {
                this.tame(player);
                this.entityData.set(DATA_HAS_MEDALLION, true);
                setSitting(false);
                shrinkUnlessCreative(player, stack);
                NamingHelper.promptRename(this, player.getUUID());
            }
            return InteractionResult.SUCCESS;
        }

        if (this.isTame() && isCarnivoreFood(stack) && this.getHealth() < this.getMaxHealth()) {
            if (!this.level().isClientSide) {
                this.playSound(ModSounds.HORSE_EATING.get(), 1.0F, 1.0F);
                this.heal(this.getMaxHealth());
                shrinkUnlessCreative(player, stack);
            }
            return InteractionResult.SUCCESS;
        }

        if (this.isTame() && !this.isBaby() && !isSterile()
                && !this.isInLove() && isBreedingFood(stack)) {
            if (!this.level().isClientSide) {
                this.playSound(ModSounds.HORSE_EATING.get(), 1.0F, 1.0F);
                this.setInLove(player);
                shrinkUnlessCreative(player, stack);
            }
            return InteractionResult.SUCCESS;
        }
        return null;
    }

    /** Darkness or light essence gives wings to the variants that can have them. */
    private InteractionResult tryWingEssence(Player player, ItemStack stack) {
        if (!(this.isTame() && this.isOwnedBy(player) && !hasWings() && !isTransforming())) {
            return null;
        }

        boolean darknessWings = stack.is(ModItems.ESSENCE_OF_DARKNESS.get()) && getVariant().canGetDarknessWings();
        boolean lightWings = stack.is(ModItems.ESSENCE_OF_LIGHT.get()) && getVariant().canGetLightWings();
        if (darknessWings || lightWings) {
            if (!this.level().isClientSide) {
                startWingTransform();
            }
            useEssence(player, stack);
            return InteractionResult.SUCCESS;
        }
        return null;
    }

    /** Saddle and chest. */
    private InteractionResult tryEquip(Player player, ItemStack stack) {
        InteractionResult saddle = MountInteractionUtil.tryEquipSaddle(this, player, stack);
        if (saddle != null) {
            return saddle;
        }

        if (this.isTame() && this.isOwnedBy(player) && !this.isBaby() && !hasChest()
                && stack.is(Items.CHEST)) {
            if (!this.level().isClientSide) {
                setHasChest(true);
                this.playSound(SoundEvents.DONKEY_CHEST, 1.0F, 1.0F);
                shrinkUnlessCreative(player, stack);
            }
            return InteractionResult.SUCCESS;
        }
        return null;
    }

    /** Mount when saddled, or open the chest when sneaking. */
    private InteractionResult tryRideOrOpenChest(Player player) {
        // Anyone can mount a saddled cat, same as a horse.
        if (isSaddled() && !this.isBaby() && !this.isVehicle() && !player.isSecondaryUseActive()) {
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
        return null;
    }

    public void setSitting(boolean sitting) {
        this.setOrderedToSit(sitting);
        this.entityData.set(DATA_SITTING_SYNCED, sitting);
    }

    private void openChestMenu(Player player) {
        if (player instanceof ServerPlayer serverPlayer && this.chestInventory.stillValid(player)) {
            Component title = this.hasCustomName()
                    ? this.getDisplayName().copy().append(" Storage")
                    : Component.literal("Big Cat Storage");
            serverPlayer.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new ChestMenu(
                            MenuType.GENERIC_9x1, id, inv, this.chestInventory, 1),
                    title));
        }
    }

    /** E while riding opens the chest instead of the player's own inventory — same hook the wyvern/elephant use. */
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

    /** Wild cubs auto-eat dropped porkchop/raw fish left nearby — the first step of taming. */
    private void tickEatNearbyFood() {
        if (this.isTame() || !this.isBaby() || hasEaten()) {
            return;
        }
        ItemEntity nearestFood = null;
        double nearestDistSqr = EAT_NEARBY_ITEM_RANGE * EAT_NEARBY_ITEM_RANGE;
        for (ItemEntity itemEntity : this.level().getEntitiesOfClass(
                ItemEntity.class, this.getBoundingBox().inflate(EAT_NEARBY_ITEM_RANGE))) {
            if (!isCarnivoreFood(itemEntity.getItem())) {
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
        this.playSound(ModSounds.HORSE_EATING.get(), 1.0F, 1.0F);
        setHasEaten(true);
    }

    /** Countdown for the wing essence: drinking sound already played on use, transform sound partway, wings appear at the end. */
    private void tickWingTransform() {
        if (!isTransforming()) {
            return;
        }
        int ticks = getTransformTicks() - 1;
        this.entityData.set(DATA_TRANSFORM_TICKS, ticks);
        if (ticks == WING_TRANSFORM_SOUND_TICKS) {
            this.playSound(ModSounds.HORSE_TRANSFORM.get(), 1.0F, 1.0F);
        }
        if (ticks <= 0) {
            this.entityData.set(DATA_HAS_WINGS, true);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.FOLLOW_RANGE, BASE_FOLLOW_RANGE)
                .add(Attributes.MAX_HEALTH, BASE_MAX_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_MOVEMENT_SPEED)
                .add(Attributes.ATTACK_DAMAGE, BASE_ATTACK_DAMAGE)
                .add(Attributes.SCALE, 1.0D);
    }

    public static int getGrowthTicks(BigCatVariant variant) {
        return variant.getGrowthTicks();
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false; // Love mode is handled by hand in mobInteract below, not vanilla's automatic feeding.
    }

    private static boolean isBreedingFood(ItemStack stack) {
        return stack.is(ModTags.BIG_CAT_BREEDING_FOOD);
    }

    /** Winged, ghost, and every hybrid are sterile — can never enter love mode at all. */
    private boolean isSterile() {
        return isGhost() || hasWings() || getVariant().isHybrid();
    }

    public static boolean isCarnivoreFood(ItemStack stack) {
        return stack.is(ModTags.BIG_CAT_FOOD);
    }

    public BigCatVariant getVariant() {
        return BigCatVariant.byId(this.entityData.get(DATA_VARIANT));
    }

    /** All big cats share one entity type, so the egg must be resolved from the variant. */
    @Override
    public ItemStack getPickResult() {
        Item egg = switch (getVariant()) {
            case LION_FEMALE, LION_MALE, WHITE_LION, WHITE_LION_FEMALE -> ModItems.LION_SPAWN_EGG.get();
            case TIGER, WHITE_TIGER -> ModItems.TIGER_SPAWN_EGG.get();
            case LEOPARD, SNOW_LEOPARD -> ModItems.LEOPARD_SPAWN_EGG.get();
            case PANTHER -> ModItems.PANTHER_SPAWN_EGG.get();
            case LIGER -> ModItems.LIGER_SPAWN_EGG.get();
            case LIARD -> ModItems.LIARD_SPAWN_EGG.get();
            case LEOGER -> ModItems.LEOGER_SPAWN_EGG.get();
            case LITHER -> ModItems.LITHER_SPAWN_EGG.get();
            case PANTHARD -> ModItems.PANTHARD_SPAWN_EGG.get();
            case PANTHGER -> ModItems.PANTHGER_SPAWN_EGG.get();
        };
        return new ItemStack(egg);
    }

    public boolean hasEaten() {
        return this.entityData.get(DATA_HAS_EATEN);
    }

    private void setHasEaten(boolean flag) {
        this.entityData.set(DATA_HAS_EATEN, flag);
    }

    public boolean hasMedallion() {
        return this.entityData.get(DATA_HAS_MEDALLION);
    }

    public void setMedallion(boolean value) {
        this.entityData.set(DATA_HAS_MEDALLION, value);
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

    public boolean hasWings() {
        return this.entityData.get(DATA_HAS_WINGS);
    }

    public void setWings(boolean wings) {
        this.entityData.set(DATA_HAS_WINGS, wings);
    }

    public boolean getIsFlying() {
        return this.entityData.get(DATA_FLYING);
    }

    public void setIsFlying(boolean flying) {
        this.entityData.set(DATA_FLYING, flying);
        this.setNoGravity(flying);
    }

    public boolean isOnAir() {
        return !this.onGround() && !this.isInWater() && !this.isInLava();
    }

    public boolean isAirborne() {
        return !this.onGround() && (isOnAir() || getIsFlying());
    }

    public boolean isGliding() {
        return isAirborne() && this.getDeltaMovement().y < -0.03D;
    }

    public boolean isAirborneFlapping() {
        return isAirborne() && !isGliding();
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

    public boolean isTransforming() {
        return this.entityData.get(DATA_TRANSFORM_TICKS) > 0;
    }

    public int getTransformTicks() {
        return this.entityData.get(DATA_TRANSFORM_TICKS);
    }

    private void startWingTransform() {
        this.entityData.set(DATA_TRANSFORM_TICKS, WING_TRANSFORM_DURATION_TICKS);
    }

    public boolean isGhost() {
        return this.entityData.get(DATA_GHOST);
    }

    private void setGhost(boolean ghost) {
        this.entityData.set(DATA_GHOST, ghost);
    }

    public boolean isSittingSynced() {
        return this.entityData.get(DATA_SITTING_SYNCED);
    }

    /** Also re-applies the species' max health/attack and heals to full — only meant to be called once, at spawn. */
    public void setVariant(BigCatVariant variant) {
        this.entityData.set(DATA_VARIANT, variant.getId());
        AttributeInstance maxHealthAttr = this.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealthAttr != null) {
            maxHealthAttr.setBaseValue(variant.getMaxHealth());
        }
        AttributeInstance damageAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (damageAttr != null) {
            damageAttr.setBaseValue(variant.getAttackDamage());
        }
        this.setHealth(this.getMaxHealth());
    }

    @Override
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            MobSpawnType spawnReason,
            @Nullable SpawnGroupData spawnGroupData) {
        SpawnGroupData resultGroupData = null;

        if (spawnReason == MobSpawnType.NATURAL
                || spawnReason == MobSpawnType.CHUNK_GENERATION) {
            VariantGroupData<BigCatWildFamily> group = VariantGroupData.of(spawnGroupData, BigCatWildFamily.class,
                    () -> BigCatWildFamily.forBiome(level.getBiome(this.blockPosition()), this.random));
            resultGroupData = group;
            setVariant(group.variant().rollVariant(this.random));
        } else {
            setVariant(BigCatVariant.randomLion(this.random)); // /summon, mob spawner, etc.
        }

        if (this.random.nextInt(4) == 0) {
            this.setAge(-getVariant().getGrowthTicks());
        }

        // Never forward our own custom SpawnGroupData into AgeableMob's finalizeSpawn —
        // it casts it internally without checking the type and crashes on anything else.
        // Let it run its own "baby chance" logic on fresh data (null), and return OURS
        // separately so the rest of the pack keeps getting the right family.
        super.finalizeSpawn(level, difficulty, spawnReason, null);
        return resultGroupData;
    }

    public static boolean isSnowyBiome(LevelReader level, BlockPos pos) {
        return level.getBiome(pos).value().getBaseTemperature() <= 0.15F;
    }

    public int getMouthTicks() {
        return this.entityData.get(DATA_MOUTH_TICKS);
    }

    private void openMouth() {
        if (this.entityData.get(DATA_MOUTH_TICKS) == 0) {
            this.entityData.set(DATA_MOUTH_TICKS, 1);
        }
    }

    /** Mouth-open animation + horse's drinking sound, shared by both essences. */
    private void useEssence(Player player, ItemStack stack) {
        openMouth();
        if (!this.level().isClientSide) {
            this.playSound(ModSounds.HORSE_DRINKING.get(), 1.0F, 1.0F);
            shrinkUnlessCreative(player, stack);
            if (!player.getInventory().add(new ItemStack(Items.GLASS_BOTTLE))) {
                player.drop(new ItemStack(Items.GLASS_BOTTLE), false);
            }
        }
    }

    public int getTailTicks() {
        return this.entityData.get(DATA_TAIL_TICKS);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, BigCatVariant.LION_FEMALE.getId());
        builder.define(DATA_MOUTH_TICKS, 0);
        builder.define(DATA_TAIL_TICKS, 0);
        builder.define(DATA_HAS_EATEN, false);
        builder.define(DATA_HAS_MEDALLION, false);
        builder.define(DATA_SITTING_SYNCED, false);
        builder.define(DATA_GHOST, false);
        builder.define(DATA_SADDLED, false);
        builder.define(DATA_HAS_CHEST, false);
        builder.define(DATA_HAS_WINGS, false);
        builder.define(DATA_TRANSFORM_TICKS, 0);
        builder.define(DATA_FLYING, false);
        builder.define(DATA_ASCEND_HELD, false);
        builder.define(DATA_DESCEND_HELD, false);
        builder.define(DATA_WING_FLAP_TICKS, 0);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("BigCatVariant", getVariant().name());
        tag.putInt("HungerCooldown", this.hungerCooldown);
        tag.putBoolean("BigCatHasEaten", hasEaten());
        tag.putBoolean("BigCatHasMedallion", hasMedallion());
        tag.putBoolean("BigCatSittingSynced", isSittingSynced());
        tag.putBoolean("BigCatGhost", isGhost());
        tag.putBoolean("BigCatSaddled", isSaddled());
        if (this.saddleItemId != null) {
            tag.putString("BigCatSaddleItem", this.saddleItemId.toString());
        }
        tag.putBoolean("BigCatHasChest", hasChest());
        if (hasChest()) {
            tag.put("BigCatChestItems", MoCInventoryUtil.saveSlots(chestInventory, this.registryAccess()));
        }
        tag.putBoolean("BigCatWings", hasWings());
        tag.putBoolean("BigCatFlying", getIsFlying());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("BigCatVariant", Tag.TAG_STRING)) {
            try {
                setVariant(BigCatVariant.valueOf(tag.getString("BigCatVariant")));
            } catch (IllegalArgumentException ignored) {
            }
        }
        if (tag.contains("HungerCooldown")) {
            this.hungerCooldown = tag.getInt("HungerCooldown");
        }
        if (tag.contains("BigCatHasEaten")) {
            setHasEaten(tag.getBoolean("BigCatHasEaten"));
        }
        if (tag.contains("BigCatHasMedallion")) {
            this.entityData.set(DATA_HAS_MEDALLION, tag.getBoolean("BigCatHasMedallion"));
        }
        if (tag.contains("BigCatSittingSynced")) {
            this.setSitting(tag.getBoolean("BigCatSittingSynced"));
        }
        if (tag.contains("BigCatGhost")) {
            setGhost(tag.getBoolean("BigCatGhost"));
        }
        if (tag.contains("BigCatSaddled")) {
            setSaddled(tag.getBoolean("BigCatSaddled"));
        }
        if (tag.contains("BigCatSaddleItem", Tag.TAG_STRING)) {
            this.saddleItemId = ResourceLocation.parse(tag.getString("BigCatSaddleItem"));
        }
        if (tag.contains("BigCatHasChest")) {
            setHasChest(tag.getBoolean("BigCatHasChest"));
        }
        if (tag.contains("BigCatChestItems", Tag.TAG_LIST)) {
            MoCInventoryUtil.loadSlots(chestInventory, tag.getList("BigCatChestItems", Tag.TAG_COMPOUND), this.registryAccess());
        }
        if (tag.contains("BigCatWings")) {
            this.entityData.set(DATA_HAS_WINGS, tag.getBoolean("BigCatWings"));
        }
        if (tag.contains("BigCatFlying")) {
            setIsFlying(tag.getBoolean("BigCatFlying"));
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt && target instanceof LivingEntity living && !living.isAlive()) {
            // Made a kill — go neutral for a while instead of immediately hunting again.
            this.hungerCooldown = HUNGER_COOLDOWN_TICKS;
            this.setTarget(null);
        }
        return hurt;
    }

    @Override
    protected AABB makeBoundingBox() {
        if (this.isBaby()) {
            EntityDimensions babyDimensions =
                    this.getType().getDimensions().scale(BABY_HITBOX_SCALE);
            return babyDimensions.makeBoundingBox(this.position());
        }
        return super.makeBoundingBox();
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
        openMouth();
        return this.isBaby() ? ModSounds.BIG_CAT_DEATH_BABY.get()
                : ModSounds.BIG_CAT_DEATH.get();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.growth.tick(this, getVariant().getGrowthTicks(), BABY_SCALE, (float) getVariant().getRenderScale());
        if (!this.level().isClientSide) {
            tickIdleCounters();
            tickSprintSpeed();
            if (MoCTickUtil.isScanTick(this, MoCTickUtil.FOOD_SCAN_INTERVAL)) {
                tickEatNearbyFood();
            }
            tickWingTransform();
            tickWingedFlight();
            avoidHazardsAhead();
            if (this.hungerCooldown > 0) {
                this.hungerCooldown--;
            }
        }
    }

    /** Wing-flap sound + no-target glide-down, only relevant once winged — same behavior the wyvern has. */
    private void tickWingedFlight() {
        if (!hasWings()) {
            return;
        }
        if (!getIsFlying() && !this.isSittingSynced() && isOnAir() && this.getDeltaMovement().y < 0.0D) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0D, 0.6D, 1.0D));
        }
        if (this.isOrderedToSit() && getIsFlying()) {
            setIsFlying(false);
        }

        if (getIsFlying() && this.isVehicle() && isAscendHeld()) {
            int flapCounter = this.entityData.get(DATA_WING_FLAP_TICKS);
            if (++flapCounter > WING_FLAP_BURST_TICKS) {
                flapCounter = 0;
            }
            this.entityData.set(DATA_WING_FLAP_TICKS, flapCounter);
            if (flapCounter == 5) {
                this.playSound(ModSounds.HORSE_WING_FLAP.get(), 0.4F, 1.0F);
            }
        } else {
            this.entityData.set(DATA_WING_FLAP_TICKS, 0);
        }

        if (getIsFlying() && !this.isVehicle()) {
            Vec3 motion = this.getDeltaMovement();
            double newY = Math.max(motion.y - 0.03D, -0.25D);
            this.setDeltaMovement(motion.x, newY, motion.z);
            if (this.onGround()) {
                setIsFlying(false);
            }
        }
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide) {
            trySpawnGhost();
        }
        super.die(source);
    }

    @Override
    public void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHitByPlayer) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHitByPlayer);
        dropAllEquipment();
        dropCombatLoot(level, recentlyHitByPlayer);
    }

    /** Medallion/saddle/chest always drop if present, regardless of who killed it. Never affected by Looting. */
    @Override
    public void dropAllEquipment() {
        dropAllEquipment(true);
    }

    private void dropAllEquipment(boolean includeMedallion) {
        if (includeMedallion && hasMedallion()) {
            this.spawnAtLocation(new ItemStack(ModItems.MEDALLION.get()));
            this.entityData.set(DATA_HAS_MEDALLION, false);
        }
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

    /** Snapshot used to restore this big cat later from a filled Pet Amulet. */
    private CompoundTag buildAmuletTag(UUID owner) {
        CompoundTag tag = new CompoundTag();
        tag.putString("BigCatVariant", getVariant().name());
        PetStorageTags.writeCommon(tag, this, owner);
        tag.putBoolean("Wings", hasWings());
        tag.putBoolean("Medallion", hasMedallion());
        return tag;
    }

    /** On amulet capture the saddle/chest drop on the ground, but the medallion travels with the cat. */
    @Override
    public void dropEquipmentForCapture() {
        dropAllEquipment(false);
    }

    private void dropCombatLoot(ServerLevel level, boolean recentlyHitByPlayer) {
        LivingEntity killer = this.getLastHurtByMob();
        if (!MoCLootUtil.isKilledByPlayerOrTamedWolf(recentlyHitByPlayer, killer)) {
            return;
        }

        MoCExperienceUtil.dropExperienceOrb(level, this, MoCExperienceUtil.rollStandardXp(this.random));

        int lootingLevel = MoCLootUtil.getLootingLevel(killer);

        MoCLootUtil.dropItems(this, ModItems.BIG_CAT_CLAW.get(), MoCLootUtil.rollWithFlatLooting(this.random, 3, lootingLevel, 5));
    }

    /** 25% chance that a tamed big cat leaves a translucent ghost of its own variant when it dies. */
    private void trySpawnGhost() {
        if (!this.isTame() || isGhost() || hasWings() || this.random.nextInt(4) != 0) {
            return;
        }
        MoCBigCatEntity ghost = (MoCBigCatEntity) this.getType().create(this.level());
        if (ghost == null) {
            return;
        }
        ghost.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0F);
        ghost.setVariant(getVariant());
        ghost.setGhost(true);
        ghost.setTame(true, false);
        ghost.setOwnerUUID(this.getOwnerUUID());
        ghost.setAge(0);
        this.level().addFreshEntity(ghost);
        ghost.playSound(ModSounds.BIG_CAT_AMBIENT.get(), 1.0F, 1.0F);
        NamingHelper.promptRename(ghost, this.getOwnerUUID());
    }

    private static final ResourceLocation SPRINT_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(
                    NeoMoCreatures.MODID, "big_cat_sprint");

    /** Wild hunting or a tamed cat chasing its target moves noticeably faster — matches the original's isSprinting() bonus. */
    private void tickSprintSpeed() {
        AttributeInstance speedAttr = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr == null) {
            return;
        }
        boolean sprinting = this.getTarget() != null;
        boolean hasBonus = speedAttr.getModifier(SPRINT_MODIFIER_ID) != null;
        if (sprinting && !hasBonus) {
            speedAttr.addTransientModifier(new AttributeModifier(
                    SPRINT_MODIFIER_ID, SPRINT_SPEED_BONUS, AttributeModifier.Operation.ADD_VALUE));
        } else if (!sprinting && hasBonus) {
            speedAttr.removeModifier(SPRINT_MODIFIER_ID);
        }
    }

    /**
     * Checks the block directly ahead in its current walking direction and stops
     * dead before stepping into water or off a drop tall enough to hurt it —
     * only while nobody's riding it (a rider's own choices aren't overridden).
     */
    private void avoidHazardsAhead() {
        if (this.isVehicle() || !this.onGround()) {
            return;
        }
        Vec3 motion = this.getDeltaMovement();
        if (motion.x * motion.x + motion.z * motion.z < HAZARD_CHECK_MIN_MOTION_SQR) {
            return;
        }
        Vec3 dir = new Vec3(motion.x, 0.0D, motion.z).normalize();
        BlockPos ahead = this.blockPosition()
                .offset((int) Math.round(dir.x), 0, (int) Math.round(dir.z));

        if (this.level().getFluidState(ahead).is(FluidTags.WATER)) {
            this.getNavigation().stop();
            this.setDeltaMovement(0.0D, motion.y, 0.0D);
            return;
        }

        BlockPos.MutableBlockPos check = ahead.below().mutable();
        int drop = 0;
        while (drop <= SAFE_FALL_BLOCKS && this.level().getBlockState(check).getCollisionShape(this.level(), check).isEmpty()) {
            check.move(0, -1, 0);
            drop++;
        }
        if (drop > SAFE_FALL_BLOCKS) {
            this.getNavigation().stop();
            this.setDeltaMovement(0.0D, motion.y, 0.0D);
        }
    }

    /** Random idle tail swish + the mouth-open animation timer. */
    private void tickIdleCounters() {
        int tail = this.entityData.get(DATA_TAIL_TICKS);
        if (tail > 0 && ++tail > TAIL_ANIMATION_TICKS) {
            tail = 0;
        }
        if (tail == 0 && this.random.nextInt(TAIL_SWISH_ODDS) == 0) {
            tail = 1;
        }
        this.entityData.set(DATA_TAIL_TICKS, tail);

        int mouth = this.entityData.get(DATA_MOUTH_TICKS);
        if (mouth > 0 && ++mouth > MOUTH_ANIMATION_TICKS) {
            mouth = 0;
        }
        this.entityData.set(DATA_MOUTH_TICKS, mouth);
    }

    private final AgeGrowthScaler growth = new AgeGrowthScaler();

    @Override
    public float getAgeScale() {
        return 1.0F; // Growth is fully handled by the SCALE attribute
    }

    @Override
    public void updateGrowthScale() {
        this.growth.tick(this, getVariant().getGrowthTicks(), BABY_SCALE, (float) getVariant().getRenderScale());
    }

    @Override
    public boolean canMate(Animal otherAnimal) {
        if (!(otherAnimal instanceof MoCBigCatEntity other) || other == this) {
            return false;
        }
        if (isSterile() || other.isSterile()) {
            return false;
        }
        if (!super.canMate(otherAnimal)) {
            return false;
        }
        return BigCatVariant.canBreedTogether(getVariant(), other.getVariant());
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        if (!(otherParent instanceof MoCBigCatEntity other)) {
            return null;
        }
        MoCBigCatEntity cub = ModEntities.MOC_BIG_CAT.get().create(level);
        if (cub == null) {
            return null;
        }
        cub.setVariant(BigCatVariant.rollOffspring(getVariant(), other.getVariant(), this.random));

        // Both parents are tamed (that's the only way they could breed at all) —
        // the cub is tamed to the same owner the instant it's born, per the wiki.
        UUID ownerId = this.getOwnerUUID() != null ? this.getOwnerUUID() : other.getOwnerUUID();
        if (ownerId != null) {
            cub.setTame(true, false);
            cub.setOwnerUUID(ownerId);
            NamingHelper.promptRename(cub, ownerId);
        }
        return cub;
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
        float extraHeight = getVariant() == BigCatVariant.LIGER ? LIGER_RIDER_HEIGHT_BONUS : 0F;
        double y = this.getY() + (RIDER_HEIGHT + extraHeight) * this.getScale();
        moveFunction.accept(passenger, x, y, z);
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        double vertical = hasWings() ? (isAscendHeld() ? 1.0D : (isDescendHeld() ? -1.0D : 0.0D)) : 0.0D;
        return new Vec3(player.xxa, vertical, player.zza);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        // One of the fastest mountable mobs — noticeably quicker than its own wandering/hunting pace.
        return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * 2.2F;
    }

    private float flyerFriction() {
        return 0.94F;
    }

    private void applyWaterBuoyancy() {
        if (this.isInWater() && !getIsFlying()) {
            double submergedFraction = this.getFluidHeight(FluidTags.WATER);
            if (this.getDeltaMovement().y < 0 && !this.onGround() && submergedFraction >= 0.5) {
                this.setDeltaMovement(this.getDeltaMovement().multiply(1, 0.0, 1));
            }
        }
    }

    private void applyLavaBuoyancy() {
        if (this.isInLava() && !getIsFlying()) {
            double submergedFraction = this.getFluidHeight(FluidTags.LAVA);
            if (this.getDeltaMovement().y < 0 && !this.onGround() && submergedFraction >= 0.5) {
                this.setDeltaMovement(this.getDeltaMovement().multiply(1, 0.0, 1));
            }
        }
    }

    @Override
    protected void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        MountInteractionUtil.alignWithRider(this, player, MountInteractionUtil.PITCH_HALF);

        if (!hasWings()) {
            return;
        }

        if (isAscendHeld()) {
            setIsFlying(true);
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, RIDDEN_ASCEND_THRUST, 0.0D));
        } else if (isDescendHeld()) {
            setIsFlying(true);
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -RIDDEN_DESCEND_THRUST, 0.0D));
        } else if (this.onGround()) {
            setIsFlying(false);
        } else {
            // No input at all while airborne and mounted — glide down, same as the wyvern with an idle rider.
            setIsFlying(true);
        }
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (!hasWings()) {
            applyWaterBuoyancy();
            applyLavaBuoyancy();
            super.travel(travelVector);
            return;
        }

        if (this.isVehicle() && this.getControllingPassenger() instanceof Player && getIsFlying()) {
            this.setNoGravity(true);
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
            return;
        }

        if (getIsFlying() && !this.isPassenger() && !this.isVehicle()) {
            if (this.isInWater()) {
                this.moveRelative(0.02F, travelVector);
                this.move(MoverType.SELF, this.getDeltaMovement());
                this.setDeltaMovement(this.getDeltaMovement().scale(0.8D));
            } else {
                this.moveRelative(this.getSpeed(), travelVector);
                this.move(MoverType.SELF, this.getDeltaMovement());
                this.setDeltaMovement(this.getDeltaMovement().scale(flyerFriction()));
            }
            this.fallDistance = 0.0F;
        } else {
            applyWaterBuoyancy();
            applyLavaBuoyancy();
            super.travel(travelVector);
        }
    }

    @Override
    public boolean canJump() {
        return isSaddled() && this.isVehicle() && !hasWings();
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return !hasWings() && !this.isBaby() && super.causeFallDamage(fallDistance, multiplier, source);
    }

    /** Fixed 2.7-block jump, no charge bar — same one-shot approach as the elephant's. */
    @Override
    public void onPlayerJump(int jumpPower) {
        if (jumpPower > 0 && (this.onGround() || this.isInWater() || this.isInLava())) {
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x, JUMP_VELOCITY, motion.z);
            this.hasImpulse = true;
        }
    }

    @Override
    public void handleStartJump(int jumpPower) {
        // No charge to release — the jump already happened in onPlayerJump().
    }

    @Override
    public void handleStopJump() {
        // Nothing to reset — no charge state is kept.
    }
    

    // ---------------------------------------------------------------------
    // Pet Amulet / Fish Net storage
    // ---------------------------------------------------------------------

    /** Restores the data saved by {@link #buildAmuletTag} when a Pet Amulet releases this pet. */
    @Override
    public void restoreFromStorage(CompoundTag tag) {
        this.setVariant(BigCatVariant.valueOf(tag.getString("BigCatVariant")));
        PetStorageTags.restoreCommon(tag, this);
        if (tag.getBoolean("Wings")) {
            this.setWings(true);
        }
        if (tag.getBoolean("Medallion")) {
            this.setMedallion(true);
        }
    }
}