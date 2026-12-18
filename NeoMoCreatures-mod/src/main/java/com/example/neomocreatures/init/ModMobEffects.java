package com.example.neomocreatures.init;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.effect.PetrifiedMobEffect;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMobEffects {

    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, NeoMoCreatures.MODID);

    public static final DeferredHolder<MobEffect, PetrifiedMobEffect> PETRIFIED =
            MOB_EFFECTS.register("petrified", PetrifiedMobEffect::new);

    private ModMobEffects() {
    }
}