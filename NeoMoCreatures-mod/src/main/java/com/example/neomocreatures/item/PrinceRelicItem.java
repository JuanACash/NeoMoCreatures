package com.example.neomocreatures.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;

/** Base for the Ogre Prince relics: diamond-tool durability, enchantable only with Unbreaking and Mending. */
public abstract class PrinceRelicItem extends Item implements PrinceRelic {

    /** Same enchantability as diamond tools. */
    private static final int ENCHANTMENT_VALUE = 10;

    protected PrinceRelicItem(Properties properties) {
        super(properties);
    }

    public static Properties properties() {
        return new Properties().durability(Tiers.DIAMOND.getUses());
    }

    @Override
    public int getEnchantmentValue() {
        return ENCHANTMENT_VALUE;
    }

}