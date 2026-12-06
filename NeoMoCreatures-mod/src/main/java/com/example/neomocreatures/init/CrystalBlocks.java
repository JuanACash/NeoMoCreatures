package com.example.neomocreatures.init;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Blue crystals of the Ogre Lair Crystal Cave, in a translucent and an opaque variant.
 * Both need an iron pickaxe (see the needs_iron_tool tag) and drop themselves.
 */
public final class CrystalBlocks {

    private static final int TRANSPARENT_LIGHT_LEVEL = 15;
    private static final int OPAQUE_LIGHT_LEVEL = 13;
    private static final float DESTROY_TIME = 2.0F;
    private static final float BLAST_RESISTANCE = 6.0F;

    public static final DeferredBlock<TransparentBlock> TRANSPARENT = ModBlocks.BLOCKS.registerBlock(
            "crystal_transparent",
            props -> new TransparentBlock(props),
            baseProperties()
                    .lightLevel(state -> TRANSPARENT_LIGHT_LEVEL)
                    .noOcclusion()
                    .isValidSpawn((state, level, pos, type) -> false)
                    .isRedstoneConductor((state, level, pos) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos) -> false));

    public static final DeferredBlock<Block> OPAQUE = ModBlocks.BLOCKS.registerSimpleBlock(
            "crystal_opaque",
            baseProperties().lightLevel(state -> OPAQUE_LIGHT_LEVEL));

    public static final DeferredItem<BlockItem> TRANSPARENT_ITEM =
            ModItems.ITEMS.registerSimpleBlockItem("crystal_transparent", TRANSPARENT);

    public static final DeferredItem<BlockItem> OPAQUE_ITEM =
            ModItems.ITEMS.registerSimpleBlockItem("crystal_opaque", OPAQUE);

    private CrystalBlocks() {
    }

    private static BlockBehaviour.Properties baseProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_LIGHT_BLUE)
                .sound(SoundType.AMETHYST)
                .strength(DESTROY_TIME, BLAST_RESISTANCE)
                .requiresCorrectToolForDrops();
    }

    /** Forces this class to load so its registry entries exist before the registry events fire. */
    public static void init() {
    }

    public static void addToCreativeTab(CreativeModeTab.Output output) {
        output.accept(TRANSPARENT_ITEM.get());
        output.accept(OPAQUE_ITEM.get());
    }
}