package com.example.neomocreatures.entity.wyvern;

import static com.example.neomocreatures.util.MoCInventoryUtil.shrinkUnlessCreative;

import java.util.UUID;

import javax.annotation.Nullable;

import com.example.neomocreatures.Config;
import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.entity.AgeGrowthScaler;
import com.example.neomocreatures.entity.AscendingMount;
import com.example.neomocreatures.entity.DescendingMount;
import com.example.neomocreatures.entity.EquippedPet;
import com.example.neomocreatures.entity.GrowthScaled;
import com.example.neomocreatures.entity.SaddledMount;
import com.example.neomocreatures.entity.StorablePet;
import com.example.neomocreatures.entity.ai.ConditionalMeleeAttackGoal;
import com.example.neomocreatures.entity.ai.ConditionalStrollGoal;
import com.example.neomocreatures.entity.egg.EggHatchable;
import com.example.neomocreatures.entity.wyvern.ai.WyvernLandGoal;
import com.example.neomocreatures.entity.wyvern.ai.WyvernMoveControl;
import com.example.neomocreatures.entity.wyvern.ai.WyvernSoarGoal;
import com.example.neomocreatures.init.ModDimensions;
import com.example.neomocreatures.init.ModEntities;
import com.example.neomocreatures.init.ModItems;
import com.example.neomocreatures.init.ModSounds;
import com.example.neomocreatures.init.ModTags;
import com.example.neomocreatures.network.OpenPlayerInventoryPayload;
import com.example.neomocreatures.util.MoCExperienceUtil;
import com.example.neomocreatures.util.MoCInventoryUtil;
import com.example.neomocreatures.util.MoCLootUtil;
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
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public class MoCWyvernEntity extends TamableAnimal implements EggHatchable, HasCustomInventoryScreen, GrowthScaled, StorablePet, AscendingMount, DescendingMount, EquippedPet, SaddledMount {

    private static final double AGGRO_RADIUS = 14.0D;
    private static final int POISON_DURATION_TICKS = 200;
    private static final int LAIR_DESPAWN_Y = 10;
    private static final int WING_FLAP_BURST_TICKS = 20;
    private static final int MOUTH_BURST_TICKS = 30;
    private static final float BABY_SCALE = 0.4F;
    private static final int TIER_1_GROWTH_TICKS = 24000;
    private static final int SLOW_GROWTH_TICKS = 48000;

    private static final int CHEST_SLOTS = 18;
    /** Extra egg drop chance (0.03 = 3%) per level of Looting. */
    private static final float EGG_LOOTING_BONUS_PER_LEVEL = 0.03F;
    /** 1 in N chance per tick that a fighting wyvern takes off or lands. */
    private static final int COMBAT_FLIGHT_TOGGLE_ODDS = 20;

    private static final EntityDataAccessor<Integer> DATA_VARIANT =
            SynchedEntityData.defineId(MoCWyvernEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_TIER =
            SynchedEntityData.defineId(MoCWyvernEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_FLYING =
            SynchedEntityData.defineId(MoCWyvernEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_WING_FLAP_TICKS =
            SynchedEntityData.defineId(MoCWyvernEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_BITE_TICKS =
            SynchedEntityData.defineId(MoCWyvernEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_SADDLED =
            SynchedEntityData.defineId(MoCWyvernEntity.class, EntityDataSerializers.BOOLEAN);
    /** 0 = none, 1 = iron, 2 = gold, 3 = diamond — same three tiers as horse armor. */
    private static final EntityDataAccessor<Integer> DATA_ARMOR_TIER =
            SynchedEntityData.defineId(MoCWyvernEntity.class, EntityDataSerializers.INT);
    /** Works on every tier, unlike armor/saddle restrictions elsewhere. */
    private static final EntityDataAccessor<Boolean> DATA_HAS_CHEST =
            SynchedEntityData.defineId(MoCWyvernEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_DIVING =
            SynchedEntityData.defineId(MoCWyvernEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_ASCEND_HELD =
            SynchedEntityData.defineId(MoCWyvernEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_DESCEND_HELD =
            SynchedEntityData.defineId(MoCWyvernEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_SITTING =
            SynchedEntityData.defineId(MoCWyvernEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_TRANSFORM_TARGET =
            SynchedEntityData.defineId(MoCWyvernEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_TRANSFORM_TICKS =
            SynchedEntityData.defineId(MoCWyvernEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_GHOST =
            SynchedEntityData.defineId(MoCWyvernEntity.class, EntityDataSerializers.BOOLEAN);
   
   
    private static final int TRANSFORM_DURATION_TICKS = 100;
    private static final int TRANSFORM_SOUND_TICKS = 60;

    public MoCWyvernEntity(EntityType<? extends MoCWyvernEntity> type, Level level) {
        super(type, level);
        this.moveControl = new WyvernMoveControl(this);
        WyvernTier tier;
        if (type == ModEntities.WYVERN_MOTHER_TAMED.get()) {
            tier = WyvernTier.MOTHER_TAMED;
        } else if (type == ModEntities.WYVERN_MOTHER.get()) {
            tier = WyvernTier.MOTHER;
        } else if (type == ModEntities.WYVERN_TIER2.get()) {
            tier = WyvernTier.TIER_2;
        } else {
            tier = WyvernTier.TIER_1;
        }
        setTier(tier);
        boolean isMotherTier = tier == WyvernTier.MOTHER || tier == WyvernTier.MOTHER_TAMED;
        // Only the server rolls the wild variant: a client-side roll could stick whenever the server's
        // pick equals the synced default (SUN), since default values aren't sent to clients.
        if (isMotherTier) {
            setVariant(WyvernVariant.MOTHER);
        } else if (!level.isClientSide) {
            setVariant(WyvernVariant.randomWild(this.random));
        }
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        this.rollInitialFlightState(level);
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    /**
     * 50/50 ground or air at spawn; it only lands if there is solid ground right below.
     * Must read through the given accessor: the server level deadlocks during world generation.
     */
    private void rollInitialFlightState(ServerLevelAccessor level) {
        boolean wantsGround = this.random.nextBoolean();
        boolean solidGroundBelow = level.getBlockState(this.blockPosition().below()).canOcclude();
        this.setIsFlying(!(wantsGround && solidGroundBelow));
    }

    @Override
    public void onHatchedFromEgg(@Nullable Player tamer, @Nullable String variantId) {
        if (variantId != null) {
            try {
                setVariant(WyvernVariant.valueOf(variantId));
            } catch (IllegalArgumentException ignored) {
            }
        }
        int growthTicks = getTier() == WyvernTier.TIER_1 ? TIER_1_GROWTH_TICKS : SLOW_GROWTH_TICKS;
        this.setAge(-growthTicks);
        tickGrowth();

        this.setHealth(this.getMaxHealth());
        if (tamer != null) {
            this.tame(tamer);
            this.setSitting(false);
            NamingHelper.promptRename(this, tamer.getUUID());
        }
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);
        return navigation;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FLYING_SPEED, 0.15D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.SCALE, 1.0D)
                .add(Attributes.ARMOR, 0.0D);
    }

    public static AttributeSupplier.Builder createTier2Attributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.FLYING_SPEED, 0.14D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.SCALE, 1.0D)
                .add(Attributes.ARMOR, 0.0D);
    }

    public static AttributeSupplier.Builder createMotherAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 80.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.FLYING_SPEED, 0.13D)
                .add(Attributes.ATTACK_DAMAGE, 17.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.SCALE, 1.0D)
                .add(Attributes.ARMOR, 0.0D);
    }

    public static AttributeSupplier.Builder createMotherTamedAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 80.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.FLYING_SPEED, 0.13D)
                .add(Attributes.ATTACK_DAMAGE, 17.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.SCALE, 1.0D)
                .add(Attributes.ARMOR, 0.0D);
    }

    public WyvernVariant getVariant() {
        return WyvernVariant.byId(this.entityData.get(DATA_VARIANT));
    }

    public void setVariant(WyvernVariant variant) {
        this.entityData.set(DATA_VARIANT, variant.getId());
    }

    public boolean isGhost() {
        return this.entityData.get(DATA_GHOST);
    }

    private void setGhost(boolean ghost) {
        this.entityData.set(DATA_GHOST, ghost);
    }

    public boolean isTransforming() {
        return this.entityData.get(DATA_TRANSFORM_TICKS) > 0;
    }

    public int getTransformTicks() {
        return this.entityData.get(DATA_TRANSFORM_TICKS);
    }

    public WyvernVariant getTransformTarget() {
        return WyvernVariant.byId(this.entityData.get(DATA_TRANSFORM_TARGET));
    }

    private void startTransform(WyvernVariant target) {
        this.entityData.set(DATA_TRANSFORM_TARGET, target.getId());
        this.entityData.set(DATA_TRANSFORM_TICKS, TRANSFORM_DURATION_TICKS);
    }

    public WyvernTier getTier() {
        return WyvernTier.byId(this.entityData.get(DATA_TIER));
    }

    public void setTier(WyvernTier tier) {
        this.entityData.set(DATA_TIER, tier.getId());
    }

    public boolean getIsFlying() {
        return this.entityData.get(DATA_FLYING);
    }

    public void setIsFlying(boolean flying) {
        if (flying && !this.getIsFlying()) {
            this.flightTicks = MIN_FLIGHT_TICKS + this.random.nextInt(FLIGHT_TICKS_RANGE);
        }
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

    public int getWingFlapTicks() {
        return this.entityData.get(DATA_WING_FLAP_TICKS);
    }

    public int getBiteTicks() {
        return this.entityData.get(DATA_BITE_TICKS);
    }

    public boolean isSittingSynced() {
        return this.entityData.get(DATA_SITTING);
    }

    public void setSitting(boolean sitting) {
        this.setOrderedToSit(sitting);
        this.entityData.set(DATA_SITTING, sitting);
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

    /** 0 = none, 1 = iron, 2 = gold, 3 = diamond. */
    public int getArmorTier() {
        return this.entityData.get(DATA_ARMOR_TIER);
    }

    // Same armor point values as vanilla's own horse armor (Iron 5 / Gold 7 /
    // Diamond 11) — wyvern armor is a literal horse armor item, so it should
    // give literally the same defense.
    private static final double[] ARMOR_TIER_POINTS = {0.0D, 5.0D, 7.0D, 11.0D};
    private static final ResourceLocation ARMOR_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(
                    NeoMoCreatures.MODID, "wyvern_armor");

    public void setArmorTier(int tier) {
        this.entityData.set(DATA_ARMOR_TIER, tier);
        AttributeInstance armorAttr = this.getAttribute(Attributes.ARMOR);
        if (armorAttr == null) {
            return;
        }
        armorAttr.removeModifier(ARMOR_MODIFIER_ID);
        if (tier > 0) {
            armorAttr.addPermanentModifier(new AttributeModifier(
                    ARMOR_MODIFIER_ID, ARMOR_TIER_POINTS[tier],
                    AttributeModifier.Operation.ADD_VALUE));
        }
    }

    // 18 slots (2 rows), every tier can carry one, shears can never remove it.
    private final SimpleContainer chestInventory = new MountChestContainer(this, CHEST_SLOTS);
    /** Which exact item to give back when the saddle is removed with shears — vanilla Saddle vs our HORSE_SADDLE. */
    @Nullable
    private ResourceLocation saddleItemId;

    public boolean hasChest() {
        return this.entityData.get(DATA_HAS_CHEST);
    }

    private void setHasChest(boolean hasChest) {
        this.entityData.set(DATA_HAS_CHEST, hasChest);
    }

    private void openChestMenu(Player player) {
        if (player instanceof ServerPlayer serverPlayer && this.chestInventory.stillValid(player)) {
            Component title = this.hasCustomName()
                    ? this.getDisplayName().copy().append(" Storage")
                    : Component.literal("Wyvern Storage");
            serverPlayer.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new ChestMenu(
                            MenuType.GENERIC_9x2, id, inv, this.chestInventory, 2),
                    title));
        }
    }

    /**
     * Generic Entity hook vanilla already calls for the E-while-riding key on
     * ANY mount (not just AbstractHorse) — no special wiring needed on our
     * side beyond this override, same as tickRidden()/getRiddenInput() etc.
     */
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

    public void dropChestAndContents() {
        if (!hasChest()) {
            return;
        }
        this.spawnAtLocation(Items.CHEST);
        for (int slot = 0; slot < chestInventory.getContainerSize(); slot++) {
            this.spawnAtLocation(chestInventory.getItem(slot));
        }
        setHasChest(false);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        if (this.isSittingSynced()) {
            return null;
        }
        startMouthAnimation();
        return ModSounds.WYVERN_GRUNT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        startMouthAnimation();
        return ModSounds.WYVERN_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.WYVERN_DEATH.get();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, WyvernVariant.SUN.getId());
        builder.define(DATA_TIER, WyvernTier.TIER_1.getId());
        builder.define(DATA_FLYING, false);
        builder.define(DATA_WING_FLAP_TICKS, 0);
        builder.define(DATA_BITE_TICKS, 0);
        builder.define(DATA_SITTING, false);
        builder.define(DATA_SADDLED, false);
        builder.define(DATA_ARMOR_TIER, 0);
        builder.define(DATA_HAS_CHEST, false);
        builder.define(DATA_DIVING, false);
        builder.define(DATA_ASCEND_HELD, false);
        builder.define(DATA_DESCEND_HELD, false);
        builder.define(DATA_TRANSFORM_TARGET, WyvernVariant.MOTHER.getId());
        builder.define(DATA_TRANSFORM_TICKS, 0);
        builder.define(DATA_GHOST, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("WyvernVariant", getVariant().name());
        tag.putString("WyvernTier", getTier().name());
        tag.putBoolean("WyvernFlying", getIsFlying());
        tag.putBoolean("WyvernSittingSynced", isSittingSynced());
        tag.putBoolean("WyvernGhost", isGhost());
        tag.putBoolean("WyvernSaddled", isSaddled());
        if (this.saddleItemId != null) {
            tag.putString("WyvernSaddleItem", this.saddleItemId.toString());
        }
        tag.putInt("WyvernArmorTier", getArmorTier());
        tag.putBoolean("WyvernHasChest", hasChest());
        if (hasChest()) {
            tag.put("WyvernChestItems", MoCInventoryUtil.saveSlots(chestInventory, this.registryAccess()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("WyvernVariant", Tag.TAG_STRING)) {
            try {
                setVariant(WyvernVariant.valueOf(tag.getString("WyvernVariant")));
            } catch (IllegalArgumentException ignored) {
            }
        }
        if (tag.contains("WyvernTier", Tag.TAG_STRING)) {
            try {
                setTier(WyvernTier.valueOf(tag.getString("WyvernTier")));
            } catch (IllegalArgumentException ignored) {
            }
        }
        if (tag.contains("WyvernFlying")) {
            setIsFlying(tag.getBoolean("WyvernFlying"));
        }
        if (tag.contains("WyvernSittingSynced")) {
            this.setSitting(tag.getBoolean("WyvernSittingSynced"));
        }
        if (tag.contains("WyvernGhost")) {
            setGhost(tag.getBoolean("WyvernGhost"));
        }
        if (tag.contains("WyvernSaddled")) {
            setSaddled(tag.getBoolean("WyvernSaddled"));
        }
        if (tag.contains("WyvernSaddleItem", Tag.TAG_STRING)) {
            this.saddleItemId = ResourceLocation.parse(tag.getString("WyvernSaddleItem"));
        }
        if (tag.contains("WyvernArmorTier")) {
            setArmorTier(tag.getInt("WyvernArmorTier"));
        }
        if (tag.getBoolean("WyvernHasChest")) {
            setHasChest(true);
        }
        if (tag.contains("WyvernChestItems", Tag.TAG_LIST)) {
            MoCInventoryUtil.loadSlots(chestInventory, tag.getList("WyvernChestItems", Tag.TAG_COMPOUND), this.registryAccess());
        }
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(2, new ConditionalMeleeAttackGoal(this, 1.2D, true, () -> !this.isVehicle()));
        this.goalSelector.addGoal(4, new WyvernLandGoal(this));
        this.goalSelector.addGoal(5, new WyvernSoarGoal(this));
        this.goalSelector.addGoal(6, new ConditionalStrollGoal(this, 1.0D, () -> !this.isVehicle() && !this.getIsFlying()));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, (int) AGGRO_RADIUS,
                false, false, target -> !this.isTame() && !this.isVehicle()));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean wasHurt = super.hurt(source, amount);
        if (!wasHurt || this.level().isClientSide) {
            return wasHurt;
        }

        Entity attacker = source.getEntity();
        if (this.isTame() && attacker != null && attacker.equals(this.getOwner())) {
            this.setLastHurtByMob(null);
            this.setTarget(null);
            return wasHurt;
        }

        if (attacker instanceof Player player) {
            this.setTarget(player);
            setIsFlying(true);
        } else if (this.isTame()) {
            this.setTarget(null);
            setIsFlying(true);
        }
        return wasHurt;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    private boolean isHealingFood(ItemStack stack) {
        return stack.is(ModTags.WYVERN_HEALING_FOOD);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {

        // Anyone may heal a tamed wyvern; the owner goes through the regular chain below
        if (this.isTame() && !this.isOwnedBy(player)) {
            InteractionResult healed = tryHealingFood(player, player.getItemInHand(hand));
            if (healed != null) {
                return healed;
            }
        }
        // Every interaction below is for the owner of a tamed wyvern only.
        if (this.isTame() && this.isOwnedBy(player)) {
            ItemStack stack = player.getItemInHand(hand);

            // Shared owner interactions: rename with a book and capture with a Pet Amulet.
            InteractionResult shared = PetInteractionUtil.tryOwnerBookOrAmulet(this, player, hand, this::buildAmuletTag);
            if (shared != InteractionResult.PASS) {
                return shared;
            }

            // Each step returns null when it does not apply, so the next one is tried.
            // Keep this order: item-based steps run before riding, and the sneak actions come last.
            InteractionResult result = tryWhip(player, stack);
            if (result == null) {
                result = tryHealingFood(player, stack);
            }
            if (result == null) {
                result = tryEssence(player, stack);
            }
            if (result == null) {
                result = tryEquip(player, stack);
            }
            if (result == null) {
                result = tryShearsInteractions(player, stack);
            }
            if (result == null) {
                result = tryRideOrSneakActions(player);
            }
            if (result != null) {
                return result;
            }
        }

        return super.mobInteract(player, hand);
    }

    /** The whip toggles sitting. */
    private InteractionResult tryWhip(Player player, ItemStack stack) {
        if (stack.is(ModTags.WHIPS)) {
            if (!this.level().isClientSide) {
                this.setSitting(!this.isSittingSynced());
                this.setTarget(null);
                this.getNavigation().stop();
                PetInteractionUtil.useWhip(this, player, stack);
            }
            return InteractionResult.SUCCESS;
        }
        return null;
    }

    /** Healing food, only while the wyvern is hurt. */
    private InteractionResult tryHealingFood(Player player, ItemStack stack) {
        if (isHealingFood(stack) && this.getHealth() < this.getMaxHealth()) {
            startMouthAnimation();
            if (!this.level().isClientSide) {
                this.playSound(ModSounds.HORSE_EATING.get(), 1.0F, 1.0F);
                this.heal(4.0F);
                shrinkUnlessCreative(player, stack);
            }
            return InteractionResult.SUCCESS;
        }
        return null;
    }

    /** Essences transform a mother wyvern, or make any wyvern drop an egg. */
    private InteractionResult tryEssence(Player player, ItemStack stack) {
        // A plain mother wyvern transforms with the dark, undead or light essence.
        if (getVariant() == WyvernVariant.MOTHER && !isTransforming()) {
            if (stack.is(ModItems.ESSENCE_OF_DARKNESS.get())) {
                return transformWithEssence(player, stack, WyvernVariant.MOTHER_DARK);
            }
            if (stack.is(ModItems.ESSENCE_OF_UNDEAD.get())) {
                return transformWithEssence(player, stack, WyvernVariant.MOTHER_UNDEAD);
            }
            if (stack.is(ModItems.ESSENCE_OF_LIGHT.get())) {
                return transformWithEssence(player, stack, WyvernVariant.MOTHER_LIGHT);
            }
        }

        // Light essence on any non-mother wyvern drops its egg.
        if (stack.is(ModItems.ESSENCE_OF_LIGHT.get()) && !getVariant().isMother()) {
            if (!this.level().isClientSide) {
                this.spawnAtLocation(new ItemStack(eggItemFor(getVariant())));
            }
            useEssence(player, stack);
            return InteractionResult.SUCCESS;
        }

        // Fire essence on a mother wyvern drops a mother egg.
        if (stack.is(ModItems.ESSENCE_OF_FIRE.get()) && getVariant().isMother()) {
            if (!this.level().isClientSide) {
                this.spawnAtLocation(new ItemStack(ModItems.MOTHER_WYVERN_EGG.get()));
            }
            useEssence(player, stack);
            return InteractionResult.SUCCESS;
        }
        return null;
    }

    private InteractionResult transformWithEssence(Player player, ItemStack stack, WyvernVariant target) {
        if (!this.level().isClientSide) {
            startTransform(target);
        }
        useEssence(player, stack);
        return InteractionResult.SUCCESS;
    }

    /** Saddle, horse armor and chest. */
    private InteractionResult tryEquip(Player player, ItemStack stack) {
        InteractionResult saddle = MountInteractionUtil.tryEquipSaddle(this, player, stack);
        if (saddle != null) {
            return saddle;
        }

        if (!this.isBaby() && this.getArmorTier() == 0
                && (stack.is(Items.IRON_HORSE_ARMOR)
                    || stack.is(Items.GOLDEN_HORSE_ARMOR)
                    || stack.is(Items.DIAMOND_HORSE_ARMOR))) {
            int newArmorTier = stack.is(Items.IRON_HORSE_ARMOR) ? 1
                    : stack.is(Items.GOLDEN_HORSE_ARMOR) ? 2 : 3;
            if (!this.level().isClientSide) {
                this.setArmorTier(newArmorTier);
                this.playSound(ModSounds.HORSE_ARMOR_PUT.get(), 1.0F, 1.0F);
                shrinkUnlessCreative(player, stack);
            }
            return InteractionResult.SUCCESS;
        }

        if (!this.isBaby() && !hasChest() && stack.is(Items.CHEST)) {
            if (!this.level().isClientSide) {
                setHasChest(true);
                this.playSound(SoundEvents.DONKEY_CHEST, 1.0F, 1.0F);
                shrinkUnlessCreative(player, stack);
            }
            return InteractionResult.SUCCESS;
        }
        return null;
    }

    /** Shears: armor first, then saddle — same order as the horse. The chest is NOT removable by shears. */
    private InteractionResult tryShearsInteractions(Player player, ItemStack stack) {
        if (!stack.is(Items.SHEARS)) {
            return null;
        }

        if (this.getArmorTier() > 0) {
            if (!this.level().isClientSide) {
                Item armorItem = switch (this.getArmorTier()) {
                    case 1 -> Items.IRON_HORSE_ARMOR;
                    case 2 -> Items.GOLDEN_HORSE_ARMOR;
                    default -> Items.DIAMOND_HORSE_ARMOR;
                };
                this.setArmorTier(0);
                this.spawnAtLocation(new ItemStack(armorItem));
                this.playSound(ModSounds.HORSE_ARMOR_OFF.get(), 1.0F, 1.0F);
            }
            return InteractionResult.SUCCESS;
        }

    // Then the saddle (armor always comes off first, same order as the horse).
        return MountInteractionUtil.tryRemoveSaddle(this, player, stack, false);
    }

    /** Empty-handed clicks: mount when saddled, or (sneaking) open the chest / toggle sitting. */
    private InteractionResult tryRideOrSneakActions(Player player) {
        if (this.isSaddled() && !this.isBaby() && !this.isVehicle() && !player.isSecondaryUseActive()) {
            if (!this.level().isClientSide) {
                this.setSitting(false);
                player.startRiding(this);
            }
            return InteractionResult.SUCCESS;
        }

        if (!this.level().isClientSide && hasChest() && player.isSecondaryUseActive()) {
            openChestMenu(player);
            return InteractionResult.SUCCESS;
        }

        if (!this.level().isClientSide && player.isSecondaryUseActive()) {
            this.setSitting(!this.isSittingSynced());
            this.setTarget(null);
            this.getNavigation().stop();
            return InteractionResult.SUCCESS;
        }
        return null;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (this.level().getDifficulty() == Difficulty.PEACEFUL) {
            poisonTarget(target);
            return true;
        }
        boolean hurt = super.doHurtTarget(target);
        if (hurt) {
            poisonTarget(target);
        }
        return hurt;
    }

    private void poisonTarget(Entity target) {
        startMouthAnimation();
        if (!this.level().isClientSide) {
            this.playSound(ModSounds.WYVERN_POISON.get(), 1.0F, 1.0F);
        }
        if (target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.POISON, POISON_DURATION_TICKS, 0));
        }
    }

    private void startMouthAnimation() {
        if (this.entityData.get(DATA_BITE_TICKS) == 0) {
            this.entityData.set(DATA_BITE_TICKS, 1);
        }
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide) {
            dropChestAndContents();
            trySpawnGhost();
        }
        super.die(source);
    }

    private void trySpawnGhost() {
        if (!this.isTame() || this.random.nextInt(4) != 0) {
            return;
        }
        MoCWyvernEntity ghost = (MoCWyvernEntity) this.getType().create(this.level());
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
        ghost.playSound(ModSounds.WYVERN_GRUNT.get(), 1.0F, 1.0F);
        NamingHelper.promptRename(ghost, this.getOwnerUUID());
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHitByPlayer) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHitByPlayer);
        dropSaddleAndArmor();
        dropCombatLoot(level, recentlyHitByPlayer);

        // Requested: an undead wyvern spawns maggots on death, same as the tamed undead horse.
        if (this.getVariant() == WyvernVariant.MOTHER_UNDEAD) {
            MoCLootUtil.spawnMaggots(level, this, this.random);
        }
    }

    /** Saddle, armor, chest and everything inside it. */
    @Override
    public void dropAllEquipment() {
        this.dropSaddleAndArmor();
        this.dropChestAndContents();
    }
    
    /** Saddle and armor always drop if equipped, regardless of what killed the wyvern. Never affected by Looting. */
    public void dropSaddleAndArmor() {
        if (this.isSaddled()) {
            Item saddleItem = MoCInventoryUtil.saddleItemOrDefault(this.saddleItemId);
            this.spawnAtLocation(new ItemStack(saddleItem));
        }
        if (this.getArmorTier() > 0) {
            Item armorItem = switch (this.getArmorTier()) {
                case 1 -> Items.IRON_HORSE_ARMOR;
                case 2 -> Items.GOLDEN_HORSE_ARMOR;
                default -> Items.DIAMOND_HORSE_ARMOR;
            };
            this.spawnAtLocation(new ItemStack(armorItem));
        }
    }

    /** Mouth-open animation + horse's drinking sound, shared by all four essences. */
    private void useEssence(Player player, ItemStack stack) {
        startMouthAnimation();
        if (!this.level().isClientSide) {
            shrinkUnlessCreative(player, stack);
            this.playSound(ModSounds.HORSE_DRINKING.get(), 1.0F, 1.0F);
            if (!player.getInventory().add(new ItemStack(Items.GLASS_BOTTLE))) {
                player.drop(new ItemStack(Items.GLASS_BOTTLE), false);
            }
        }
    }

    /** Snapshot used to restore this wyvern later from a filled Pet Amulet. */
    private CompoundTag buildAmuletTag(UUID owner) {
        CompoundTag tag = new CompoundTag();
        tag.putString("WyvernVariant", getVariant().name());
        tag.putString("WyvernTier", getTier().name());
        PetStorageTags.writeCommon(tag, this, owner);
        return tag;
    }

    /**
     * Experience and an egg of its own species, only if it was killed by a
     * player or a tamed wolf. Looting only raises the egg chance.
     */
    private void dropCombatLoot(ServerLevel level, boolean recentlyHitByPlayer) {
        LivingEntity killer = this.getLastHurtByMob();
        if (!MoCLootUtil.isKilledByPlayerOrTamedWolf(recentlyHitByPlayer, killer)) {
            return;
        }

        MoCExperienceUtil.dropExperienceOrb(level, this, 5);

        int lootingLevel = MoCLootUtil.getLootingLevel(killer);

        int baseChancePercent = getVariant().isMother()
                ? Config.CREATURES.motherWyvernEggDropChance.get()
                : Config.CREATURES.wyvernEggDropChance.get();
        if (MoCLootUtil.rollChance(this.random, baseChancePercent / 100.0F, EGG_LOOTING_BONUS_PER_LEVEL, lootingLevel)) {
            this.spawnAtLocation(new ItemStack(eggItemFor(getVariant())));
        }
    }

    /** Each variant only drops its own egg; every mother form shares the mother egg. */
    private static Item eggItemFor(WyvernVariant variant) {
        return switch (variant) {
            case JUNGLE -> ModItems.JUNGLE_WYVERN_EGG.get();
            case SWAMP -> ModItems.SWAMP_WYVERN_EGG.get();
            case SAND -> ModItems.SAND_WYVERN_EGG.get();
            case SUN -> ModItems.SUN_WYVERN_EGG.get();
            case ARCTIC -> ModItems.ARCTIC_WYVERN_EGG.get();
            case CAVE -> ModItems.CAVE_WYVERN_EGG.get();
            case MOUNTAIN -> ModItems.MOUNTAIN_WYVERN_EGG.get();
            case SEA -> ModItems.SEA_WYVERN_EGG.get();
            case MOTHER, MOTHER_UNDEAD, MOTHER_LIGHT, MOTHER_DARK, MOTHER_CORRUPT ->
                    ModItems.MOTHER_WYVERN_EGG.get();
        };
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        if (this.isSaddled() && this.getFirstPassenger() instanceof Player player && this.hasPassenger(player)) {
            return player;
        }
        return null;
    }

    public boolean canBeControlledByRider() {
        return this.isSaddled() && this.getControllingPassenger() instanceof Player;
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!this.level().isClientSide && passenger instanceof Player && getIsFlying() && !this.onGround()) {
            setIsFlying(false);
        }
    }

    @Override
    public void setAscendHeld(boolean held) {
        this.entityData.set(DATA_ASCEND_HELD, held);
    }

    @Override
    public void setDescendHeld(boolean held) {
        this.entityData.set(DATA_DESCEND_HELD, held);
    }

    private boolean isAscendHeld() {
        return this.entityData.get(DATA_ASCEND_HELD);
    }

    private boolean isDescendHeld() {
        return this.entityData.get(DATA_DESCEND_HELD);
    }

    private static final float RIDER_FORWARD = 0.2F;
    private static final float RIDER_HEIGHT = 1.1F;
    private static final float MOTHER_TAMED_RIDER_HEIGHT_BONUS = 0.6F;
    private static final float MOTHER_TAMED_RIDER_FORWARD_BONUS = 0.3F;

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction moveFunction) {
        if (!this.hasPassenger(passenger)) {
            return;
        }
        float forward = RIDER_FORWARD
                + (getTier() == WyvernTier.MOTHER_TAMED ? MOTHER_TAMED_RIDER_FORWARD_BONUS : 0.0F);
        float yaw = this.getYRot() * Mth.DEG_TO_RAD;
        double x = this.getX() - Math.sin(yaw) * forward;
        double z = this.getZ() + Math.cos(yaw) * forward;
        double y = this.getY() + RIDER_HEIGHT * getVisualScale()
                + (getTier() == WyvernTier.MOTHER_TAMED ? MOTHER_TAMED_RIDER_HEIGHT_BONUS : 0.0F);
        moveFunction.accept(passenger, x, y, z);
    }

    @Override
    protected void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        MountInteractionUtil.alignWithRider(this, player, MountInteractionUtil.PITCH_HALF);

        if (isAscendHeld()) {
            setIsFlying(true);
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, RIDDEN_ASCEND_THRUST, 0.0D));
        } else if (isDescendHeld()) {
            setIsFlying(true);
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -RIDDEN_DESCEND_THRUST, 0.0D));
        } else if (this.onGround()) {
            setIsFlying(false);
        } else {
            setIsFlying(true);
        }
        setDiving(isDescendHeld() && isOnAir());

        if (!this.level().isClientSide && isAscendHeld() && isAirborneFlapping()) {
            wingFlap();
        }
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        double vertical = isAscendHeld() ? 1.0D : (isDescendHeld() ? -1.0D : 0.0D);
        return new Vec3(player.xxa, vertical, player.zza);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        return getIsFlying()
                ? (float) this.getAttributeValue(Attributes.FLYING_SPEED)
                : (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED);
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

    private static final float RIDDEN_FLYER_FRICTION = 0.93F;
    private static final float RIDDEN_FLYER_MOVE_SPEED = RIDDEN_FLYER_FRICTION / 10F;
    private static final double RIDDEN_ASCEND_THRUST = 0.15D;
    private static final double RIDDEN_DESCEND_THRUST = 0.3D;
    private static final double RIDDEN_FLYER_FALL_SPEED = 0.6D;
    private static final double RIDDEN_FLYER_GRAVITY_PULL = 0.02D;

    // ---------------------------------------------------------------------
    // Free flight (not ridden) — ghast-style gliding, parrot-style takeoffs and landings
    // ---------------------------------------------------------------------

    /** Ghast-like 0.91 air drag while flying on its own (the impulses come from WyvernMoveControl). */
    private static final double AIR_DRAG = 0.91D;
    /** Parrot-like: on the ground it takes off now and then (about every 30 s on average). */
    private static final int TAKE_OFF_CHANCE = 600;
    private static final double TAKE_OFF_BOOST = 0.4D;
    /** Each flight lasts 20-50 s before it looks for a place to land. */
    private static final int MIN_FLIGHT_TICKS = 400;
    private static final int FLIGHT_TICKS_RANGE = 600;

    /** Server-side: ticks left in the current free flight before it looks for somewhere to land. */
    private int flightTicks;

    /** Flying on its own: not ridden, not ordered to sit, and not chasing anything. */
    public boolean canFlyFreely() {
        return this.getIsFlying() && !this.isVehicle() && !this.isOrderedToSit() && this.getTarget() == null;
    }

    public boolean wantsToLand() {
        return this.flightTicks <= 0;
    }

    /** Nowhere to land (water, lava): keep soaring a little longer before trying again. */
    public void extendFlight() {
        this.flightTicks = WyvernLandGoal.LANDING_RETRY_TICKS;
    }

    /** Parrot-like takeoff: a hop into the air, then it glides like a ghast. */
    private void takeOff() {
        this.setIsFlying(true);
        if (this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, TAKE_OFF_BOOST, 0.0D));
        }
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isVehicle() && this.getControllingPassenger() instanceof Player && getIsFlying()) {
            this.setNoGravity(true);
            this.moveRelative(RIDDEN_FLYER_MOVE_SPEED, travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            Vec3 delta = this.getDeltaMovement()
                    .multiply(RIDDEN_FLYER_FRICTION, RIDDEN_FLYER_FALL_SPEED, RIDDEN_FLYER_FRICTION)
                    .subtract(0.0D, RIDDEN_FLYER_GRAVITY_PULL, 0.0D);
            // Even with descend/Z held, never push it below the water
            // surface once it's touching water — floats instead of sinking.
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
                this.move(MoverType.SELF, this.getDeltaMovement());
                this.setDeltaMovement(this.getDeltaMovement().scale(AIR_DRAG));
            }
            this.fallDistance = 0.0F;
        } else {
            applyWaterBuoyancy();
            applyLavaBuoyancy();
            super.travel(travelVector);
        }
    }

    @Override
    public void aiStep() {
        tickWingFlap();
        tickGrowth();
        tickEssenceTransform();

        if (!this.level().isClientSide) {
            if (!getIsFlying() && !this.isSittingSynced() && isOnAir() && this.getDeltaMovement().y < 0.0D) {
                this.setDeltaMovement(this.getDeltaMovement().multiply(1.0D, 0.6D, 1.0D));
            }

            if (!this.isTame() && this.level().dimension() == ModDimensions.WYVERN_LAIR
                    && this.getY() < LAIR_DESPAWN_Y) {
                this.discard();
                return;
            }

            // Parrot-like: mostly on the ground, taking off now and then; landing is handled by WyvernLandGoal.
            if (!this.isOrderedToSit() && !this.isTame() && !getIsFlying() && this.getTarget() == null
                    && this.onGround() && this.random.nextInt(TAKE_OFF_CHANCE) == 0) {
                this.takeOff();
            }
            if (this.canFlyFreely() && this.flightTicks > 0) {
                this.flightTicks--;
            }

            if (this.isOrderedToSit() && getIsFlying()) {
                setIsFlying(false);
            }

            boolean solidGroundBelow = this.level().getBlockState(this.blockPosition().below()).canOcclude();
            if (this.getTarget() != null && !this.isOrderedToSit() && !this.isVehicle()) {
                if (!solidGroundBelow && this.random.nextInt(COMBAT_FLIGHT_TOGGLE_ODDS) == 0) {
                    // No solid ground to fight from here — take off instead.
                    setIsFlying(true);
                    if (this.onGround()) {
                        this.setDeltaMovement(this.getDeltaMovement().add(0, 0.4D, 0));
                    }
                } else if (getIsFlying() && solidGroundBelow && this.random.nextInt(COMBAT_FLIGHT_TOGGLE_ODDS) == 0) {
                    // Ground is available — land to keep fighting from there instead of flying.
                    setIsFlying(false);
                }
            }

            if (getIsFlying() && !this.isVehicle() && isAirborneFlapping()) {
                wingFlap();
            }
        }

        super.aiStep();
    }

    private final AgeGrowthScaler growth = new AgeGrowthScaler();

    private int getGrowthTicks() {
        return getTier() == WyvernTier.TIER_1 ? TIER_1_GROWTH_TICKS : SLOW_GROWTH_TICKS;
    }

    /** Scale fraction a baby starts with, relative to the tier's render scale. */
    private float getBabyFraction() {
        return BABY_SCALE / getTier().getRenderScale();
    }

    private float getGrowthFraction() {
        return this.growth.targetScale(this, getGrowthTicks(), getBabyFraction(), 1.0F);
    }

    private void tickGrowth() {
        this.growth.tick(this, getGrowthTicks(), getBabyFraction(), 1.0F);
    }

    @Override
    public void updateGrowthScale() {
        this.tickGrowth();
    }

    public float getVisualScale() {
        return getGrowthFraction() * getTier().getRenderScale();
    }

    private void tickWingFlap() {
        if (this.level().isClientSide) {
            return;
        }

        int flapCounter = this.entityData.get(DATA_WING_FLAP_TICKS);
        if (flapCounter > 0 && ++flapCounter > WING_FLAP_BURST_TICKS) {
            flapCounter = 0;
        }
        this.entityData.set(DATA_WING_FLAP_TICKS, flapCounter);
        if (flapCounter == 5) {
            this.playSound(ModSounds.WYVERN_WING_FLAP.get(), 0.4F, 1.0F);
        }

        int mouthCounter = this.entityData.get(DATA_BITE_TICKS);
        if (mouthCounter > 0 && ++mouthCounter > MOUTH_BURST_TICKS) {
            mouthCounter = 0;
        }
        this.entityData.set(DATA_BITE_TICKS, mouthCounter);
    }

    /** Countdown for essence transformations: sound partway through, variant swap at the end. */
    private void tickEssenceTransform() {
        if (this.level().isClientSide || !isTransforming()) {
            return;
        }
        int ticks = getTransformTicks() - 1;
        this.entityData.set(DATA_TRANSFORM_TICKS, ticks);
        if (ticks == TRANSFORM_SOUND_TICKS) {
            this.playSound(ModSounds.HORSE_TRANSFORM.get(), 1.0F, 1.0F);
        }
        if (ticks <= 0) {
            setVariant(getTransformTarget());
        }
    }

    public void wingFlap() {
        if (this.entityData.get(DATA_WING_FLAP_TICKS) == 0) {
            this.entityData.set(DATA_WING_FLAP_TICKS, 1);
        }
    }

    public boolean isDiving() {
        return this.entityData.get(DATA_DIVING);
    }

    private void setDiving(boolean diving) {
        if (this.entityData.get(DATA_DIVING) != diving) {
            this.entityData.set(DATA_DIVING, diving);
        }
    }

    @Override
    public void jumpFromGround() {
        if (getIsFlying()) {
            wingFlap();
        }
        super.jumpFromGround();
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
        this.setVariant(WyvernVariant.valueOf(tag.getString("WyvernVariant")));
        PetStorageTags.restoreCommon(tag, this);
    }
}
