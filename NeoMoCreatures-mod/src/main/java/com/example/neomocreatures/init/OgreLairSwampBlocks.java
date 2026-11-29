package com.example.neomocreatures.init;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MudBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/** Blocks that belong only to the Ogre Lair swamp. */
public final class OgreLairSwampBlocks {

    public static final DeferredBlock<MudBlock> MUD = ModBlocks.BLOCKS.registerBlock("mud_ogre_lair",
            MudBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.MUD));

    public static final DeferredItem<BlockItem> MUD_ITEM =
            ModItems.ITEMS.registerSimpleBlockItem("mud_ogre_lair", MUD);

    private OgreLairSwampBlocks() {
    }

    /** Forces this class to load so its registry entries exist before the registry events fire. */
    public static void init() {
    }

    public static void addToCreativeTab(CreativeModeTab.Output output) {
        output.accept(MUD_ITEM.get());
    }
}