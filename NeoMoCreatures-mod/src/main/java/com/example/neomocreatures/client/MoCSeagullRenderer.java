package com.example.neomocreatures.client;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.entity.seagull.MoCSeagullEntity;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class MoCSeagullRenderer extends MobRenderer<MoCSeagullEntity, MoCSeagullModel<MoCSeagullEntity>> {

    public static final ModelLayerLocation MOC_SEAGULL_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID, "moc_seagull"), "main");

    private static final EntityTextureCache TEXTURE_CACHE = new EntityTextureCache("moc_seagull");
    private static final float SHADOW_RADIUS = 0.3F;

    public MoCSeagullRenderer(EntityRendererProvider.Context context) {
        super(context, new MoCSeagullModel<>(context.bakeLayer(MOC_SEAGULL_LAYER)), SHADOW_RADIUS);
    }

    @Override
    public ResourceLocation getTextureLocation(MoCSeagullEntity entity) {
        return TEXTURE_CACHE.get("seagull");
    }
}