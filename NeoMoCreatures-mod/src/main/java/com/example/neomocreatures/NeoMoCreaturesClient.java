package com.example.neomocreatures;

import com.example.neomocreatures.client.*;
import com.example.neomocreatures.client.legacy.LegacyRendererSelector;
import com.example.neomocreatures.client.legacy.MoCLegacyBigCatManeModel;
import com.example.neomocreatures.client.legacy.MoCLegacyBigCatModel;
import com.example.neomocreatures.client.legacy.MoCLegacyBigCatRenderer;
import com.example.neomocreatures.client.legacy.MoCLegacyScorpionModel;
import com.example.neomocreatures.client.legacy.MoCLegacyScorpionRenderer;
import com.example.neomocreatures.client.legacy.MoCLegacySharkModel;
import com.example.neomocreatures.client.legacy.MoCLegacySharkRenderer;
import com.example.neomocreatures.init.ModBlocks;
import com.example.neomocreatures.init.ModEntities;
import com.example.neomocreatures.init.ModFluids;
import com.example.neomocreatures.init.OgreLairWoodBlocks;
import com.example.neomocreatures.init.WyvwoodBlocks;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = NeoMoCreatures.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = NeoMoCreatures.MODID, value = Dist.CLIENT)
public class NeoMoCreaturesClient {
    public NeoMoCreaturesClient(ModContainer container, IEventBus modEventBus) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        // Client-only registrations. They live here (not in NeoMoCreatures) because this class
        // never loads on a dedicated server, where KeyMapping, Minecraft and particle providers don't exist.
        modEventBus.addListener(ModKeyMappings::register);
        modEventBus.addListener(CrystalWaterClientExtensions::register);
        modEventBus.addListener(OgreLairDimensionEffects::register);
        modEventBus.register(ModClientParticles.class);
        NeoForge.EVENT_BUS.register(NightmareOverlayHandler.class);

    }

    /** Registers the model layer definition of every creature. */
    @SubscribeEvent
    static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
                event.registerLayerDefinition(MoCHorseRenderer.MOC_HORSE_LAYER, MoCHorseModel::createBodyLayer);
                event.registerLayerDefinition(MoCHorseMobRenderer.MOC_HORSE_MOB_LAYER, MoCHorseMobModel::createBodyLayer);
                event.registerLayerDefinition(MoCWyvernRenderer.MOC_WYVERN_LAYER, MoCWyvernModel::createBodyLayer);
                event.registerLayerDefinition(MoCEggRenderer.MOC_EGG_LAYER, MoCEggModel::createBodyLayer);
                event.registerLayerDefinition(MoCElephantRenderer.MOC_ELEPHANT_LAYER, MoCElephantModel::createBodyLayer);
                event.registerLayerDefinition(MoCBigCatRenderer.MOC_BIG_CAT_LAYER, MoCBigCatModel::createBodyLayer);
                event.registerLayerDefinition(MoCLegacyBigCatRenderer.MOC_LEGACY_BIG_CAT_LAYER, MoCLegacyBigCatModel::createBodyLayer);
                event.registerLayerDefinition(MoCLegacyBigCatRenderer.MOC_LEGACY_BIG_CAT_MANE_LAYER, MoCLegacyBigCatManeModel::createBodyLayer);
                event.registerLayerDefinition(MoCManticoreRenderer.MOC_MANTICORE_LAYER, MoCManticoreModel::createBodyLayer);
                event.registerLayerDefinition(MoCScorpionRenderer.MOC_SCORPION_LAYER, MoCScorpionModel::createBodyLayer);
                event.registerLayerDefinition(MoCLegacyScorpionRenderer.MOC_LEGACY_SCORPION_LAYER, MoCLegacyScorpionModel::createBodyLayer);
                event.registerLayerDefinition(MoCOstrichRenderer.MOC_OSTRICH_LAYER, MoCOstrichModel::createBodyLayer);
                event.registerLayerDefinition(MoCBearRenderer.MOC_BEAR_LAYER, MoCBearModel::createBodyLayer);
                event.registerLayerDefinition(MoCFoxRenderer.MOC_FOX_LAYER, MoCFoxModel::createBodyLayer);
                event.registerLayerDefinition(MoCKomodoDragonRenderer.MOC_KOMODO_LAYER, MoCKomodoDragonModel::createBodyLayer);
                event.registerLayerDefinition(MoCRaccoonRenderer.MOC_RACCOON_LAYER, MoCRaccoonModel::createBodyLayer);
                event.registerLayerDefinition(MoCChimpanzeeRenderer.MOC_CHIMPANZEE_LAYER, MoCChimpanzeeModel::createBodyLayer);
                event.registerLayerDefinition(MoCGorillaRenderer.MOC_GORILLA_LAYER, MoCGorillaModel::createBodyLayer);
                event.registerLayerDefinition(MoCMeerkatRenderer.MOC_MEERKAT_LAYER, MoCMeerkatModel::createBodyLayer);
                event.registerLayerDefinition(MoCTurkeyRenderer.MOC_TURKEY_LAYER, MoCTurkeyModel::createBodyLayer);
                event.registerLayerDefinition(MoCVultureRenderer.MOC_VULTURE_LAYER, MoCVultureModel::createBodyLayer);
                event.registerLayerDefinition(MoCSeagullRenderer.MOC_SEAGULL_LAYER, MoCSeagullModel::createBodyLayer);
                event.registerLayerDefinition(MoCGoatRenderer.MOC_GOAT_LAYER, MoCGoatModel::createBodyLayer);
                event.registerLayerDefinition(MoCKittyRenderer.MOC_KITTY_LAYER, MoCKittyModel::createBodyLayer);
                event.registerLayerDefinition(MoCKittyBedRenderer.MOC_KITTY_BED_LAYER, MoCKittyBedModel::createBodyLayer);
                event.registerLayerDefinition(MoCLitterBoxRenderer.MOC_LITTER_BOX_LAYER, MoCLitterBoxModel::createBodyLayer);
                event.registerLayerDefinition(MoCSnakeRenderer.MOC_SNAKE_LAYER, MoCSnakeModel::createBodyLayer);
                event.registerLayerDefinition(MoCBunnyRenderer.MOC_BUNNY_LAYER, MoCBunnyModel::createBodyLayer);
                event.registerLayerDefinition(MoCBirdRenderer.MOC_BIRD_LAYER, MoCBirdModel::createBodyLayer);
                event.registerLayerDefinition(MoCSharkRenderer.MOC_SHARK_LAYER, MoCSharkModel::createBodyLayer);
                event.registerLayerDefinition(MoCLegacySharkRenderer.MOC_LEGACY_SHARK_LAYER, MoCLegacySharkModel::createBodyLayer);
                event.registerLayerDefinition(MoCTurtleRenderer.MOC_TURTLE_LAYER, MoCTurtleModel::createBodyLayer);
                event.registerLayerDefinition(MoCStingrayRenderer.MOC_STINGRAY_LAYER, MoCStingrayModel::createBodyLayer);
                event.registerLayerDefinition(MoCDolphinRenderer.MOC_DOLPHIN_LAYER, MoCDolphinModel::createBodyLayer);
                event.registerLayerDefinition(MoCMantaRayRenderer.MOC_MANTA_RAY_LAYER, MoCMantaRayModel::createBodyLayer);
                event.registerLayerDefinition(MoCFishyRenderer.MOC_FISHY_LAYER, MoCFishyModel::createBodyLayer);
                event.registerLayerDefinition(MoCMediumFishRenderer.MOC_MEDIUM_FISH_LAYER, MoCMediumFishModel::createBodyLayer);
                event.registerLayerDefinition(MoCSmallFishRenderer.MOC_SMALL_FISH_LAYER, MoCSmallFishModel::createBodyLayer);
                event.registerLayerDefinition(MoCJellyfishRenderer.MOC_JELLYFISH_LAYER, MoCJellyfishModel::createBodyLayer);
                event.registerLayerDefinition(MoCCrabRenderer.MOC_CRAB_LAYER, MoCCrabModel::createBodyLayer);
                event.registerLayerDefinition(MoCCrocodileRenderer.MOC_CROCODILE_LAYER, MoCCrocodileModel::createBodyLayer);
                event.registerLayerDefinition(MoCOgreRenderer.MOC_OGRE_LAYER, MoCOgreModel::createBodyLayer);
                event.registerLayerDefinition(MoCGreenOgrePrinceLayer.LAYER, MoCGreenOgrePrinceLayer::createLayer);
                event.registerLayerDefinition(MoCFireOgrePrinceLayer.LAYER, MoCFireOgrePrinceLayer::createLayer);
                event.registerLayerDefinition(MoCCaveOgrePrinceLayer.LAYER, MoCCaveOgrePrinceLayer::createLayer);
                event.registerLayerDefinition(MoCWerewolfRenderer.MOC_WEREWOLF_LAYER, MoCWerewolfModel::createBodyLayer);
                event.registerLayerDefinition(MoCWerewolfRenderer.MOC_WEREHUMAN_LAYER,
                        () -> LayerDefinition.create(
                                HumanoidModel.createMesh(
                                        CubeDeformation.NONE, 0.0F),
                                64, 32));
                event.registerLayerDefinition(MoCMinotaurRenderer.MOC_MINOTAUR_LAYER, MoCMinotaurModel::createBodyLayer);
                event.registerLayerDefinition(MoCWildWolfRenderer.MOC_WILD_WOLF_LAYER, MoCWildWolfModel::createBodyLayer);
                event.registerLayerDefinition(MoCBoarRenderer.MOC_BOAR_LAYER, MoCBoarModel::createBodyLayer);
                event.registerLayerDefinition(MoCDeerRenderer.MOC_DEER_LAYER, MoCDeerModel::createBodyLayer);
                event.registerLayerDefinition(MoCRatRenderer.MOC_RAT_LAYER, MoCRatModel::createBodyLayer);
                event.registerLayerDefinition(MoCMouseRenderer.MOC_MOUSE_LAYER, MoCMouseModel::createBodyLayer);
                event.registerLayerDefinition(MoCMoleRenderer.MOC_MOLE_LAYER, MoCMoleModel::createBodyLayer);
                event.registerLayerDefinition(MoCDuckRenderer.MOC_DUCK_LAYER, MoCDuckModel::createBodyLayer);
                event.registerLayerDefinition(MoCFlyRenderer.LAYER, MoCFlyModel::createBodyLayer);
                event.registerLayerDefinition(MoCButterflyRenderer.LAYER, MoCButterflyModel::createBodyLayer);
                event.registerLayerDefinition(MoCDragonflyRenderer.LAYER, MoCDragonflyModel::createBodyLayer);
                event.registerLayerDefinition(MoCFireflyRenderer.LAYER, MoCFireflyModel::createBodyLayer);
                event.registerLayerDefinition(MoCBeeRenderer.LAYER, MoCBeeModel::createBodyLayer);
                event.registerLayerDefinition(MoCSnailRenderer.LAYER, MoCSnailModel::createBodyLayer);
                event.registerLayerDefinition(MoCRoachRenderer.LAYER, MoCRoachModel::createBodyLayer);
                event.registerLayerDefinition(MoCAntRenderer.LAYER, MoCAntModel::createBodyLayer);
                event.registerLayerDefinition(MoCMaggotRenderer.LAYER, MoCMaggotModel::createBodyLayer);
                event.registerLayerDefinition(MoCCricketRenderer.LAYER, MoCCricketModel::createBodyLayer);
                event.registerLayerDefinition(MoCGrasshopperRenderer.LAYER, MoCGrasshopperModel::createBodyLayer);
                event.registerLayerDefinition(MoCSilverSkeletonRenderer.MOC_SILVER_SKELETON_LAYER, MoCSilverSkeletonModel::createBodyLayer);
                event.registerLayerDefinition(MoCWraithRenderer.MOC_WRAITH_LAYER,
                        () -> LayerDefinition.create(
                                HumanoidModel.createMesh(
                                        CubeDeformation.NONE, 0.0F),
                                64, 40));
                event.registerLayerDefinition(MoCMedusaRenderer.MOC_MEDUSA_LAYER, MoCMedusaModel::createBodyLayer);
                event.registerLayerDefinition(MoCEntRenderer.MOC_ENT_LAYER, MoCEntModel::createBodyLayer);
                event.registerLayerDefinition(MoCMiniGolemRenderer.MOC_MINI_GOLEM_LAYER, MoCMiniGolemModel::createBodyLayer);
                event.registerLayerDefinition(MoCBigGolemRenderer.MOC_BIG_GOLEM_LAYER, MoCBigGolemModel::createBodyLayer);
                event.registerLayerDefinition(PetrifiedStoneShell.WIDE_LAYER, () -> PetrifiedStoneShell.createLayer(false));
                event.registerLayerDefinition(PetrifiedStoneShell.SLIM_LAYER, () -> PetrifiedStoneShell.createLayer(true));
    }

    /** Binds every entity type to its renderer. */
    @SubscribeEvent
    static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
                event.registerEntityRenderer(ModEntities.MOC_HORSE.get(), MoCHorseRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_HORSE_MOB.get(), MoCHorseMobRenderer::new);
                event.registerEntityRenderer(ModEntities.WYVERN.get(), MoCWyvernRenderer::new);
                event.registerEntityRenderer(ModEntities.WYVERN_TIER2.get(), MoCWyvernRenderer::new);
                event.registerEntityRenderer(ModEntities.WYVERN_MOTHER.get(), MoCWyvernRenderer::new);
                event.registerEntityRenderer(ModEntities.WYVERN_MOTHER_TAMED.get(), MoCWyvernRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_EGG.get(), MoCEggRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_ELEPHANT.get(), MoCElephantRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_BIG_CAT.get(), LegacyRendererSelector.of(
                        () -> Config.LEGACY.legacyBigCatModels.get(),
                        MoCLegacyBigCatRenderer::new,
                        MoCBigCatRenderer::new));
                event.registerEntityRenderer(ModEntities.MOC_MANTICORE.get(), MoCManticoreRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_SCORPION.get(), LegacyRendererSelector.of(
                        () -> Config.LEGACY.legacyScorpionModel.get(),
                        MoCLegacyScorpionRenderer::new,
                        MoCScorpionRenderer::new));
                event.registerEntityRenderer(ModEntities.MOC_OSTRICH.get(), MoCOstrichRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_BEAR.get(), MoCBearRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_FOX.get(), MoCFoxRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_KOMODO_DRAGON.get(), MoCKomodoDragonRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_RACCOON.get(), MoCRaccoonRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_CHIMPANZEE.get(), MoCChimpanzeeRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_GORILLA.get(), MoCGorillaRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_MEERKAT.get(), MoCMeerkatRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_TURKEY.get(), MoCTurkeyRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_VULTURE.get(), MoCVultureRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_SEAGULL.get(), MoCSeagullRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_GOAT.get(), MoCGoatRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_KITTY.get(), MoCKittyRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_KITTY_BED.get(), MoCKittyBedRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_LITTER_BOX.get(), MoCLitterBoxRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_SNAKE.get(), MoCSnakeRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_BUNNY.get(), MoCBunnyRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_BIRD.get(), MoCBirdRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_SHARK.get(), LegacyRendererSelector.of(
                        () -> Config.LEGACY.legacySharkModel.get(),
                        MoCLegacySharkRenderer::new,
                        MoCSharkRenderer::new));
                event.registerEntityRenderer(ModEntities.MOC_TURTLE.get(), MoCTurtleRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_STINGRAY.get(), MoCStingrayRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_DOLPHIN.get(), MoCDolphinRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_MANTA_RAY.get(), MoCMantaRayRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_FISHY.get(), MoCFishyRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_COD.get(), MoCMediumFishRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_SALMON.get(), MoCMediumFishRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_BASS.get(), MoCMediumFishRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_SMALL_FISH.get(), MoCSmallFishRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_JELLYFISH.get(), MoCJellyfishRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_CRAB.get(), MoCCrabRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_CROCODILE.get(), MoCCrocodileRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_GREEN_OGRE.get(), MoCOgreRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_FIRE_OGRE.get(), MoCOgreRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_CAVE_OGRE.get(), MoCOgreRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_GREEN_OGRE_PRINCE.get(),
                        context -> new MoCOgreRenderer<>(context, MoCGreenOgrePrinceLayer.LAYER));
                event.registerEntityRenderer(ModEntities.MOC_FIRE_OGRE_PRINCE.get(),
                        context -> new MoCOgreRenderer<>(context, MoCFireOgrePrinceLayer.LAYER));
                event.registerEntityRenderer(ModEntities.MOC_CAVE_OGRE_PRINCE.get(),
                        context -> new MoCOgreRenderer<>(context, MoCCaveOgrePrinceLayer.LAYER));
                event.registerEntityRenderer(ModEntities.MOC_WEREWOLF.get(), MoCWerewolfRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_MINOTAUR.get(), MoCMinotaurRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_WILD_WOLF.get(), MoCWildWolfRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_BOAR.get(), MoCBoarRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_DEER.get(), MoCDeerRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_RAT.get(), MoCRatRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_HELL_RAT.get(), MoCHellRatRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_MOUSE.get(), MoCMouseRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_MOLE.get(), MoCMoleRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_DUCK.get(), MoCDuckRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_FLY.get(), MoCFlyRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_BUTTERFLY.get(), MoCButterflyRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_DRAGONFLY.get(), MoCDragonflyRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_FIREFLY.get(), MoCFireflyRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_BEE.get(), MoCBeeRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_SNAIL.get(), MoCSnailRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_ROACH.get(), MoCRoachRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_ANT.get(), MoCAntRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_MAGGOT.get(), MoCMaggotRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_CRICKET.get(), MoCCricketRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_GRASSHOPPER.get(), MoCGrasshopperRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_SILVER_SKELETON.get(), MoCSilverSkeletonRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_WRAITH.get(), MoCWraithRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_FLAME_WRAITH.get(), (MoCWraithRenderer::new));
                event.registerEntityRenderer(ModEntities.MOC_MEDUSA.get(), MoCMedusaRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_ENT.get(), MoCEntRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_MINI_GOLEM.get(), MoCMiniGolemRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_THROWABLE_ROCK.get(), MoCThrowableRockRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_BIG_GOLEM.get(), MoCBigGolemRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_SUMMONED_ROCK.get(), MoCThrowableRockRenderer::new);
                event.registerEntityRenderer(ModEntities.MOC_OGRE_DYNAMITE.get(), MoCThrowableRockRenderer::new);
    }

    /** Adds the petrified stone shell to both player renderers (wide and slim arms). */
    @SubscribeEvent
    static void addPlayerLayers(EntityRenderersEvent.AddLayers event) {
        BlockRenderDispatcher blockRenderer = event.getContext().getBlockRenderDispatcher();
        for (PlayerSkin.Model skin : PlayerSkin.Model.values()) {
            if (event.getSkin(skin) instanceof PlayerRenderer renderer) {
                boolean slim = skin == PlayerSkin.Model.SLIM;
                ModelLayerLocation shellLayer = slim ? PetrifiedStoneShell.SLIM_LAYER : PetrifiedStoneShell.WIDE_LAYER;
                PlayerModel<AbstractClientPlayer> shell =
                        new PlayerModel<>(event.getEntityModels().bakeLayer(shellLayer), slim);
                renderer.addLayer(new PetrifiedStoneLayer(renderer, blockRenderer, shell));
            }
        }
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Wyvern block set: render as "cutout"
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.WYVWOOD_SAPLING.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.TALL_WYVGRASS.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.WYVWOOD_LEAVES.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(WyvwoodBlocks.DOOR.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(WyvwoodBlocks.TRAPDOOR.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(OgreLairWoodBlocks.DOOR.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(OgreLairWoodBlocks.TRAPDOOR.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModFluids.CRYSTAL_WATER.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(ModFluids.FLOWING_CRYSTAL_WATER.get(), RenderType.translucent());
            ModItemProperties.register();
        });
    }
}