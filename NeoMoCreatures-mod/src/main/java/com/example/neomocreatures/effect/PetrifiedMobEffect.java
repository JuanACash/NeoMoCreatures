package com.example.neomocreatures.effect;

import com.example.neomocreatures.NeoMoCreatures;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Turns the victim into a statue: no walking and no jumping while the effect lasts. */
public class PetrifiedMobEffect extends MobEffect {

    private static final int EFFECT_COLOR = 0x6B6B6B;
    private static final double FULL_REDUCTION = -1.0D;

    public PetrifiedMobEffect() {
        super(MobEffectCategory.HARMFUL, EFFECT_COLOR);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED,
                ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID, "effect.petrified.speed"),
                FULL_REDUCTION, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(Attributes.JUMP_STRENGTH,
                ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID, "effect.petrified.jump"),
                FULL_REDUCTION, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}