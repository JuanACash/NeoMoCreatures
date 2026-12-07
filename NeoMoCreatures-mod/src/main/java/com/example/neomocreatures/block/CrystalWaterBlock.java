package com.example.neomocreatures.block;

import com.example.neomocreatures.NeoMoCreatures;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * Glowing crystal water: heals players that touch it and burns the ogres listed in the harmed entity tag.
 * Ogre princes are simply not in that tag, so the block needs no special case for them.
 */
public class CrystalWaterBlock extends LiquidBlock {

    public static final TagKey<EntityType<?>> HARMED_ENTITIES = TagKey.create(Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID, "crystal_water_harmed"));

    private static final int REGENERATION_AMPLIFIER = 1;
    private static final int REGENERATION_DURATION_TICKS = 100;
    /** The effect is only renewed below this duration so it keeps its normal healing rhythm. */
    private static final int REGENERATION_REFRESH_BELOW_TICKS = 40;
    private static final float HARM_AMOUNT = 3.0F;
    private static final int HARM_INTERVAL_TICKS = 20;

    public CrystalWaterBlock(FlowingFluid fluid, BlockBehaviour.Properties properties) {
        super(fluid, properties);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !(entity instanceof LivingEntity living)) {
            return;
        }
        if (living instanceof Player) {
            this.healPlayer(living);
        } else if (entity.getType().is(HARMED_ENTITIES)) {
            this.harm(level, living);
        }
    }

    private void healPlayer(LivingEntity player) {
        MobEffectInstance current = player.getEffect(MobEffects.REGENERATION);
        if (current == null || current.getDuration() < REGENERATION_REFRESH_BELOW_TICKS) {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, REGENERATION_DURATION_TICKS,
                    REGENERATION_AMPLIFIER, true, true));
        }
    }

    private void harm(Level level, LivingEntity entity) {
        if (entity.tickCount % HARM_INTERVAL_TICKS == 0) {
            entity.hurt(level.damageSources().magic(), HARM_AMOUNT);
        }
    }
}