package com.example.neomocreatures.entity.gorilla;

import java.util.UUID;

import javax.annotation.Nullable;

import com.example.neomocreatures.entity.AgeGrowthScaler;
import com.example.neomocreatures.entity.GrowthScaled;
import com.example.neomocreatures.entity.StorablePet;
import com.example.neomocreatures.entity.ai.DefendYoungGoal;
import com.example.neomocreatures.entity.ai.YoungDefender;
import com.example.neomocreatures.entity.ai.YoungDefense;
import com.example.neomocreatures.init.ModEntities;
import com.example.neomocreatures.init.ModSounds;
import com.example.neomocreatures.util.MoCInventoryUtil;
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
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

public class MoCGorillaEntity extends TamableAnimal
        implements GorillaAppearance, YoungDefender, GrowthScaled, StorablePet {

    private static final float FEMALE_SCALE = 0.85F;
    private static final float BIRTH_SCALE = 0.425F;
    private static final int GROWTH_TICKS = 24000;
    private static final byte GROUND_SLAM_EVENT = 100;

    public static final String AMULET_KEY = "Gorilla";

    private static final EntityDataAccessor<Boolean> FEMALE =
            SynchedEntityData.defineId(MoCGorillaEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> VARIANT =
            SynchedEntityData.defineId(MoCGorillaEntity.class, EntityDataSerializers.INT);

    private final GorillaGroundSlam groundSlam = new GorillaGroundSlam();
    private final GorillaTaming taming = new GorillaTaming();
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
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2D, true));
        this.goalSelector.addGoal(2, new GroundSlamWarningGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.defendYoungGoal = new DefendYoungGoal(this);
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(1, this.defendYoungGoal);
        this.targetSelector.addGoal(2, new TerritorialTargetGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FEMALE, false);
        builder.define(VARIANT, GorillaVariant.SILVERBACK.ordinal());
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData spawnData) {
        setFemale(this.random.nextBoolean());
        return super.finalizeSpawn(level, difficulty, spawnType, spawnData);
    }

    @Override
    public void aiStep() {
        updateSwingTime();
        super.aiStep();
        updateGrowthScale();
        if (this.groundSlam.tick() && level() instanceof ServerLevel serverLevel) {
            GroundImpactEffect.spawn(serverLevel, this);
        }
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
        int foodPoints = GorillaTaming.pointsFor(stack);
        boolean canHeal = isTame() && getHealth() < getMaxHealth();
        boolean canTame = !isTame() && isBaby();

        if (foodPoints > 0 && (canHeal || canTame)) {
            if (!level().isClientSide) {
                eat(player, stack, foodPoints);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player, hand);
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