package com.example.neomocreatures.event;

import javax.annotation.Nullable;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.effect.PetrifiedImmunity;
import com.example.neomocreatures.init.ModMobEffects;

import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

/** Grants a short immunity when Petrified ends (expired or removed) and refuses it while that immunity lasts. */
@EventBusSubscriber(modid = NeoMoCreatures.MODID)
public final class PetrifiedImmunityHandler {

    private PetrifiedImmunityHandler() {
    }

    private static boolean isPetrified(@Nullable MobEffectInstance instance) {
        return instance != null && instance.getEffect().value() == ModMobEffects.PETRIFIED.get();
    }

    @SubscribeEvent
    public static void onEffectExpired(MobEffectEvent.Expired event) {
        if (!event.getEntity().level().isClientSide() && isPetrified(event.getEffectInstance())) {
            PetrifiedImmunity.grant(event.getEntity());
        }
    }

    /** Covers milk, commands and any other way of removing the effect early. */
    @SubscribeEvent
    public static void onEffectRemoved(MobEffectEvent.Remove event) {
        if (!event.getEntity().level().isClientSide() && isPetrified(event.getEffectInstance())) {
            PetrifiedImmunity.grant(event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (isPetrified(event.getEffectInstance()) && PetrifiedImmunity.isImmune(event.getEntity())) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }
}