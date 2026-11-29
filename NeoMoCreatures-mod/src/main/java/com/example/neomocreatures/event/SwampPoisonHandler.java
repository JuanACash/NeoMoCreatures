package com.example.neomocreatures.event;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.init.ModTags;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Poisons any creature swimming in the water of the Ogre Lair swamp, except the ones in the immune tag. */
@EventBusSubscriber(modid = NeoMoCreatures.MODID)
public class SwampPoisonHandler {

    private static final int CHECK_INTERVAL_TICKS = 10;
    private static final int POISON_DURATION_TICKS = 100;
    private static final int POISON_AMPLIFIER = 0;

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (entity.level().isClientSide || !(entity instanceof LivingEntity living)) {
            return;
        }
        if (living.tickCount % CHECK_INTERVAL_TICKS != 0 || !living.isInWater()) {
            return;
        }
        if (living.getType().is(ModTags.SWAMP_POISON_IMMUNE)) {
            return;
        }
        if (living.level().getBiome(living.blockPosition()).is(ModTags.OGRE_LAIR_SWAMP_BIOMES)) {
            living.addEffect(new MobEffectInstance(MobEffects.POISON, POISON_DURATION_TICKS, POISON_AMPLIFIER));
        }
    }
}