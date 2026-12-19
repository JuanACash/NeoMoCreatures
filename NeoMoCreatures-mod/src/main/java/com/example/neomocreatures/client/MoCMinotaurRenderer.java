package com.example.neomocreatures.client;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.entity.minotaur.MoCMinotaurEntity;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Renders the Minotaur with one texture per coat variant. */
public class MoCMinotaurRenderer extends MobRenderer<MoCMinotaurEntity, MoCMinotaurModel<MoCMinotaurEntity>> {

    private static final EntityTextureCache TEXTURE_CACHE = new EntityTextureCache("moc_minotaur");

    public static final ModelLayerLocation MOC_MINOTAUR_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID, "moc_minotaur"), "main");

    private static final float SHADOW_RADIUS = 0.7F;

    public MoCMinotaurRenderer(EntityRendererProvider.Context context) {
        super(context, new MoCMinotaurModel<>(context.bakeLayer(MOC_MINOTAUR_LAYER)), SHADOW_RADIUS);
    }

    @Override
    public ResourceLocation getTextureLocation(MoCMinotaurEntity entity) {
        return TEXTURE_CACHE.get(entity.getVariant().getTextureName());
    }
}