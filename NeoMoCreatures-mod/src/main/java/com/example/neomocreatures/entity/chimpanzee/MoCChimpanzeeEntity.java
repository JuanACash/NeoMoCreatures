package com.example.neomocreatures.entity.chimpanzee;

import java.util.function.Predicate;

import javax.annotation.Nullable;

import com.example.neomocreatures.entity.AgeGrowthScaler;
import com.example.neomocreatures.entity.GrowthScaled;
import com.example.neomocreatures.entity.ai.ConditionalPanicGoal;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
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
import net.minecraft.world.level.Level;

/**
 * Chimpanzee: planned for the original Mo' Creatures but never released, so
 * there is no original code to port. Behaviour follows the only source that
 * exists (the wiki): neutral, attacks only when provoked. Babies never fight
 * and flee from players.
 * <p>
 * Extends {@link TamableAnimal} so taming can be added later without
 * re-registering the entity type or migrating saved data. Taming is
 * intentionally NOT implemented in this step.
 */
public class MoCChimpanzeeEntity extends TamableAnimal implements GrowthScaled {

    private static final int GROWTH_TICKS = 24000;
    private static final float BABY_SCALE = 0.5F;
    private static final float ADULT_SCALE = 0.65F;
    private static final float BABY_FLEE_DISTANCE = 6.0F;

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

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new ConditionalPanicGoal(this, 1.0D, this::isBaby));
        // Babies flee from players; adults are only neutral and never flee on sight.
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, BABY_FLEE_DISTANCE, 1.0D, 1.2D,
                (Predicate<LivingEntity>) target -> this.isBaby()));
        this.goalSelector.addGoal(3, new FollowParentGoal(this, 1.0D));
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
    }

    @Override
    public void updateGrowthScale() {
        this.growth.tick(this);
    }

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