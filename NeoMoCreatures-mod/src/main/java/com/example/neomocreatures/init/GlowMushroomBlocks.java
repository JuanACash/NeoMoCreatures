package com.example.neomocreatures.init;

import com.example.neomocreatures.NeoMoCreatures;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/** Small neon mushrooms of the Ogre Lair. Each one can be grown into its huge version with bone meal. */
public final class GlowMushroomBlocks {

    /** Faint glow: enough to read the cave, not enough to light it up. */
    private static final int LIGHT_LEVEL = 9;

    /** Brighter than the small mushrooms, so a huge one lights its surroundings. */
    private static final int CAP_LIGHT_LEVEL = 12;

    public static final DeferredBlock<MushroomBlock> GREEN = registerMushroom("glow_mushroom_green");
    public static final DeferredBlock<MushroomBlock> BLUE = registerMushroom("glow_mushroom_blue");
    public static final DeferredBlock<MushroomBlock> ORANGE = registerMushroom("glow_mushroom_orange");
    public static final DeferredBlock<MushroomBlock> YELLOW = registerMushroom("glow_mushroom_yellow");

    public static final DeferredItem<BlockItem> GREEN_ITEM = ModItems.ITEMS.registerSimpleBlockItem("glow_mushroom_green", GREEN);
    public static final DeferredItem<BlockItem> BLUE_ITEM = ModItems.ITEMS.registerSimpleBlockItem("glow_mushroom_blue", BLUE);
    public static final DeferredItem<BlockItem> ORANGE_ITEM = ModItems.ITEMS.registerSimpleBlockItem("glow_mushroom_orange", ORANGE);
    public static final DeferredItem<BlockItem> YELLOW_ITEM = ModItems.ITEMS.registerSimpleBlockItem("glow_mushroom_yellow", YELLOW);

    public static final DeferredBlock<HugeMushroomBlock> CAP_GREEN = registerCap("glow_mushroom_cap_green");
    public static final DeferredBlock<HugeMushroomBlock> CAP_BLUE = registerCap("glow_mushroom_cap_blue");
    public static final DeferredBlock<HugeMushroomBlock> CAP_ORANGE = registerCap("glow_mushroom_cap_orange");
    public static final DeferredBlock<HugeMushroomBlock> CAP_YELLOW = registerCap("glow_mushroom_cap_yellow");

    public static final DeferredItem<BlockItem> CAP_GREEN_ITEM = ModItems.ITEMS.registerSimpleBlockItem("glow_mushroom_cap_green", CAP_GREEN);
    public static final DeferredItem<BlockItem> CAP_BLUE_ITEM = ModItems.ITEMS.registerSimpleBlockItem("glow_mushroom_cap_blue", CAP_BLUE);
    public static final DeferredItem<BlockItem> CAP_ORANGE_ITEM = ModItems.ITEMS.registerSimpleBlockItem("glow_mushroom_cap_orange", CAP_ORANGE);
    public static final DeferredItem<BlockItem> CAP_YELLOW_ITEM = ModItems.ITEMS.registerSimpleBlockItem("glow_mushroom_cap_yellow", CAP_YELLOW);

    private GlowMushroomBlocks() {
    }

    /** Forces this class to load so its registry entries exist before the registry events fire. */
    public static void init() {
    }

    public static void addToCreativeTab(CreativeModeTab.Output output) {
        output.accept(GREEN_ITEM.get());
        output.accept(BLUE_ITEM.get());
        output.accept(ORANGE_ITEM.get());
        output.accept(YELLOW_ITEM.get());
        output.accept(CAP_GREEN_ITEM.get());
        output.accept(CAP_BLUE_ITEM.get());
        output.accept(CAP_ORANGE_ITEM.get());
        output.accept(CAP_YELLOW_ITEM.get());
    }

    private static DeferredBlock<MushroomBlock> registerMushroom(String name) {
        ResourceKey<ConfiguredFeature<?, ?>> hugeVariant = ResourceKey.create(Registries.CONFIGURED_FEATURE,
                ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID, name + "_huge"));
        return ModBlocks.BLOCKS.registerBlock(name,
                props -> new MushroomBlock(hugeVariant, props),
                BlockBehaviour.Properties.ofFullCopy(Blocks.RED_MUSHROOM).lightLevel(state -> LIGHT_LEVEL));
    }

    private static DeferredBlock<HugeMushroomBlock> registerCap(String name) {
        return ModBlocks.BLOCKS.registerBlock(name, HugeMushroomBlock::new,
                BlockBehaviour.Properties.ofFullCopy(Blocks.RED_MUSHROOM_BLOCK).lightLevel(state -> CAP_LIGHT_LEVEL));
    }

}