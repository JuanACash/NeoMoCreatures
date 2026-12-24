package com.example.neomocreatures.entity.meerkat;

import javax.annotation.Nullable;

import com.example.neomocreatures.entity.AgeGrowthScaler;
import com.example.neomocreatures.init.ModEntities;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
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

public class MoCMeerkatEntity extends TamableAnimal implements MeerkatPose {

    private static final int GROWTH_TICKS = 24000;
    private static final float BABY_SCALE = 0.4F;
    private static final float ADULT_SCALE = 0.7F;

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
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STANDING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.5D));
        this.goalSelector.addGoal(2, new MeerkatSentinelGoal(this));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.growth.tick(this);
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