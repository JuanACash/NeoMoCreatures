package com.example.neomocreatures.client;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.entity.medusa.MoCMedusaEntity;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Renders the Medusa with the texture of its variant. */
public class MoCMedusaRenderer extends MobRenderer<MoCMedusaEntity, MoCMedusaModel<MoCMedusaEntity>> {

    private static final EntityTextureCache TEXTURE_CACHE = new EntityTextureCache("moc_medusa");

    public static final ModelLayerLocation MOC_MEDUSA_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID, "moc_medusa"), "main");

    private static final float SHADOW_RADIUS = 0.6F;

    public MoCMedusaRenderer(EntityRendererProvider.Context context) {
        super(context, new MoCMedusaModel<>(context.bakeLayer(MOC_MEDUSA_LAYER)), SHADOW_RADIUS);
    }

    @Override
    public ResourceLocation getTextureLocation(MoCMedusaEntity entity) {
        return TEXTURE_CACHE.get(entity.getVariant().getTextureName());
    }
}