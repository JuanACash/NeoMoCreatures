package com.example.neomocreatures.init;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Ogre stone: as tough as obsidian, needs a diamond pickaxe and can never be broken by ogres.
 * It is the building material of the ogre camps and huts.
 */
public final class OgreStoneBlocks {

    public static final DeferredBlock<Block> STONE = registerBlock("ogre_stone");
    public static final DeferredBlock<Block> BRICKS = registerBlock("ogre_stone_bricks");
    public static final DeferredBlock<Block> CHISELED = registerBlock("chiseled_ogre_stone");
    public static final DeferredBlock<RotatedPillarBlock> PILLAR = ModBlocks.BLOCKS.registerBlock(
            "ogre_stone_pillar", RotatedPillarBlock::new, stoneProperties());
    public static final DeferredBlock<StairBlock> BRICK_STAIRS = ModBlocks.BLOCKS.registerBlock(
            "ogre_stone_brick_stairs",
            props -> new StairBlock(BRICKS.get().defaultBlockState(), props), stoneProperties());
    public static final DeferredBlock<SlabBlock> BRICK_SLAB = ModBlocks.BLOCKS.registerBlock(
            "ogre_stone_brick_slab", SlabBlock::new, stoneProperties());

    public static final DeferredItem<BlockItem> STONE_ITEM = ModItems.ITEMS.registerSimpleBlockItem("ogre_stone", STONE);
    public static final DeferredItem<BlockItem> BRICKS_ITEM = ModItems.ITEMS.registerSimpleBlockItem("ogre_stone_bricks", BRICKS);
    public static final DeferredItem<BlockItem> CHISELED_ITEM = ModItems.ITEMS.registerSimpleBlockItem("chiseled_ogre_stone", CHISELED);
    public static final DeferredItem<BlockItem> PILLAR_ITEM = ModItems.ITEMS.registerSimpleBlockItem("ogre_stone_pillar", PILLAR);
    public static final DeferredItem<BlockItem> BRICK_STAIRS_ITEM = ModItems.ITEMS.registerSimpleBlockItem("ogre_stone_brick_stairs", BRICK_STAIRS);
    public static final DeferredItem<BlockItem> BRICK_SLAB_ITEM = ModItems.ITEMS.registerSimpleBlockItem("ogre_stone_brick_slab", BRICK_SLAB);

    private OgreStoneBlocks() {
    }

    /** Forces this class to load so its registry entries exist before the registry events fire. */
    public static void init() {
    }

    public static void addToCreativeTab(CreativeModeTab.Output output) {
        output.accept(STONE_ITEM.get());
        output.accept(BRICKS_ITEM.get());
        output.accept(CHISELED_ITEM.get());
        output.accept(PILLAR_ITEM.get());
        output.accept(BRICK_STAIRS_ITEM.get());
        output.accept(BRICK_SLAB_ITEM.get());
    }

    private static DeferredBlock<Block> registerBlock(String name) {
        return ModBlocks.BLOCKS.registerBlock(name, Block::new, stoneProperties());
    }

    /** Same hardness, blast resistance and tool requirement as obsidian, with its own map colour. */
    private static BlockBehaviour.Properties stoneProperties() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN).mapColor(MapColor.TERRACOTTA_BROWN);
    }
}