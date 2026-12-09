package com.example.neomocreatures.init;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.worldgen.PlatformChasmPiece;
import com.example.neomocreatures.worldgen.PlatformChasmStructure;
import com.example.neomocreatures.worldgen.lair.OgreLairPiece;
import com.example.neomocreatures.worldgen.lair.OgreLairStructure;
import com.example.neomocreatures.worldgen.lair.OgreTemplePiece;
import com.example.neomocreatures.worldgen.lair.OgreTempleStructure;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModStructures {

    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, NeoMoCreatures.MODID);

    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, NeoMoCreatures.MODID);

    public static final DeferredHolder<StructureType<?>, StructureType<PlatformChasmStructure>> PLATFORM_CHASM =
            STRUCTURE_TYPES.register("platform_chasm", () -> () -> PlatformChasmStructure.CODEC);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> PLATFORM_CHASM_PIECE =
            STRUCTURE_PIECES.register("platform_chasm",
                    () -> (StructurePieceType.ContextlessType) PlatformChasmPiece::new);

    public static final DeferredHolder<StructureType<?>, StructureType<OgreTempleStructure>> OGRE_TEMPLE =
            STRUCTURE_TYPES.register("ogre_temple", () -> () -> OgreTempleStructure.CODEC);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> OGRE_TEMPLE_PIECE =
            STRUCTURE_PIECES.register("ogre_temple",
                    () -> (StructurePieceType.ContextlessType) OgreTemplePiece::new);

    public static final DeferredHolder<StructureType<?>, StructureType<OgreLairStructure>> OGRE_LAIR =
            STRUCTURE_TYPES.register("ogre_lair", () -> () -> OgreLairStructure.CODEC);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> OGRE_LAIR_PIECE =
            STRUCTURE_PIECES.register("ogre_lair",
                    () -> (StructurePieceType.ContextlessType) OgreLairPiece::new);

    private ModStructures() {
    }
}