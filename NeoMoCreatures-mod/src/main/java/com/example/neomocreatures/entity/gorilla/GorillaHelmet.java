package com.example.neomocreatures.entity.gorilla;

import java.util.Arrays;
import java.util.Optional;
import java.util.function.Supplier;

import com.example.neomocreatures.init.ModItems;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Helmets a gorilla can wear, each one with its own texture. */
public enum GorillaHelmet {
    LEATHER("leather", () -> Items.LEATHER_HELMET),
    IRON("iron", () -> Items.IRON_HELMET),
    GOLDEN("golden", () -> Items.GOLDEN_HELMET),
    DIAMOND("diamond", () -> Items.DIAMOND_HELMET),
    NETHERITE("netherite", () -> Items.NETHERITE_HELMET),
    HIDE("hide", ModItems.HIDE_HELMET),
    FUR("fur", ModItems.FUR_HELMET),
    REPTILE("reptile", ModItems.REPTILE_HELMET),
    SCORP_DIRT("scorp_dirt", ModItems.SCORP_HELMET_DIRT),
    SCORP_CAVE("scorp_cave", ModItems.SCORP_HELMET_CAVE),
    SCORP_FROST("scorp_frost", ModItems.SCORP_HELMET_FROST),
    SCORP_NETHER("scorp_nether", ModItems.SCORP_HELMET_NETHER),
    SCORP_UNDEAD("scorp_undead", ModItems.SCORP_HELMET_UNDEAD);

    private final String textureName;
    private final Supplier<? extends Item> item;

    GorillaHelmet(String textureName, Supplier<? extends Item> item) {
        this.textureName = textureName;
        this.item = item;
    }

    public String textureName() {
        return this.textureName;
    }

    public static Optional<GorillaHelmet> of(ItemStack stack) {
        return Arrays.stream(values()).filter(helmet -> stack.is(helmet.item.get())).findFirst();
    }
}