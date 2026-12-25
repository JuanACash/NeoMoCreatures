package com.example.neomocreatures.client;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.entity.vulture.MoCVultureEntity;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class MoCVultureRenderer extends MobRenderer<MoCVultureEntity, MoCVultureModel<MoCVultureEntity>> {

    public static final ModelLayerLocation MOC_VULTURE_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID, "moc_vulture"), "main");

    private static final EntityTextureCache TEXTURE_CACHE = new EntityTextureCache("moc_vulture");
    private static final float SHADOW_RADIUS = 0.5F;

    public MoCVultureRenderer(EntityRendererProvider.Context context) {
        super(context, new MoCVultureModel<>(context.bakeLayer(MOC_VULTURE_LAYER)), SHADOW_RADIUS);
    }

    @Override
    public ResourceLocation getTextureLocation(MoCVultureEntity entity) {
        return TEXTURE_CACHE.get("vulture");
    }
}