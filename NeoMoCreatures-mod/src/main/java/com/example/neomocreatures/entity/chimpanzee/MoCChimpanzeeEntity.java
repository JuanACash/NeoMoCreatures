package com.example.neomocreatures.entity.chimpanzee;

import java.util.function.Predicate;

import javax.annotation.Nullable;

import com.example.neomocreatures.entity.AgeGrowthScaler;
import com.example.neomocreatures.entity.GrowthScaled;
import com.example.neomocreatures.entity.ai.ConditionalPanicGoal;
import com.example.neomocreatures.entity.chimpanzee.ai.ClimbOnAdultGoal;
import com.example.neomocreatures.entity.chimpanzee.ai.RideAdultGoal;
import com.example.neomocreatures.init.ModEntities;
import com.example.neomocreatures.init.ModItems;
import com.example.neomocreatures.init.ModSounds;
import com.example.neomocreatures.util.MoCInventoryUtil;
import com.example.neomocreatures.util.MoCLootUtil;
import com.example.neomocreatures.util.NamingHelper;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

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
public class MoCChimpanzeeEntity extends TamableAnimal implements GrowthScaled {

    private static final int GROWTH_TICKS = 24000;
    private static final float BABY_SCALE = 0.3F;
    private static final float ADULT_SCALE = 0.65F;
    private static final float BABY_FLEE_DISTANCE = 6.0F;
    private static final float HURT_VOLUME_MULTIPLIER = 1.5F;

    // Chance that a freshly spawned adult carries a baby on its back.
    private static final float BABY_ON_BACK_CHANCE = 0.25F;
    // Chance that a wild spawn (natural or chunk generation) is a baby of a random age.
    private static final float WILD_BABY_CHANCE = 0.25F;

    // Back attachment of the carrier in blocks at scale 1; multiplied by the carrier's scale.
    private static final float CARRIED_BACK_HEIGHT = 0.89F;
    private static final float CARRIED_BACK_BEHIND = 0.4F;
    private static final int CLIMB_COOLDOWN_TICKS = 600;
    private static final double CLIMB_SPEED = 1.2D;
    private static final double CLIMB_SEARCH_RANGE = 10.0D;
    // A baby can ride only while it has at least this much growth left (negative age = ticks until adult).
    private static final int CARRY_MAX_AGE = -GROWTH_TICKS / 2;

    private int climbCooldown;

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
        boolean free = !this.isBaby() && this.isAlive() && !this.isVehicle();
        return free && (!this.isTame() || baby.isTame());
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
    // Behaviour
    // ---------------------------------------------------------------------

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(0, new RideAdultGoal(this));
        this.goalSelector.addGoal(1, new ConditionalPanicGoal(this, 1.0D, this::isBaby));
        // Babies flee from players; adults are only neutral and never flee on sight.
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, BABY_FLEE_DISTANCE, 1.0D, 1.2D,
                (Predicate<LivingEntity>) target -> this.isBaby()));
        this.goalSelector.addGoal(3, new FollowParentGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new ClimbOnAdultGoal(this, CLIMB_SPEED, CLIMB_SEARCH_RANGE));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        // Neutral: the only way to get a target is being hurt.
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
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
        this.growth.tick(this);
        if (this.climbCooldown > 0) {
            this.climbCooldown--;
        }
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

        if (this.isTame() && this.isOwnedBy(player) && stack.is(Items.BOOK)) {
            return NamingHelper.renameWithBook(this, player);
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

        return super.mobInteract(player, hand);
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
        if (this.isBaby()) {
            return;
        }
        int lootingLevel = MoCLootUtil.getLootingLevel(level, damageSource);
        MoCLootUtil.dropItems(this, ModItems.HIDE.get(),
                MoCLootUtil.rollWithFlatLooting(this.random, 3, lootingLevel, 5));
    }

    // ---------------------------------------------------------------------
    // Feeding and breeding (not implemented yet)
    // ---------------------------------------------------------------------

    
    @Override
    public boolean isFood(ItemStack stack) {
        return false; // taming and feeding come in the next step
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return null; // no breeding yet
    }
}