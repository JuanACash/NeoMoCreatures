package com.example.neomocreatures.entity.chimpanzee;

import java.util.UUID;
import java.util.function.Predicate;

import javax.annotation.Nullable;

import com.example.neomocreatures.entity.AgeGrowthScaler;
import com.example.neomocreatures.entity.EquippedPet;
import com.example.neomocreatures.entity.GrowthScaled;
import com.example.neomocreatures.entity.StorablePet;
import com.example.neomocreatures.entity.ai.ConditionalPanicGoal;
import com.example.neomocreatures.entity.ai.OwnerDefense;
import com.example.neomocreatures.entity.chimpanzee.ai.ClimbOnAdultGoal;
import com.example.neomocreatures.entity.chimpanzee.ai.ClimbOnTargetPlayerGoal;
import com.example.neomocreatures.entity.chimpanzee.ai.ClingAttackGoal;
import com.example.neomocreatures.entity.chimpanzee.ai.ClingToPlayerGoal;
import com.example.neomocreatures.entity.chimpanzee.ai.DefendBabyChimpanzeeGoal;
import com.example.neomocreatures.entity.chimpanzee.ai.FollowOwnerAdultGoal;
import com.example.neomocreatures.entity.chimpanzee.ai.RideAdultGoal;
import com.example.neomocreatures.init.ModEntities;
import com.example.neomocreatures.init.ModItems;
import com.example.neomocreatures.init.ModSounds;
import com.example.neomocreatures.init.ModTags;
import com.example.neomocreatures.util.MoCInventoryUtil;
import com.example.neomocreatures.util.MoCLootUtil;
import com.example.neomocreatures.util.NamingHelper;
import com.example.neomocreatures.util.PetInteractionUtil;
import com.example.neomocreatures.util.PetStorageTags;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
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
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

/**
 * Chimpanzee: planned for the original Mo' Creatures but never released, so
 * there is no original code to port. Behaviour follows the only source that
 * exists (the wiki): neutral, attacks only when provoked. Babies never fight
 * and flee from players.
 * <p>
 * Extends {@link TamableAnimal} so taming can be added later without
 * re-registering the entity type or migrating saved data. Taming is
 * intentionally NOT implemented in this step.
 * <p>
 * A baby can ride an adult's back as a regular passenger; see {@link #isCarried()}.
 */
public class MoCChimpanzeeEntity extends TamableAnimal implements GrowthScaled, StorablePet, EquippedPet {

    private static final int GROWTH_TICKS = 24000;
    private static final float BABY_SCALE = 0.3F;
    private static final float ADULT_SCALE = 0.65F;
    private static final float BABY_FLEE_DISTANCE = 6.0F;
    private static final float HURT_VOLUME_MULTIPLIER = 1.5F;
    public static final String AMULET_KEY = "Chimpanzee";

    private static final double FOLLOW_SPEED = 1.1D;
    private static final float FOLLOW_START_DISTANCE = 8.0F;
    private static final float FOLLOW_STOP_DISTANCE = 2.0F;

    // Chance that a freshly spawned adult carries a baby on its back.
    private static final float BABY_ON_BACK_CHANCE = 0.25F;
    // Chance that a wild spawn (natural or chunk generation) is a baby of a random age.
    private static final float WILD_BABY_CHANCE = 0.25F;

    private static final String TAG_RESUME_ON_BACK = "ResumeOnOwnerBack";
    private static final double RESUME_MAX_DISTANCE_SQR = 16.0D * 16.0D;
    // Ticks to wait after the owner joins, so their client already knows this chimpanzee.
    private static final int RESUME_DELAY_TICKS = 0;

    // Back attachment of the carrier in blocks at scale 1; multiplied by the carrier's scale.
    private static final float CARRIED_BACK_HEIGHT = 0.89F;
    private static final float CARRIED_BACK_BEHIND = 0.4F;
    // Clinging to a player's back by stretched arms: the hands rest on the shoulders and the body
    // hangs behind the player. The two "units" values are in model units (1/16 block at the chimpanzee's scale).
    private static final float PLAYER_SHOULDER_HEIGHT = 1.35F;
    private static final float CLING_HAND_UNITS = 21.5F;
    private static final float CLING_DISTANCE_UNITS = 13.0F;
    private static final float CROUCH_DROP = 0.2F;
    private static final int CLIMB_COOLDOWN_TICKS = 600;
    // Ticks a wild chimpanzee waits after being dropped before it climbs on a player again.
    private static final int PLAYER_CLIMB_COOLDOWN_TICKS = 100;
    private static final double CLIMB_SPEED = 1.2D;
    private static final double CLIMB_SEARCH_RANGE = 10.0D;
    // A baby can ride only while it has at least this much growth left (negative age = ticks until adult).
    private static final int CARRY_MAX_AGE = -GROWTH_TICKS / 2;

    private static final EntityDataAccessor<Integer> DATA_CHEST_COUNT =
            SynchedEntityData.defineId(MoCChimpanzeeEntity.class, EntityDataSerializers.INT);

    private int climbCooldown;
    private boolean resumeOnOwnerBack;
    private int resumeWaitTicks;
    // Heading used to hang behind the player; it matches the body the player is drawn with.
    private float clingYaw;
    private float clingYawO;

    private final ChimpanzeeChestStorage chestStorage = new ChimpanzeeChestStorage(this);

    private final AgeGrowthScaler growth =
            new AgeGrowthScaler(GROWTH_TICKS, BABY_SCALE / ADULT_SCALE, ADULT_SCALE);

    public MoCChimpanzeeEntity(EntityType<? extends MoCChimpanzeeEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.FOLLOW_RANGE, 16.0D)
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.SCALE, ADULT_SCALE);
    }

    // ---------------------------------------------------------------------
    // Carrying a baby on the back
    // ---------------------------------------------------------------------

    /** True for a baby riding another chimpanzee's back. */
    public boolean isCarried() {
        return this.isBaby() && this.getVehicle() instanceof MoCChimpanzeeEntity;
    }

    /** A free baby may climb on an adult's back once its cooldown is over. */
    public boolean canClimbOnBack() {
        return this.isSmallEnoughToBeCarried() && !this.isPassenger() && this.climbCooldown <= 0;
    }

    /** Babies stop being carried once they have grown past the younger half of their growth. */
    public boolean isSmallEnoughToBeCarried() {
        return this.isBaby() && this.getAge() <= CARRY_MAX_AGE;
    }

    /** A free adult can carry a baby; a tamed adult only carries babies that are tamed too. */
    public boolean canCarry(MoCChimpanzeeEntity baby) {
        boolean free = !this.isBaby() && this.isAlive() && !this.isVehicle() && !this.hasChests()
                && !this.isOrderedToSit() && !this.isInSittingPose();
        return free && (!this.isTame() || baby.isTame());
    }

    // ---------------------------------------------------------------------
    // Storage chests
    // ---------------------------------------------------------------------

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CHEST_COUNT, 0);
    }

    public int getChestCount() {
        return this.entityData.get(DATA_CHEST_COUNT);
    }

    private void setChestCount(int count) {
        this.entityData.set(DATA_CHEST_COUNT, count);
    }

    public boolean hasChests() {
        return getChestCount() > 0;
    }

    /** Chest item: adds one chest to a tamed adult chimpanzee of the player. */
    private boolean tryEquipChest(Player player, ItemStack stack) {
        boolean canWear = this.isTame() && this.isOwnedBy(player) && !this.isBaby();
        if (!stack.is(Items.CHEST) || !canWear || getChestCount() >= ChimpanzeeChestStorage.MAX_CHESTS) {
            return false;
        }
        if (!this.level().isClientSide) {
            // A baby on the back would be in the chest's way, so it climbs down.
            this.ejectPassengers();
            setChestCount(getChestCount() + 1);
            this.playSound(SoundEvents.DONKEY_CHEST, 1.0F, 1.0F);
            MoCInventoryUtil.shrinkUnlessCreative(player, stack);
        }
        return true;
    }

    /** Sneak + right click opens the chests; only the owner, so nobody can steal the contents. */
    private boolean tryOpenChest(Player player) {
        if (!hasChests() || !this.isOwnedBy(player) || !player.isSecondaryUseActive()) {
            return false;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            openChestMenu(serverPlayer);
        }
        return true;
    }

    /** Opens the chests for the player; used by the sneak + right click and by the backpack key. */
    public void openChestMenu(ServerPlayer player) {
        Component title = this.hasCustomName()
                ? this.getDisplayName().copy().append(" Storage")
                : Component.literal("Chimpanzee Storage");
        this.chestStorage.openMenu(player, getChestCount(), title);
    }

    @Override
    public void dropAllEquipment() {
        this.chestStorage.dropAll(getChestCount(), this::spawnAtLocation);
        setChestCount(0);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.chestStorage.save(tag, getChestCount(), this.registryAccess());
        tag.putBoolean(TAG_RESUME_ON_BACK, this.resumeOnOwnerBack);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setChestCount(this.chestStorage.load(tag, this.registryAccess()));
        this.resumeOnOwnerBack = tag.getBoolean(TAG_RESUME_ON_BACK);
    }

    public void startClimbCooldown() {
        this.climbCooldown = CLIMB_COOLDOWN_TICKS;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction moveFunction) {
        if (!this.hasPassenger(passenger)) {
            return;
        }
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        float scale = this.getScale();
        double x = this.getX() + Mth.sin(yaw) * CARRIED_BACK_BEHIND * scale;
        double z = this.getZ() - Mth.cos(yaw) * CARRIED_BACK_BEHIND * scale;
        double y = this.getY() + CARRIED_BACK_HEIGHT * scale;
        moveFunction.accept(passenger, x, y, z);
        alignWithCarrier(passenger);
    }

    /** The carried baby always faces the same way as the adult. */
    private void alignWithCarrier(Entity passenger) {
        passenger.setYRot(this.yBodyRot);
        passenger.yRotO = this.yBodyRotO;
        if (passenger instanceof LivingEntity living) {
            living.yBodyRot = this.yBodyRot;
            living.yBodyRotO = this.yBodyRotO;
            living.yHeadRot = this.yBodyRot;
            living.yHeadRotO = this.yBodyRotO;
        }
    }

    // ---------------------------------------------------------------------
    // Clinging to a player's back
    // ---------------------------------------------------------------------

    /** True while this chimpanzee rides a player's back. */
    public boolean isOnPlayerBack() {
        return this.getVehicle() instanceof Player;
    }

    /**
     * The player offers its passenger point at the top of its hitbox; this offset moves the
     * chimpanzee down and behind the player so it ends up on the back.
     */
    @Override
    public Vec3 getVehicleAttachmentPoint(Entity vehicle) {
        Vec3 base = super.getVehicleAttachmentPoint(vehicle);
        if (!(vehicle instanceof Player player)) {
            return base;
        }
        float unit = this.getScale() / 16.0F;
        float height = PLAYER_SHOULDER_HEIGHT - CLING_HAND_UNITS * unit
                - (player.isCrouching() ? CROUCH_DROP : 0.0F);
        float behind = CLING_DISTANCE_UNITS * unit;
        float yaw = this.clingYaw * Mth.DEG_TO_RAD;
        return new Vec3(
                base.x - Mth.sin(yaw) * behind,
                base.y + player.getBbHeight() - height,
                base.z + Mth.cos(yaw) * behind);
    }

    @Override
    public void rideTick() {
        // The heading is updated first so the position computed in super.rideTick() already uses it.
        if (this.getVehicle() instanceof Player player) {
            updateClingYaw(player);
        }
        super.rideTick();
        if (this.getVehicle() instanceof Player) {
            faceClingYaw();
        }
    }

    /** Heading of the chimpanzee on a player's back, interpolated for rendering. */
    public float getClingYaw(float partialTick) {
        return Mth.rotLerp(partialTick, this.clingYawO, this.clingYaw);
    }

    /**
     * The chimpanzee turns exactly with the body the player is drawn with: the mount's body while the
     * player rides a living mount (the renderer uses it), otherwise the player's own body.
     */
    private void updateClingYaw(Player player) {
        if (player.getVehicle() instanceof LivingEntity mount) {
            this.clingYawO = mount.yBodyRotO;
            this.clingYaw = mount.yBodyRot;
        } else {
            this.clingYawO = player.yBodyRotO;
            this.clingYaw = player.yBodyRot;
        }
    }

    private void faceClingYaw() {
        this.setYRot(this.clingYaw);
        this.yRotO = this.clingYawO;
        this.setXRot(0.0F);
        this.yBodyRot = this.clingYaw;
        this.yBodyRotO = this.clingYawO;
        this.yHeadRot = this.clingYaw;
        this.yHeadRotO = this.clingYawO;
    }

    public void setResumeOnOwnerBack(boolean resume) {
        this.resumeOnOwnerBack = resume;
    }

    public boolean isResumingOnOwnerBack() {
        return this.resumeOnOwnerBack;
    }

    public boolean canClimbOnPlayer() {
        return this.climbCooldown <= 0;
    }

    public void startPlayerClimbCooldown() {
        this.climbCooldown = PLAYER_CLIMB_COOLDOWN_TICKS;
    }

    /**
     * After the owner logs back in, a chimpanzee that was on their back when they left climbs up again.
     * It waits until the owner is online; if the owner is far away when that happens, it gives up.
     */
    private void resumeOnOwnerBackIfNeeded() {
        if (!this.resumeOnOwnerBack || this.level().isClientSide || this.isPassenger()) {
            return;
        }
        LivingEntity owner = this.getOwner();
        if (owner == null) {
            return;
        }
        if (!(owner instanceof Player player) || this.distanceToSqr(player) > RESUME_MAX_DISTANCE_SQR) {
            this.resumeOnOwnerBack = false;
            return;
        }
        // Boarding right away would be lost: the player's client does not know this chimpanzee yet.
        if (this.resumeWaitTicks < RESUME_DELAY_TICKS) {
            this.resumeWaitTicks++;
            return;
        }
        this.resumeOnOwnerBack = false;
        ChimpanzeeBackCarry.mount(this, player);
    }

    // ---------------------------------------------------------------------
    // Behaviour
    // ---------------------------------------------------------------------

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(0, new RideAdultGoal(this));
        this.goalSelector.addGoal(0, new ClingToPlayerGoal(this));
        this.goalSelector.addGoal(2, new ClingAttackGoal(this));
        this.goalSelector.addGoal(3, new ClimbOnTargetPlayerGoal(this));
        this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(1, new ConditionalPanicGoal(this, 1.0D, this::isBaby));
        // Babies flee from players; adults are only neutral and never flee on sight.
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, BABY_FLEE_DISTANCE, 1.0D, 1.2D,
                (Predicate<LivingEntity>) target -> this.isBaby()));
        this.goalSelector.addGoal(3, new FollowOwnerAdultGoal(this, FOLLOW_SPEED,
                FOLLOW_START_DISTANCE, FOLLOW_STOP_DISTANCE));
        this.goalSelector.addGoal(3, new FollowParentGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new ClimbOnAdultGoal(this, CLIMB_SPEED, CLIMB_SEARCH_RANGE));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        // Neutral: the only way to get a target is being hurt.
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        // Wild adults defend wild babies that a player hurts nearby.
        this.targetSelector.addGoal(2, new DefendBabyChimpanzeeGoal(this));
        // A tamed chimpanzee fights for its owner like a vanilla wolf.
        OwnerDefense.addGoals(this.targetSelector, this);
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        return OwnerDefense.wantsToAttack(target, owner);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (this.isBaby()) {
            return;
        }
        super.setTarget(target);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        resumeOnOwnerBackIfNeeded();
        if (this.climbCooldown > 0) {
            this.climbCooldown--;
        }
        this.growth.tick(this);
    }

    @Override
    public float getAgeScale() {
        return 1.0F; // Growth is fully handled by the SCALE attribute
    }

    @Override
    public void updateGrowthScale() {
        this.growth.tick(this);
    }

    // ---------------------------------------------------------------------
    // Sounds
    // ---------------------------------------------------------------------

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.CHIMPANZEE_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CHIMPANZEE_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CHIMPANZEE_DEATH.get();
    }

    @Override
    protected void playHurtSound(DamageSource source) {
        SoundEvent sound = this.getHurtSound(source);
        if (sound != null) {
            this.playSound(sound, this.getSoundVolume() * HURT_VOLUME_MULTIPLIER, this.getVoicePitch());
        }
    }

    // ---------------------------------------------------------------------
    // Spawning
    // ---------------------------------------------------------------------

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
        if (isWildSpawn(spawnType)) {
            rollWildBabyAge();
        }
        // Rolled last: babies never carry another baby, and the age above decides who is a baby.
        if (spawnType != MobSpawnType.COMMAND && !this.isBaby()
                && this.random.nextFloat() < BABY_ON_BACK_CHANCE) {
            spawnBabyOnBack(level);
        }
        return data;
    }

    private static boolean isWildSpawn(MobSpawnType spawnType) {
        return spawnType == MobSpawnType.NATURAL || spawnType == MobSpawnType.CHUNK_GENERATION;
    }

    /** Wild babies get a random age so a troop mixes babies of different sizes. */
    private void rollWildBabyAge() {
        if (this.random.nextFloat() < WILD_BABY_CHANCE) {
            this.setAge(-(1 + this.random.nextInt(GROWTH_TICKS)));
        }
    }

    /** Creates a real baby and mounts it on this adult; the spawner adds both to the world together. */
    private void spawnBabyOnBack(ServerLevelAccessor level) {
        MoCChimpanzeeEntity baby = ModEntities.MOC_CHIMPANZEE.get().create(level.getLevel());
        if (baby == null) {
            return;
        }
        baby.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0F);
        baby.setAge(randomCarriedBabyAge());
        baby.startRiding(this, true);
    }

    /** Carried babies start in the younger half of their growth, so they are always small enough to ride. */
    private int randomCarriedBabyAge() {
        int half = GROWTH_TICKS / 2;
        return -(half + this.random.nextInt(half));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        InteractionResult shared = PetInteractionUtil.tryOwnerBookOrAmulet(this, player, hand, this::buildAmuletTag);
        if (shared != InteractionResult.PASS) {
            return shared;
        }

        if (tryToggleSitWithWhip(player, stack)) {
            return InteractionResult.SUCCESS;
        }

        if (tryEquipChest(player, stack) || tryOpenChest(player)) {
            return InteractionResult.SUCCESS;
        }

        if (tryFeedForBreeding(player, stack)) {
            return InteractionResult.SUCCESS;
        }

        if (!this.isTame() && !this.isBaby() && stack.is(Items.RABBIT_STEW)) {
            if (!this.level().isClientSide) {
                tameBy(player, hand, stack);
            }
            return InteractionResult.SUCCESS;
        }

        if (this.isTame() && this.isOwnedBy(player) && stack.is(Items.MUSHROOM_STEW)
                && this.getHealth() < this.getMaxHealth()) {
            if (!this.level().isClientSide) {
                this.setHealth(this.getMaxHealth());
                this.playSound(ModSounds.HORSE_EATING.get(), 1.0F, 1.0F);
                MoCInventoryUtil.shrinkAndReturn(player, hand, stack, new ItemStack(Items.BOWL));
            }
            return InteractionResult.SUCCESS;
        }

        if (ChimpanzeeBackCarry.tryMount(this, player)) {
            return InteractionResult.SUCCESS;
        }

        return super.mobInteract(player, hand);
    }

    /** The owner's whip toggles sitting on a tamed chimpanzee; any babies on its back climb down. */
    private boolean tryToggleSitWithWhip(Player player, ItemStack stack) {
        if (!this.isTame() || !this.isOwnedBy(player) || !stack.is(ModTags.WHIPS)) {
            return false;
        }
        // A click that lands on a baby riding its parent's back is meant for the parent.
        if (this.getVehicle() instanceof MoCChimpanzeeEntity carrier
                && carrier.isTame() && carrier.isOwnedBy(player)) {
            return carrier.tryToggleSitWithWhip(player, stack);
        }
        // World changes happen on the server only.
        if (!this.level().isClientSide) {
            dropCarriedBabies();
            this.setOrderedToSit(!this.isOrderedToSit());
            this.setTarget(null);
            this.getNavigation().stop();
            PetInteractionUtil.useWhip(this, player, stack);
        }
        return true;
    }

    /** Lets the babies on this chimpanzee's back climb down; they wait before climbing up again. */
    private void dropCarriedBabies() {
        for (Entity passenger : this.getPassengers()) {
            passenger.stopRiding();
            if (passenger instanceof MoCChimpanzeeEntity baby) {
                baby.startClimbCooldown();
            }
        }
    }

    /** The owner feeds a tamed adult that is ready to breed; it enters love mode. */
    private boolean tryFeedForBreeding(Player player, ItemStack stack) {
        boolean ready = this.isTame() && !this.isBaby()
                && this.getAge() == 0 && this.canFallInLove();
        if (!ready || !stack.is(ModTags.CHIMPANZEE_BREEDING_FOOD)) {
            return false;
        }
        if (!this.level().isClientSide) {
            this.playSound(ModSounds.HORSE_EATING.get(), 1.0F, 1.0F);
            this.setInLove(player);
            MoCInventoryUtil.shrinkUnlessCreative(player, stack);
        }
        return true;
    }

    private void tameBy(Player player, InteractionHand hand, ItemStack stack) {
        this.tame(player);
        this.getNavigation().stop();
        this.setTarget(null);
        // A tamed adult only carries tamed babies, so a baby that was riding falls off.
        this.ejectPassengers();
        NamingHelper.promptRename(this, player.getUUID());
        this.setHealth(this.getMaxHealth());
        this.playSound(ModSounds.HORSE_EATING.get(), 1.0F, 1.0F);
        MoCInventoryUtil.shrinkAndReturn(player, hand, stack, new ItemStack(Items.BOWL));
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        dropAllEquipment();
        if (this.isBaby()) {
            return;
        }
        int lootingLevel = MoCLootUtil.getLootingLevel(level, damageSource);
        MoCLootUtil.dropItems(this, ModItems.HIDE.get(),
                MoCLootUtil.rollWithFlatLooting(this.random, 3, lootingLevel, 5));
    }

    // ---------------------------------------------------------------------
    // Feeding and breeding
    // ---------------------------------------------------------------------

    @Override
    public boolean isFood(ItemStack stack) {
        return false; // love mode is handled by hand in mobInteract, not by vanilla's automatic feeding
    }

    /** Only tamed chimpanzees that are standing and not riding a player's back mate. */
    @Override
    public boolean canMate(Animal otherAnimal) {
        if (!(otherAnimal instanceof MoCChimpanzeeEntity other) || other == this) {
            return false;
        }
        boolean ready = this.isTame() && other.isTame()
                && !this.isInSittingPose() && !other.isInSittingPose()
                && !this.isPassenger() && !other.isPassenger();
        return ready && super.canMate(otherAnimal);
    }

    /** The baby is born tamed to the owner, like the big cat cubs, and asks to be named. */
    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        MoCChimpanzeeEntity baby = ModEntities.MOC_CHIMPANZEE.get().create(level);
        if (baby == null) {
            return null;
        }
        UUID ownerId = this.getOwnerUUID();
        if (ownerId == null && otherParent instanceof TamableAnimal other) {
            ownerId = other.getOwnerUUID();
        }
        if (ownerId != null) {
            baby.setTame(true, false);
            baby.setOwnerUUID(ownerId);
            NamingHelper.promptRename(baby, ownerId);
        }
        return baby;
    }

    // ---------------------------------------------------------------------
    // Pet Amulet storage
    // ---------------------------------------------------------------------

    /** Snapshot used to restore this chimpanzee later from a filled Pet Amulet. */
    private CompoundTag buildAmuletTag(UUID owner) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean(AMULET_KEY, true);
        PetStorageTags.writeCommon(tag, this, owner);
        return tag;
    }

    /** Restores the data saved by {@link #buildAmuletTag} when a Pet Amulet releases this chimpanzee. */
    @Override
    public void restoreFromStorage(CompoundTag tag) {
        PetStorageTags.restoreCommon(tag, this);
    }

}