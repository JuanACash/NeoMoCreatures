package com.example.neomocreatures.item;

import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.common.extensions.IItemExtension;

/** Rules shared by every Ogre Prince relic, whichever class it extends. */
public interface PrinceRelic extends IItemExtension {

    /** Only Unbreaking and Mending are allowed, at the enchanting table, in anvils and by command. */
    @Override
    default boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return enchantment.is(Enchantments.UNBREAKING) || enchantment.is(Enchantments.MENDING);
    }

    /** Losing durability must not replay the equip animation; only a different item or slot should. */
    @Override
    default boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }
}