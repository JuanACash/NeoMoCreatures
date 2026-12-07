package com.example.neomocreatures.init;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.block.CrystalWaterBlock;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Registers the crystal water fluid: its type, its source and flowing forms and its block. */
public final class ModFluids {

    /** Full brightness, so the water shines strongly in the dark cave. */
    private static final int LIGHT_LEVEL = 15;

    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, NeoMoCreatures.MODID);

    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(Registries.FLUID, NeoMoCreatures.MODID);

    public static final DeferredHolder<FluidType, FluidType> CRYSTAL_WATER_TYPE =
            FLUID_TYPES.register("crystal_water", () -> new FluidType(FluidType.Properties.create()
                    .descriptionId("block.neomocreatures.crystal_water")
                    .lightLevel(LIGHT_LEVEL)
                    .canSwim(true)
                    .canDrown(false)
                    .canExtinguish(true)
                    .supportsBoating(true)));

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> CRYSTAL_WATER =
            FLUIDS.register("crystal_water", () -> new BaseFlowingFluid.Source(ModFluids.PROPERTIES));

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING_CRYSTAL_WATER =
            FLUIDS.register("flowing_crystal_water", () -> new BaseFlowingFluid.Flowing(ModFluids.PROPERTIES));

    public static final DeferredBlock<CrystalWaterBlock> CRYSTAL_WATER_BLOCK =
            ModBlocks.BLOCKS.register("crystal_water", () -> new CrystalWaterBlock(CRYSTAL_WATER.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).lightLevel(state -> LIGHT_LEVEL)));

    public static final DeferredHolder<Item, BucketItem> CRYSTAL_WATER_BUCKET =
            ModItems.ITEMS.register("crystal_water_bucket", () -> new BucketItem(CRYSTAL_WATER.get(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    private static final BaseFlowingFluid.Properties PROPERTIES =
            new BaseFlowingFluid.Properties(CRYSTAL_WATER_TYPE, CRYSTAL_WATER, FLOWING_CRYSTAL_WATER)
                    .block(CRYSTAL_WATER_BLOCK)
                    .bucket(CRYSTAL_WATER_BUCKET);

    private ModFluids() {
    }
}