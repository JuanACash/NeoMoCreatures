package com.example.neomocreatures.init;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Reinforced Ogre Lair wood: Ogre Lair timber fused with ogre stone. Players break it like wood, but
 * ogres can never destroy it, and it has a wall instead of a fence.
 */
public final class ReinforcedOgreWoodBlocks {

    private static final int BUTTON_PRESS_TICKS = 30;

    public static final DeferredBlock<Block> PLANKS = ModBlocks.BLOCKS.registerBlock(
            "reinforced_ogre_lair_planks", Block::new, woodProperties(Blocks.OAK_PLANKS));
    public static final DeferredBlock<StairBlock> STAIRS = ModBlocks.BLOCKS.registerBlock(
            "reinforced_ogre_lair_stairs",
            props -> new StairBlock(PLANKS.get().defaultBlockState(), props), woodProperties(Blocks.OAK_PLANKS));
    public static final DeferredBlock<SlabBlock> SLAB = ModBlocks.BLOCKS.registerBlock(
            "reinforced_ogre_lair_slab", SlabBlock::new, woodProperties(Blocks.OAK_PLANKS));
    public static final DeferredBlock<WallBlock> WALL = ModBlocks.BLOCKS.registerBlock(
            "reinforced_ogre_lair_wall", WallBlock::new, woodProperties(Blocks.OAK_PLANKS).forceSolidOn());
    public static final DeferredBlock<ButtonBlock> BUTTON = ModBlocks.BLOCKS.registerBlock(
            "reinforced_ogre_lair_button",
            props -> new ButtonBlock(ModBlockSetTypes.OGRE_LAIR, BUTTON_PRESS_TICKS, props),
            woodProperties(Blocks.OAK_BUTTON));
    public static final DeferredBlock<PressurePlateBlock> PRESSURE_PLATE = ModBlocks.BLOCKS.registerBlock(
            "reinforced_ogre_lair_pressure_plate",
            props -> new PressurePlateBlock(ModBlockSetTypes.OGRE_LAIR, props),
            woodProperties(Blocks.OAK_PRESSURE_PLATE));

    public static final DeferredBlock<RotatedPillarBlock> LOG = registerPillar("reinforced_ogre_lair_log");
    public static final DeferredBlock<RotatedPillarBlock> WOOD = registerPillar("reinforced_ogre_lair_wood");
    public static final DeferredBlock<RotatedPillarBlock> CARVED_LOG = registerPillar("carved_reinforced_ogre_lair_log");

    public static final DeferredItem<BlockItem> PLANKS_ITEM = item("reinforced_ogre_lair_planks", PLANKS);
    public static final DeferredItem<BlockItem> STAIRS_ITEM = item("reinforced_ogre_lair_stairs", STAIRS);
    public static final DeferredItem<BlockItem> SLAB_ITEM = item("reinforced_ogre_lair_slab", SLAB);
    public static final DeferredItem<BlockItem> WALL_ITEM = item("reinforced_ogre_lair_wall", WALL);
    public static final DeferredItem<BlockItem> BUTTON_ITEM = item("reinforced_ogre_lair_button", BUTTON);
    public static final DeferredItem<BlockItem> PRESSURE_PLATE_ITEM = item("reinforced_ogre_lair_pressure_plate", PRESSURE_PLATE);
    public static final DeferredItem<BlockItem> LOG_ITEM = item("reinforced_ogre_lair_log", LOG);
    public static final DeferredItem<BlockItem> WOOD_ITEM = item("reinforced_ogre_lair_wood", WOOD);
    public static final DeferredItem<BlockItem> CARVED_LOG_ITEM = item("carved_reinforced_ogre_lair_log", CARVED_LOG);

    private ReinforcedOgreWoodBlocks() {
    }

    /** Forces this class to load so its registry entries exist before the registry events fire. */
    public static void init() {
    }

    public static void addToCreativeTab(CreativeModeTab.Output output) {
        output.accept(LOG_ITEM.get());
        output.accept(WOOD_ITEM.get());
        output.accept(CARVED_LOG_ITEM.get());
        output.accept(PLANKS_ITEM.get());
        output.accept(STAIRS_ITEM.get());
        output.accept(SLAB_ITEM.get());
        output.accept(WALL_ITEM.get());
        output.accept(BUTTON_ITEM.get());
        output.accept(PRESSURE_PLATE_ITEM.get());
    }

    private static DeferredBlock<RotatedPillarBlock> registerPillar(String name) {
        return ModBlocks.BLOCKS.registerBlock(name, RotatedPillarBlock::new, woodProperties(Blocks.OAK_LOG));
    }

    private static DeferredItem<BlockItem> item(String name, DeferredBlock<? extends Block> block) {
        return ModItems.ITEMS.registerSimpleBlockItem(name, block);
    }

    /** Wood hardness and sounds, with the dark map colour of the reinforced material. */
    private static BlockBehaviour.Properties woodProperties(Block base) {
        return BlockBehaviour.Properties.ofFullCopy(base).mapColor(MapColor.TERRACOTTA_BROWN);
    }
}